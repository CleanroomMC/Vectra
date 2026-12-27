/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.doubles;

import com.cleanroommc.vectra.api.function.DoubleObjConsumer;
import com.cleanroommc.vectra.api.function.DoubleObjFunction;
import com.cleanroommc.vectra.api.function.DoubleObjPredicate;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjMap;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Generation;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.Reserved;
import com.cleanroommc.vectra.view.doubles.Double2ObjMapView;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.BiFunction;
import java.util.function.DoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

/**
 * Concurrent {@link Double2ObjMap}. Every operation on a single key is atomic and linearizable, and readers never write.
 *
 * <p>Keys and values sit in parallel arrays. A key is written once into its slot and stays there until the table is
 * replaced, so removal leaves the key behind with a tombstone value. Each update is one CAS on the value reference.
 * Growth copies live entries into a larger table, and threads that run into a copy help finish it in chunks.
 *
 * <p>The mapping functions of {@code compute}, {@code computeIfAbsent}, {@code merge} and the like run once per call.
 * Other writes to the key wait for them, and lookups still see the value from before.
 *
 * <p>{@code size}, {@code forEach}, {@code clear}, cursors and streams are weakly consistent. Cursors and streams
 * traverse a snapshot taken when they are created.
 *
 * @param <V> the value type
 */
@SuppressWarnings("unchecked")
public final class ConcurrentDouble2ObjHashMap<V> implements Double2ObjMap<V>, Concurrent {

