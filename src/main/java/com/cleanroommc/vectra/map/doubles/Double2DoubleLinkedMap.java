/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.doubles;

import com.cleanroommc.vectra.api.function.DoubleDoubleConsumer;
import com.cleanroommc.vectra.api.function.DoubleDoublePredicate;
import com.cleanroommc.vectra.api.map.doubles.Double2DoubleCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2DoubleMap;
import com.cleanroommc.vectra.api.map.doubles.Double2DoubleOrderedMap;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.doubles.Double2DoubleMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.StreamSupport;

/**
 * {@link Double2DoubleHashMap} that keeps insertion order, like {@link java.util.LinkedHashMap}. An array lists the slots in
 * insertion order and each slot records its place in it, so cursors, streams and {@code forEach} walk that array
 * instead of chasing links.
 * Putting a present key keeps its position.
 *
 * <p>{@link #moveToFirst} and {@link #moveToLast} reorder an entry, which is enough to run an LRU cache.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Double2DoubleLinkedMap implements Double2DoubleOrderedMap, Trimmable {

    private double[] keys;
    private double[] values;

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
    public Double2DoubleLinkedMap() {
        keys = new double[Linear.DEFAULT_CAPACITY + 1];
        values = new double[Linear.DEFAULT_CAPACITY + 1];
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
    public Double2DoubleLinkedMap(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            keys = new double[capacity + 1];
            values = new double[capacity + 1];
            ranks = new int[capacity + 1];
            order = new int[expectedSize];
        } else {
            keys = SharedArrays.DOUBLES_2;
            values = SharedArrays.DOUBLES_2;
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
    public Double2DoubleLinkedMap(Double2DoubleMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public double get(double key) {
        double[] keys = this.keys;
        int mask = keys.length - 2;
        if (Double.doubleToRawLongBits(key) == 0) {
            return containsZero ? values[mask + 1] : 0;
        }
        long bits = Double.doubleToLongBits(key);
        int i = Hashing.mix(bits) & mask;
        double k = keys[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Double.doubleToRawLongBits(k) == bits) {
            return values[i];
        }
        if (Double.doubleToRawLongBits(k) == 0) {
            return 0;
        }
        for (;;) {
            i = (i + 1) & mask;
            k = keys[i];
            if (Double.doubleToRawLongBits(k) == bits) {
                return values[i];
            }
            if (Double.doubleToRawLongBits(k) == 0) {
                return 0;
            }
        }
    }

    @Override
    public double getOrDefault(double key, double fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalDouble getOptional(double key) {
        int slot = find(key);
        return slot < 0 ? OptionalDouble.empty() : OptionalDouble.of(values[slot]);
    }

    @Override
    public boolean containsKey(double key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(double value) {
        return !forEachWhile((_, v) -> Double.doubleToLongBits(v) != Double.doubleToLongBits(value));
    }

    @Override
    public double put(double key, double value) {
        int slot = locate(key);
        if (slot >= 0) {
            double old = values[slot];
            values[slot] = value;
            return old;
        }
        insert(~slot, key, value);
        return 0;
    }

    @Override
    public double putIfAbsent(double key, double value) {
        int slot = locate(key);
        if (slot >= 0) {
            return values[slot];
        }
        insert(~slot, key, value);
        return 0;
    }

    @Override
    public double remove(double key) {
        int slot = find(key);
        if (slot < 0) {
            return 0;
        }
        double old = values[slot];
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
    public double addAndGet(double key, double delta) {
        int slot = locate(key);
        if (slot >= 0) {
            return values[slot] += delta;
        }
        insert(~slot, key, delta);
        return delta;
    }

    @Override
    public double getAndAdd(double key, double delta) {
        int slot = locate(key);
        if (slot >= 0) {
            double old = values[slot];
            values[slot] = old + delta;
            return old;
        }
        insert(~slot, key, delta);
        return 0;
    }

    @Override
    public double updateAndGet(double key, DoubleUnaryOperator update) {
        int slot = locate(key);
        if (slot >= 0) {
            return values[slot] = update.applyAsDouble(values[slot]);
        }
        double value = update.applyAsDouble(0);
        insert(~slot, key, value);
        return value;
    }

    @Override
    public double getAndUpdate(double key, DoubleUnaryOperator update) {
        int slot = locate(key);
        if (slot >= 0) {
            double old = values[slot];
            values[slot] = update.applyAsDouble(old);
            return old;
        }
        insert(~slot, key, update.applyAsDouble(0));
        return 0;
    }

    @Override
    public double computeIfAbsent(double key, DoubleUnaryOperator mapping) {
        int slot = locate(key);
        if (slot >= 0) {
            return values[slot];
        }
        double value = mapping.applyAsDouble(key);
        insert(~slot, key, value);
        return value;
    }

    @Override
    public double computeIfPresent(double key, DoubleBinaryOperator remapping) {
        int slot = find(key);
        if (slot < 0) {
            return 0;
        }
        return values[slot] = remapping.applyAsDouble(key, values[slot]);
    }

    @Override
    public double merge(double key, double value, DoubleBinaryOperator remapping) {
        int slot = locate(key);
        if (slot >= 0) {
            return values[slot] = remapping.applyAsDouble(values[slot], value);
        }
        insert(~slot, key, value);
        return value;
    }

    @Override
    public void forEach(DoubleDoubleConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean removeIf(DoubleDoublePredicate filter) {
        int before = size;
        for (Double2DoubleCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Double, Double> asMap() {
        return new Double2DoubleMapView(this);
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
    public boolean forEachWhile(DoubleDoublePredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(DoubleDoublePredicate action, boolean descending) {
        int[] order = this.order;
        if (descending) {
            for (int r = tail - 1; r >= head; r--) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                if (!action.test(keys[i], values[i])) {
                    return false;
                }
            }
        } else {
            for (int r = head; r < tail; r++) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                if (!action.test(keys[i], values[i])) {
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
    public DoubleStream valueStream() {
        return valueStream(false);
    }

    private DoubleStream valueStream(boolean descending) {
        return StreamSupport.doubleStream(new Spliterators.AbstractDoubleSpliterator(size,
                        Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.SIZED) {

                    private int rank = descending ? tail - 1 : head;

                    @Override
                    public boolean tryAdvance(DoubleConsumer action) {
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
    public Double2DoubleCursor cursor() {
        return new Cursor(false);
    }

    @Override
    public double firstKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return keys[order[head]];
    }

    @Override
    public double lastKey() {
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
    public boolean moveToFirst(double key) {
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
    public boolean moveToLast(double key) {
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
    public Double2DoubleOrderedMap reversed() {
        return new Reversed();
    }

    private int find(double key) {
        double[] keys = this.keys;
        int mask = keys.length - 2;
        if (Double.doubleToRawLongBits(key) == 0) {
            return containsZero ? mask + 1 : -1;
        }
        long bits = Double.doubleToLongBits(key);
        int i = Hashing.mix(bits) & mask;
        double k = keys[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Double.doubleToRawLongBits(k) == bits) {
            return i;
        }
        if (Double.doubleToRawLongBits(k) == 0) {
            return -1;
        }
        for (;;) {
            i = (i + 1) & mask;
            k = keys[i];
            if (Double.doubleToRawLongBits(k) == bits) {
                return i;
            }
            if (Double.doubleToRawLongBits(k) == 0) {
                return -1;
            }
        }
    }

    /**
     * Returns the slot holding {@code key}, or the complement of the slot to insert it into.
     */
    private int locate(double key) {
        double[] keys = this.keys;
        int mask = keys.length - 2;
        if (Double.doubleToRawLongBits(key) == 0) {
            return containsZero ? mask + 1 : ~(mask + 1);
        }
        long bits = Double.doubleToLongBits(key);
        int i = Hashing.mix(bits) & mask;
        for (;; i = (i + 1) & mask) {
            double k = keys[i];
            if (Double.doubleToRawLongBits(k) == bits) {
                return i;
            }
            if (Double.doubleToRawLongBits(k) == 0) {
                return ~i;
            }
        }
    }

    private void insert(int slot, double key, double value) {
        if (keys == SharedArrays.DOUBLES_2) {
            keys = new double[Linear.DEFAULT_CAPACITY + 1];
            values = new double[Linear.DEFAULT_CAPACITY + 1];
            ranks = new int[Linear.DEFAULT_CAPACITY + 1];
            order = new int[Linear.DEFAULT_CAPACITY];
            slot = ~locate(key);
        }
        if (Double.doubleToRawLongBits(key) == 0) {
            containsZero = true;
        }

        // Lookups compare raw bits, so every NaN is stored as the canonical one.
        keys[slot] = Double.longBitsToDouble(Double.doubleToLongBits(key));
        values[slot] = value;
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
        double[] keys = this.keys;
        int mask = keys.length - 2;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            double k;
            for (;;) {
                if (Double.doubleToRawLongBits((k = keys[pos])) == 0) {
                    keys[last] = 0;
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

    /**
     * Rebuilds the table at {@code capacity}, inserting entries in encounter order and packing the order.
     */
    private void rehash(int capacity) {
        double[] oldKeys = keys;
        double[] oldValues = values;
        int[] oldOrder = order;
        double[] keys = new double[capacity + 1];
        double[] values = new double[capacity + 1];
        int[] ranks = new int[capacity + 1];
        int[] order = new int[Math.max(Linear.DEFAULT_CAPACITY, size << 1)];
        int mask = capacity - 1;
        int n = 0;
        for (int r = head; r < tail; r++) {
            int j = oldOrder[r];
            if (j < 0) {
                continue;
            }
            double k = oldKeys[j];
            int i = capacity;
            if (Double.doubleToRawLongBits(k) != 0) {
                i = Hashing.mix(k) & mask;
                while (Double.doubleToRawLongBits(keys[i]) != 0) {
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

    private final class Cursor implements Double2DoubleCursor {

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
        public double key() {
            return keys[current()];
        }

        @Override
        public double value() {
            return values[current()];
        }

        @Override
        public void value(double value) {
            values[current()] = value;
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
    private final class Reversed implements Double2DoubleOrderedMap {

        @Override
        public int size() {
            return Double2DoubleLinkedMap.this.size();
        }

        @Override
        public double get(double key) {
            return Double2DoubleLinkedMap.this.get(key);
        }

        @Override
        public double getOrDefault(double key, double fallback) {
            return Double2DoubleLinkedMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalDouble getOptional(double key) {
            return Double2DoubleLinkedMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(double key) {
            return Double2DoubleLinkedMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(double value) {
            return Double2DoubleLinkedMap.this.containsValue(value);
        }

        @Override
        public double put(double key, double value) {
            return Double2DoubleLinkedMap.this.put(key, value);
        }

        @Override
        public double putIfAbsent(double key, double value) {
            return Double2DoubleLinkedMap.this.putIfAbsent(key, value);
        }

        @Override
        public double remove(double key) {
            return Double2DoubleLinkedMap.this.remove(key);
        }

        @Override
        public void clear() {
            Double2DoubleLinkedMap.this.clear();
        }

        @Override
        public double addAndGet(double key, double delta) {
            return Double2DoubleLinkedMap.this.addAndGet(key, delta);
        }

        @Override
        public double getAndAdd(double key, double delta) {
            return Double2DoubleLinkedMap.this.getAndAdd(key, delta);
        }

        @Override
        public double updateAndGet(double key, DoubleUnaryOperator update) {
            return Double2DoubleLinkedMap.this.updateAndGet(key, update);
        }

        @Override
        public double getAndUpdate(double key, DoubleUnaryOperator update) {
            return Double2DoubleLinkedMap.this.getAndUpdate(key, update);
        }

        @Override
        public double computeIfAbsent(double key, DoubleUnaryOperator mapping) {
            return Double2DoubleLinkedMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public double computeIfPresent(double key, DoubleBinaryOperator remapping) {
            return Double2DoubleLinkedMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public double merge(double key, double value, DoubleBinaryOperator remapping) {
            return Double2DoubleLinkedMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(DoubleDoublePredicate filter) {
            return Double2DoubleLinkedMap.this.removeIf(filter);
        }

        @Override
        public void forEach(DoubleDoubleConsumer action) {
            Double2DoubleLinkedMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(DoubleDoublePredicate action) {
            return Double2DoubleLinkedMap.this.forEachWhile(action, true);
        }

        @Override
        public DoubleStream keyStream() {
            return Double2DoubleLinkedMap.this.keyStream(true);
        }

        @Override
        public DoubleStream valueStream() {
            return Double2DoubleLinkedMap.this.valueStream(true);
        }

        @Override
        public Double2DoubleCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Double, Double> asMap() {
            return new Double2DoubleMapView(this);
        }

        @Override
        public double firstKey() {
            return Double2DoubleLinkedMap.this.lastKey();
        }

        @Override
        public double lastKey() {
            return Double2DoubleLinkedMap.this.firstKey();
        }

        @Override
        public Double2DoubleOrderedMap reversed() {
            return Double2DoubleLinkedMap.this;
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
