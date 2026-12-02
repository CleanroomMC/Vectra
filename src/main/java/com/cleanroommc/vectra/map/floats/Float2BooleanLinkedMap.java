/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.floats;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.FloatBooleanConsumer;
import com.cleanroommc.vectra.api.function.FloatBooleanPredicate;
import com.cleanroommc.vectra.api.function.FloatBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.FloatToBooleanFunction;
import com.cleanroommc.vectra.api.map.floats.Float2BooleanCursor;
import com.cleanroommc.vectra.api.map.floats.Float2BooleanMap;
import com.cleanroommc.vectra.api.map.floats.Float2BooleanOrderedMap;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.floats.Float2BooleanMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * {@link Float2BooleanHashMap} that keeps insertion order, like {@link java.util.LinkedHashMap}. An array lists the slots in
 * insertion order and each slot records its place in it, so cursors, streams and {@code forEach} walk that array
 * instead of chasing links.
 * Putting a present key keeps its position.
 *
 * <p>{@link #moveToFirst} and {@link #moveToLast} reorder an entry, which is enough to run an LRU cache.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Float2BooleanLinkedMap implements Float2BooleanOrderedMap, Trimmable {

    private float[] keys;
    private long[] values;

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
    public Float2BooleanLinkedMap() {
        keys = new float[Linear.DEFAULT_CAPACITY + 1];
        values = new long[Bits.words(Linear.DEFAULT_CAPACITY + 1)];
        ranks = new int[Linear.DEFAULT_CAPACITY + 1];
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
    public Float2BooleanLinkedMap(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            keys = new float[capacity + 1];
            values = new long[Bits.words(capacity + 1)];
            ranks = new int[capacity + 1];
            order = new int[expectedSize];
        } else {
            keys = SharedArrays.FLOATS_2;
            values = SharedArrays.LONGS_1;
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
    public Float2BooleanLinkedMap(Float2BooleanMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean get(float key) {
        float[] keys = this.keys;
        int mask = keys.length - 2;
        if (Float.floatToRawIntBits(key) == 0) {
            return containsZero ? Bits.get(values, mask + 1) : false;
        }
        int bits = Float.floatToIntBits(key);
        int i = Hashing.mix(bits) & mask;
        float k = keys[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Float.floatToRawIntBits(k) == bits) {
            return Bits.get(values, i);
        }
        if (Float.floatToRawIntBits(k) == 0) {
            return false;
        }
        for (;;) {
            i = (i + 1) & mask;
            k = keys[i];
            if (Float.floatToRawIntBits(k) == bits) {
                return Bits.get(values, i);
            }
            if (Float.floatToRawIntBits(k) == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean getOrDefault(float key, boolean fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : Bits.get(values, slot);
    }

    @Override
    public OptionalInt getOptional(float key) {
        int slot = find(key);
        return slot < 0 ? OptionalInt.empty() : OptionalInt.of((Bits.get(values, slot) ? 1 : 0));
    }

    @Override
    public boolean containsKey(float key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(boolean value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public boolean put(float key, boolean value) {
        int slot = locate(key);
        if (slot >= 0) {
            boolean old = Bits.get(values, slot);
            Bits.set(values, slot, value);
            return old;
        }
        insert(~slot, key, value);
        return false;
    }

    @Override
    public boolean putIfAbsent(float key, boolean value) {
        int slot = locate(key);
        if (slot >= 0) {
            return Bits.get(values, slot);
        }
        insert(~slot, key, value);
        return false;
    }

    @Override
    public boolean remove(float key) {
        int slot = find(key);
        if (slot < 0) {
            return false;
        }
        boolean old = Bits.get(values, slot);
        eraseAt(slot);
        return old;
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(keys, 0);
            size = 0;
            head = 0;
            tail = 0;
            containsZero = false;
        }
    }

    @Override
    public void trimToSize() {
        int capacity = Linear.capacityFor(size);
        if (capacity < keys.length - 1) {
            rehash(capacity);
        }
    }

    @Override
    public boolean flip(float key) {
        int slot = locate(key);
        if (slot >= 0) {
            return Bits.flip(values, slot);
        }
        insert(~slot, key, true);
        return true;
    }

    @Override
    public boolean updateAndGet(float key, BooleanUnaryOperator update) {
        int slot = locate(key);
        if (slot >= 0) {
            return Bits.set(values, slot, update.applyAsBoolean(Bits.get(values, slot)));
        }
        boolean value = update.applyAsBoolean(false);
        insert(~slot, key, value);
        return value;
    }

    @Override
    public boolean getAndUpdate(float key, BooleanUnaryOperator update) {
        int slot = locate(key);
        if (slot >= 0) {
            boolean old = Bits.get(values, slot);
            Bits.set(values, slot, update.applyAsBoolean(old));
            return old;
        }
        insert(~slot, key, update.applyAsBoolean(false));
        return false;
    }

    @Override
    public boolean computeIfAbsent(float key, FloatToBooleanFunction mapping) {
        int slot = locate(key);
        if (slot >= 0) {
            return Bits.get(values, slot);
        }
        boolean value = mapping.applyAsBoolean(key);
        insert(~slot, key, value);
        return value;
    }

    @Override
    public boolean computeIfPresent(float key, FloatBooleanToBooleanFunction remapping) {
        int slot = find(key);
        if (slot < 0) {
            return false;
        }
        return Bits.set(values, slot, remapping.applyAsBoolean(key, Bits.get(values, slot)));
    }

    @Override
    public boolean merge(float key, boolean value, BooleanBinaryOperator remapping) {
        int slot = locate(key);
        if (slot >= 0) {
            return Bits.set(values, slot, remapping.applyAsBoolean(Bits.get(values, slot), value));
        }
        insert(~slot, key, value);
        return value;
    }

    @Override
    public void forEach(FloatBooleanConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean removeIf(FloatBooleanPredicate filter) {
        int before = size;
        for (Float2BooleanCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Float, Boolean> asMap() {
        return new Float2BooleanMapView(this);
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

    /**
     * Returns the slot holding {@code key}, or {@code -1}.
     */

    @Override
    public boolean forEachWhile(FloatBooleanPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(FloatBooleanPredicate action, boolean descending) {
        int[] order = this.order;
        if (descending) {
            for (int r = tail - 1; r >= head; r--) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                if (!action.test(keys[i], Bits.get(values, i))) {
                    return false;
                }
            }
        } else {
            for (int r = head; r < tail; r++) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                if (!action.test(keys[i], Bits.get(values, i))) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public DoubleStream keyStream() {
        return keyStream(false);
    }

    private DoubleStream keyStream(boolean descending) {
        return StreamSupport.doubleStream(new Spliterators.AbstractDoubleSpliterator(size,
                        Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.SIZED) {

                    private int rank = descending ? tail - 1 : head;

                    @Override
                    public boolean tryAdvance(DoubleConsumer action) {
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
    public IntStream valueStream() {
        return valueStream(false);
    }

    private IntStream valueStream(boolean descending) {
        return StreamSupport.intStream(new Spliterators.AbstractIntSpliterator(size,
                        Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.SIZED) {

                    private int rank = descending ? tail - 1 : head;

                    @Override
                    public boolean tryAdvance(IntConsumer action) {
                        if (rank < head || rank >= tail) {
                            return false;
                        }
                        int i = order[rank];
                        rank = step(rank, descending);
                        action.accept((Bits.get(values, i) ? 1 : 0));
                        return true;
                    }

                },
                false);
    }

    @Override
    public Float2BooleanCursor cursor() {
        return new Cursor(false);
    }

    @Override
    public float firstKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return keys[order[head]];
    }

    @Override
    public float lastKey() {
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
    public boolean moveToFirst(float key) {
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
    public boolean moveToLast(float key) {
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
    public Float2BooleanOrderedMap reversed() {
        return new Reversed();
    }

    private int find(float key) {
        float[] keys = this.keys;
        int mask = keys.length - 2;
        if (Float.floatToRawIntBits(key) == 0) {
            return containsZero ? mask + 1 : -1;
        }
        int bits = Float.floatToIntBits(key);
        int i = Hashing.mix(bits) & mask;
        float k = keys[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Float.floatToRawIntBits(k) == bits) {
            return i;
        }
        if (Float.floatToRawIntBits(k) == 0) {
            return -1;
        }
        for (;;) {
            i = (i + 1) & mask;
            k = keys[i];
            if (Float.floatToRawIntBits(k) == bits) {
                return i;
            }
            if (Float.floatToRawIntBits(k) == 0) {
                return -1;
            }
        }
    }

    /**
     * Returns the slot holding {@code key}, or the complement of the slot to insert it into.
     */
    private int locate(float key) {
        float[] keys = this.keys;
        int mask = keys.length - 2;
        if (Float.floatToRawIntBits(key) == 0) {
            return containsZero ? mask + 1 : ~(mask + 1);
        }
        int bits = Float.floatToIntBits(key);
        int i = Hashing.mix(bits) & mask;
        for (;; i = (i + 1) & mask) {
            float k = keys[i];
            if (Float.floatToRawIntBits(k) == bits) {
                return i;
            }
            if (Float.floatToRawIntBits(k) == 0) {
                return ~i;
            }
        }
    }

    private void insert(int slot, float key, boolean value) {
        if (keys == SharedArrays.FLOATS_2) {
            keys = new float[Linear.DEFAULT_CAPACITY + 1];
            values = new long[Bits.words(Linear.DEFAULT_CAPACITY + 1)];
            ranks = new int[Linear.DEFAULT_CAPACITY + 1];
            order = new int[Linear.DEFAULT_CAPACITY];
            slot = ~locate(key);
        }
        if (Float.floatToRawIntBits(key) == 0) {
            containsZero = true;
        }

        // Lookups compare raw bits, so every NaN is stored as the canonical one.
        keys[slot] = Float.intBitsToFloat(Float.floatToIntBits(key));
        Bits.set(values, slot, value);
        append(slot);
        if (++size > Linear.maxFill(keys.length - 1)) {
            rehash((keys.length - 1) << 1);
        }
    }

    private void eraseAt(int slot) {
        unlinkSlot(slot);
        size--;
        if (slot == keys.length - 1) {
            containsZero = false;
        } else {
            shift(slot);
        }
    }

    /**
     * Closes the gap at {@code pos} by moving later entries of the same cluster back.
     */
    private void shift(int pos) {
        float[] keys = this.keys;
        int mask = keys.length - 2;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            float k;
            for (;;) {
                if (Float.floatToRawIntBits((k = keys[pos])) == 0) {
                    keys[last] = 0;
                    return;
                }
                if (Linear.canShift(last, pos, Hashing.mix(k) & mask)) {
                    break;
                }
                pos = (pos + 1) & mask;
            }
            keys[last] = k;
            Bits.set(values, last, Bits.get(values, pos));
            int rank = ranks[pos];
            ranks[last] = rank;
            order[rank] = last;
        }
    }

    /**
     * Rebuilds the table at {@code capacity}, inserting entries in encounter order and packing the order.
     */
    private void rehash(int capacity) {
        float[] oldKeys = keys;
        long[] oldValues = values;
        int[] oldOrder = order;
        float[] keys = new float[capacity + 1];
        long[] values = new long[Bits.words(capacity + 1)];
        int[] ranks = new int[capacity + 1];
        int[] order = new int[Math.max(Linear.DEFAULT_CAPACITY, size << 1)];
        int mask = capacity - 1;
        int n = 0;
        for (int r = head; r < tail; r++) {
            int j = oldOrder[r];
            if (j < 0) {
                continue;
            }
            float k = oldKeys[j];
            int i = capacity;
            if (Float.floatToRawIntBits(k) != 0) {
                i = Hashing.mix(k) & mask;
                while (Float.floatToRawIntBits(keys[i]) != 0) {
                    i = (i + 1) & mask;
                }
            }
            keys[i] = k;
            Bits.set(values, i, Bits.get(oldValues, j));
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
        order[rank] = -1;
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

    private final class Cursor implements Float2BooleanCursor {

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
        public float key() {
            return keys[current()];
        }

        @Override
        public boolean value() {
            return Bits.get(values, current());
        }

        @Override
        public void value(boolean value) {
            Bits.set(values, current(), value);
        }

        @Override
        public void remove() {
            int slot = current();
            unlinkSlot(slot);
            size--;
            if (slot == keys.length - 1) {
                containsZero = false;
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
    private final class Reversed implements Float2BooleanOrderedMap {

        @Override
        public int size() {
            return Float2BooleanLinkedMap.this.size();
        }

        @Override
        public boolean get(float key) {
            return Float2BooleanLinkedMap.this.get(key);
        }

        @Override
        public boolean getOrDefault(float key, boolean fallback) {
            return Float2BooleanLinkedMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(float key) {
            return Float2BooleanLinkedMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(float key) {
            return Float2BooleanLinkedMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(boolean value) {
            return Float2BooleanLinkedMap.this.containsValue(value);
        }

        @Override
        public boolean put(float key, boolean value) {
            return Float2BooleanLinkedMap.this.put(key, value);
        }

        @Override
        public boolean putIfAbsent(float key, boolean value) {
            return Float2BooleanLinkedMap.this.putIfAbsent(key, value);
        }

        @Override
        public boolean remove(float key) {
            return Float2BooleanLinkedMap.this.remove(key);
        }

        @Override
        public void clear() {
            Float2BooleanLinkedMap.this.clear();
        }

        @Override
        public boolean updateAndGet(float key, BooleanUnaryOperator update) {
            return Float2BooleanLinkedMap.this.updateAndGet(key, update);
        }

        @Override
        public boolean getAndUpdate(float key, BooleanUnaryOperator update) {
            return Float2BooleanLinkedMap.this.getAndUpdate(key, update);
        }

        @Override
        public boolean computeIfAbsent(float key, FloatToBooleanFunction mapping) {
            return Float2BooleanLinkedMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public boolean computeIfPresent(float key, FloatBooleanToBooleanFunction remapping) {
            return Float2BooleanLinkedMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public boolean merge(float key, boolean value, BooleanBinaryOperator remapping) {
            return Float2BooleanLinkedMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(FloatBooleanPredicate filter) {
            return Float2BooleanLinkedMap.this.removeIf(filter);
        }

        @Override
        public void forEach(FloatBooleanConsumer action) {
            Float2BooleanLinkedMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(FloatBooleanPredicate action) {
            return Float2BooleanLinkedMap.this.forEachWhile(action, true);
        }

        @Override
        public DoubleStream keyStream() {
            return Float2BooleanLinkedMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Float2BooleanLinkedMap.this.valueStream(true);
        }

        @Override
        public Float2BooleanCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Float, Boolean> asMap() {
            return new Float2BooleanMapView(this);
        }

        @Override
        public float firstKey() {
            return Float2BooleanLinkedMap.this.lastKey();
        }

        @Override
        public float lastKey() {
            return Float2BooleanLinkedMap.this.firstKey();
        }

        @Override
        public Float2BooleanOrderedMap reversed() {
            return Float2BooleanLinkedMap.this;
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
