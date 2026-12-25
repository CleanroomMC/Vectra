/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.objs;

import com.cleanroommc.vectra.api.function.ObjLongPredicate;
import com.cleanroommc.vectra.api.function.ObjLongToLongFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2LongCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.Reservation;
import com.cleanroommc.vectra.view.objs.Obj2LongMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.function.ObjLongConsumer;
import java.util.function.ToLongFunction;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/**
 * Concurrent {@link Obj2LongMap}. Every operation on a single key is atomic and linearizable, and readers never write.
 * Keys are compared with {@code equals} and must not be {@code null}.
 *
 * <p>Removal clears the key and value. A new entry with the same hash can reuse that slot. Readers validate
 * the key and value against a shared version and retry if a write overlaps them.
 *
 * <p>Mapping functions run outside the commit while they hold the key. They run once per call. Other writes to the key
 * wait for them, and lookups still see the value from before.
 *
 * <p>{@code size}, {@code forEach}, {@code clear}, cursors and streams are weakly consistent. Cursors and streams
 * traverse a snapshot taken when they are created.
 *
 * @param <K> the key type
 */
@SuppressWarnings("unchecked")
public final class ConcurrentObj2LongHashMap<K> extends ConcurrentObjStore implements Obj2LongMap<K> {

    private static final int PUT = 0;
    private static final int PUT_IF_ABSENT = 1;
    private static final int ADD_AND_GET = 2;
    private static final int GET_AND_ADD = 3;
    private static final int UPDATE_AND_GET = 4;
    private static final int GET_AND_UPDATE = 5;
    private static final int COMPUTE_IF_ABSENT = 6;
    private static final int COMPUTE_IF_PRESENT = 7;
    private static final int MERGE = 8;
    private static final int REMOVE = 9;

    /**
     * Removes an entry if it has the given value. Only the same key instance matches, unless {@code fn} is set.
     */
    private static final int REMOVE_IF = 10;

    private static final int KEEP = 0;
    private static final int WRITE = 1;
    private static final int DELETE = 2;

