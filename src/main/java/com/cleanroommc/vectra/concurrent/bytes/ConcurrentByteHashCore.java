/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.bytes;

import com.cleanroommc.vectra.api.function.ByteIntPredicate;
import com.cleanroommc.vectra.api.function.ByteIntToIntFunction;
import com.cleanroommc.vectra.api.function.ByteToIntFunction;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.internal.Reservation;
import com.cleanroommc.vectra.internal.SharedArrays;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;

/**
 * Direct table of 256 value words indexed by the unsigned key, shared by {@link ConcurrentByte2IntHashMap}, the maps
 * with narrower values and {@link ConcurrentByteHashSet}. The set stores {@code 1} for every element.
 *
 * <p>Nothing hashes, probes or resizes, and every update is one CAS on the key's word. The table is allocated by the
 * first write that inserts.
 */
abstract sealed class ConcurrentByteHashCore implements Concurrent permits ConcurrentByte2IntHashMap,
        ConcurrentByte2BooleanHashMap, ConcurrentByte2ByteHashMap, ConcurrentByte2ShortHashMap,
        ConcurrentByte2CharHashMap, ConcurrentByte2FloatHashMap, ConcurrentByteHashSet {

    static final VarHandle WORDS = MethodHandles.arrayElementVarHandle(long[].class);
    static final VarHandle TABLE;

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            TABLE = lookup.findVarHandle(ConcurrentByteHashCore.class, "words", long[].class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    /**
     * Value word layout. The low 32 bits hold the value. A word without this bit is an absent key.
     */
    static final long LIVE = 1L << 32;
    // A thread is running a mapping function for the key. Other writers wait, readers carry on
    static final long BUSY = 1L << 33;
    // A held word records its holder, so a resize carries both
    static final long OWNER = -1L << 34;

    /**
     * Largest capacity the hashed cores accept, kept so the maps size their constructors alike.
     */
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

    /**
     * The shared all-absent table until the first insertion.
     */
    volatile long[] words = SharedArrays.LONGS_256;

    final LongAdder size = new LongAdder();

    ConcurrentByteHashCore(int capacity) { }

    /**
     * Visits every live entry until {@code action} returns {@code false}.
     */
    final boolean scan(ByteIntPredicate action) {
        long[] words = this.words;
        for (int i = 0; i < 256; i++) {
            long v = (long) WORDS.getAcquire(words, i);
            if ((v & LIVE) != 0 && !action.test((byte) i, (int) v)) {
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
    final long lookup(byte key) {
        return (long) WORDS.getAcquire(words, key & 0xFF);
    }

    final int write(byte key, int op, int x, Object fn) {
        boolean inserts = op != REMOVE && op != REMOVE_IF && op != COMPUTE_IF_PRESENT;
        long[] words = this.words;
        if (inserts && words == SharedArrays.LONGS_256) {
            long[] witness = (long[]) TABLE.compareAndExchange(this, words, new long[256]);
            words = witness == SharedArrays.LONGS_256 ? this.words : witness;
        }
        return apply(words, key & 0xFF, key, op, x, fn);
    }

    private int apply(long[] words, int index, byte key, int op, int x, Object fn) {
        for (int spins = 0;;) {
            long v = (long) WORDS.getAcquire(words, index);
            // A present key answers these without waiting
            if ((v & BUSY) != 0 && ((v & LIVE) == 0 || op != PUT_IF_ABSENT && op != COMPUTE_IF_ABSENT)) {
                Reservation.await((v & OWNER) == Reservation.owner(OWNER), spins++);
                continue;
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
                    if (WORDS.compareAndSet(words, index, v, 0L)) {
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
    private int compute(long[] words, int index, byte key, int op, int x, Object fn, long v) {
        boolean present = (v & LIVE) != 0;
        int current = present ? (int) v : 0;
        long word = v;
        try {
            int next = switch (op) {
                case COMPUTE_IF_ABSENT -> ((ByteToIntFunction) fn).applyAsInt(key);
                case COMPUTE_IF_PRESENT -> ((ByteIntToIntFunction) fn).applyAsInt(key, current);
                case MERGE -> ((IntBinaryOperator) fn).applyAsInt(current, x);
                default -> ((IntUnaryOperator) fn).applyAsInt(current);
            };
            word = LIVE | (next & 0xFFFFFFFFL);
            return op == GET_AND_UPDATE ? current : next;
        } finally {
            WORDS.setRelease(words, index, word);
            if (!present && (word & LIVE) != 0) {
                size.increment();
            }
        }
    }

}
