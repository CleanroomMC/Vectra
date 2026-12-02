/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.longs;

import com.cleanroommc.vectra.api.function.LongObjConsumer;
import com.cleanroommc.vectra.api.function.LongObjFunction;
import com.cleanroommc.vectra.api.function.LongObjPredicate;
import com.cleanroommc.vectra.api.map.longs.Long2ObjCursor;
import com.cleanroommc.vectra.api.map.longs.Long2ObjMap;
import com.cleanroommc.vectra.api.map.longs.Long2ObjOrderedMap;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.longs.Long2ObjMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.LongConsumer;
import java.util.function.LongFunction;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * {@link Long2ObjHashMap} that keeps insertion order, like {@link java.util.LinkedHashMap}. An array lists the slots in
 * insertion order and each slot records its place in it, so cursors, streams and {@code forEach} walk that array
 * instead of chasing links.
 * Putting a present key keeps its position.
 *
 * <p>{@link #moveToFirst} and {@link #moveToLast} reorder an entry, which is enough to run an LRU cache.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <V> the value type
 */
@SuppressWarnings("unchecked")
public final class Long2ObjLinkedMap<V> implements Long2ObjOrderedMap<V>, Trimmable {

    private long[] keys;
    private Object[] values;

    // Index of each slot's entry in order
    private int[] ranks;

    // Slots in encounter order from head to tail, exclusive, with -1 where an entry left. Both ends hold an entry.
    private int[] order;
    private int head;
    private int tail;
    private int size;
    private boolean containsZero;

    /**
     * Creates an empty map.
     */
    public Long2ObjLinkedMap() {
        keys = new long[Linear.LOW_LOAD_DEFAULT_CAPACITY + 1];
        values = new Object[Linear.LOW_LOAD_DEFAULT_CAPACITY + 1];
        ranks = new int[Linear.LOW_LOAD_DEFAULT_CAPACITY + 1];
        order = new int[Linear.DEFAULT_CAPACITY];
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
    public Long2ObjLinkedMap(int expectedSize) {
        int capacity = Linear.lowLoadCapacityFor(expectedSize);
        if (expectedSize > 0) {
            keys = new long[capacity + 1];
            values = new Object[capacity + 1];
            ranks = new int[capacity + 1];
            order = new int[expectedSize];
        } else {
            keys = SharedArrays.LONGS_2;
            values = SharedArrays.OBJS_2;
            ranks = SharedArrays.INTS_2;
            order = SharedArrays.INTS_2;
        }
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Long2ObjLinkedMap(Long2ObjMap<? extends V> map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public V get(long key) {
        long[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? (V) values[mask + 1] : null;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            long k = keys[i];
            if (k == key) {
                return (V) values[i];
            }
            if (k == 0) {
                return null;
            }
        }
    }

    @Override
    public V getOrDefault(long key, V fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : (V) values[slot];
    }

    @Override
    public boolean containsKey(long key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(V value) {
        return !forEachWhile((_, v) -> !v.equals(value));
    }

    @Override
    public V put(long key, V value) {
        Objects.requireNonNull(value);
        int slot = locate(key);
        if (slot >= 0) {
            V old = (V) values[slot];
            values[slot] = value;
            return old;
        }
        insert(~slot, key, value);
        return null;
    }

    @Override
    public V putIfAbsent(long key, V value) {
        Objects.requireNonNull(value);
        int slot = locate(key);
        if (slot >= 0) {
            return (V) values[slot];
        }
        insert(~slot, key, value);
        return null;
    }

    @Override
    public V remove(long key) {
        int slot = find(key);
        return slot < 0 ? null : eraseAt(slot);
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(keys, 0);
            Arrays.fill(values, null);
            size = 0;
            head = 0;
            tail = 0;
            containsZero = false;
        }
    }

    @Override
    public void trimToSize() {
        int capacity = Linear.lowLoadCapacityFor(size);
        if (capacity < keys.length - 1) {
            rehash(capacity);
        }
    }

    @Override
    public V computeIfAbsent(long key, LongFunction<? extends V> mapping) {
        int slot = locate(key);
        if (slot >= 0) {
            return (V) values[slot];
        }
        V value = mapping.apply(key);
        if (value != null) {
            insert(~slot, key, value);
        }
        return value;
    }

    @Override
    public V computeIfPresent(long key, LongObjFunction<? super V, ? extends V> remapping) {
        int slot = find(key);
        return slot < 0 ? null : remapAt(slot, remapping.apply(key, (V) values[slot]));
    }

    @Override
    public V compute(long key, LongObjFunction<? super V, ? extends V> remapping) {
        int slot = locate(key);
        if (slot >= 0) {
            return remapAt(slot, remapping.apply(key, (V) values[slot]));
        }
        V value = remapping.apply(key, null);
        if (value != null) {
            insert(~slot, key, value);
        }
        return value;
    }

    @Override
    public V merge(long key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(value);
        int slot = locate(key);
        if (slot >= 0) {
            return remapAt(slot, remapping.apply((V) values[slot], value));
        }
        insert(~slot, key, value);
        return value;
    }

    @Override
    public void forEach(LongObjConsumer<? super V> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean removeIf(LongObjPredicate<? super V> filter) {
        int before = size;
        for (Long2ObjCursor<V> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Long, V> asMap() {
        return new Long2ObjMapView<>(this);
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
    public boolean forEachWhile(LongObjPredicate<? super V> action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(LongObjPredicate<? super V> action, boolean descending) {
        int[] order = this.order;
        if (descending) {
            for (int r = tail - 1; r >= head; r--) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                if (!action.test(keys[i], (V) values[i])) {
                    return false;
                }
            }
        } else {
            for (int r = head; r < tail; r++) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                if (!action.test(keys[i], (V) values[i])) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public LongStream keyStream() {
        return keyStream(false);
    }

    private LongStream keyStream(boolean descending) {
        return StreamSupport.longStream(new Spliterators.AbstractLongSpliterator(size,
                        Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.SIZED) {

                    private int rank = descending ? tail - 1 : head;

                    @Override
                    public boolean tryAdvance(LongConsumer action) {
                        if (rank < head || rank >= tail) {
                            return false;
                        }
                        int i = order[rank];
                        rank = step(rank, descending);
                        action.accept(keys[i]);
                        return true;
                    }

                },
                false);
    }

    @Override
    public Stream<V> valueStream() {
        return valueStream(false);
    }

    private Stream<V> valueStream(boolean descending) {
        return StreamSupport.stream(new Spliterators.AbstractSpliterator<V>(size,
                        Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.SIZED) {

                    private int rank = descending ? tail - 1 : head;

                    @Override
                    public boolean tryAdvance(Consumer<? super V> action) {
                        if (rank < head || rank >= tail) {
                            return false;
                        }
                        int i = order[rank];
                        rank = step(rank, descending);
                        action.accept((V) values[i]);
                        return true;
                    }

                },
                false);
    }

    @Override
    public Long2ObjCursor<V> cursor() {
        return new Cursor(false);
    }

    @Override
    public long firstKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return keys[order[head]];
    }

    @Override
    public long lastKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return keys[order[tail - 1]];
    }

    /**
     * Moves {@code key} to the front of the encounter order.
     *
     * @param key the key to move
     * @return {@code true} if this map contains {@code key}
     */
    public boolean moveToFirst(long key) {
        int slot = find(key);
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
    public boolean moveToLast(long key) {
        int slot = find(key);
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
    public Long2ObjOrderedMap<V> reversed() {
        return new Reversed();
    }

    private int find(long key) {
        long[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? mask + 1 : -1;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            long k = keys[i];
            if (k == key) {
                return i;
            }
            if (k == 0) {
                return -1;
            }
        }
    }

    private int locate(long key) {
        long[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? mask + 1 : ~(mask + 1);
        }
        int i = Hashing.mix(key) & mask;
        for (;; i = (i + 1) & mask) {
            long k = keys[i];
            if (k == key) {
                return i;
            }
            if (k == 0) {
                return ~i;
            }
        }
    }

    private void insert(int slot, long key, V value) {
        if (keys == SharedArrays.LONGS_2) {
            keys = new long[Linear.LOW_LOAD_DEFAULT_CAPACITY + 1];
            values = new Object[Linear.LOW_LOAD_DEFAULT_CAPACITY + 1];
            ranks = new int[Linear.LOW_LOAD_DEFAULT_CAPACITY + 1];
            order = new int[Linear.DEFAULT_CAPACITY];
            slot = ~locate(key);
        }
        if (key == 0) {
            containsZero = true;
        }
        keys[slot] = key;
        values[slot] = value;
        append(slot);
        if (++size > Linear.lowLoadMaxFill(keys.length - 1)) {
            rehash((keys.length - 1) << 1);
        }
    }

    private V eraseAt(int slot) {
        unlinkSlot(slot);
        V old = (V) values[slot];
        size--;
        if (slot == keys.length - 1) {
            containsZero = false;
            values[slot] = null;
        } else {
            shift(slot);
        }
        return old;
    }

    /**
     * Closes the gap at {@code pos} by moving later entries of the same cluster back.
     */
    private void shift(int pos) {
        long[] keys = this.keys;
        Object[] values = this.values;
        int mask = keys.length - 2;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            long k;
            for (;;) {
                if ((k = keys[pos]) == 0) {
                    keys[last] = 0;
                    values[last] = null;
                    return;
                }
                if (Linear.canShift(last, pos, Hashing.mix(k) & mask)) {
                    break;
                }
                pos = (pos + 1) & mask;
            }
            keys[last] = k;
            values[last] = values[pos];
            int rank = ranks[pos];
            ranks[last] = rank;
            order[rank] = last;
        }
    }

    private V remapAt(int slot, V value) {
        if (value == null) {
            eraseAt(slot);
        } else {
            values[slot] = value;
        }
        return value;
    }

    /**
     * Rebuilds the table at {@code capacity}, inserting entries in encounter order and packing the order.
     */
    private void rehash(int capacity) {
        long[] oldKeys = keys;
        Object[] oldValues = values;
        int[] oldOrder = order;
        long[] keys = new long[capacity + 1];
        Object[] values = new Object[capacity + 1];
        int[] ranks = new int[capacity + 1];
        int[] order = new int[Math.max(Linear.DEFAULT_CAPACITY, size << 1)];
        int mask = capacity - 1;
        int n = 0;
        for (int r = head; r < tail; r++) {
            int j = oldOrder[r];
            if (j < 0) {
                continue;
            }
            long k = oldKeys[j];
            int i = capacity;
            if (k != 0) {
                i = Hashing.mix(k) & mask;
                while (keys[i] != 0) {
                    i = (i + 1) & mask;
                }
            }
            keys[i] = k;
            values[i] = oldValues[j];
            ranks[i] = n;
            order[n++] = i;
        }
        head = 0;
        tail = n;
        this.keys = keys;
        this.values = values;
        this.ranks = ranks;
        this.order = order;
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

    private final class Cursor implements Long2ObjCursor<V> {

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
        public long key() {
            return keys[current()];
        }

        @Override
        public V value() {
            return (V) values[current()];
        }

        @Override
        public void value(V value) {
            Objects.requireNonNull(value);
            values[current()] = value;
        }

        @Override
        public void remove() {
            int slot = current();
            unlinkSlot(slot);
            size--;
            if (slot == keys.length - 1) {
                containsZero = false;
                values[slot] = null;
            } else {
                shift(slot);
            }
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
    private final class Reversed implements Long2ObjOrderedMap<V> {

        @Override
        public int size() {
            return Long2ObjLinkedMap.this.size();
        }

        @Override
        public V get(long key) {
            return Long2ObjLinkedMap.this.get(key);
        }

        @Override
        public V getOrDefault(long key, V fallback) {
            return Long2ObjLinkedMap.this.getOrDefault(key, fallback);
        }

        @Override
        public boolean containsKey(long key) {
            return Long2ObjLinkedMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(V value) {
            return Long2ObjLinkedMap.this.containsValue(value);
        }

        @Override
        public V put(long key, V value) {
            return Long2ObjLinkedMap.this.put(key, value);
        }

        @Override
        public V putIfAbsent(long key, V value) {
            return Long2ObjLinkedMap.this.putIfAbsent(key, value);
        }

        @Override
        public V remove(long key) {
            return Long2ObjLinkedMap.this.remove(key);
        }

        @Override
        public void clear() {
            Long2ObjLinkedMap.this.clear();
        }

        @Override
        public V computeIfAbsent(long key, LongFunction<? extends V> mapping) {
            return Long2ObjLinkedMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public V computeIfPresent(long key, LongObjFunction<? super V, ? extends V> remapping) {
            return Long2ObjLinkedMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public V compute(long key, LongObjFunction<? super V, ? extends V> remapping) {
            return Long2ObjLinkedMap.this.compute(key, remapping);
        }

        @Override
        public V merge(long key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
            return Long2ObjLinkedMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(LongObjPredicate<? super V> filter) {
            return Long2ObjLinkedMap.this.removeIf(filter);
        }

        @Override
        public void forEach(LongObjConsumer<? super V> action) {
            Long2ObjLinkedMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(LongObjPredicate<? super V> action) {
            return Long2ObjLinkedMap.this.forEachWhile(action, true);
        }

        @Override
        public LongStream keyStream() {
            return Long2ObjLinkedMap.this.keyStream(true);
        }

        @Override
        public Stream<V> valueStream() {
            return Long2ObjLinkedMap.this.valueStream(true);
        }

        @Override
        public Long2ObjCursor<V> cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Long, V> asMap() {
            return new Long2ObjMapView<>(this);
        }

        @Override
        public long firstKey() {
            return Long2ObjLinkedMap.this.lastKey();
        }

        @Override
        public long lastKey() {
            return Long2ObjLinkedMap.this.firstKey();
        }

        @Override
        public Long2ObjOrderedMap<V> reversed() {
            return Long2ObjLinkedMap.this;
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
