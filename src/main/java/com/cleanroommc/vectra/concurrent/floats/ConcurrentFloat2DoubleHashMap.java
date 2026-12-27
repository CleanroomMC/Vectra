/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.floats;

import com.cleanroommc.vectra.api.function.FloatDoubleConsumer;
import com.cleanroommc.vectra.api.function.FloatDoublePredicate;
import com.cleanroommc.vectra.api.function.FloatDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.function.FloatToDoubleFunction;
import com.cleanroommc.vectra.api.map.floats.Float2DoubleCursor;
import com.cleanroommc.vectra.api.map.floats.Float2DoubleMap;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Generation;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.Reservation;
import com.cleanroommc.vectra.internal.Spin;
import com.cleanroommc.vectra.view.floats.Float2DoubleMapView;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;

/**
 * Concurrent {@link Float2DoubleMap}. Every operation on a single key is atomic and linearizable, and readers never write.
 *
 * <p>A {@code long} value leaves no spare bits for slot state and the JVM has no 128-bit CAS, so each slot holds a key
 * word, a state word and a value word side by side. The state word is a seqlock. A writer locks the slot with one CAS,
 * writes the value and unlocks with a release store. A reader reads the value between two reads of the state word and
 * retries if the word changed. A key is written once into its slot and stays there until the
 * table is replaced, so removal only marks the slot. Growth copies live entries into a larger table, and threads that
 * run into a copy help finish it in chunks.
 *
 * <p>Updates lock the slot, then read and write it. A mapping function runs outside that lock while it holds the key.
 * The mapping functions of {@code updateAndGet}, {@code computeIfAbsent}, {@code merge} and the like run once per call.
 * Other writes to the key wait for them, and lookups still see the value from before.
 *
 * <p>{@code size}, {@code forEach}, {@code clear}, cursors and streams are weakly consistent. Cursors and streams
 * traverse a snapshot taken when they are created.
 */
public final class ConcurrentFloat2DoubleHashMap implements Float2DoubleMap, Concurrent {

