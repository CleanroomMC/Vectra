/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.objs;

import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.internal.Generation;
import com.cleanroommc.vectra.internal.Spin;

import java.lang.invoke.VarHandle;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.AtomicLongArray;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.concurrent.atomic.LongAdder;

/**
 * Equal hashes share a version. A writer probes past vacant slots and checks that version before committing,
 * so two racing inserts cannot claim different gaps for the same key. User functions run outside the commit.
 */
abstract class ConcurrentObjStore implements Concurrent {

    static final int MAX_CAPACITY = 1 << 30;
    private static final int SPREAD_CAPACITY = 128;
    private static final int SPREAD_SHIFT = 3;
    private static final int KEY_SPREAD_SHIFT = 4;
    private static final int FULL = Integer.MIN_VALUE;

    final LongAdder size = new LongAdder();
    // Absent keys held by a mapping function, which take room in the table but are not entries yet
    final LongAdder reserved = new LongAdder();

    volatile Slots table;

    ConcurrentObjStore(int capacity, boolean objects) {
        table = new Slots(this, capacity, objects);
    }

    public int size() {
        return (int) Math.clamp(size.sum(), 0, Integer.MAX_VALUE);
    }

    // Takes the key's place while a mapping function runs on it. Writers of the key wait, readers see what was there
    record Pending(Object key, boolean present, Thread holder) {

        boolean matches(Object other) {
            return other == key || other.equals(key);
        }

    }

    static final class Slots extends Generation<Slots> {

        /**
         * Small tables space the slots of each array, and the versions, 64 bytes apart, so threads that change
         * neighbouring slots do not share a cache line.
         */
        final AtomicReferenceArray<Object> keys;
        final Object[] objects;
        final long[] words;
        final AtomicIntegerArray hashes;
        final int shift;
        final int keyShift;
        private final AtomicLongArray versions;
        private final ConcurrentObjStore owner;

        private AtomicIntegerArray chunks;

        Slots(ConcurrentObjStore owner, int capacity, boolean objects) {
            super(capacity, true);
            this.owner = owner;
            shift = capacity <= SPREAD_CAPACITY ? SPREAD_SHIFT : 0;
            keyShift = capacity <= SPREAD_CAPACITY ? KEY_SPREAD_SHIFT : 0;
            keys = new AtomicReferenceArray<>(capacity << keyShift);
            hashes = new AtomicIntegerArray(capacity << keyShift);
            this.objects = objects ? new Object[capacity] : null;
            words = objects ? null : new long[capacity << shift];
            versions = new AtomicLongArray(Math.min(capacity >>> 1, 4096) << shift);
        }

        @Override
        protected Slots current() {
            return owner.table;
        }

        @Override
        protected synchronized void promote() {
            if (current() == this) {
                owner.table = next;
            }
        }

        @Override
        protected Slots create(int capacity) {
            chunks = new AtomicIntegerArray(mask / CHUNK + 1);
            return new Slots(owner, capacity, objects != null);
        }

        @Override
        protected int copyRange(int start, int end) {
            int chunk = start / CHUNK;
            if (!chunks.compareAndSet(chunk, 0, 1)) {
                for (int spins = 0; chunks.get(chunk) != 2; spins++) {
                    Spin.backOff(spins);
                }
                return 0;
            }
            Slots target = next;
            int count = 0;
            for (int i = start; i < end; i++) {
                int hash = hashes.get(i << keyShift);
                if (hash == 0) {
                    continue;
                }

                // New commits see next after claiming a hash. Drain any earlier writer before reading the slot.
                stamp(hash);
                Object key = keys.getAcquire(i << keyShift);
                if (key == null) {
                    continue;
                }
                int j = hash & target.mask;
                while (!target.hashes.compareAndSet(j << target.keyShift, 0, hash)) {
                    j = (j + 1) & target.mask;
                }
                target.keys.setPlain(j << target.keyShift, key);
                if (objects == null) {
                    target.words[j << target.shift] = words[i << shift];
                } else {
                    target.objects[j] = objects[i];
                }
                count++;
            }
            target.used.add(count);
            chunks.set(chunk, 2);
            return end - start;
        }

        @Override
        protected long live() {
            return owner.size.sum() + owner.reserved.sum();
        }

        @Override
        protected int maxCapacity() {
            return MAX_CAPACITY;
        }

        long stamp(int hash) {
            int stripe = stripe(hash);
            for (int spins = 0;; spins++) {
                long stamp = versions.get(stripe);
                if ((stamp & 1) == 0) {
                    return stamp;
                }
                Spin.backOff(spins);
            }
        }

        boolean valid(int hash, long stamp) {
            VarHandle.loadLoadFence();
            return versions.get(stripe(hash)) == stamp;
        }

        // An absent key returns the complement of its insertion slot, or FULL if the table must grow.
        int find(Object key, int hash) {
            int gap = FULL;
            for (int i = hash & mask, n = 0; n <= mask; n++,i = (i + 1) & mask) {
                int h = hashes.getAcquire(i << keyShift);
                if (h == 0) {
                    return gap == FULL ? ~i : gap;
                }
                if (h == hash) {
                    Object k = keys.getAcquire(i << keyShift);
                    if (k == null) {
                        if (gap == FULL) {
                            gap = ~i;
                        }
                    } else if (k == key || (k instanceof Pending held ? held.matches(key) : key.equals(k))) {
                        return i;
                    }
                }
            }
            return gap;
        }

        // Like find, for readers, to which a held absent key is still absent
        int lookup(Object key, int hash) {
            int i = find(key, hash);
            return i >= 0 && keys.getAcquire(i << keyShift) instanceof Pending held && !held.present() ? ~i : i;
        }

        boolean commit(int hash, long stamp, int slot, Object key, long word, Object value) {
            if (slot == FULL) {
                advance();
                return false;
            }
            int i = slot < 0 ? ~slot : slot;
            int stripe = stripe(hash);
            if (!versions.compareAndSet(stripe, stamp, stamp + 1)) {
                return false;
            }
            boolean fresh = slot < 0 && hashes.get(i << keyShift) == 0 && hashes.compareAndSet(i << keyShift, 0, hash);
            if (next != null || slot < 0 && !fresh && hashes.get(i << keyShift) != hash) {
                versions.setRelease(stripe, stamp + 2);
                if (next != null) {
                    advance();
                }
                return false;
            }
            if (slot < 0 || key == null || key instanceof Pending) {
                keys.setRelease(i << keyShift, key);
            }
            if (objects == null) {
                words[i << shift] = key == null ? 0 : word;
            } else {
                objects[i] = value;
            }
            versions.setRelease(stripe, stamp + 2);
            if (slot < 0) {
                (key instanceof Pending ? owner.reserved : owner.size).increment();
                if (fresh) {
                    used.increment();
                    if ((mask < 4096 || (hash & (31 << 24)) == 0) && used.sum() > fill) {
                        grow();
                    }
                }
            } else if (key == null) {
                owner.size.decrement();
            }
            return true;
        }

        // Puts an entry in place of this thread's hold, or nothing when key is null
        boolean settle(int hash, long stamp, int slot, Object key, long word) {
            int stripe = stripe(hash);
            if (!versions.compareAndSet(stripe, stamp, stamp + 1)) {
                return false;
            }
            if (next != null) {
                versions.setRelease(stripe, stamp + 2);
                advance();
                return false;
            }
            keys.setRelease(slot << keyShift, key);
            words[slot << shift] = word;
            versions.setRelease(stripe, stamp + 2);
            return true;
        }

        private int stripe(int hash) {
            return (hash << shift) & (versions.length() - 1);
        }

    }

}
