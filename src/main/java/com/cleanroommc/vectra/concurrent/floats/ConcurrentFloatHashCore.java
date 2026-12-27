/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.floats;

import com.cleanroommc.vectra.api.function.FloatIntPredicate;
import com.cleanroommc.vectra.api.function.FloatIntToIntFunction;
import com.cleanroommc.vectra.api.function.FloatToIntFunction;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.internal.Generation;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Reservation;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;

/**
 * Table of {@code float} keys and value words, shared by {@link ConcurrentFloat2IntHashMap} and
 * {@link ConcurrentFloatHashSet}. The set stores {@code 1} for every element.
 */
abstract sealed class ConcurrentFloatHashCore implements Concurrent permits ConcurrentFloat2IntHashMap,
        ConcurrentFloat2BooleanHashMap, ConcurrentFloat2ByteHashMap, ConcurrentFloat2ShortHashMap,
        ConcurrentFloat2CharHashMap, ConcurrentFloat2FloatHashMap, ConcurrentFloatHashSet {

    static final VarHandle WORDS = MethodHandles.arrayElementVarHandle(long[].class);
    static final VarHandle TABLE;

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            TABLE = lookup.findVarHandle(ConcurrentFloatHashCore.class, "table", Slots.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    /**
     * Value word layout. The low 32 bits hold the value. A word of {@code 0} was never written in this table.
     */
    static final long LIVE = 1L << 32;
    static final long TOMB = 1L << 33;
    static final long FROZEN = 1L << 34;
    // A thread is running a mapping function for the key. Other writers wait, readers carry on
    static final long BUSY = 1L << 35;
    // A held word records its holder, so a resize carries both
    static final long OWNER = -1L << 36;

    /**
     * A frozen slot whose entry, if any, now lives in the next table.
     */
    static final long DEAD = FROZEN;

    /**
     * Summing {@code used} reads every contended cell, so claims in a large table check the fill only when these hash
     * bits are clear, about one claim in 32. A table overshoots its fill by a few dozen slots before it grows.
     */
    static final int FILL_SAMPLE = 31 << 24;
    static final int FILL_SAMPLE_CAPACITY = 1 << 12;
    static final int MAX_CAPACITY = 1 << 29;

    static final int PUT = 0;
    static final int PUT_IF_ABSENT = 1;
    static final int ADD_AND_GET = 2;
    static final int GET_AND_ADD = 3;
    static final int UPDATE_AND_GET = 4;
    static final int GET_AND_UPDATE = 5;
    static final int COMPUTE_IF_ABSENT = 6;
    static final int COMPUTE_IF_PRESENT = 7;
    static final int MERGE = 8;
    static final int REMOVE = 9;
    static final int REMOVE_IF = 10;
    // UPDATE_AND_GET and GET_AND_UPDATE for additions, which may retry
    static final int SUM_AND_GET = 11;
    static final int GET_AND_SUM = 12;

    volatile Slots table;

    /**
     * Value word of key {@code 0}, which never enters a table.
     */
    final long[] zero = new long[1];
    final LongAdder size = new LongAdder();
    // Absent keys held by a mapping function, which take room in the table but are not entries yet
    final LongAdder reserved = new LongAdder();

    ConcurrentFloatHashCore(int capacity) {
        table = new Slots(this, capacity);
    }

    /**
     * Visits every live entry until {@code action} returns {@code false}.
     */
    final boolean scan(FloatIntPredicate action) {
        long z = (long) WORDS.getAcquire(zero, 0);
        if ((z & LIVE) != 0 && !action.test(0, (int) z)) {
            return false;
        }
        Slots t = table.settle();
        long[] words = t.words;
        for (int i = 0; i < words.length; i += 2) {
            long v = (long) WORDS.getAcquire(words, i + 1);
            float k = Float.intBitsToFloat((int) ((long) WORDS.getAcquire(words, i)));
            if (v == DEAD && Float.floatToRawIntBits(k) != 0) {
                v = lookup(t.next, k);
            }
            if ((v & LIVE) != 0 && !action.test(k, (int) v)) {
                return false;
            }
        }
        return true;
    }

    public int size() {
        return (int) Math.max(0, Math.min(Integer.MAX_VALUE, size.sum()));
    }

    /**
     * Returns the value word of {@code key} if it is live, or {@code 0}.
     */
    final long lookup(float key) {
        if (Float.floatToRawIntBits(key) == 0) {
            long v = (long) WORDS.getAcquire(zero, 0);
            return (v & LIVE) != 0 ? v : 0;
        }
        return lookup(table, key);
    }

    static long lookup(Slots t, float key) {
        do {
            long[] words = t.words;
            int mask = t.mask;
            for (int i = Hashing.mix(key) & mask, n = 0;; i = (i + 1) & mask) {
                long k = (long) WORDS.getAcquire(words, i << 1);
                if (k == (Float.floatToIntBits(key) & 0xFFFFFFFFL)) {
                    long v = (long) WORDS.getAcquire(words, (i << 1) + 1);
                    if (v != DEAD) {
                        return (v & LIVE) != 0 ? v : 0;
                    }
                    break;
                }
                if (k == 0 || ++n > mask) {
                    break;
                }
            }
            t = t.next;
        } while (t != null);
        return 0;
    }

    final int write(float key, int op, int x, Object fn) {
        if (Float.floatToRawIntBits(key) == 0) {
            return (int) apply(zero, 0, key, op, x, fn);
        }
        boolean inserts = op != REMOVE && op != REMOVE_IF && op != COMPUTE_IF_PRESENT;
        for (Slots t = table;;) {
            int i = inserts ? claim(t, key) : find(t, key);
            if (i >= 0) {
                long result = apply(t.words, (i << 1) + 1, key, op, x, fn);
                if (result != FROZEN) {
                    return (int) result;
                }
                if (copySlot(t, i)) {
                    t.copied(1);
                }
            } else if (!inserts && t.next == null) {
                return 0;
            }
            t = inserts ? t.advance() : t.next;
        }
    }

    /**
     * Applies {@code op} to one value word and returns the result, or {@link #FROZEN} if the slot is frozen.
     */
    final long apply(long[] words, int index, float key, int op, int x, Object fn) {
        for (int spins = 0;;) {
            long v = (long) WORDS.getAcquire(words, index);
            if ((v & (FROZEN | BUSY)) != 0) {
                if ((v & FROZEN) != 0) {
                    return FROZEN;
                }
                // A present key answers these without waiting
                if ((v & LIVE) == 0 || op != PUT_IF_ABSENT && op != COMPUTE_IF_ABSENT) {
                    Reservation.await((v & OWNER) == Reservation.owner(OWNER), spins++);
                    continue;
                }
            }
            boolean present = (v & LIVE) != 0;
            int current = present ? (int) v : 0;
            if (calls(op, present)) {
                if (!WORDS.compareAndSet(words, index, v, v | BUSY | Reservation.owner(OWNER))) {
                    continue;
                }
                return compute(words, index, key, op, x, fn, v);
            }
            int result;
            int next;
            switch (op) {
                case PUT -> {
                    result = current;
                    next = x;
                }
                case PUT_IF_ABSENT -> {
                    if (present) {
                        return current;
                    }
                    result = 0;
                    next = x;
                }
                case ADD_AND_GET -> result = next = current + x;
                case GET_AND_ADD -> {
                    result = current;
                    next = current + x;
                }
                case SUM_AND_GET -> result = next = ((IntUnaryOperator) fn).applyAsInt(current);
                case GET_AND_SUM -> {
                    result = current;
                    next = ((IntUnaryOperator) fn).applyAsInt(current);
                }
                // Only a present key gets here for the first and an absent one for the others, the rest run compute
                case COMPUTE_IF_ABSENT -> {
                    return current;
                }
                case COMPUTE_IF_PRESENT -> {
                    return 0;
                }
                case MERGE -> result = next = x;
                default -> {
                    if (!present) {
                        return 0;
                    }
                    if (op == REMOVE_IF && current != x) {
                        return 0;
                    }
                    if (WORDS.compareAndSet(words, index, v, TOMB)) {
                        size.decrement();
                        if (op == REMOVE && fn != null) {
                            ((boolean[]) fn)[0] = true;
                        }
                        return op == REMOVE_IF ? 1 : current;
                    }
                    continue;
                }
            }
            if (WORDS.compareAndSet(words, index, v, LIVE | (next & 0xFFFFFFFFL))) {
                if (!present) {
                    size.increment();
                }
                if (op == PUT && fn != null) {
                    ((boolean[]) fn)[0] = present;
                }
                return result;
            }
        }
    }

    // Whether this write runs a caller's function
    static boolean calls(int op, boolean present) {
        return switch (op) {
            case UPDATE_AND_GET, GET_AND_UPDATE -> true;
            case COMPUTE_IF_ABSENT -> !present;
            case COMPUTE_IF_PRESENT, MERGE -> present;
            default -> false;
        };
    }

    // Runs the function with the key held, so it runs once while other writers of the key wait
    private int compute(long[] words, int index, float key, int op, int x, Object fn, long v) {
        boolean present = (v & LIVE) != 0;
        int current = present ? (int) v : 0;
        long word = present ? v : TOMB;
        if (!present) {
            reserved.increment();
        }
        try {
            int next = switch (op) {
                case COMPUTE_IF_ABSENT -> ((FloatToIntFunction) fn).applyAsInt(key);
                case COMPUTE_IF_PRESENT -> ((FloatIntToIntFunction) fn).applyAsInt(key, current);
                case MERGE -> ((IntBinaryOperator) fn).applyAsInt(current, x);
                default -> ((IntUnaryOperator) fn).applyAsInt(current);
            };
            word = LIVE | (next & 0xFFFFFFFFL);
            return op == GET_AND_UPDATE ? current : next;
        } finally {
            publish(words, index, key, v | BUSY | Reservation.owner(OWNER), word);
            if (!present) {
                reserved.decrement();
                if (word != TOMB) {
                    size.increment();
                }
            }
        }
    }

    // Writes over this thread's hold, which a resize may have carried to a later table
    private void publish(long[] words, int index, float key, long held, long word) {
        if (WORDS.compareAndSet(words, index, held, word)) {
            return;
        }
        for (Slots t = table;; t = t.next) {
            int i = find(t, key);
            if (i >= 0) {
                if (WORDS.compareAndSet(t.words, (i << 1) + 1, held, word)) {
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
    static int find(Slots t, float key) {
        long[] words = t.words;
        int mask = t.mask;
        for (int i = Hashing.mix(key) & mask, n = 0;; i = (i + 1) & mask) {
            long k = (long) WORDS.getAcquire(words, i << 1);
            if (k == (Float.floatToIntBits(key) & 0xFFFFFFFFL)) {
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
    final int claim(Slots t, float key) {
        long[] words = t.words;
        int mask = t.mask;
        for (int i = Hashing.mix(key) & mask, n = 0;; i = (i + 1) & mask) {
            long k = (long) WORDS.getAcquire(words, i << 1);
            if (k == 0) {
                if (t.next != null) {
                    if (copySlot(t, i)) {
                        t.copied(1);
                    }
                    k = (long) WORDS.getAcquire(words, i << 1);
                    if (k == 0 || k == (Float.floatToIntBits(key) & 0xFFFFFFFFL)) {
                        return -1;
                    }
                } else if (WORDS.compareAndSet(words, i << 1, 0L, (Float.floatToIntBits(key) & 0xFFFFFFFFL))) {
                    t.used.increment();
                    if (n > 0
                            && t == table
                            && (mask < FILL_SAMPLE_CAPACITY || (Hashing.mix(key) & FILL_SAMPLE) == 0)
                            && t.used.sum() > t.fill) {
                        t.grow();
                    }
                    return i;
                } else {
                    k = (long) WORDS.getAcquire(words, i << 1);
                }
            }
            if (k == (Float.floatToIntBits(key) & 0xFFFFFFFFL)) {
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
    static boolean copySlot(Slots t, int i) {
        long[] words = t.words;
        int index = (i << 1) + 1;
        long v = (long) WORDS.getAcquire(words, index);
        while ((v & FROZEN) == 0) {
            long frozen = (v & (LIVE | BUSY)) != 0 ? v | FROZEN : DEAD;
            if (WORDS.compareAndSet(words, index, v, frozen)) {
                if (frozen == DEAD) {
                    return true;
                }
                v = frozen;
                break;
            }
            v = (long) WORDS.getAcquire(words, index);
        }
        if (v == DEAD) {
            return false;
        }
        copyIn(t.next, Float.intBitsToFloat((int) ((long) WORDS.getAcquire(words, i << 1))), v & ~FROZEN);
        return WORDS.compareAndSet(words, index, v, DEAD);
    }

    /**
     * Writes a copied entry unless the slot already holds a newer write, which only happens after the copy.
     */
    static void copyIn(Slots t, float key, long word) {
        long[] words = t.words;
        int mask = t.mask;
        for (int i = Hashing.mix(key) & mask, n = 0;; i = (i + 1) & mask) {
            long k = (long) WORDS.getAcquire(words, i << 1);
            if (k == 0) {
                if (WORDS.compareAndSet(words, i << 1, 0L, (Float.floatToIntBits(key) & 0xFFFFFFFFL))) {
                    t.used.increment();
                    k = (Float.floatToIntBits(key) & 0xFFFFFFFFL);
                } else {
                    k = (long) WORDS.getAcquire(words, i << 1);
                }
            }
            if (k == (Float.floatToIntBits(key) & 0xFFFFFFFFL)) {
                WORDS.compareAndSet(words, (i << 1) + 1, 0L, word);
                return;
            }
            if (++n > mask) {
                throw new IllegalStateException("Copy target is full");
            }
        }
    }

    static final class Slots extends Generation<Slots> {

        /**
         * Key at {@code 2 * slot}, value word at {@code 2 * slot + 1}. A key of {@code 0} marks an empty slot.
         */
        final long[] words;
        final ConcurrentFloatHashCore owner;

        Slots(ConcurrentFloatHashCore owner, int capacity) {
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

}
