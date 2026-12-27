/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.refs;

import com.cleanroommc.vectra.api.function.ObjIntPredicate;
import com.cleanroommc.vectra.api.function.ObjIntToIntFunction;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.internal.Generation;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Reservation;
import com.cleanroommc.vectra.internal.Spin;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Objects;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.ToIntFunction;

/**
 * Table of object keys and value words, shared by {@link ConcurrentRef2IntHashMap} and
 * {@link ConcurrentRefHashSet}. Keys are compared by identity. The set stores {@code 1} for every element.
 */
@SuppressWarnings("unchecked")
abstract sealed class ConcurrentRefHashCore<K> implements Concurrent permits ConcurrentRef2IntHashMap,
        ConcurrentRef2BooleanHashMap, ConcurrentRef2ByteHashMap, ConcurrentRef2ShortHashMap, ConcurrentRef2CharHashMap,
        ConcurrentRef2FloatHashMap, ConcurrentRefHashSet {

    static final VarHandle KEYS = MethodHandles.arrayElementVarHandle(Object[].class);
    static final VarHandle WORDS = MethodHandles.arrayElementVarHandle(long[].class);
    static final VarHandle TABLE;

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            TABLE = lookup.findVarHandle(ConcurrentRefHashCore.class, "table", Slots.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    /**
     * Value word layout. The high 32 bits hold the value and the low bits the flags. A word without {@code LIVE} is an
     * absent entry, and its value bits mean nothing.
     */
    static final long LIVE = 1;

    /**
     * One thread is copying the slot's entry to the next table. The value bits stay.
     */
    static final long MOVING = 2;

    /**
     * The slot's entry, if any, now lives in the next table.
     */
    static final long MOVED = 4;
    // A thread is running a mapping function for the key. Other writers wait, readers carry on
    static final long BUSY = 16;
    // A held word records its holder, so a resize carries both
    static final long OWNER = 0xFFFFFFE0L;
    static final long COPYING = MOVING | MOVED;

    /**
     * Key of an empty slot that a copy sealed.
     */
    static final Object SEALED = new Object();

    /**
     * Tables up to this many slots give each value word a cache line, so threads updating different keys do not
     * share one.
     */
    static final int SPREAD_CAPACITY = 128;
    static final int SPREAD_SHIFT = 3;

    /**
     * Summing {@code used} reads every contended cell, so claims in a large table check the fill only when these hash
     * bits are clear, about one claim in 32. A table overshoots its fill by a few dozen slots before it grows.
     */
    static final int FILL_SAMPLE = 31;
    static final int FILL_SAMPLE_CAPACITY = 1 << 12;
    static final int MAX_CAPACITY = 1 << 30;

    // Returned by slot when the key belongs in the next table
    static final int NEXT = -2;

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

    /**
     * Removes an entry if it has the given value. Only the same key instance matches, unless {@code fn} is set.
     */
    static final int REMOVE_IF = 10;
    // UPDATE_AND_GET and GET_AND_UPDATE for additions, which may retry
    static final int SUM_AND_GET = 11;
    static final int GET_AND_SUM = 12;

    volatile Slots table;

    final LongAdder size = new LongAdder();
    // Absent keys held by a mapping function, which take room in the table but are not entries yet
    final LongAdder reserved = new LongAdder();

    ConcurrentRefHashCore(int capacity) {
        table = new Slots(this, capacity);
    }

    /**
     * Visits every live entry until {@code action} returns {@code false}.
     */
    final boolean scan(ObjIntPredicate<? super K> action) {
        Slots t = table.settle();
        Object[] keys = t.keys;
        long[] words = t.words;
        int shift = t.shift;
        for (int i = 0; i < keys.length; i++) {
            Object k = KEYS.getAcquire(keys, i);
            if (k == null || k == SEALED) {
                continue;
            }
            long v = (long) WORDS.getAcquire(words, i << shift);
            if ((v & COPYING) != 0) {
                moved(words, i << shift);
                v = lookup(t.next, k, hash(k));
            }
            if ((v & LIVE) != 0 && !action.test((K) k, (int) (v >>> 32))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Hashes by identity. Rejects {@code null}, which would otherwise match an empty slot.
     */
    static int hash(Object key) {
        return Hashing.mix(System.identityHashCode(Objects.requireNonNull(key)));
    }

    public int size() {
        return (int) Math.max(0, Math.min(Integer.MAX_VALUE, size.sum()));
    }

    /**
     * Returns the value word of {@code key} if it is live, or {@code 0}. The value is {@code (int) (word >>> 32)}.
     */
    static long lookup(Slots t, Object key, int hash) {
        outer:
        for (;;) {
            Object[] keys = t.keys;
            int mask = t.mask;
            for (int i = (hash << 1) >>> t.home, n = 0;; i = (i + 1) & mask) {
                Object k = KEYS.getAcquire(keys, i);
                if (k == null) {
                    return 0;
                }
                if (k == key) {
                    long v = (long) WORDS.getAcquire(t.words, i << t.shift);
                    if ((v & COPYING) == 0) {
                        return (v & LIVE) != 0 ? v : 0;
                    }
                    moved(t.words, i << t.shift);
                    t = t.next;
                    continue outer;
                }
                if (k == SEALED) {
                    t = t.next;
                    continue outer;
                }

                // Racing claims can fill a small table before it grows
                if (++n > mask) {
                    if (t.next == null) {
                        return 0;
                    }
                    t = t.next;
                    continue outer;
                }
            }
        }
    }

    final int write(K key, int op, int x, Object fn) {
        int hash = hash(key);
        boolean inserts = op != REMOVE && op != REMOVE_IF && op != COMPUTE_IF_PRESENT;
        Slots t = table;
        probe:
        for (;;) {
            int i = slot(t, key, hash, inserts);
            if (i < 0) {
                if (i != NEXT) {
                    return 0;
                }

                // New keys enter the next table only once it is current
                t = inserts ? t.advance() : t.next;
                continue;
            }
            long[] words = t.words;
            int w = i << t.shift;
            long v = (long) WORDS.getAcquire(words, w);

            // A failed CAS retries from the word it saw, since reloading it would miss on the contended line again
            for (int spins = 0;;) {
                if ((v & COPYING) != 0) {
                    moved(words, w);
                    t = inserts ? t.advance() : t.next;
                    continue probe;
                }
                boolean present = (v & LIVE) != 0;
                // A present key answers these without waiting
                if ((v & BUSY) != 0 && (!present || op != PUT_IF_ABSENT && op != COMPUTE_IF_ABSENT)) {
                    Reservation.await((v & OWNER) == Reservation.owner(OWNER), spins++);
                    v = (long) WORDS.getAcquire(words, w);
                    continue;
                }
                int current = present ? (int) (v >>> 32) : 0;
                if (calls(op, present)) {
                    long seen = (long) WORDS.compareAndExchange(words, w, v, v | BUSY | Reservation.owner(OWNER));
                    if (seen != v) {
                        v = seen;
                        continue;
                    }
                    return compute(words, w, key, hash, op, x, fn, v);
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
                        if (!present || op == REMOVE_IF && current != x) {
                            return 0;
                        }
                        long seen = (long) WORDS.compareAndExchange(words, w, v, 0L);
                        if (seen == v) {
                            size.decrement();
                            if (op == REMOVE && fn != null) {
                                ((boolean[]) fn)[0] = true;
                            }
                            return op == REMOVE_IF ? 1 : current;
                        }
                        v = seen;
                        continue;
                    }
                }
                long seen = (long) WORDS.compareAndExchange(words, w, v, (long) next << 32 | LIVE);
                if (seen == v) {
                    if (!present) {
                        size.increment();
                    }
                    if (op == PUT && fn != null) {
                        ((boolean[]) fn)[0] = present;
                    }
                    return result;
                }
                v = seen;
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
    private int compute(long[] words, int w, K key, int hash, int op, int x, Object fn, long v) {
        boolean present = (v & LIVE) != 0;
        int current = present ? (int) (v >>> 32) : 0;
        long word = present ? v : 0;
        if (!present) {
            reserved.increment();
        }
        try {
            int next = switch (op) {
                case COMPUTE_IF_ABSENT -> ((ToIntFunction<? super K>) fn).applyAsInt(key);
                case COMPUTE_IF_PRESENT -> ((ObjIntToIntFunction<? super K>) fn).applyAsInt(key, current);
                case MERGE -> ((IntBinaryOperator) fn).applyAsInt(current, x);
                default -> ((IntUnaryOperator) fn).applyAsInt(current);
            };
            word = (long) next << 32 | LIVE;
            return op == GET_AND_UPDATE ? current : next;
        } finally {
            publish(words, w, key, hash, v | BUSY | Reservation.owner(OWNER), word);
            if (!present) {
                reserved.decrement();
                if (word != 0) {
                    size.increment();
                }
            }
        }
    }

    // Writes over this thread's hold, which a resize may have carried to a later table
    private void publish(long[] words, int w, K key, int hash, long held, long word) {
        if (WORDS.compareAndSet(words, w, held, word)) {
            return;
        }
        for (Slots t = table;; t = t.next) {
            int i = slot(t, key, hash, false);
            if (i >= 0) {
                int at = i << t.shift;
                while (((long) WORDS.getAcquire(t.words, at) & COPYING) == 0) {
                    if (WORDS.compareAndSet(t.words, at, held, word)) {
                        return;
                    }
                }
                moved(t.words, at);
            }
        }
    }

    /**
     * Waits until the entry of the word at {@code w} is no longer being copied.
     */
    static void moved(long[] words, int w) {
        for (int spins = 0; ((long) WORDS.getAcquire(words, w) & MOVING) != 0; spins++) {
            Spin.backOff(spins);
        }
    }

    /**
     * Returns the slot holding {@code key}, claiming an empty one if {@code inserts}. Returns {@code -1} if the key
     * is absent, or {@link #NEXT} if it belongs in the next table.
     *
     * <p>Once a copy has started, the empty slot that ends the probe is sealed, so no key lands in this table after
     * the copy passed it.
     */
    final int slot(Slots t, Object key, int hash, boolean inserts) {
        Object[] keys = t.keys;
        int mask = t.mask;
        for (int i = (hash << 1) >>> t.home, n = 0;; i = (i + 1) & mask) {
            Object k = KEYS.getAcquire(keys, i);
            if (k == null) {
                if (!inserts) {
                    return -1;
                }
                if (t.next != null) {
                    if (copySlot(t, i)) {
                        t.copied(1);
                    }
                    k = KEYS.getAcquire(keys, i);
                } else if (KEYS.compareAndSet(keys, i, null, key)) {
                    t.used.increment();
                    if (t == table
                            && (mask < FILL_SAMPLE_CAPACITY || (hash & FILL_SAMPLE) == 0)
                            && t.used.sum() > t.fill) {
                        t.grow();
                    }
                    return i;
                } else {
                    k = KEYS.getAcquire(keys, i);
                }
            }
            if (k == SEALED) {
                return NEXT;
            }
            if (k == key) {
                return i;
            }
            if (++n > mask) {
                return full(t, inserts);
            }
        }
    }

    /**
     * Handles a probe that went over the whole table without finding the key or room for it.
     */
    static int full(Slots t, boolean inserts) {
        if (t.next != null) {
            return NEXT;
        }
        if (!inserts) {
            return -1;
        }
        t.grow();
        return NEXT;
    }

    /**
     * Seals or copies slot {@code i}. The thread that marks an entry moving copies it alone, and others wait for it,
     * so every slot is final once a copy pass returns. Returns {@code true} if this call finished the slot.
     */
    static boolean copySlot(Slots t, int i) {
        Object[] keys = t.keys;
        Object k = KEYS.getAcquire(keys, i);
        if (k == null) {
            if (KEYS.compareAndSet(keys, i, null, SEALED)) {
                return true;
            }
            k = KEYS.getAcquire(keys, i);
        }
        if (k == SEALED) {
            return false;
        }
        long[] words = t.words;
        int w = i << t.shift;
        for (;;) {
            long v = (long) WORDS.getAcquire(words, w);
            if ((v & MOVED) != 0) {
                return false;
            }
            if ((v & MOVING) != 0) {
                moved(words, w);
                return false;
            }
            if ((v & (LIVE | BUSY)) == 0) {
                if (WORDS.compareAndSet(words, w, v, MOVED)) {
                    return true;
                }
            } else if (WORDS.compareAndSet(words, w, v, v | MOVING)) {
                copyIn(t.next, k, hash(k), v);
                WORDS.setRelease(words, w, MOVED);
                return true;
            }
        }
    }

    /**
     * Places an entry in a table that takes no new keys until the copy into it finishes, and holds each key once.
     */
    static void copyIn(Slots t, Object key, int hash, long word) {
        Object[] keys = t.keys;
        int mask = t.mask;
        for (int i = (hash << 1) >>> t.home;; i = (i + 1) & mask) {
            if (KEYS.getAcquire(keys, i) == null && KEYS.compareAndSet(keys, i, null, key)) {
                WORDS.setRelease(t.words, i << t.shift, word);
                t.used.increment();
                return;
            }
        }
    }

    static final class Slots extends Generation<Slots> {

        /**
         * A {@code null} key marks an empty slot.
         */
        final Object[] keys;

        /**
         * Value word of each slot, {@code 1 << shift} words apart.
         */
        final long[] words;
        final int shift;

        /**
         * Shift that takes a slot's home from the top hash bits below the sign bit.
         */
        final int home;
        final ConcurrentRefHashCore<?> owner;

        Slots(ConcurrentRefHashCore<?> owner, int capacity) {
            super(capacity, true);
            this.owner = owner;
            shift = capacity <= SPREAD_CAPACITY ? SPREAD_SHIFT : 0;
            home = Integer.numberOfLeadingZeros(capacity) + 1;
            keys = new Object[capacity];
            words = new long[capacity << shift];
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
