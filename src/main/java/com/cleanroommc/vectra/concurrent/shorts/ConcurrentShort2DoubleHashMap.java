/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.shorts;

import com.cleanroommc.vectra.api.function.ShortDoubleConsumer;
import com.cleanroommc.vectra.api.function.ShortDoublePredicate;
import com.cleanroommc.vectra.api.function.ShortDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.function.ShortToDoubleFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2DoubleCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2DoubleMap;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Generation;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.Reservation;
import com.cleanroommc.vectra.internal.Spin;
import com.cleanroommc.vectra.view.shorts.Short2DoubleMapView;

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
import java.util.stream.IntStream;

/**
 * Concurrent {@link Short2DoubleMap}. Every operation on a single key is atomic and linearizable, and readers never write.
 *
 * <p>A {@code long} value leaves no spare bits for slot state and the JVM has no 128-bit CAS, so each slot holds a
 * state word and a value word side by side. The {@code short} key sits in the high half of the state word and the
 * seqlock state in the low half. A writer locks the slot with one CAS,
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
public final class ConcurrentShort2DoubleHashMap implements Short2DoubleMap, Concurrent {

    private static final VarHandle WORDS = MethodHandles.arrayElementVarHandle(long[].class);
    private static final VarHandle TABLE;

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            TABLE = lookup.findVarHandle(ConcurrentShort2DoubleHashMap.class, "table", Slots.class);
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
    private static final long KEY = 0xFFFFFFFFL << 32;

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
    private final long[] zero = new long[2];
    private final LongAdder size = new LongAdder();
    // Absent keys held by a mapping function, which take room in the table but are not entries yet
    private final LongAdder reserved = new LongAdder();

    /**
     * Creates an empty map.
     */
    public ConcurrentShort2DoubleHashMap() {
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
    public ConcurrentShort2DoubleHashMap(int expectedSize) {
        table = new Slots(this, Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentShort2DoubleHashMap(Short2DoubleMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int size() {
        return (int) Math.max(0, Math.min(Integer.MAX_VALUE, size.sum()));
    }

    @Override
    public double get(short key) {
        return Double.longBitsToDouble(read(key, 0, false, null));
    }

    @Override
    public double getOrDefault(short key, double fallback) {
        return Double.longBitsToDouble(read(key, Double.doubleToLongBits(fallback), false, null));
    }

    @Override
    public OptionalDouble getOptional(short key) {
        long[] value = new long[1];
        return read(key, 0, true, value) != 0
                ? OptionalDouble.of(Double.longBitsToDouble(value[0]))
                : OptionalDouble.empty();
    }

    @Override
    public boolean containsKey(short key) {
        return read(key, 0, true, null) != 0;
    }

    @Override
    public boolean containsValue(double value) {
        return !forEachWhile((_, v) -> Double.doubleToLongBits(v) != Double.doubleToLongBits(value));
    }

    @Override
    public double put(short key, double value) {
        return Double.longBitsToDouble(write(key, PUT, Double.doubleToLongBits(value), null));
    }

    @Override
    public double putIfAbsent(short key, double value) {
        return Double.longBitsToDouble(write(key, PUT_IF_ABSENT, Double.doubleToLongBits(value), null));
    }

    @Override
    public double remove(short key) {
        return Double.longBitsToDouble(write(key, REMOVE, 0, null));
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public double addAndGet(short key, double delta) {
        return Double.longBitsToDouble(write(key, ADD_AND_GET, Double.doubleToLongBits(delta), null));
    }

    @Override
    public double getAndAdd(short key, double delta) {
        return Double.longBitsToDouble(write(key, GET_AND_ADD, Double.doubleToLongBits(delta), null));
    }

    @Override
    public double updateAndGet(short key, DoubleUnaryOperator update) {
        return Double.longBitsToDouble(write(key, UPDATE_AND_GET, 0, update));
    }

    @Override
    public double getAndUpdate(short key, DoubleUnaryOperator update) {
        return Double.longBitsToDouble(write(key, GET_AND_UPDATE, 0, update));
    }

    @Override
    public double computeIfAbsent(short key, ShortToDoubleFunction mapping) {
        return Double.longBitsToDouble(write(key, COMPUTE_IF_ABSENT, 0, mapping));
    }

    @Override
    public double computeIfPresent(short key, ShortDoubleToDoubleFunction remapping) {
        return Double.longBitsToDouble(write(key, COMPUTE_IF_PRESENT, 0, remapping));
    }

    @Override
    public double merge(short key, double value, DoubleBinaryOperator remapping) {
        return Double.longBitsToDouble(write(key, MERGE, Double.doubleToLongBits(value), remapping));
    }

    @Override
    public void forEach(ShortDoubleConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ShortDoublePredicate action) {
        long[] value = new long[1];
        if (read((short) 0, 0, true, value) != 0 && !action.test((short) 0, Double.longBitsToDouble(value[0]))) {
            return false;
        }
        long[] words = table.settle().words;
        for (int i = 0; i < words.length; i += 2) {
            long word;
            long v;
            do {
                word = unlocked(words, i);
                v = (long) WORDS.getOpaque(words, i + 1);
                VarHandle.loadLoadFence();
            } while ((long) WORDS.getOpaque(words, i) != word);
            short k = keyOf(word);
            int state = state(word);
            if (k == 0) {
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
    public boolean removeIf(ShortDoublePredicate filter) {
        boolean[] removed = { false };
        forEach((k, v) -> {
            if (filter.test(k, v)) {
                removed[0] |= write(k, REMOVE_IF, Double.doubleToLongBits(v), null) != 0;
            }
        });
        return removed[0];
    }

    @Override
    public IntStream keyStream() {
        return ArraySpliterators.stream(new Cursor().keys);
    }

    @Override
    public DoubleStream valueStream() {
        return DoubleStream.of(new Cursor().values);
    }

    @Override
    public Short2DoubleCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Short, Double> asMap() {
        return new Short2DoubleMapView(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    /**
     * Returns {@code word} with its low half replaced by {@code state}, keeping the key in the high half.
     */
    private static long withState(long word, int state) {
        return (word & KEY) | (state & 0xFFFFFFFFL);
    }

    private static long keyBits(short key) {
        return (long) key << 32;
    }

    private static short keyOf(long word) {
        return (short) (word >>> 32);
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
    private long read(short key, long fallback, boolean presence, long[] box) {
        Slots t = table;
        long[] words = zero;
        int index = 0;
        for (;;) {
            if (key != 0) {
                int slot = find(t, key);
                if (slot < 0) {
                    t = t.next;
                    if (t == null) {
                        return presence ? 0 : fallback;
                    }
                    continue;
                }
                words = t.words;
                index = slot << 1;
            }
            long word;
            long value;
            do {
                word = unlocked(words, index);
                value = (long) WORDS.getOpaque(words, index + 1);
                VarHandle.loadLoadFence();
            } while ((long) WORDS.getOpaque(words, index) != word);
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

    private Double putBoxed(short key, double value) {
        boolean[] present = new boolean[1];
        double old = Double.longBitsToDouble(write(key, PUT, Double.doubleToLongBits(value), present));
        return present[0] ? old : null;
    }

    private Double removeBoxed(short key) {
        boolean[] present = new boolean[1];
        double old = Double.longBitsToDouble(write(key, REMOVE, 0, present));
        return present[0] ? old : null;
    }

    private boolean removeEntry(short key, double value) {
        return write(key, REMOVE_IF, Double.doubleToLongBits(value), null) != 0;
    }

    private long write(short key, int op, long x, Object fn) {
        if (op >= UPDATE_AND_GET && op <= MERGE) {
            Objects.requireNonNull(fn);
        }
        boolean inserts = op != REMOVE && op != REMOVE_IF && op != COMPUTE_IF_PRESENT;
        Slots t = table;
        long[] words = zero;
        int slot = -1;
        int index = 0;
        for (;;) {
            if (key != 0) {
                slot = inserts ? claim(t, key) : find(t, key);
                if (slot < 0) {
                    if (!inserts && t.next == null) {
                        return 0;
                    }
                    t = inserts ? t.advance() : t.next;
                    continue;
                }
                words = t.words;
                index = slot << 1;
            }
            for (int spins = 0;;) {
                long word;
                long value;
                boolean locked = fn == null || op == PUT || op == REMOVE;
                if (locked) {
                    word = unlocked(words, index);
                    if ((state(word) & FROZEN) != 0) {
                        break;
                    }
                    if (waits(state(word), op)) {
                        Reservation.await(this, key, spins++);
                        continue;
                    }
                    if (!WORDS.compareAndSet(words, index, word, withState(word, state(word) | LOCKED))) {
                        continue;
                    }
                    value = (long) WORDS.getOpaque(words, index + 1);
                } else {
                    do {
                        word = unlocked(words, index);
                        value = (long) WORDS.getOpaque(words, index + 1);
                        VarHandle.loadLoadFence();
                    } while ((long) WORDS.getOpaque(words, index) != word);
                    if ((state(word) & FROZEN) != 0) {
                        break;
                    }
                    if (waits(state(word), op)) {
                        Reservation.await(this, key, spins++);
                        continue;
                    }
                }
                int state = state(word);
                boolean present = (state & LIVE) != 0;
                long current = present ? value : 0;
                if (calls(op, present)) {
                    if (!WORDS.compareAndSet(words, index, word, withState(word, state | BUSY))) {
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
                        WORDS.setRelease(words, index, word);
                    }
                    return result;
                }
                if (outcome == DELETE) {
                    long tomb = withState(word, bump(state) | TOMB);
                    if (locked) {
                        WORDS.setRelease(words, index, tomb);
                    } else if (!WORDS.compareAndSet(words, index, word, tomb)) {
                        continue;
                    }
                    size.decrement();
                    if (op == REMOVE && fn != null) {
                        ((boolean[]) fn)[0] = true;
                    }
                    return result;
                }
                if (locked || WORDS.compareAndSet(words, index, word, withState(word, state | LOCKED))) {
                    commit(words, index, word, bump(state) | LIVE, next);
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
    private long compute(long[] words, int index, short key, int op, long x, Object fn, boolean present, long current) {
        int flags = present ? LIVE : TOMB;
        long value = current;
        if (!present) {
            reserved.increment();
        }
        Reservation reservation = Reservation.hold(this, key);
        try {
            long next = switch (op) {
                case COMPUTE_IF_ABSENT -> Double.doubleToLongBits(((ShortToDoubleFunction) fn).applyAsDouble(key));
                case COMPUTE_IF_PRESENT ->
                        Double.doubleToLongBits(((ShortDoubleToDoubleFunction) fn).applyAsDouble(key,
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
    private void publish(long[] words, int index, short key, int flags, long value) {
        Slots t = table;
        for (int slot = -1;;) {
            long word = unlocked(words, index);
            int state = state(word);
            if ((state & FROZEN) == 0) {
                if (WORDS.compareAndSet(words, index, word, withState(word, state | LOCKED))) {
                    commit(words, index, word, bump(state) | flags, value);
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
            index = slot << 1;
        }
    }

    /**
     * Writes {@code value} into the slot at {@code index}, which this thread has locked, and unlocks it with {@code state}.
     * The key comes from {@code word}.
     */
    private static void commit(long[] words, int index, long word, int state, long value) {
        VarHandle.storeStoreFence();
        WORDS.setOpaque(words, index + 1, value);
        WORDS.setRelease(words, index, withState(word, state));
    }

    /**
     * Returns the slot holding {@code key}, or {@code -1} if this table does not have it.
     */
    private static int find(Slots t, short key) {
        long[] words = t.words;
        int mask = t.mask;
        for (int i = Hashing.mix(key) & mask, n = 0;; i = (i + 1) & mask) {
            short k = keyOf((long) WORDS.getAcquire(words, i << 1));
            if (k == key) {
                return i;
            }
            if (k == 0 || ++n > mask) {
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
    private int claim(Slots t, short key) {
        long[] words = t.words;
        int mask = t.mask;
        for (int i = Hashing.mix(key) & mask, n = 0;; i = (i + 1) & mask) {
            short k = keyOf((long) WORDS.getAcquire(words, i << 1));
            if (k == 0) {
                if (t.next != null) {
                    if (copySlot(t, i)) {
                        t.copied(1);
                    }
                    k = keyOf((long) WORDS.getAcquire(words, i << 1));
                    if (k == 0 || k == key) {
                        return -1;
                    }
                } else if (WORDS.compareAndSet(words, i << 1, 0L, keyBits(key))) {
                    t.used.increment();
                    if (n > 0
                            && t == table
                            && (mask < FILL_SAMPLE_CAPACITY || (Hashing.mix(key) & FILL_SAMPLE) == 0)
                            && t.used.sum() > t.fill) {
                        t.grow();
                    }
                    return i;
                } else {
                    k = keyOf((long) WORDS.getAcquire(words, i << 1));
                }
            }
            if (k == key) {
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
        int index = i << 1;
        long word;
        for (;;) {
            word = unlocked(words, index);
            int state = state(word);
            if ((state & FROZEN) != 0) {
                break;
            }
            int frozen = (state & (LIVE | BUSY)) != 0 ? state | FROZEN : DEAD;
            long next = withState(word, frozen);
            if (WORDS.compareAndSet(words, index, word, next)) {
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
        copyIn(t.next, keyOf(word), (long) WORDS.getAcquire(words, index + 1), state(word) & (LIVE | BUSY));
        return WORDS.compareAndSet(words, index, word, withState(word, DEAD));
    }

    /**
     * Writes a copied entry unless the slot was already written, which only happens after the copy.
     */
    private static void copyIn(Slots t, short key, long value, int flags) {
        long[] words = t.words;
        int mask = t.mask;
        for (int i = Hashing.mix(key) & mask, n = 0;; i = (i + 1) & mask) {
            int index = i << 1;
            long kb = keyBits(key);
            long k = (long) WORDS.getAcquire(words, index) & KEY;
            if (k == 0) {
                if (WORDS.compareAndSet(words, index, 0L, kb | LOCKED)) {
                    t.used.increment();
                    commit(words, index, kb, VERSION | flags, value);
                    return;
                }
                k = (long) WORDS.getAcquire(words, index) & KEY;
            }
            if (k == kb) {
                if (WORDS.compareAndSet(words, index, kb, kb | LOCKED)) {
                    commit(words, index, kb, VERSION | flags, value);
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
         * Key and state word at {@code 2 * slot} and value at {@code 2 * slot + 1}. A state word with no key bits
         * marks an empty slot.
         */
        final long[] words;
        final ConcurrentShort2DoubleHashMap owner;

        Slots(ConcurrentShort2DoubleHashMap owner, int capacity) {
            super(capacity);
            this.owner = owner;
            words = new long[capacity << 1];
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

    private final class Cursor implements Short2DoubleCursor {

        final short[] keys;
        final double[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            short[][] snapshotKeys = { new short[Math.max(size(), 8)] };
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
        public short key() {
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
            ConcurrentShort2DoubleHashMap.this.remove(keys[current()]);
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
