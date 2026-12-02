/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.objs;

import com.cleanroommc.vectra.api.function.ObjLongPredicate;
import com.cleanroommc.vectra.api.function.ObjLongToLongFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2LongCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;
import com.cleanroommc.vectra.api.map.objs.Obj2LongOrderedMap;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.objs.Obj2LongMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalLong;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Consumer;
import java.util.function.LongBinaryOperator;
import java.util.function.LongConsumer;
import java.util.function.LongUnaryOperator;
import java.util.function.ObjLongConsumer;
import java.util.function.ToLongFunction;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * {@link Obj2LongHashMap} that keeps insertion order, like {@link java.util.LinkedHashMap}. An array lists the slots in
 * insertion order and each slot records its place in it, so cursors, streams and {@code forEach} walk that array
 * instead of chasing links.
 * Putting a present key keeps its position.
 *
 * <p>{@link #moveToFirst} and {@link #moveToLast} reorder an entry, which is enough to run an LRU cache.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <K> the key type
 */
@SuppressWarnings("unchecked")
public final class Obj2LongLinkedMap<K> implements Obj2LongOrderedMap<K>, Trimmable {

    private Object[] keys;
    private int[] hashes;
    private long[] values;

    // Index of each slot's entry in order
    private int[] ranks;

    // Slots in encounter order from head to tail, exclusive, with -1 where an entry left. Both ends hold an entry.
    private int[] order;
    private int head;
    private int tail;
    private int size;

    /**
     * Creates an empty map.
     */
    public Obj2LongLinkedMap() {
        allocate(Linear.LOW_LOAD_DEFAULT_CAPACITY);
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before it resizes.
     *
     * <p>An {@code expectedSize} of 0 defers allocation to the first insertion.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Obj2LongLinkedMap(int expectedSize) {
        int capacity = Linear.lowLoadCapacityFor(expectedSize);
        if (expectedSize > 0) {
            allocate(capacity);
        } else {
            keys = SharedArrays.OBJS_1;
            hashes = SharedArrays.INTS_1;
            values = SharedArrays.LONGS_1;
            ranks = SharedArrays.INTS_1;
            order = SharedArrays.INTS_1;
        }
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Obj2LongLinkedMap(Obj2LongMap<? extends K> map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public long get(K key) {
        int slot = find(key, Hashing.tag(key.hashCode()));
        return slot < 0 ? 0 : values[slot];
    }

    @Override
    public long getOrDefault(K key, long fallback) {
        int slot = find(key, Hashing.tag(key.hashCode()));
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalLong getOptional(K key) {
        int slot = find(key, Hashing.tag(key.hashCode()));
        return slot < 0 ? OptionalLong.empty() : OptionalLong.of(values[slot]);
    }

    @Override
    public boolean containsKey(K key) {
        return find(key, Hashing.tag(key.hashCode())) >= 0;
    }

    @Override
    public boolean containsValue(long value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public long put(K key, long value) {
        int hash = Hashing.tag(key.hashCode());
        int slot = locate(key, hash);
        if (slot >= 0) {
            long old = values[slot];
            values[slot] = value;
            return old;
        }
        insert(~slot, hash, key, value);
        return 0;
    }

    @Override
    public long putIfAbsent(K key, long value) {
        int hash = Hashing.tag(key.hashCode());
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot];
        }
        insert(~slot, hash, key, value);
        return 0;
    }

    @Override
    public long remove(K key) {
        int slot = find(key, Hashing.tag(key.hashCode()));
        if (slot < 0) {
            return 0;
        }
        long old = values[slot];
        eraseAt(slot);
        return old;
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(keys, null);
            Arrays.fill(hashes, 0);
            size = 0;
            head = 0;
            tail = 0;
        }
    }

    @Override
    public void trimToSize() {
        int capacity = Linear.lowLoadCapacityFor(size);
        if (capacity < keys.length) {
            rehash(capacity);
        }
    }

    @Override
    public long addAndGet(K key, long delta) {
        int hash = Hashing.tag(key.hashCode());
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot] += delta;
        }
        insert(~slot, hash, key, delta);
        return delta;
    }

    @Override
    public long getAndAdd(K key, long delta) {
        int hash = Hashing.tag(key.hashCode());
        int slot = locate(key, hash);
        if (slot >= 0) {
            long old = values[slot];
            values[slot] = old + delta;
            return old;
        }
        insert(~slot, hash, key, delta);
        return 0;
    }

    @Override
    public long updateAndGet(K key, LongUnaryOperator update) {
        int hash = Hashing.tag(key.hashCode());
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot] = update.applyAsLong(values[slot]);
        }
        long value = update.applyAsLong(0);
        insert(~slot, hash, key, value);
        return value;
    }

    @Override
    public long getAndUpdate(K key, LongUnaryOperator update) {
        int hash = Hashing.tag(key.hashCode());
        int slot = locate(key, hash);
        if (slot >= 0) {
            long old = values[slot];
            values[slot] = update.applyAsLong(old);
            return old;
        }
        insert(~slot, hash, key, update.applyAsLong(0));
        return 0;
    }

    @Override
    public long computeIfAbsent(K key, ToLongFunction<? super K> mapping) {
        int hash = Hashing.tag(key.hashCode());
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot];
        }
        long value = mapping.applyAsLong(key);
        insert(~slot, hash, key, value);
        return value;
    }

    @Override
    public long computeIfPresent(K key, ObjLongToLongFunction<? super K> remapping) {
        int slot = find(key, Hashing.tag(key.hashCode()));
        if (slot < 0) {
            return 0;
        }
        return values[slot] = remapping.applyAsLong(key, values[slot]);
    }

    @Override
    public long merge(K key, long value, LongBinaryOperator remapping) {
        int hash = Hashing.tag(key.hashCode());
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot] = remapping.applyAsLong(values[slot], value);
        }
        insert(~slot, hash, key, value);
        return value;
    }

    @Override
    public void forEach(ObjLongConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean removeIf(ObjLongPredicate<? super K> filter) {
        int before = size;
        for (Obj2LongCursor<K> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<K, Long> asMap() {
        return new Obj2LongMapView<>(this);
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

    @Override
    public boolean forEachWhile(ObjLongPredicate<? super K> action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(ObjLongPredicate<? super K> action, boolean descending) {
        int[] order = this.order;
        if (descending) {
            for (int r = tail - 1; r >= head; r--) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                if (!action.test((K) keys[i], values[i])) {
                    return false;
                }
            }
        } else {
            for (int r = head; r < tail; r++) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                if (!action.test((K) keys[i], values[i])) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public Stream<K> keyStream() {
        return keyStream(false);
    }

    private Stream<K> keyStream(boolean descending) {
        return StreamSupport.stream(new Spliterators.AbstractSpliterator<K>(size,
                        Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.SIZED) {

                    private int rank = descending ? tail - 1 : head;

                    @Override
                    public boolean tryAdvance(Consumer<? super K> action) {
                        if (rank < head || rank >= tail) {
                            return false;
                        }
                        int i = order[rank];
                        rank = step(rank, descending);
                        action.accept((K) keys[i]);
                        return true;
                    }

                },
                false);
    }

    @Override
    public LongStream valueStream() {
        return valueStream(false);
    }

    private LongStream valueStream(boolean descending) {
        return StreamSupport.longStream(new Spliterators.AbstractLongSpliterator(size,
                        Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.SIZED) {

                    private int rank = descending ? tail - 1 : head;

                    @Override
                    public boolean tryAdvance(LongConsumer action) {
                        if (rank < head || rank >= tail) {
                            return false;
                        }
                        int i = order[rank];
                        rank = step(rank, descending);
                        action.accept(values[i]);
                        return true;
                    }

                },
                false);
    }

    @Override
    public Obj2LongCursor<K> cursor() {
        return new Cursor(false);
    }

    @Override
    public K firstKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return (K) keys[order[head]];
    }

    @Override
    public K lastKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return (K) keys[order[tail - 1]];
    }

    /**
     * Moves {@code key} to the front of the encounter order.
     *
     * @param key the key to move
     * @return {@code true} if this map contains {@code key}
     */
    public boolean moveToFirst(K key) {
        int slot = find(key, Hashing.tag(key.hashCode()));
        if (slot < 0) {
            return false;
        }
        if (ranks[slot] != head) {
            unlinkSlot(slot);
            prepend(slot);
        }
        return true;
    }

    /**
     * Moves {@code key} to the back of the encounter order. An LRU cache calls this on every access and evicts
     * {@link #firstKey()}.
     *
     * @param key the key to move
     * @return {@code true} if this map contains {@code key}
     */
    public boolean moveToLast(K key) {
        int slot = find(key, Hashing.tag(key.hashCode()));
        if (slot < 0) {
            return false;
        }
        if (ranks[slot] != tail - 1) {
            unlinkSlot(slot);
            append(slot);
        }
        return true;
    }

    @Override
    public Obj2LongOrderedMap<K> reversed() {
        return new Reversed();
    }

    private void allocate(int capacity) {
        keys = new Object[capacity];
        hashes = new int[capacity];
        values = new long[capacity];
        ranks = new int[capacity];
        order = new int[Math.max(Linear.DEFAULT_CAPACITY, size << 1)];
    }

    private int find(K key, int hash) {
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == 0) {
                return -1;
            }
            if (h == hash && key.equals(keys[i])) {
                return i;
            }
        }
    }

    private int locate(K key, int hash) {
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == 0) {
                return ~i;
            }
            if (h == hash && key.equals(keys[i])) {
                return i;
            }
        }
    }

    private void insert(int slot, int hash, K key, long value) {
        if (keys == SharedArrays.OBJS_1) {
            allocate(Linear.LOW_LOAD_DEFAULT_CAPACITY);
            slot = ~locate(key, hash);
        }
        keys[slot] = key;
        hashes[slot] = hash;
        values[slot] = value;
        append(slot);
        if (++size > Linear.lowLoadMaxFill(keys.length)) {
            rehash(keys.length << 1);
        }
    }

    private void eraseAt(int slot) {
        unlinkSlot(slot);
        size--;
        shift(slot);
    }

    /**
     * Closes the gap at {@code pos} by moving later entries of the same cluster back.
     */
    private void shift(int pos) {
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        long[] values = this.values;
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
            keys[last] = k;
            hashes[last] = hashes[pos];
            values[last] = values[pos];
            int rank = ranks[pos];
            ranks[last] = rank;
            order[rank] = last;
        }
    }

    /**
     * Rebuilds the table at {@code capacity}, inserting entries in encounter order and packing the order.
     */
    private void rehash(int capacity) {
        Object[] oldKeys = keys;
        int[] oldHashes = hashes;
        long[] oldValues = values;
        int[] oldOrder = order;
        allocate(capacity);
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        long[] values = this.values;
        int[] ranks = this.ranks;
        int[] order = this.order;
        int mask = capacity - 1;
        int n = 0;
        for (int r = head; r < tail; r++) {
            int j = oldOrder[r];
            if (j < 0) {
                continue;
            }
            int i = oldHashes[j] & mask;
            while (keys[i] != null) {
                i = (i + 1) & mask;
            }
            keys[i] = oldKeys[j];
            hashes[i] = oldHashes[j];
            values[i] = oldValues[j];
            ranks[i] = n;
            order[n++] = i;
        }
        head = 0;
        tail = n;
    }

    private void append(int slot) {
        if (tail == order.length) {
            pack(0);
        }
        ranks[slot] = tail;
        order[tail++] = slot;
    }

    private void prepend(int slot) {
        if (head == 0) {
            pack(Math.max(1, size >> 2));
        }
        ranks[slot] = --head;
        order[head] = slot;
    }

    /**
     * Removes the holes from order and starts it at {@code front}, leaving room behind the entries for three times as
     * many.
     */
    private void pack(int front) {
        int[] old = order;
        int length = Math.max(Linear.DEFAULT_CAPACITY, front + (size << 2));
        // Packing to the front moves entries left, so it can reuse the array
        int[] order = front == 0 && length <= old.length ? old : new int[length];
        int[] ranks = this.ranks;
        int n = front;

        // Branch-free, since holes fall at random
        for (int r = head; r < tail; r++) {
            int i = old[r];
            order[n] = i;
            n += ~i >>> 31;
        }
        for (int r = front; r < n; r++) {
            ranks[order[r]] = r;
        }
        head = front;
        tail = n;
        this.order = order;
    }

    private void unlinkSlot(int slot) {
        int[] order = this.order;
        int rank = ranks[slot];
        if (rank == head) {
            head++;
            while (head < tail && order[head] < 0) {
                head++;
            }
        } else if (rank == tail - 1) {
            tail--;
            while (tail > head && order[tail - 1] < 0) {
                tail--;
            }
        } else {
            order[rank] = -1;
        }
    }

    /**
     * Returns the next rank after {@code rank} that holds an entry, or one past the end.
     */
    private int step(int rank, boolean descending) {
        int[] order = this.order;
        if (descending) {
            rank--;
            while (rank >= head && order[rank] < 0) {
                rank--;
            }
        } else {
            rank++;
            while (rank < tail && order[rank] < 0) {
                rank++;
            }
        }
        return rank;
    }

    private final class Cursor implements Obj2LongCursor<K> {

        private final boolean descending;

        private int next;
        private int current = -1;

        Cursor(boolean descending) {
            this.descending = descending;
            next = descending ? tail - 1 : head;
        }

        @Override
        public boolean hasNext() {
            return next >= head && next < tail;
        }

        @Override
        public void next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            current = order[next];
            next = step(next, descending);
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
            values[current()] = value;
        }

        @Override
        public void remove() {
            int slot = current();
            unlinkSlot(slot);
            size--;
            shift(slot);
            current = -1;
        }

        private int current() {
            if (current < 0) {
                throw new IllegalStateException();
            }
            return current;
        }

    }

    /**
     * View in reverse encounter order. Writes reach the map.
     */
    private final class Reversed implements Obj2LongOrderedMap<K> {

        @Override
        public int size() {
            return Obj2LongLinkedMap.this.size();
        }

        @Override
        public long get(K key) {
            return Obj2LongLinkedMap.this.get(key);
        }

        @Override
        public long getOrDefault(K key, long fallback) {
            return Obj2LongLinkedMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalLong getOptional(K key) {
            return Obj2LongLinkedMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(K key) {
            return Obj2LongLinkedMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(long value) {
            return Obj2LongLinkedMap.this.containsValue(value);
        }

        @Override
        public long put(K key, long value) {
            return Obj2LongLinkedMap.this.put(key, value);
        }

        @Override
        public long putIfAbsent(K key, long value) {
            return Obj2LongLinkedMap.this.putIfAbsent(key, value);
        }

        @Override
        public long remove(K key) {
            return Obj2LongLinkedMap.this.remove(key);
        }

        @Override
        public void clear() {
            Obj2LongLinkedMap.this.clear();
        }

        @Override
        public long addAndGet(K key, long delta) {
            return Obj2LongLinkedMap.this.addAndGet(key, delta);
        }

        @Override
        public long getAndAdd(K key, long delta) {
            return Obj2LongLinkedMap.this.getAndAdd(key, delta);
        }

        @Override
        public long updateAndGet(K key, LongUnaryOperator update) {
            return Obj2LongLinkedMap.this.updateAndGet(key, update);
        }

        @Override
        public long getAndUpdate(K key, LongUnaryOperator update) {
            return Obj2LongLinkedMap.this.getAndUpdate(key, update);
        }

        @Override
        public long computeIfAbsent(K key, ToLongFunction<? super K> mapping) {
            return Obj2LongLinkedMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public long computeIfPresent(K key, ObjLongToLongFunction<? super K> remapping) {
            return Obj2LongLinkedMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public long merge(K key, long value, LongBinaryOperator remapping) {
            return Obj2LongLinkedMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(ObjLongPredicate<? super K> filter) {
            return Obj2LongLinkedMap.this.removeIf(filter);
        }

        @Override
        public void forEach(ObjLongConsumer<? super K> action) {
            Obj2LongLinkedMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(ObjLongPredicate<? super K> action) {
            return Obj2LongLinkedMap.this.forEachWhile(action, true);
        }

        @Override
        public Stream<K> keyStream() {
            return Obj2LongLinkedMap.this.keyStream(true);
        }

        @Override
        public LongStream valueStream() {
            return Obj2LongLinkedMap.this.valueStream(true);
        }

        @Override
        public Obj2LongCursor<K> cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<K, Long> asMap() {
            return new Obj2LongMapView<>(this);
        }

        @Override
        public K firstKey() {
            return Obj2LongLinkedMap.this.lastKey();
        }

        @Override
        public K lastKey() {
            return Obj2LongLinkedMap.this.firstKey();
        }

        @Override
        public Obj2LongOrderedMap<K> reversed() {
            return Obj2LongLinkedMap.this;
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

    }

}
