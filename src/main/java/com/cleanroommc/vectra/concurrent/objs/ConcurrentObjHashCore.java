/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.objs;

import com.cleanroommc.vectra.api.function.ObjIntPredicate;
import com.cleanroommc.vectra.api.function.ObjIntToIntFunction;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.internal.Generation;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.Reservation;
import com.cleanroommc.vectra.internal.Spin;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.ToIntFunction;

/**
 * Table of object keys and value words, shared by {@link ConcurrentObj2IntHashMap} and
 * {@link ConcurrentObjHashSet}. The set stores {@code 1} for every element.
 */
@SuppressWarnings("unchecked")
abstract sealed class ConcurrentObjHashCore<K> implements Concurrent permits ConcurrentObj2IntHashMap,
        ConcurrentObj2BooleanHashMap, ConcurrentObj2ByteHashMap, ConcurrentObj2ShortHashMap, ConcurrentObj2CharHashMap,
        ConcurrentObj2FloatHashMap, ConcurrentObjHashSet {

    static final VarHandle HASHES = MethodHandles.arrayElementVarHandle(int[].class);
    static final VarHandle KEYS = MethodHandles.arrayElementVarHandle(Object[].class);
    static final VarHandle WORDS = MethodHandles.arrayElementVarHandle(long[].class);
    static final VarHandle TABLE;

    static {
        try {
            TABLE = MethodHandles.lookup().findVarHandle(ConcurrentObjHashCore.class, "table", Slots.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    static final int EMPTY_HASH = 0;
    static final int VACANT_HASH = 1;
    static final int SEALED_EMPTY_HASH = 2;
    static final int SEALED_VACANT_HASH = 3;

    // Each value word packs the int value in bits 32..63, a 24-bit slot epoch in bits 8..31, and state flags in bits 0..7.
    static final long LIVE = 1L;
    static final long MOVING = 2L;
    static final long MOVED = 4L;
    static final long COPYING = MOVING | MOVED;
    static final long CLAIMING = 8L;
    static final long REMOVING = 16L;
    static final long KILLED = 32L;
    static final long EXHAUSTED = 64L;
    // A thread is running a mapping function for the key. Other writers wait, readers carry on
    static final long BUSY = 128L;
    static final long EPOCH_STEP = 1L << 8;
    static final long EPOCH_MASK = 0xFFFFFF00L;
    static final long STATE_MASK = 0xFFFFFFFFL;

    static final int SPREAD_CAPACITY = 128;
    static final int SPREAD_SHIFT = 3;
    static final int KEY_SPREAD_SHIFT = 4;

    static final int FILL_SAMPLE = 31;
    static final int FILL_SAMPLE_CAPACITY = 1 << 12;
    static final int MAX_CAPACITY = 1 << 30;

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

    private static final long RETRY_INSERT = Long.MIN_VALUE;

    volatile Slots table;

    final LongAdder size = new LongAdder();
    // Absent keys held by a mapping function, which take room in the table but are not entries yet
    final LongAdder reserved = new LongAdder();

    ConcurrentObjHashCore(int capacity) {
        table = new Slots(this, capacity);
    }

    public int size() {
        return (int) Math.clamp(size.sum(), 0, Integer.MAX_VALUE);
    }

    static long lookup(Slots t, Object key, int hash) {
        outer:
        for (;;) {
            int[] hashes = t.hashes;
            Object[] keys = t.keys;
            long[] words = t.words;
            int mask = t.mask;
            int shift = t.shift;
            int keyShift = t.keyShift;
            for (int i = (hash << 1) >>> t.home, n = 0;;) {
                int h = (int) HASHES.getAcquire(hashes, i << keyShift);
                if (h == EMPTY_HASH) {
                    return 0;
                }
                if (h == hash) {
                    int w = i << shift;
                    long v1 = (long) WORDS.getAcquire(words, w);
                    Object k = KEYS.getAcquire(keys, i << keyShift);
                    if ((v1 & (LIVE | COPYING | CLAIMING | REMOVING)) == LIVE) {
                        if (k == key || k != null && key.equals(k)) {
                            long v2 = (long) WORDS.getAcquire(words, w);
                            if (((v1 ^ v2) & STATE_MASK) == 0) {
                                return v2;
                            }
                            continue;
                        }
                    } else if ((v1 & REMOVING) != 0) {
                        continue;
                    } else if ((v1 & COPYING) != 0) {
                        moved(words, w);
                        t = t.next;
                        continue outer;
                    }
                } else if (h == SEALED_EMPTY_HASH) {
                    t = t.next;
                    continue outer;
                }
                if (++n > mask) {
                    if (t.next == null) {
                        return 0;
                    }
                    t = t.next;
                    continue outer;
                }
                i = (i + 1) & mask;
            }
        }
    }

    final boolean scan(ObjIntPredicate<? super K> action) {
        Slots t = table.settle();
        int[] hashes = t.hashes;
        Object[] keys = t.keys;
        long[] words = t.words;
        int shift = t.shift;
        int keyShift = t.keyShift;
        for (int i = 0, n = t.mask + 1; i < n; i++) {
            int w = i << shift;
            for (int spins = 0;;) {
                int h = (int) HASHES.getAcquire(hashes, i << keyShift);
                if (h >= 0) {
                    break;
                }
                long v1 = (long) WORDS.getAcquire(words, w);
                if ((v1 & REMOVING) != 0) {
                    Spin.backOff(spins++);
                    continue;
                }
                if ((v1 & COPYING) != 0) {
                    moved(words, w);
                    Object k = KEYS.getAcquire(keys, i << keyShift);
                    long v = k != null ? lookup(t.next, k, h) : 0;
                    if ((v & LIVE) != 0 && !action.test((K) k, (int) (v >>> 32))) {
                        return false;
                    }
                    break;
                }
                if ((v1 & LIVE) == 0) {
                    break;
                }
                Object k = KEYS.getAcquire(keys, i << keyShift);
                long v2 = (long) WORDS.getAcquire(words, w);
                if (((v1 ^ v2) & STATE_MASK) == 0) {
                    if (k != null && !action.test((K) k, (int) (v2 >>> 32))) {
                        return false;
                    }
                    break;
                }
            }
        }
        return true;
    }

    final int putValue(K key, int value) {
        int hash = Hashing.tag(key.hashCode());
        Slots t = table;
        int spins = 0;
        probe:
        for (;;) {
            int[] hashes = t.hashes;
            Object[] keys = t.keys;
            long[] words = t.words;
            int mask = t.mask;
            int shift = t.shift;
            int keyShift = t.keyShift;
            int home = (hash << 1) >>> t.home;
            int gap = -1;
            int target = -1;
            for (int i = home, n = 0;;) {
                int h = (int) HASHES.getAcquire(hashes, i << keyShift);
                if (h == EMPTY_HASH) {
                    target = i;
                    break;
                }
                if (h == hash) {
                    int w = i << shift;
                    long v = (long) WORDS.getAcquire(words, w);
                    Object k = KEYS.getAcquire(keys, i << keyShift);
                    if ((v & (LIVE | COPYING | CLAIMING | REMOVING | BUSY)) == LIVE) {
                        if (k == key || k != null && key.equals(k)) {
                            for (;;) {
                                long seen = (long) WORDS.compareAndExchange(words, w, v,
                                        ((long) value << 32) | (v & STATE_MASK));
                                if (seen == v) {
                                    return (int) (v >>> 32);
                                }
                                if (((seen ^ v) & STATE_MASK) != 0) {
                                    continue probe;
                                }
                                v = seen;
                            }
                        }
                    } else if ((v & (CLAIMING | REMOVING)) != 0) {
                        Spin.backOff(0);
                        continue;
                    } else if ((v & COPYING) != 0) {
                        moved(words, w);
                        t = t.advance();
                        continue probe;
                    } else if ((v & BUSY) != 0 && (k == key || k != null && key.equals(k))) {
                        Reservation.await(this, k, spins++);
                        continue;
                    }
                } else if (h == VACANT_HASH) {
                    gap = gap < 0 ? i : gap;
                } else if (h == SEALED_EMPTY_HASH || h == SEALED_VACANT_HASH) {
                    t = t.advance();
                    continue probe;
                }
                if (++n > mask) {
                    if (t.next != null) {
                        t = t.advance();
                        continue probe;
                    }
                    break;
                }
                i = (i + 1) & mask;
            }
            if (t.next != null) {
                t = t.advance();
                continue;
            }
            if (claimAndPublish(t, key, hash, value, LIVE, home, gap, target) >= 0) {
                return 0;
            }
            t = t.next != null ? t.advance() : table;
        }
    }

    final int removeValue(K key) {
        int hash = Hashing.tag(key.hashCode());
        Slots t = table;
        int spins = 0;
        probe:
        for (;;) {
            int[] hashes = t.hashes;
            Object[] keys = t.keys;
            long[] words = t.words;
            int mask = t.mask;
            int shift = t.shift;
            int keyShift = t.keyShift;
            for (int i = (hash << 1) >>> t.home, n = 0;;) {
                int h = (int) HASHES.getAcquire(hashes, i << keyShift);
                if (h == EMPTY_HASH) {
                    return 0;
                }
                if (h == hash) {
                    int w = i << shift;
                    long v = (long) WORDS.getAcquire(words, w);
                    Object k = KEYS.getAcquire(keys, i << keyShift);
                    if ((v & (LIVE | COPYING | CLAIMING | REMOVING | BUSY)) == LIVE) {
                        if (k == key || k != null && key.equals(k)) {
                            for (;;) {
                                long removing = (v & EPOCH_MASK) | REMOVING;
                                long seen = (long) WORDS.compareAndExchange(words, w, v, removing);
                                if (seen == v) {
                                    vacate(t, i, v);
                                    size.decrement();
                                    return (int) (v >>> 32);
                                }
                                if (((seen ^ v) & STATE_MASK) != 0) {
                                    continue probe;
                                }
                                v = seen;
                            }
                        }
                    } else if ((v & (CLAIMING | REMOVING)) != 0) {
                        Spin.backOff(0);
                        continue;
                    } else if ((v & COPYING) != 0) {
                        moved(words, w);
                        t = t.next;
                        continue probe;
                    } else if ((v & BUSY) != 0 && (k == key || k != null && key.equals(k))) {
                        Reservation.await(this, k, spins++);
                        continue;
                    }
                } else if (h == SEALED_EMPTY_HASH) {
                    t = t.next;
                    continue probe;
                }
                if (++n > mask) {
                    if (t.next == null) {
                        return 0;
                    }
                    t = t.next;
                    continue probe;
                }
                i = (i + 1) & mask;
            }
        }
    }

    final int addAndGetValue(K key, int delta) {
        int hash = Hashing.tag(key.hashCode());
        Slots t = table;
        int spins = 0;
        probe:
        for (;;) {
            int[] hashes = t.hashes;
            Object[] keys = t.keys;
            long[] words = t.words;
            int mask = t.mask;
            int shift = t.shift;
            int keyShift = t.keyShift;
            int home = (hash << 1) >>> t.home;
            int gap = -1;
            int target = -1;
            for (int i = home, n = 0;;) {
                int h = (int) HASHES.getAcquire(hashes, i << keyShift);
                if (h == EMPTY_HASH) {
                    target = i;
                    break;
                }
                if (h == hash) {
                    int w = i << shift;
                    long v = (long) WORDS.getAcquire(words, w);
                    Object k = KEYS.getAcquire(keys, i << keyShift);
                    if ((v & (LIVE | COPYING | CLAIMING | REMOVING | BUSY)) == LIVE) {
                        if (k == key || k != null && key.equals(k)) {
                            for (;;) {
                                int next = (int) (v >>> 32) + delta;
                                long seen = (long) WORDS.compareAndExchange(words, w, v,
                                        ((long) next << 32) | (v & STATE_MASK));
                                if (seen == v) {
                                    return next;
                                }
                                if (((seen ^ v) & STATE_MASK) != 0) {
                                    continue probe;
                                }
                                v = seen;
                            }
                        }
                    } else if ((v & (CLAIMING | REMOVING)) != 0) {
                        Spin.backOff(0);
                        continue;
                    } else if ((v & COPYING) != 0) {
                        moved(words, w);
                        t = t.advance();
                        continue probe;
                    } else if ((v & BUSY) != 0 && (k == key || k != null && key.equals(k))) {
                        Reservation.await(this, k, spins++);
                        continue;
                    }
                } else if (h == VACANT_HASH) {
                    gap = gap < 0 ? i : gap;
                } else if (h == SEALED_EMPTY_HASH || h == SEALED_VACANT_HASH) {
                    t = t.advance();
                    continue probe;
                }
                if (++n > mask) {
                    if (t.next != null) {
                        t = t.advance();
                        continue probe;
                    }
                    break;
                }
                i = (i + 1) & mask;
            }
            if (t.next != null) {
                t = t.advance();
                continue;
            }
            if (claimAndPublish(t, key, hash, delta, LIVE, home, gap, target) >= 0) {
                return delta;
            }
            t = t.next != null ? t.advance() : table;
        }
    }

    final int write(K key, int op, int x, Object fn) {
        if (op == PUT && fn == null) {
            return putValue(key, x);
        }
        if (op == REMOVE && fn == null) {
            return removeValue(key);
        }
        if (op == ADD_AND_GET) {
            return addAndGetValue(key, x);
        }
        int hash = Hashing.tag(key.hashCode());
        boolean inserts = op != REMOVE && op != REMOVE_IF && op != COMPUTE_IF_PRESENT;
        Slots t = table;
        int spins = 0;
        probe:
        for (;;) {
            int[] hashes = t.hashes;
            Object[] keys = t.keys;
            long[] words = t.words;
            int mask = t.mask;
            int shift = t.shift;
            int keyShift = t.keyShift;
            int home = (hash << 1) >>> t.home;
            int gap = -1;
            int target = -1;
            for (int i = home, n = 0;;) {
                int h = (int) HASHES.getAcquire(hashes, i << keyShift);
                if (h == EMPTY_HASH) {
                    target = i;
                    break;
                }
                if (h == hash) {
                    int w = i << shift;
                    long v = (long) WORDS.getAcquire(words, w);
                    Object k = KEYS.getAcquire(keys, i << keyShift);
                    if ((v & (CLAIMING | REMOVING)) != 0) {
                        Spin.backOff(0);
                        continue;
                    }
                    if ((v & COPYING) != 0) {
                        moved(words, w);
                        t = inserts ? t.advance() : t.next;
                        continue probe;
                    }
                    // A present key answers these without waiting
                    if ((v & BUSY) != 0
                            && ((v & LIVE) == 0 || op != PUT_IF_ABSENT && op != COMPUTE_IF_ABSENT)
                            && (k == key || k != null && key.equals(k))) {
                        Reservation.await(this, k, spins++);
                        continue;
                    }
                    if ((v & LIVE) != 0 && (k == key || k != null && key.equals(k))) {
                        long checked = (long) WORDS.getAcquire(words, w);
                        if (((v ^ checked) & STATE_MASK) != 0) {
                            continue;
                        }
                        v = checked;
                        for (;;) {
                            int current = (int) (v >>> 32);
                            if (calls(op, true)) {
                                long seen = (long) WORDS.compareAndExchange(words, w, v, v | BUSY);
                                if (seen == v) {
                                    return compute(t, i, key, k, hash, op, x, fn, true, current);
                                }
                                if (((seen ^ v) & STATE_MASK) != 0) {
                                    continue probe;
                                }
                                v = seen;
                                continue;
                            }
                            int result;
                            int next;
                            switch (op) {
                                case PUT -> {
                                    result = current;
                                    next = x;
                                }
                                case PUT_IF_ABSENT, COMPUTE_IF_ABSENT -> {
                                    return current;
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
                                default -> {
                                    if (op == REMOVE_IF && (current != x || fn == null && k != key)) {
                                        return 0;
                                    }
                                    long removing = (v & EPOCH_MASK) | REMOVING;
                                    long seen = (long) WORDS.compareAndExchange(words, w, v, removing);
                                    if (seen == v) {
                                        vacate(t, i, v);
                                        size.decrement();
                                        if (op == REMOVE && fn != null) {
                                            ((boolean[]) fn)[0] = true;
                                        }
                                        return op == REMOVE_IF ? 1 : current;
                                    }
                                    if (((seen ^ v) & STATE_MASK) != 0) {
                                        continue probe;
                                    }
                                    v = seen;
                                    continue;
                                }
                            }
                            long seen = (long) WORDS.compareAndExchange(words, w, v,
                                    ((long) next << 32) | (v & STATE_MASK));
                            if (seen == v) {
                                if (op == PUT && fn != null) {
                                    ((boolean[]) fn)[0] = true;
                                }
                                return result;
                            }
                            if (((seen ^ v) & STATE_MASK) != 0) {
                                continue probe;
                            }
                            v = seen;
                        }
                    }
                } else if (h == VACANT_HASH) {
                    gap = gap < 0 ? i : gap;
                } else if (h == SEALED_EMPTY_HASH) {
                    t = inserts ? t.advance() : t.next;
                    continue probe;
                } else if (h == SEALED_VACANT_HASH && inserts) {
                    t = t.advance();
                    continue probe;
                }
                if (++n > mask) {
                    if (t.next != null) {
                        t = inserts ? t.advance() : t.next;
                        continue probe;
                    }
                    break;
                }
                i = (i + 1) & mask;
            }
            if (!inserts) {
                return 0;
            }
            if (t.next != null) {
                t = t.advance();
                continue;
            }
            long inserted = insert(t, key, hash, op, x, fn, home, gap, target);
            if (inserted != RETRY_INSERT) {
                return (int) inserted;
            }
            t = t.next != null ? t.advance() : table;
        }
    }

    private long insert(Slots t, K key, int hash, int op, int x, Object fn, int home, int gap, int target) {
        int result;
        int next;
        switch (op) {
            case PUT, PUT_IF_ABSENT -> {
                result = 0;
                next = x;
            }
            case ADD_AND_GET -> result = next = x;
            case GET_AND_ADD -> {
                result = 0;
                next = x;
            }
            case SUM_AND_GET -> result = next = ((IntUnaryOperator) fn).applyAsInt(0);
            case GET_AND_SUM -> {
                result = 0;
                next = ((IntUnaryOperator) fn).applyAsInt(0);
            }
            case UPDATE_AND_GET, GET_AND_UPDATE, COMPUTE_IF_ABSENT -> {
                int slot = claimAndPublish(t, key, hash, 0, BUSY, home, gap, target);
                return slot < 0 ? RETRY_INSERT : compute(t, slot, key, key, hash, op, x, fn, false, 0) & 0xFFFFFFFFL;
            }
            case MERGE -> result = next = x;
            default -> {
                return 0;
            }
        }
        if (claimAndPublish(t, key, hash, next, LIVE, home, gap, target) >= 0) {
            if (op == PUT && fn != null) {
                ((boolean[]) fn)[0] = false;
            }
            return result & 0xFFFFFFFFL;
        }
        return RETRY_INSERT;
    }

    final K addOrGet(K key, int x) {
        int hash = Hashing.tag(key.hashCode());
        Slots t = table;
        probe:
        for (;;) {
            int[] hashes = t.hashes;
            Object[] keys = t.keys;
            long[] words = t.words;
            int mask = t.mask;
            int shift = t.shift;
            int keyShift = t.keyShift;
            int home = (hash << 1) >>> t.home;
            int gap = -1;
            int target = -1;
            for (int i = home, n = 0;;) {
                int h = (int) HASHES.getAcquire(hashes, i << keyShift);
                if (h == EMPTY_HASH) {
                    target = i;
                    break;
                }
                if (h == hash) {
                    int w = i << shift;
                    long v = (long) WORDS.getAcquire(words, w);
                    Object k = KEYS.getAcquire(keys, i << keyShift);
                    if ((v & (CLAIMING | REMOVING)) != 0) {
                        Spin.backOff(0);
                        continue;
                    }
                    if ((v & COPYING) != 0) {
                        moved(words, w);
                        t = t.advance();
                        continue probe;
                    }
                    if ((v & LIVE) != 0 && (k == key || k != null && key.equals(k))) {
                        long checked = (long) WORDS.getAcquire(words, w);
                        if (((v ^ checked) & STATE_MASK) == 0) {
                            return (K) k;
                        }
                        continue;
                    }
                } else if (h == VACANT_HASH) {
                    gap = gap < 0 ? i : gap;
                } else if (h == SEALED_EMPTY_HASH || h == SEALED_VACANT_HASH) {
                    t = t.advance();
                    continue probe;
                }
                if (++n > mask) {
                    if (t.next != null) {
                        t = t.advance();
                        continue probe;
                    }
                    break;
                }
                i = (i + 1) & mask;
            }
            if (t.next != null) {
                t = t.advance();
                continue;
            }
            if (claimAndPublish(t, key, hash, x, LIVE, home, gap, target) >= 0) {
                return key;
            }
            t = t.next != null ? t.advance() : table;
        }
    }

    private int claimAndPublish(Slots t, K key, int hash, int value, long flags, int home, int gap, int target) {
        int[] hashes = t.hashes;
        Object[] keys = t.keys;
        long[] words = t.words;
        int mask = t.mask;
        int shift = t.shift;
        int keyShift = t.keyShift;
        // A never-used home slot cannot have any entry with the same hash past it.
        if (gap < 0 && target == home) {
            int w = home << shift;
            if (!WORDS.compareAndSet(words, w, 0L, REMOVING)) {
                return -1;
            }
            KEYS.setRelease(keys, home << keyShift, key);
            HASHES.setRelease(hashes, home << keyShift, hash);
            WORDS.setRelease(words, w, ((long) value << 32) | EPOCH_STEP | flags);
            count(flags);
            t.used.increment();
            maybeGrow(t, hash);
            return home;
        }
        int claimSlot = gap >= 0 ? gap : target;
        if (claimSlot < 0) {
            t.advance();
            return -1;
        }
        boolean fresh = gap < 0;
        int cw = claimSlot << shift;
        long expected;
        if (fresh) {
            expected = 0L;
        } else {
            expected = (long) WORDS.getAcquire(words, cw);
            if ((expected & (LIVE | BUSY | COPYING | CLAIMING | REMOVING | KILLED | EXHAUSTED)) != 0
                    || (int) HASHES.getAcquire(hashes, claimSlot << keyShift) != VACANT_HASH) {
                return -1;
            }
        }
        long claimEpoch = expected & EPOCH_MASK;
        if (!WORDS.compareAndSet(words, cw, expected, claimEpoch | REMOVING)) {
            return -1;
        }
        if (fresh) {
            t.used.increment();
        }
        KEYS.setRelease(keys, claimSlot << keyShift, key);
        HASHES.setRelease(hashes, claimSlot << keyShift, hash);
        // Home claims hold REMOVING while scanning forward; displaced claims publish CLAIMING and resolve races by probe distance.
        boolean atHome = claimSlot == home;
        long claiming = claimEpoch | CLAIMING;
        boolean ok = true;
        if (atHome) {
            if (t.next != null) {
                ok = false;
            } else {
                int nextSlot = (home + 1) & mask;
                int first = (int) HASHES.getAcquire(hashes, nextSlot << keyShift);
                if (first != EMPTY_HASH) {
                    for (int i = nextSlot, n = 1;;) {
                        int h = i == nextSlot ? first : (int) HASHES.getAcquire(hashes, i << keyShift);
                        if (h == EMPTY_HASH) {
                            break;
                        }
                        if (h == SEALED_EMPTY_HASH || h == SEALED_VACANT_HASH) {
                            ok = false;
                            break;
                        }
                        if (h == hash) {
                            int w = i << shift;
                            long ov = (long) WORDS.getAcquire(words, w);
                            if ((ov & COPYING) != 0) {
                                ok = false;
                                break;
                            }
                            if ((ov & REMOVING) != 0) {
                                continue;
                            }
                            Object k = KEYS.getAcquire(keys, i << keyShift);
                            if (((ov ^ (long) WORDS.getAcquire(words, w)) & STATE_MASK) != 0) {
                                continue;
                            }
                            if (k == key || k != null && key.equals(k)) {
                                if ((ov & CLAIMING) != 0) {
                                    if (!WORDS.compareAndSet(words, w, ov, (ov & EPOCH_MASK) | KILLED)) {
                                        continue;
                                    }
                                } else if ((ov & (LIVE | BUSY)) != 0) {
                                    ok = false;
                                    break;
                                }
                            }
                        }
                        if (++n > mask) {
                            break;
                        }
                        i = (i + 1) & mask;
                    }
                }
            }
        } else {
            WORDS.setVolatile(words, cw, claiming);
            if (t.next != null) {
                ok = false;
            } else {
                int selfDist = (claimSlot - home) & mask;
                for (int i = home, n = 0;;) {
                    if (i != claimSlot) {
                        int h = (int) HASHES.getAcquire(hashes, i << keyShift);
                        if (h == EMPTY_HASH) {
                            break;
                        }
                        if (h == SEALED_EMPTY_HASH || h == SEALED_VACANT_HASH) {
                            ok = false;
                            break;
                        }
                        if (h == VACANT_HASH && n < selfDist) {
                            if (((long) WORDS.getAcquire(words, i << shift) & REMOVING) != 0) {
                                continue;
                            }
                        } else if (h == hash) {
                            int w = i << shift;
                            long ov = (long) WORDS.getAcquire(words, w);
                            if ((ov & COPYING) != 0) {
                                ok = false;
                                break;
                            }
                            if ((ov & REMOVING) != 0) {
                                continue;
                            }
                            Object k = KEYS.getAcquire(keys, i << keyShift);
                            if (((ov ^ (long) WORDS.getAcquire(words, w)) & STATE_MASK) != 0) {
                                continue;
                            }
                            if (k == key || k != null && key.equals(k)) {
                                if ((ov & CLAIMING) != 0) {
                                    int otherDist = (i - home) & mask;
                                    if (otherDist < selfDist) {
                                        ok = false;
                                        break;
                                    }
                                    if (!WORDS.compareAndSet(words, w, ov, (ov & EPOCH_MASK) | KILLED)) {
                                        continue;
                                    }
                                } else if ((ov & (LIVE | BUSY)) != 0) {
                                    ok = false;
                                    break;
                                }
                            }
                        }
                    }
                    if (++n > mask) {
                        break;
                    }
                    i = (i + 1) & mask;
                }
            }
        }
        long commitEpoch = (claimEpoch + EPOCH_STEP) & EPOCH_MASK;
        boolean exhausted = commitEpoch == 0;
        if (ok && !exhausted) {
            long liveWord = ((long) value << 32) | commitEpoch | flags;
            if (atHome) {
                WORDS.setRelease(words, cw, liveWord);
                count(flags);
                if (fresh) {
                    maybeGrow(t, hash);
                }
                return claimSlot;
            }
            if (WORDS.compareAndSet(words, cw, claiming, liveWord)) {
                count(flags);
                if (fresh) {
                    maybeGrow(t, hash);
                }
                return claimSlot;
            }
        }
        if (!atHome) {
            WORDS.compareAndSet(words, cw, claiming, claimEpoch | KILLED);
        }
        KEYS.setRelease(keys, claimSlot << keyShift, null);
        HASHES.setRelease(hashes, claimSlot << keyShift, VACANT_HASH);
        WORDS.setRelease(words, cw, exhausted ? EXHAUSTED : commitEpoch);
        if (exhausted) {
            t.grow();
        }
        return -1;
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

    private void count(long flags) {
        (flags == LIVE ? size : reserved).increment();
    }

    // Runs the function with the key held, so it runs once while other writers of the key wait
    private int compute(Slots t, int i, K key, Object stored, int hash, int op, int x, Object fn, boolean present,
            int current) {
        boolean computed = false;
        int next = current;
        Reservation reservation = Reservation.hold(this, stored);
        try {
            next = switch (op) {
                case COMPUTE_IF_ABSENT -> ((ToIntFunction<? super K>) fn).applyAsInt(key);
                case COMPUTE_IF_PRESENT -> ((ObjIntToIntFunction<? super K>) fn).applyAsInt(key, current);
                case MERGE -> ((IntBinaryOperator) fn).applyAsInt(current, x);
                default -> ((IntUnaryOperator) fn).applyAsInt(current);
            };
            computed = true;
            return op == GET_AND_UPDATE ? current : next;
        } finally {
            reservation.release();
            settle(t, i, stored, hash, present || computed, next);
            if (!present) {
                reserved.decrement();
                if (computed) {
                    size.increment();
                }
            }
        }
    }

    // Ends this thread's hold, keeping the key with value or dropping it. A resize may have carried the hold on
    private void settle(Slots t, int i, Object stored, int hash, boolean keep, int value) {
        for (;;) {
            long[] words = t.words;
            int w = i << t.shift;
            long v = (long) WORDS.getAcquire(words, w);
            if ((v & COPYING) != 0) {
                moved(words, w);
                t = t.next;
                i = held(t, stored, hash);
            } else if (keep) {
                if (WORDS.compareAndSet(words, w, v, (long) value << 32 | v & STATE_MASK & ~BUSY | LIVE)) {
                    return;
                }
            } else if (WORDS.compareAndSet(words, w, v, v & EPOCH_MASK | REMOVING)) {
                vacate(t, i, v);
                return;
            }
        }
    }

    // The slot a resize copied this thread's hold to. A slot copied further on has given up BUSY for MOVED
    private static int held(Slots t, Object stored, int hash) {
        for (int i = (hash << 1) >>> t.home;; i = (i + 1) & t.mask) {
            if (KEYS.getAcquire(t.keys, i << t.keyShift) == stored
                    && ((long) WORDS.getAcquire(t.words, i << t.shift) & (BUSY | MOVED)) != 0) {
                return i;
            }
        }
    }

    // Empties a slot this thread has marked REMOVING
    private static void vacate(Slots t, int i, long v) {
        KEYS.setRelease(t.keys, i << t.keyShift, null);
        HASHES.setRelease(t.hashes, i << t.keyShift, VACANT_HASH);
        long nextEpoch = ((v & EPOCH_MASK) + EPOCH_STEP) & EPOCH_MASK;
        if (nextEpoch == 0) {
            WORDS.setRelease(t.words, i << t.shift, EXHAUSTED);
            t.grow();
        } else {
            WORDS.setRelease(t.words, i << t.shift, nextEpoch);
        }
    }

    private void maybeGrow(Slots t, int hash) {
        int mask = t.mask;
        if (t != table || (mask >= FILL_SAMPLE_CAPACITY && (hash & FILL_SAMPLE) != 0)) {
            return;
        }
        long used = t.used.sum();
        if (used > t.fill) {
            t.grow();
            return;
        }
        if (mask >= Linear.SPARSE_CAPACITY) {
            long live = Math.max(0L, size.sum() + reserved.sum());
            long limit = Math.max((long) (mask + 1) >>> 2, live * 3);
            if (used > limit) {
                t.grow();
            }
        }
    }

    static void moved(long[] words, int w) {
        for (int spins = 0; (((long) WORDS.getAcquire(words, w)) & MOVING) != 0; spins++) {
            Spin.backOff(spins);
        }
    }

    static boolean copySlot(Slots t, int i) {
        int[] hashes = t.hashes;
        Object[] keys = t.keys;
        long[] words = t.words;
        int w = i << t.shift;
        int keyShift = t.keyShift;
        for (int spins = 0;;) {
            long v = (long) WORDS.getAcquire(words, w);
            if ((v & MOVED) != 0) {
                return false;
            }
            if ((v & MOVING) != 0) {
                moved(words, w);
                return false;
            }
            if ((v & (REMOVING | KILLED)) != 0) {
                Spin.backOff(spins++);
                continue;
            }
            if ((v & CLAIMING) != 0) {
                int h = (int) HASHES.getAcquire(hashes, i << keyShift);
                if (h == EMPTY_HASH || h == VACANT_HASH || ((h << 1) >>> t.home) == i) {
                    Spin.backOff(spins++);
                    continue;
                }
                WORDS.compareAndSet(words, w, v, (v & EPOCH_MASK) | KILLED);
                continue;
            }
            if ((v & (LIVE | BUSY)) == 0) {
                if (WORDS.compareAndSet(words, w, v, (v & EPOCH_MASK) | MOVED)) {
                    HASHES.setRelease(hashes, i << keyShift, v == 0L ? SEALED_EMPTY_HASH : SEALED_VACANT_HASH);
                    return true;
                }
                continue;
            }
            if (WORDS.compareAndSet(words, w, v, v | MOVING)) {
                int h = (int) HASHES.getAcquire(hashes, i << keyShift);
                Object k = KEYS.getAcquire(keys, i << keyShift);
                copyIn(t.next, k, h, (int) (v >>> 32), v & (LIVE | BUSY));
                WORDS.setRelease(words, w, (v & EPOCH_MASK) | MOVED);
                return true;
            }
        }
    }

    static void copyIn(Slots t, Object key, int hash, int value, long flags) {
        int[] hashes = t.hashes;
        Object[] keys = t.keys;
        long[] words = t.words;
        int mask = t.mask;
        int shift = t.shift;
        int keyShift = t.keyShift;
        for (int i = (hash << 1) >>> t.home;; i = (i + 1) & mask) {
            int w = i << shift;
            if ((long) WORDS.getAcquire(words, w) == 0L && WORDS.compareAndSet(words, w, 0L, REMOVING)) {
                KEYS.setRelease(keys, i << keyShift, key);
                HASHES.setRelease(hashes, i << keyShift, hash);
                WORDS.setRelease(words, w, ((long) value << 32) | EPOCH_STEP | flags);
                t.used.increment();
                return;
            }
            // Wait until the occupying copier publishes its hash so readers never see EMPTY_HASH ahead of a later slot.
            while ((int) HASHES.getAcquire(hashes, i << keyShift) == EMPTY_HASH) {
                Spin.backOff(0);
            }
        }
    }

    static final class Slots extends Generation<Slots> {

        /**
         * Small tables space the slots of each array 64 bytes apart, so threads that change neighbouring slots do not
         * share a cache line.
         */
        final int[] hashes;
        final Object[] keys;
        final long[] words;
        final int shift;
        final int keyShift;
        final int home;
        final ConcurrentObjHashCore<?> owner;

        Slots(ConcurrentObjHashCore<?> owner, int capacity) {
            super(capacity, true);
            this.owner = owner;
            shift = capacity <= SPREAD_CAPACITY ? SPREAD_SHIFT : 0;
            home = Integer.numberOfLeadingZeros(capacity) + 1;
            keyShift = capacity <= SPREAD_CAPACITY ? KEY_SPREAD_SHIFT : 0;
            hashes = new int[capacity << keyShift];
            keys = new Object[capacity << keyShift];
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