    private static final VarHandle KEYS = MethodHandles.arrayElementVarHandle(double[].class);
    private static final VarHandle VALUES = MethodHandles.arrayElementVarHandle(Object[].class);
    private static final VarHandle TABLE;

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            TABLE = lookup.findVarHandle(ConcurrentDouble2ObjHashMap.class, "table", Slots.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    /**
     * Value states besides a live value. A {@code null} value was never written in this table, and a {@link Frozen}
     * value is live but being copied.
     */
    private static final Object TOMB = new Object();

    /**
     * A frozen slot whose entry, if any, now lives in the next table. Also returned by {@link #apply} for a frozen
     * slot.
     */
    private static final Object DEAD = new Object();

    /**
     * Summing {@code used} reads every contended cell, so claims in a large table check the fill only when these hash
     * bits are clear, about one claim in 32. A table overshoots its fill by a few dozen slots before it grows.
     */
    private static final int FILL_SAMPLE = 31 << 24;
    private static final int FILL_SAMPLE_CAPACITY = 1 << 12;
    private static final int MAX_CAPACITY = 1 << 30;

    private static final int PUT = 0;
    private static final int PUT_IF_ABSENT = 1;
    private static final int COMPUTE_IF_ABSENT = 2;
    private static final int COMPUTE_IF_PRESENT = 3;
    private static final int COMPUTE = 4;
    private static final int MERGE = 5;
    private static final int REMOVE = 6;
    private static final int REMOVE_IF = 7;

    private volatile Slots table;

    /**
     * Value of key {@code 0}, which never enters a table.
     */
    private final Object[] zero = new Object[1];
    private final LongAdder size = new LongAdder();
    // Absent keys held by a mapping function, which take room in the table but are not entries yet
    private final LongAdder reserved = new LongAdder();

    /**
     * Creates an empty map.
     */
    public ConcurrentDouble2ObjHashMap() {
        table = new Slots(this, Linear.DEFAULT_CAPACITY);
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public ConcurrentDouble2ObjHashMap(int expectedSize) {
        table = new Slots(this, Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentDouble2ObjHashMap(Double2ObjMap<? extends V> map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int size() {
        return (int) Math.max(0, Math.min(Integer.MAX_VALUE, size.sum()));
    }

    @Override
    public V get(double key) {
        return (V) lookup(key);
    }

    @Override
    public V getOrDefault(double key, V fallback) {
        Object v = lookup(key);
        return v != null ? (V) v : fallback;
    }

    @Override
    public boolean containsKey(double key) {
        return lookup(key) != null;
    }

    @Override
    public boolean containsValue(V value) {
        return !forEachWhile((_, v) -> !v.equals(value));
    }

    @Override
    public V put(double key, V value) {
        return write(key, PUT, Objects.requireNonNull(value), null);
    }

    @Override
    public V putIfAbsent(double key, V value) {
        return write(key, PUT_IF_ABSENT, Objects.requireNonNull(value), null);
    }

    @Override
    public V remove(double key) {
        return write(key, REMOVE, null, null);
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public V computeIfAbsent(double key, DoubleFunction<? extends V> mapping) {
        return write(key, COMPUTE_IF_ABSENT, null, mapping);
    }

    @Override
    public V computeIfPresent(double key, DoubleObjFunction<? super V, ? extends V> remapping) {
        return write(key, COMPUTE_IF_PRESENT, null, remapping);
    }

    @Override
    public V compute(double key, DoubleObjFunction<? super V, ? extends V> remapping) {
        return write(key, COMPUTE, null, remapping);
    }

    @Override
    public V merge(double key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        return write(key, MERGE, Objects.requireNonNull(value), remapping);
    }

    @Override
    public void forEach(DoubleObjConsumer<? super V> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(DoubleObjPredicate<? super V> action) {
        Object z = value(VALUES.getAcquire(zero, 0));
        if (z != null && !action.test(0, (V) z)) {
            return false;
        }
        Slots t = table.settle();
        double[] keys = t.keys;
        Object[] values = t.values;
        for (int i = 0; i < keys.length; i++) {
            Object v = VALUES.getAcquire(values, i);
            double k = (double) KEYS.getAcquire(keys, i);
            v = v == DEAD ? Double.doubleToRawLongBits(k) != 0 ? lookup(t.next, k) : null : value(v);
            if (v != null && !action.test(k, (V) v)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(DoubleObjPredicate<? super V> filter) {
        boolean[] removed = { false };
        forEach((k, v) -> {
            if (filter.test(k, v)) {
                removed[0] |= write(k, REMOVE_IF, v, null) != null;
            }
        });
        return removed[0];
    }

    @Override
    public DoubleStream keyStream() {
        return DoubleStream.of(new Cursor().keys);
    }

    @Override
    public Stream<V> valueStream() {
        return Arrays.stream((V[]) new Cursor().values);
    }

    @Override
    public Double2ObjCursor<V> cursor() {
        return new Cursor();
    }

    @Override
    public Map<Double, V> asMap() {
        return new Double2ObjMapView<>(this, this::removeEntry);
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.equals(this, o);
    }

    @Override
    public int hashCode() {
        return Contracts.hashCode(this);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    /**
     * Returns the live value held by a slot state other than {@link #DEAD}, or {@code null}.
     */
    private static Object value(Object v) {
        if (v instanceof Frozen frozen) {
            v = frozen.value;
        }
        if (v instanceof Reserved held) {
            return held.previous;
        }
        return v == TOMB ? null : v;
    }

    /**
     * Returns the value of {@code key}, or {@code null}.
     */
    private Object lookup(double key) {
        if (Double.doubleToRawLongBits(key) == 0) {
            return value(VALUES.getAcquire(zero, 0));
        }
        return lookup(table, key);
    }

    private static Object lookup(Slots t, double key) {
        do {
            double[] keys = t.keys;
            int mask = t.mask;
            for (int i = Hashing.mix(key) & mask, n = 0;; i = (i + 1) & mask) {
                double k = (double) KEYS.getAcquire(keys, i);
                if (Double.doubleToLongBits(k) == Double.doubleToLongBits(key)) {
                    Object v = VALUES.getAcquire(t.values, i);
                    if (v != DEAD) {
                        return value(v);
                    }
                    break;
                }
                if (Double.doubleToRawLongBits(k) == 0 || ++n > mask) {
                    break;
                }
            }
            t = t.next;
        } while (t != null);
        return null;
    }

    private boolean removeEntry(double key, V value) {
        return write(key, REMOVE_IF, value, null) != null;
    }

    private V write(double key, int op, Object x, Object fn) {
        if (Double.doubleToRawLongBits(key) == 0) {
            return (V) apply(zero, 0, key, op, x, fn);
        }
        boolean inserts = op != REMOVE && op != REMOVE_IF && op != COMPUTE_IF_PRESENT;
        for (Slots t = table;;) {
            int i = inserts ? claim(t, key) : find(t, key);
            if (i >= 0) {
                Object result = apply(t.values, i, key, op, x, fn);
                if (result != DEAD) {
                    return (V) result;
                }
                if (copySlot(t, i)) {
                    t.copied(1);
                }
            } else if (!inserts && t.next == null) {
                return null;
            }
            t = inserts ? t.advance() : t.next;
        }
    }

    /**
     * Applies {@code op} to one value and returns the result, or {@link #DEAD} if the slot is frozen.
     */
    private Object apply(Object[] values, int index, double key, int op, Object x, Object fn) {
        for (int spins = 0;;) {
            Object v = VALUES.getAcquire(values, index);
            if (v == DEAD || v instanceof Frozen) {
                return DEAD;
            }
            if (v instanceof Reserved held) {
                // A present key answers these without waiting
                if (held.previous != null && (op == PUT_IF_ABSENT || op == COMPUTE_IF_ABSENT)) {
                    return held.previous;
                }
                held.await(spins++);
                continue;
            }
            Object current = v == TOMB ? null : v;
            if (calls(op, current != null)) {
                Reserved held = new Reserved(current);
                if (!VALUES.compareAndSet(values, index, v, held)) {
                    continue;
                }
                return compute(values, index, key, op, x, fn, held);
            }
            Object next;
            switch (op) {
                case PUT -> next = x;
                case PUT_IF_ABSENT -> {
                    if (current != null) {
                        return current;
                    }
                    next = x;
                }
                // Reached only when they call nothing, the rest run compute
                case COMPUTE_IF_ABSENT -> {
                    return current;
                }
                case COMPUTE_IF_PRESENT -> {
                    return null;
                }
                case MERGE -> next = x;
                case REMOVE_IF -> {
                    if (current != x) {
                        return null;
                    }
                    next = null;
                }
                default -> next = null;
            }
            if (next == null) {
                if (current == null) {
                    return null;
                }
                if (VALUES.compareAndSet(values, index, v, TOMB)) {
                    size.decrement();
                    return op == REMOVE || op == REMOVE_IF ? current : null;
                }
                continue;
            }
            if (VALUES.compareAndSet(values, index, v, next)) {
                if (current == null) {
                    size.increment();
                }
                return op == PUT || op == PUT_IF_ABSENT ? current : next;
            }
        }
    }

    // Whether this write runs a caller's function
    private static boolean calls(int op, boolean present) {
        return switch (op) {
            case COMPUTE -> true;
            case COMPUTE_IF_ABSENT -> !present;
            case COMPUTE_IF_PRESENT, MERGE -> present;
            default -> false;
        };
    }

    // Runs the function with the key held, so it runs once while other writers of the key wait
    private Object compute(Object[] values, int index, double key, int op, Object x, Object fn, Reserved held) {
        Object current = held.previous;
        Object next = current;
        if (current == null) {
            reserved.increment();
        }
        try {
            next = switch (op) {
                case COMPUTE_IF_ABSENT -> ((DoubleFunction<?>) fn).apply(key);
                case COMPUTE_IF_PRESENT -> ((DoubleObjFunction<Object, ?>) fn).apply(key, current);
                case COMPUTE -> ((DoubleObjFunction<Object, ?>) fn).apply(key, current);
                default -> ((BiFunction<Object, Object, ?>) fn).apply(current, x);
            };
            return next;
        } finally {
            publish(values, index, key, held, next == null ? TOMB : next);
            if (current == null) {
                reserved.decrement();
                if (next != null) {
                    size.increment();
                }
            } else if (next == null) {
                size.decrement();
            }
        }
    }

    // Writes over this thread's hold, which a resize may have carried to a later table
    private void publish(Object[] values, int index, double key, Reserved held, Object next) {
        if (VALUES.compareAndSet(values, index, held, next)) {
            return;
        }
        for (Slots t = table;; t = t.next) {
            int i = find(t, key);
            if (i >= 0) {
                if (VALUES.compareAndSet(t.values, i, held, next)) {
                    return;
                }
                // The slot is moving, so finish the move before looking further
                if (copySlot(t, i)) {
                    t.copied(1);
                }
            }
        }
    }

    /**
     * Returns the slot holding {@code key}, or {@code -1} if this table does not have it.
     */
    private static int find(Slots t, double key) {
        double[] keys = t.keys;
        int mask = t.mask;
        for (int i = Hashing.mix(key) & mask, n = 0;; i = (i + 1) & mask) {
            double k = (double) KEYS.getAcquire(keys, i);
            if (Double.doubleToLongBits(k) == Double.doubleToLongBits(key)) {
                return i;
            }
            if (Double.doubleToRawLongBits(k) == 0 || ++n > mask) {
                return -1;
            }
        }
    }

    /**
     * Returns the slot holding {@code key}, claiming an empty one if needed, or {@code -1} if the key belongs in the
     * next table.
     *
     * <p>Once a copy has started, new keys go to the next table. The empty slot that ends the probe is frozen first,
     * so a thread that already passed the copy check cannot land the same key in this table afterwards.
     */
    private int claim(Slots t, double key) {
        double[] keys = t.keys;
        int mask = t.mask;
        for (int i = Hashing.mix(key) & mask, n = 0;; i = (i + 1) & mask) {
            double k = (double) KEYS.getAcquire(keys, i);
            if (Double.doubleToRawLongBits(k) == 0) {
                if (t.next != null) {
                    if (copySlot(t, i)) {
                        t.copied(1);
                    }
                    k = (double) KEYS.getAcquire(keys, i);
                    if (Double.doubleToRawLongBits(k) == 0
                            || Double.doubleToLongBits(k) == Double.doubleToLongBits(key)) {
                        return -1;
                    }
                } else if (KEYS.compareAndSet(keys, i, 0L, key)) {
                    t.used.increment();
                    if (n > 0
                            && t == table
                            && (mask < FILL_SAMPLE_CAPACITY || (Hashing.mix(key) & FILL_SAMPLE) == 0)
                            && t.used.sum() > t.fill) {
                        t.grow();
                    }
                    return i;
                } else {
                    k = (double) KEYS.getAcquire(keys, i);
                }
            }
            if (Double.doubleToLongBits(k) == Double.doubleToLongBits(key)) {
                return i;
            }
            if (++n > mask) {
                return -1;
            }
        }
    }

    /**
     * Freezes slot {@code i} and copies its live entry into the next table. Returns {@code true} for the one call that
     * leaves the slot dead, so each slot is counted once.
     */
    private static boolean copySlot(Slots t, int i) {
        Object[] values = t.values;
        Object v = VALUES.getAcquire(values, i);
        Frozen frozen;
        for (;;) {
            if (v == DEAD) {
                return false;
            }
            if (v instanceof Frozen f) {
                frozen = f;
                break;
            }
            Object next = v == null || v == TOMB ? DEAD : new Frozen(v);
            if (VALUES.compareAndSet(values, i, v, next)) {
                if (next == DEAD) {
                    return true;
                }
                frozen = (Frozen) next;
                break;
            }
            v = VALUES.getAcquire(values, i);
        }
        copyIn(t.next, (double) KEYS.getAcquire(t.keys, i), frozen.value);
        return VALUES.compareAndSet(values, i, frozen, DEAD);
    }

    /**
     * Writes a copied entry unless the slot already holds a newer write, which only happens after the copy.
     */
    private static void copyIn(Slots t, double key, Object value) {
        double[] keys = t.keys;
        int mask = t.mask;
        for (int i = Hashing.mix(key) & mask, n = 0;; i = (i + 1) & mask) {
            double k = (double) KEYS.getAcquire(keys, i);
            if (Double.doubleToRawLongBits(k) == 0) {
                if (KEYS.compareAndSet(keys, i, 0L, key)) {
                    t.used.increment();
                    k = key;
                } else {
                    k = (double) KEYS.getAcquire(keys, i);
                }
            }
            if (Double.doubleToLongBits(k) == Double.doubleToLongBits(key)) {
                VALUES.compareAndSet(t.values, i, null, value);
                return;
            }
            if (++n > mask) {
                throw new IllegalStateException("Copy target is full");
            }
        }
    }

    /**
     * A live value whose slot no longer takes writes.
     */
    private record Frozen(Object value) { }

    private static final class Slots extends Generation<Slots> {

        /**
         * A key of {@code 0} marks an empty slot.
         */
        final double[] keys;
        final Object[] values;
        final ConcurrentDouble2ObjHashMap<?> owner;

        Slots(ConcurrentDouble2ObjHashMap<?> owner, int capacity) {
            super(capacity);
            this.owner = owner;
            keys = new double[capacity];
            values = new Object[capacity];
        }

        @Override
        protected Slots current() {
            return owner.table;
        }

        @Override
        protected void promote() {
            TABLE.compareAndSet(owner, this, next);
        }

        @Override
        protected Slots create(int capacity) {
            return new Slots(owner, capacity);
        }

        @Override
        protected int copyRange(int start, int end) {
            int done = 0;
            for (int i = start; i < end; i++) {
                if (copySlot(this, i)) {
                    done++;
                }
            }
            return done;
        }

        @Override
        protected long live() {
            return owner.size.sum() + owner.reserved.sum();
        }

        @Override
        protected int maxCapacity() {
            return MAX_CAPACITY;
        }

    }

    private final class Cursor implements Double2ObjCursor<V> {

        final double[] keys;
        final Object[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            double[][] snapshotKeys = { new double[Math.max(size(), 8)] };
            Object[][] snapshotValues = { new Object[snapshotKeys[0].length] };
            int[] n = { 0 };
            forEach((k, v) -> {
                if (n[0] == snapshotKeys[0].length) {
                    snapshotKeys[0] = Arrays.copyOf(snapshotKeys[0], n[0] << 1);
                    snapshotValues[0] = Arrays.copyOf(snapshotValues[0], n[0] << 1);
                }
                snapshotKeys[0][n[0]] = k;
                snapshotValues[0][n[0]++] = v;
            });
            keys = Arrays.copyOf(snapshotKeys[0], n[0]);
            values = Arrays.copyOf(snapshotValues[0], n[0]);
        }

        @Override
        public boolean hasNext() {
            return pos + 1 < keys.length;
        }

        @Override
        public void next() {
            if (pos + 1 >= keys.length) {
                throw new NoSuchElementException();
            }
            pos++;
            removed = false;
        }

        @Override
        public double key() {
            return keys[current()];
        }

        @Override
        public V value() {
            return (V) values[current()];
        }

        @Override
        public void value(V value) {
            int i = current();
            put(keys[i], value);
            values[i] = value;
        }

        @Override
        public void remove() {
            ConcurrentDouble2ObjHashMap.this.remove(keys[current()]);
            removed = true;
        }

        private int current() {
            if (pos < 0 || removed) {
                throw new IllegalStateException();
            }
            return pos;
        }

    }

}
