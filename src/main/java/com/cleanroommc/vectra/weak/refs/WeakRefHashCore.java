/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.weak.refs;

import com.cleanroommc.vectra.api.trait.Expungeable;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.WeakKey;

import java.lang.ref.ReferenceQueue;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Open-addressing table of weak keys compared by identity, shared by {@link WeakRef2IntHashMap} and
 * {@link WeakRefHashSet}. The set leaves {@link #values} {@code null}.
 */
@SuppressWarnings("unchecked")
abstract sealed class WeakRefHashCore<K> implements Trimmable, Expungeable permits WeakRef2IntHashMap, WeakRefHashSet {

    final ReferenceQueue<Object> queue = new ReferenceQueue<>();

    Object[] keys;
    int[] hashes;
    int[] values;
    int size;

    /**
     * Allocates {@code capacity} slots, or defers allocation to the first insertion if it is {@code 0}.
     */
    WeakRefHashCore(int capacity, boolean hasValues) {
        if (hasValues) {
            values = SharedArrays.INTS_1;
        }
        if (capacity > 0) {
            allocate(capacity);
        } else {
            keys = SharedArrays.OBJS_1;
            hashes = SharedArrays.INTS_1;
        }
    }

    static int hash(Object key) {
        return Hashing.tag(System.identityHashCode(Objects.requireNonNull(key)));
    }

    static boolean matches(Object slot, Object key) {
        return ((WeakKey) slot).refersTo(key);
    }

    /**
     * Returns the number of entries, after dropping the entries whose keys were cleared. Keys the garbage collector
     * clears later may still be counted.
     */
    public int size() {
        expunge();
        return size;
    }

    public void clear() {
        if (size != 0) {
            Arrays.fill(keys, null);
            Arrays.fill(hashes, 0);
            size = 0;
        }
    }

    @Override
    public void trimToSize() {
        expunge();
        int capacity = Linear.weakCapacityFor(size);
        if (capacity < keys.length) {
            rehash(capacity);
        }
    }

    /**
     * Drops the entry of every key the garbage collector cleared. A reference whose entry was already removed or
     * dropped by a rehash finds no slot.
     */
    @Override
    public void expunge() {
        for (Object ref; (ref = queue.poll()) != null;) {
            Object[] keys = this.keys;
            int mask = keys.length - 1;
            for (int i = ((WeakKey) ref).hash & mask;; i = (i + 1) & mask) {
                Object k = keys[i];
                if (k == ref) {
                    eraseAt(i);
                    break;
                }
                if (k == null) {
                    break;
                }
            }
        }
    }

    final void allocate(int capacity) {
        keys = new Object[capacity];
        hashes = new int[capacity];
        if (values != null) {
            values = new int[capacity];
        }
    }

    final int find(Object key, int hash) {
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == 0) {
                return -1;
            }
            if (h == hash && matches(keys[i], key)) {
                return i;
            }
        }
    }

    final int locate(K key, int hash) {
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == 0) {
                return ~i;
            }
            if (h == hash && matches(keys[i], key)) {
                return i;
            }
        }
    }

    final void insert(int slot, int hash, K key, int value) {
        if (keys == SharedArrays.OBJS_1) {
            allocate(Linear.LOW_LOAD_DEFAULT_CAPACITY);
            slot = ~locate(key, hash);
        }
        keys[slot] = new WeakKey(key, hash, queue);
        hashes[slot] = hash;
        if (values != null) {
            values[slot] = value;
        }
        if (++size > Linear.weakMaxFill(keys.length)) {
            rehash(Linear.lowLoadGrowCapacity(keys.length));
        }
    }

    /**
     * Copies the live entries into a table of {@code capacity} slots and drops the cleared ones.
     */
    final void rehash(int capacity) {
        Object[] oldKeys = keys;
        int[] oldHashes = hashes;
        int[] oldValues = values;
        allocate(capacity);
        Object[] keys = this.keys;
        int mask = capacity - 1;
        for (int j = 0; j < oldKeys.length; j++) {
            Object k = oldKeys[j];
            if (k == null) {
                continue;
            }
            if (((WeakKey) k).get() == null) {
                size--;
                continue;
            }
            int i = oldHashes[j] & mask;
            while (keys[i] != null) {
                i = (i + 1) & mask;
            }
            keys[i] = k;
            hashes[i] = oldHashes[j];
            if (oldValues != null) {
                values[i] = oldValues[j];
            }
        }
    }

    final void eraseAt(int slot) {
        size--;
        shift(slot, null);
    }

    /**
     * Closes the gap at {@code pos} by moving later entries of the same cluster back. Entries that wrap from the
     * start of the table to its end are reported to {@code wrapped} when it is not {@code null}.
     */
    final void shift(int pos, Walker wrapped) {
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int[] values = this.values;
        int mask = keys.length - 1;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            Object k;
            for (;;) {
                if ((k = keys[pos]) == null) {
                    keys[last] = null;
                    hashes[last] = 0;
                    return;
                }
                if (Linear.canShift(last, pos, hashes[pos] & mask)) {
                    break;
                }
                pos = (pos + 1) & mask;
            }
            if (wrapped != null && pos < last) {
                wrapped.addWrapped(k);
            }
            keys[last] = k;
            hashes[last] = hashes[pos];
            if (values != null) {
                values[last] = values[pos];
            }
        }
    }

    /**
     * Walks slots downward. Backward shift only moves entries toward slots this order has already visited, except
     * for entries that wrap from the start of the table to its end. Removal collects those so they are visited last,
     * by key.
     *
     * <p>{@code hasNext} holds the next key strongly until {@code next} takes it, so the collector cannot clear it in
     * between. A removal in between may move that entry into the wrapped ones, so {@code next} scans again.
     */
    abstract class Walker {

        static final int NONE = -1;
        static final int WRAPPED = -2;

        int current = NONE;
        K currentKey;

        private int pos = keys.length;
        private K pinned;
        private int pinnedSlot = NONE;
        private Object[] wrapped;
        private int wrappedCount;

        public final boolean hasNext() {
            if (pinned != null || wrappedCount != 0) {
                return true;
            }
            Object[] keys = WeakRefHashCore.this.keys;
            for (int i = pos - 1; i >= 0; i--) {
                Object k = keys[i];
                if (k != null && (pinned = (K) ((WeakKey) k).get()) != null) {
                    pinnedSlot = i;
                    return true;
                }
            }
            return false;
        }

        public final K key() {
            if (current == NONE) {
                throw new IllegalStateException();
            }
            return currentKey;
        }

        public final void remove() {
            switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> eraseAt(find(currentKey, hash(currentKey)));
                default -> {
                    size--;
                    shift(current, this);
                }
            }
            current = NONE;
            currentKey = null;
            pinnedSlot = NONE;
        }

        final void step() {
            if (pinnedSlot >= 0) {
                current = pos = pinnedSlot;
                currentKey = pinned;
            } else {
                take();
            }
            pinned = null;
            pinnedSlot = NONE;
        }

        final void addWrapped(Object key) {
            Object k = ((WeakKey) key).get();
            if (k == null) {
                return;
            }
            if (wrapped == null) {
                wrapped = new Object[2];
            } else if (wrappedCount == wrapped.length) {
                wrapped = Arrays.copyOf(wrapped, wrappedCount << 1);
            }
            wrapped[wrappedCount++] = k;
        }

        private void take() {
            Object[] keys = WeakRefHashCore.this.keys;
            while (--pos >= 0) {
                Object k = keys[pos];
                if (k != null && (k = ((WeakKey) k).get()) != null) {
                    current = pos;
                    currentKey = (K) k;
                    return;
                }
            }
            if (wrappedCount == 0) {
                throw new NoSuchElementException();
            }
            current = WRAPPED;
            currentKey = (K) wrapped[--wrappedCount];
            wrapped[wrappedCount] = null;
        }

    }

}