    private static final VarHandle WORDS = MethodHandles.arrayElementVarHandle(long[].class);
    private static final VarHandle TABLE;

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            TABLE = lookup.findVarHandle(ConcurrentFloat2DoubleHashMap.class, "table", Slots.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    /**
     * Slot state, the low half of a state word. Flags sit in the low bits and a version fills the rest. Every write
     * bumps the version, which wraps without reaching the flags. A state of {@code 0} was never written.
     */
    private static final int LOCKED = 1;
    private static final int LIVE = 1 << 1;
    private static final int TOMB = 1 << 2;
    private static final int FROZEN = 1 << 3;
    // A thread is running a mapping function for the key. Other writers wait, readers carry on
    private static final int BUSY = 1 << 4;
    private static final int FLAGS = (1 << 5) - 1;
    private static final int VERSION = 1 << 5;

    /**
     * A frozen slot whose entry, if any, now lives in the next table.
     */
    private static final int DEAD = FROZEN;

    /**
     * Summing {@code used} reads every contended cell, so claims in a large table check the fill only when these hash
     * bits are clear, about one claim in 32. A table overshoots its fill by a few dozen slots before it grows.
     */
    private static final int FILL_SAMPLE = 31 << 24;
    private static final int FILL_SAMPLE_CAPACITY = 1 << 12;
    private static final int MAX_CAPACITY = 1 << 29;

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
    private static final int REMOVE_IF = 10;

    private static final int KEEP = 0;
    private static final int WRITE = 1;
    private static final int DELETE = 2;

    private volatile Slots table;

    /**
     * Slot of key {@code 0}, which never enters a table.
     */
    private final long[] zero = new long[3];
    private final LongAdder size = new LongAdder();
    // Absent keys held by a mapping function, which take room in the table but are not entries yet
    private final LongAdder reserved = new LongAdder();

    /**
     * Creates an empty map.
     */
    public ConcurrentFloat2DoubleHashMap() {
        table = new Slots(this, Linear.DEFAULT_CAPACITY);
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before it resizes.
     *
     * <p>A very large {@code expectedSize} is capped at the maximum table size.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public ConcurrentFloat2DoubleHashMap(int expectedSize) {
        table = new Slots(this, Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentFloat2DoubleHashMap(Float2DoubleMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int size() {
        return (int) Math.max(0, Math.min(Integer.MAX_VALUE, size.sum()));
    }

    @Override
    public double get(float key) {
        return Double.longBitsToDouble(read(key, 0, false, null));
    }

    @Override
    public double getOrDefault(float key, double fallback) {
        return Double.longBitsToDouble(read(key, Double.doubleToLongBits(fallback), false, null));
    }

    @Override
    public OptionalDouble getOptional(float key) {
        long[] value = new long[1];
        return read(key, 0, true, value) != 0
                ? OptionalDouble.of(Double.longBitsToDouble(value[0]))
                : OptionalDouble.empty();
    }

    @Override
    public boolean containsKey(float key) {
        return read(key, 0, true, null) != 0;
    }

    @Override
    public boolean containsValue(double value) {
        return !forEachWhile((_, v) -> Double.doubleToLongBits(v) != Double.doubleToLongBits(value));
    }

    @Override
    public double put(float key, double value) {
        return Double.longBitsToDouble(write(key, PUT, Double.doubleToLongBits(value), null));
    }

    @Override
    public double putIfAbsent(float key, double value) {
        return Double.longBitsToDouble(write(key, PUT_IF_ABSENT, Double.doubleToLongBits(value), null));
    }

    @Override
    public double remove(float key) {
        return Double.longBitsToDouble(write(key, REMOVE, 0, null));
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public double addAndGet(float key, double delta) {
        return Double.longBitsToDouble(write(key, ADD_AND_GET, Double.doubleToLongBits(delta), null));
    }

    @Override
    public double getAndAdd(float key, double delta) {
        return Double.longBitsToDouble(write(key, GET_AND_ADD, Double.doubleToLongBits(delta), null));
    }

    @Override
    public double updateAndGet(float key, DoubleUnaryOperator update) {
        return Double.longBitsToDouble(write(key, UPDATE_AND_GET, 0, update));
    }

    @Override
    public double getAndUpdate(float key, DoubleUnaryOperator update) {
        return Double.longBitsToDouble(write(key, GET_AND_UPDATE, 0, update));
    }

    @Override
    public double computeIfAbsent(float key, FloatToDoubleFunction mapping) {
        return Double.longBitsToDouble(write(key, COMPUTE_IF_ABSENT, 0, mapping));
    }

    @Override
    public double computeIfPresent(float key, FloatDoubleToDoubleFunction remapping) {
        return Double.longBitsToDouble(write(key, COMPUTE_IF_PRESENT, 0, remapping));
    }

    @Override
    public double merge(float key, double value, DoubleBinaryOperator remapping) {
        return Double.longBitsToDouble(write(key, MERGE, Double.doubleToLongBits(value), remapping));
    }

    @Override
    public void forEach(FloatDoubleConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(FloatDoublePredicate action) {
        long[] value = new long[1];
        if (read(0, 0, true, value) != 0 && !action.test(0, Double.longBitsToDouble(value[0]))) {
            return false;
        }
        long[] words = table.settle().words;
        for (int i = 0; i < words.length; i += 3) {
            float k = Float.intBitsToFloat((int) ((long) WORDS.getAcquire(words, i)));
            long word;
            long v;
            do {
                word = unlocked(words, i + 1);
                v = (long) WORDS.getOpaque(words, i + 2);
                VarHandle.loadLoadFence();
            } while ((long) WORDS.getOpaque(words, i + 1) != word);
            int state = state(word);
            if (Float.floatToRawIntBits(k) == 0) {
                continue;
            }
            if (state == DEAD) {
                if (read(k, 0, true, value) == 0) {
                    continue;
                }
                v = value[0];
            } else if ((state & LIVE) == 0) {
                continue;
            }
            if (!action.test(k, Double.longBitsToDouble(v))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(FloatDoublePredicate filter) {
        boolean[] removed = { false };
        forEach((k, v) -> {
            if (filter.test(k, v)) {
                removed[0] |= write(k, REMOVE_IF, Double.doubleToLongBits(v), null) != 0;
            }
        });
        return removed[0];
    }

    @Override
    public DoubleStream keyStream() {
        return ArraySpliterators.stream(new Cursor().keys);
    }

    @Override
    public DoubleStream valueStream() {
        return DoubleStream.of(new Cursor().values);
    }

    @Override
    public Float2DoubleCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Float, Double> asMap() {
        return new Float2DoubleMapView(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    private static int state(long word) {
        return (int) word;
    }

    private static long withState(int state) {
        return state & 0xFFFFFFFFL;
    }

    /**
     * Returns {@code state} with its flags cleared and its version bumped.
     */
    private static int bump(int state) {
        return (state & ~FLAGS) + VERSION;
    }

    /**
     * Returns the state word at {@code index} once no writer holds it.
     */
    private static long unlocked(long[] words, int index) {
        for (int spins = 0;; spins++) {
            long word = (long) WORDS.getAcquire(words, index);
            if ((state(word) & LOCKED) == 0) {
                return word;
            }
            Spin.backOff(spins);
        }
    }

    /**
     * Reads {@code key}. Returns its value, or {@code fallback} if it is absent. With {@code presence} set, returns
     * {@code 1} if it is present and {@code 0} if not, and stores the value in {@code box} if one is given.
     */
    private long read(float key, long fallback, boolean presence, long[] box) {
        Slots t = table;
        long[] words = zero;
        int index = 0;
        for (;;) {
            if (Float.floatToRawIntBits(key) != 0) {
                int slot = find(t, key);
                if (slot < 0) {
                    t = t.next;
                    if (t == null) {
                        return presence ? 0 : fallback;
                    }
                    continue;
                }
                words = t.words;
                index = slot * 3;
            }
            long word;
            long value;
            do {
                word = unlocked(words, index + 1);
                value = (long) WORDS.getOpaque(words, index + 2);
                VarHandle.loadLoadFence();
            } while ((long) WORDS.getOpaque(words, index + 1) != word);
            int state = state(word);
            if (state != DEAD) {
                boolean live = (state & LIVE) != 0;
                if (!presence) {
                    return live ? value : fallback;
                }
                if (live && box != null) {
                    box[0] = value;
                }
                return live ? 1 : 0;
            }
            t = t.next;
        }
    }

    private Double putBoxed(float key, double value) {
        boolean[] present = new boolean[1];
        double old = Double.longBitsToDouble(write(key, PUT, Double.doubleToLongBits(value), present));
        return present[0] ? old : null;
    }

    private Double removeBoxed(float key) {
        boolean[] present = new boolean[1];
        double old = Double.longBitsToDouble(write(key, REMOVE, 0, present));
        return present[0] ? old : null;
    }

    private boolean removeEntry(float key, double value) {
        return write(key, REMOVE_IF, Double.doubleToLongBits(value), null) != 0;
    }

    private long write(float key, int op, long x, Object fn) {
        if (op >= UPDATE_AND_GET && op <= MERGE) {
            Objects.requireNonNull(fn);
        }
        boolean inserts = op != REMOVE && op != REMOVE_IF && op != COMPUTE_IF_PRESENT;
        Slots t = table;
        long[] words = zero;
        int slot = -1;
        int index = 0;
        for (;;) {
            if (Float.floatToRawIntBits(key) != 0) {
                slot = inserts ? claim(t, key) : find(t, key);
                if (slot < 0) {
                    if (!inserts && t.next == null) {
                        return 0;
                    }
                    t = inserts ? t.advance() : t.next;
                    continue;
                }
                words = t.words;
                index = slot * 3;
            }
            for (int spins = 0;;) {
                long word;
                long value;
                boolean locked = fn == null || op == PUT || op == REMOVE;
                if (locked) {
                    word = unlocked(words, index + 1);
                    if ((state(word) & FROZEN) != 0) {
                        break;
                    }
                    if (waits(state(word), op)) {
                        Reservation.await(this, Float.floatToIntBits(key), spins++);
                        continue;
                    }
                    if (!WORDS.compareAndSet(words, index + 1, word, withState(state(word) | LOCKED))) {
                        continue;
                    }
                    value = (long) WORDS.getOpaque(words, index + 2);
                } else {
                    do {
                        word = unlocked(words, index + 1);
                        value = (long) WORDS.getOpaque(words, index + 2);
                        VarHandle.loadLoadFence();
                    } while ((long) WORDS.getOpaque(words, index + 1) != word);
                    if ((state(word) & FROZEN) != 0) {
                        break;
                    }
                    if (waits(state(word), op)) {
                        Reservation.await(this, Float.floatToIntBits(key), spins++);
                        continue;
                    }
                }
                int state = state(word);
                boolean present = (state & LIVE) != 0;
                long current = present ? value : 0;
                if (calls(op, present)) {
                    if (!WORDS.compareAndSet(words, index + 1, word, withState(state | BUSY))) {
                        continue;
                    }
                    return compute(words, index, key, op, x, fn, present, current);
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
                    case ADD_AND_GET ->
                            result = next = Double.doubleToLongBits(Double.longBitsToDouble(current)
                                            + Double.longBitsToDouble(x));
                    case GET_AND_ADD ->
                            next = Double.doubleToLongBits(Double.longBitsToDouble(current)
                                            + Double.longBitsToDouble(x));
                    // Reached only when they call nothing, the rest run compute
                    case COMPUTE_IF_ABSENT, COMPUTE_IF_PRESENT -> outcome = KEEP;
                    case MERGE -> result = next = x;
                    case REMOVE_IF -> {
                        outcome = present && current == x ? DELETE : KEEP;
                        result = outcome == DELETE ? 1 : 0;
                    }
                    default -> outcome = present ? DELETE : KEEP;
                }
                if (outcome == KEEP) {
                    if (locked) {
                        WORDS.setRelease(words, index + 1, word);
                    }
                    return result;
                }
                if (outcome == DELETE) {
                    long tomb = withState(bump(state) | TOMB);
                    if (locked) {
                        WORDS.setRelease(words, index + 1, tomb);
                    } else if (!WORDS.compareAndSet(words, index + 1, word, tomb)) {
                        continue;
                    }
                    size.decrement();
                    if (op == REMOVE && fn != null) {
                        ((boolean[]) fn)[0] = true;
                    }
                    return result;
                }
                if (locked || WORDS.compareAndSet(words, index + 1, word, withState(state | LOCKED))) {
                    commit(words, index, bump(state) | LIVE, next);
                    if (!present) {
                        size.increment();
                    }
                    if (op == PUT && fn != null) {
                        ((boolean[]) fn)[0] = present;
                    }
                    return result;
                }
            }
            if (copySlot(t, slot)) {
                t.copied(1);
            }
            t = inserts ? t.advance() : t.next;
        }
    }

    // Whether the write has to wait for the function holding the slot. A present key answers some writes anyway
    private static boolean waits(int state, int op) {
        return (state & BUSY) != 0 && ((state & LIVE) == 0 || op != PUT_IF_ABSENT && op != COMPUTE_IF_ABSENT);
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

    // Runs the function with the key held, so it runs once while other writers of the key wait
    private long compute(long[] words, int index, float key, int op, long x, Object fn, boolean present, long current) {
        int flags = present ? LIVE : TOMB;
        long value = current;
        if (!present) {
            reserved.increment();
        }
        Reservation reservation = Reservation.hold(this, Float.floatToIntBits(key));
        try {
            long next = switch (op) {
                case COMPUTE_IF_ABSENT -> Double.doubleToLongBits(((FloatToDoubleFunction) fn).applyAsDouble(key));
                case COMPUTE_IF_PRESENT ->
                        Double.doubleToLongBits(((FloatDoubleToDoubleFunction) fn).applyAsDouble(key,
                                Double.longBitsToDouble(current)));
                case MERGE ->
                        Double.doubleToLongBits(((DoubleBinaryOperator) fn).applyAsDouble(
                                Double.longBitsToDouble(current), Double.longBitsToDouble(x)));
                default ->
                        Double.doubleToLongBits(((DoubleUnaryOperator) fn).applyAsDouble(
                                Double.longBitsToDouble(current)));
            };
            flags = LIVE;
            value = next;
            return op == GET_AND_UPDATE ? current : next;
        } finally {
            reservation.release();
            publish(words, index, key, flags, value);
            if (!present) {
                reserved.decrement();
                if (flags == LIVE) {
                    size.increment();
                }
            }
        }
    }

    // Writes over this thread's hold, which a resize may have carried to a later table
    private void publish(long[] words, int index, float key, int flags, long value) {
        Slots t = table;
        for (int slot = -1;;) {
            long word = unlocked(words, index + 1);
            int state = state(word);
            if ((state & FROZEN) == 0) {
                if (WORDS.compareAndSet(words, index + 1, word, withState(state | LOCKED))) {
                    commit(words, index, bump(state) | flags, value);
                    return;
                }
                continue;
            }
            // The slot is moving, so finish the move before looking further
            if (slot >= 0) {
                if (copySlot(t, slot)) {
                    t.copied(1);
                }
                t = t.next;
            }
            while ((slot = find(t, key)) < 0) {
                t = t.next;
            }
            words = t.words;
            index = slot * 3;
        }
    }

    /**
     * Writes {@code value} into the slot at {@code index}, which this thread has locked, and unlocks it with {@code state}.
     */
    private static void commit(long[] words, int index, int state, long value) {
        VarHandle.storeStoreFence();
        WORDS.setOpaque(words, index + 2, value);
        WORDS.setRelease(words, index + 1, withState(state));
    }

    /**
     * Returns the slot holding {@code key}, or {@code -1} if this table does not have it.
     */
    private static int find(Slots t, float key) {
        long[] words = t.words;
        int mask = t.mask;
        for (int i = Hashing.mix(key) & mask, n = 0;; i = (i + 1) & mask) {
            float k = Float.intBitsToFloat((int) ((long) WORDS.getAcquire(words, i * 3)));
            if (Float.floatToIntBits(k) == Float.floatToIntBits(key)) {
                return i;
            }
            if (Float.floatToRawIntBits(k) == 0 || ++n > mask) {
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
    private int claim(Slots t, float key) {
        long[] words = t.words;
        int mask = t.mask;
        for (int i = Hashing.mix(key) & mask, n = 0;; i = (i + 1) & mask) {
            float k = Float.intBitsToFloat((int) ((long) WORDS.getAcquire(words, i * 3)));
            if (Float.floatToRawIntBits(k) == 0) {
                if (t.next != null) {
                    if (copySlot(t, i)) {
                        t.copied(1);
                    }
                    k = Float.intBitsToFloat((int) ((long) WORDS.getAcquire(words, i * 3)));
                    if (Float.floatToRawIntBits(k) == 0 || Float.floatToIntBits(k) == Float.floatToIntBits(key)) {
                        return -1;
                    }
                } else if (WORDS.compareAndSet(words, i * 3, 0L, (Float.floatToIntBits(key) & 0xFFFFFFFFL))) {
                    t.used.increment();
                    if (n > 0
                            && t == table
                            && (mask < FILL_SAMPLE_CAPACITY || (Hashing.mix(key) & FILL_SAMPLE) == 0)
                            && t.used.sum() > t.fill) {
                        t.grow();
                    }
                    return i;
                } else {
                    k = Float.intBitsToFloat((int) ((long) WORDS.getAcquire(words, i * 3)));
                }
            }
            if (Float.floatToIntBits(k) == Float.floatToIntBits(key)) {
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
     *
     * <p>A slot is only frozen while unlocked, since the lock holder unlocks with a plain store that would erase the
     * freeze.
     */
    private static boolean copySlot(Slots t, int i) {
        long[] words = t.words;
        int index = i * 3;
        long word;
        for (;;) {
            word = unlocked(words, index + 1);
            int state = state(word);
            if ((state & FROZEN) != 0) {
                break;
            }
            int frozen = (state & (LIVE | BUSY)) != 0 ? state | FROZEN : DEAD;
            long next = withState(frozen);
            if (WORDS.compareAndSet(words, index + 1, word, next)) {
                if (frozen == DEAD) {
                    return true;
                }
                word = next;
                break;
            }
        }
        if (state(word) == DEAD) {
            return false;
        }
        copyIn(t.next, Float.intBitsToFloat((int) ((long) WORDS.getAcquire(words, index))), (long) WORDS.getAcquire(
                        words, index + 2),
                state(word) & (LIVE | BUSY));
        return WORDS.compareAndSet(words, index + 1, word, withState(DEAD));
    }

    /**
     * Writes a copied entry unless the slot was already written, which only happens after the copy.
     */
    private static void copyIn(Slots t, float key, long value, int flags) {
        long[] words = t.words;
        int mask = t.mask;
        for (int i = Hashing.mix(key) & mask, n = 0;; i = (i + 1) & mask) {
            int index = i * 3;
            long k = (long) WORDS.getAcquire(words, index);
            if (k == 0) {
                if (WORDS.compareAndSet(words, index, 0L, (Float.floatToIntBits(key) & 0xFFFFFFFFL))) {
                    t.used.increment();
                    k = (Float.floatToIntBits(key) & 0xFFFFFFFFL);
                } else {
                    k = (long) WORDS.getAcquire(words, index);
                }
            }
            if (k == (Float.floatToIntBits(key) & 0xFFFFFFFFL)) {
                if (WORDS.compareAndSet(words, index + 1, 0L, withState(LOCKED))) {
                    commit(words, index, VERSION | flags, value);
                }
                return;
            }
            if (++n > mask) {
                throw new IllegalStateException("Copy target is full");
            }
        }
    }

    private static final class Slots extends Generation<Slots> {

        /**
         * Key at {@code 3 * slot}, state word at {@code 3 * slot + 1} and value at {@code 3 * slot + 2}. A key of
         * {@code 0} marks an empty slot.
         */
        final long[] words;
        final ConcurrentFloat2DoubleHashMap owner;

        Slots(ConcurrentFloat2DoubleHashMap owner, int capacity) {
            super(capacity);
            this.owner = owner;
            words = new long[capacity * 3];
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

    private final class Cursor implements Float2DoubleCursor {

        final float[] keys;
        final double[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            float[][] snapshotKeys = { new float[Math.max(size(), 8)] };
            double[][] snapshotValues = { new double[snapshotKeys[0].length] };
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
        public float key() {
            return keys[current()];
        }

        @Override
        public double value() {
            return values[current()];
        }

        @Override
        public void value(double value) {
            int i = current();
            put(keys[i], value);
            values[i] = value;
        }

        @Override
        public void remove() {
            ConcurrentFloat2DoubleHashMap.this.remove(keys[current()]);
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