    /**
     * Creates an empty map.
     */
    public ConcurrentObj2LongHashMap() {
        super(Linear.DEFAULT_CAPACITY, false);
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public ConcurrentObj2LongHashMap(int expectedSize) {
        super(Linear.sparseCapacityFor(expectedSize), false);
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentObj2LongHashMap(Obj2LongMap<? extends K> map) {
        this(map.size());
        putAll(map);
    }

    private static long read(Slots t, Object key, int hash, long fallback, boolean presence, long[] box) {
        for (;;) {
            long stamp = t.stamp(hash);
            int i = t.lookup(key, hash);
            long value = i < 0 ? fallback : t.words[i << t.shift];
            if (t.valid(hash, stamp)) {
                if (box != null) {
                    box[0] = value;
                }
                return presence ? (i < 0 ? 0 : 1) : value;
            }
        }
    }

    // Whether this write runs a caller's function
    private static boolean calls(int op, boolean present) {
        return switch (op) {
            case UPDATE_AND_GET, GET_AND_UPDATE -> true;
            case COMPUTE_IF_ABSENT -> !present;
            case COMPUTE_IF_PRESENT, MERGE -> present;
            default -> false;
        };
    }

    @Override
    public long get(K key) {
        return read(table, key, Hashing.tag(key.hashCode()), 0, false, null);
    }

    @Override
    public long getOrDefault(K key, long fallback) {
        return read(table, key, Hashing.tag(key.hashCode()), fallback, false, null);
    }

    @Override
    public OptionalLong getOptional(K key) {
        long[] value = new long[1];
        return read(table, key, Hashing.tag(key.hashCode()), 0, true, value) != 0
                ? OptionalLong.of(value[0])
                : OptionalLong.empty();
    }

    @Override
    public boolean containsKey(K key) {
        return read(table, key, Hashing.tag(key.hashCode()), 0, true, null) != 0;
    }

    @Override
    public boolean containsValue(long value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public long put(K key, long value) {
        return write(key, PUT, value, null);
    }

    @Override
    public long putIfAbsent(K key, long value) {
        return write(key, PUT_IF_ABSENT, value, null);
    }

    @Override
    public long remove(K key) {
        return write(key, REMOVE, 0, null);
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public long addAndGet(K key, long delta) {
        return write(key, ADD_AND_GET, delta, null);
    }

    @Override
    public long getAndAdd(K key, long delta) {
        return write(key, GET_AND_ADD, delta, null);
    }

    @Override
    public long updateAndGet(K key, LongUnaryOperator update) {
        return write(key, UPDATE_AND_GET, 0, update);
    }

    @Override
    public long getAndUpdate(K key, LongUnaryOperator update) {
        return write(key, GET_AND_UPDATE, 0, update);
    }

    @Override
    public long computeIfAbsent(K key, ToLongFunction<? super K> mapping) {
        return write(key, COMPUTE_IF_ABSENT, 0, mapping);
    }

    @Override
    public long computeIfPresent(K key, ObjLongToLongFunction<? super K> remapping) {
        return write(key, COMPUTE_IF_PRESENT, 0, remapping);
    }

    @Override
    public long merge(K key, long value, LongBinaryOperator remapping) {
        return write(key, MERGE, value, remapping);
    }

    @Override
    public void forEach(ObjLongConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ObjLongPredicate<? super K> action) {
        Slots t = table;
        for (int i = 0; i <= t.mask; i++) {
            int hash = t.hashes.getAcquire(i << t.keyShift);
            if (hash == 0) {
                continue;
            }
            long stamp;
            Object k;
            long value;
            do {
                stamp = t.stamp(hash);
                k = t.keys.getAcquire(i << t.keyShift);
                value = t.words[i << t.shift];
            } while (!t.valid(hash, stamp));
            if (k instanceof Pending held) {
                k = held.present() ? held.key() : null;
            }
            if (k != null && !action.test((K) k, value)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(ObjLongPredicate<? super K> filter) {
        boolean[] removed = { false };
        forEach((k, v) -> {
            if (filter.test(k, v)) {
                removed[0] |= write(k, REMOVE_IF, v, null) != 0;
            }
        });
        return removed[0];
    }

    @Override
    public Stream<K> keyStream() {
        return Arrays.stream((K[]) new Cursor().keys);
    }

    @Override
    public LongStream valueStream() {
        return LongStream.of(new Cursor().values);
    }

    @Override
    public Obj2LongCursor<K> cursor() {
        return new Cursor();
    }

    @Override
    public Map<K, Long> asMap() {
        return new Obj2LongMapView<>(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    private Long putBoxed(K key, long value) {
        boolean[] present = new boolean[1];
        long old = write(key, PUT, value, present);
        return present[0] ? old : null;
    }

    private Long removeBoxed(K key) {
        boolean[] present = new boolean[1];
        long old = write(key, REMOVE, 0, present);
        return present[0] ? old : null;
    }

    private boolean removeEntry(K key, long value) {
        return write(key, REMOVE_IF, value, this) != 0;
    }

    // Runs the function with the key held, so it runs once while other writers of the key wait
    private long compute(K key, int hash, int op, long x, Object fn, Pending held, long current) {
        boolean computed = false;
        long next = current;
        try {
            next = switch (op) {
                case COMPUTE_IF_ABSENT -> ((ToLongFunction<? super K>) fn).applyAsLong(key);
                case COMPUTE_IF_PRESENT -> ((ObjLongToLongFunction<? super K>) fn).applyAsLong(key, current);
                case MERGE -> ((LongBinaryOperator) fn).applyAsLong(current, x);
                default -> ((LongUnaryOperator) fn).applyAsLong(current);
            };
            computed = true;
            return op == GET_AND_UPDATE ? current : next;
        } finally {
            settle(hash, held, held.present() || computed, next);
            if (!held.present()) {
                reserved.decrement();
                if (computed) {
                    size.increment();
                }
            }
        }
    }

    // Ends the hold with an entry, or without one when the key stays absent. A resize may have moved the hold
    private void settle(int hash, Pending held, boolean keep, long value) {
        for (;;) {
            Slots t = table;
            long stamp = t.stamp(hash);
            int i = t.find(held.key(), hash);
            if (i >= 0
                    && t.valid(hash, stamp)
                    && t.settle(hash, stamp, i, keep ? held.key() : null, keep ? value : 0)) {
                return;
            }
        }
    }

    private long write(K key, int op, long x, Object fn) {
        if (op >= UPDATE_AND_GET && op <= MERGE) {
            Objects.requireNonNull(fn);
        }
        int hash = Hashing.tag(key.hashCode());
        boolean inserts = op != REMOVE && op != REMOVE_IF && op != COMPUTE_IF_PRESENT;
        for (int spins = 0;;) {
            Slots t = table;
            long stamp = t.stamp(hash);
            int i = t.find(key, hash);
            boolean present = i >= 0;
            long current = present ? t.words[i << t.shift] : 0;
            Object stored = present ? t.keys.getAcquire(i << t.keyShift) : null;
            if (!t.valid(hash, stamp)) {
                continue;
            }
            if (stored instanceof Pending held) {
                // A present key answers these without waiting
                if (held.present() && (op == PUT_IF_ABSENT || op == COMPUTE_IF_ABSENT)) {
                    return current;
                }
                Reservation.await(held.holder() == Thread.currentThread(), spins++);
                continue;
            }
            if (!present && !inserts) {
                return 0;
            }
            if (calls(op, present)) {
                Pending held = new Pending(present ? stored : key, present, Thread.currentThread());
                if (!t.commit(hash, stamp, i, held, current, null)) {
                    continue;
                }
                return compute(key, hash, op, x, fn, held, current);
            }
            long result = current;
            long next = current;
            int outcome = WRITE;
            switch (op) {
                case PUT -> next = x;
                case PUT_IF_ABSENT -> {
                    if (present) {
                        outcome = KEEP;
                    } else {
                        next = x;
                    }
                }
                case ADD_AND_GET -> result = next = current + x;
                case GET_AND_ADD -> next = current + x;
                // Reached only when they call nothing, the rest run compute
                case COMPUTE_IF_ABSENT, COMPUTE_IF_PRESENT -> outcome = KEEP;
                case MERGE -> result = next = x;
                case REMOVE_IF -> {
                    outcome = current == x && (fn != null || stored == key) ? DELETE : KEEP;
                    result = outcome == DELETE ? 1 : 0;
                }
                default -> outcome = DELETE;
            }
            if (outcome == KEEP) {
                return result;
            }
            if (t.commit(hash, stamp, i, outcome == DELETE ? null : key, next, null)) {
                if ((op == PUT || op == REMOVE) && fn != null) {
                    ((boolean[]) fn)[0] = present;
                }
                return result;
            }
        }
    }

    private final class Cursor implements Obj2LongCursor<K> {

        final Object[] keys;
        final long[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            Object[][] snapshotKeys = { new Object[Math.max(size(), 8)] };
            long[][] snapshotValues = { new long[snapshotKeys[0].length] };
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
        public K key() {
            return (K) keys[current()];
        }

        @Override
        public long value() {
            return values[current()];
        }

        @Override
        public void value(long value) {
            int i = current();
            put((K) keys[i], value);
            values[i] = value;
        }

        @Override
        public void remove() {
            ConcurrentObj2LongHashMap.this.remove((K) keys[current()]);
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
