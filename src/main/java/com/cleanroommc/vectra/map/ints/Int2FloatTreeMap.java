/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.ints;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.function.IntFloatConsumer;
import com.cleanroommc.vectra.api.function.IntFloatPredicate;
import com.cleanroommc.vectra.api.function.IntFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.IntToFloatFunction;
import com.cleanroommc.vectra.api.map.ints.Int2FloatCursor;
import com.cleanroommc.vectra.api.map.ints.Int2FloatMap;
import com.cleanroommc.vectra.api.map.ints.Int2FloatSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.ints.Int2FloatMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Int2FloatSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Int2FloatHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Int2FloatTreeMap implements Int2FloatSortedMap {

    private final IntComparator comparator;
    private final BPlusTree<int[], float[]> tree = new BPlusTree<>(int[]::new, float[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Int2FloatTreeMap() {
        this((IntComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Int2FloatTreeMap(IntComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Int2FloatTreeMap(Int2FloatMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public float get(int key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public float getOrDefault(int key, float fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalDouble getOptional(int key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalDouble.empty() : OptionalDouble.of(page.values[node]);
    }

    @Override
    public boolean containsKey(int key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(float value) {
        return !forEachWhile((_, v) -> Float.floatToIntBits(v) != Float.floatToIntBits(value));
    }

    @Override
    public float put(int key, float value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            float old = page.values[node];
            page.values[node] = value;
            return old;
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public float putIfAbsent(int key, float value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public float remove(int key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        float old = page.values[node];
        tree.removeAt(page, node);
        size--;
        return old;
    }

    @Override
    public float addAndGet(int key, float delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public float getAndAdd(int key, float delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            float old = page.values[node];
            page.values[node] = old + delta;
            return old;
        }
        insert(page, ~node, key, delta);
        return 0;
    }

    @Override
    public float updateAndGet(int key, FloatUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = update.applyAsFloat(page.values[node]);
        }
        float value = update.applyAsFloat(0);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public float getAndUpdate(int key, FloatUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            float old = page.values[node];
            page.values[node] = update.applyAsFloat(old);
            return old;
        }
        insert(page, ~node, key, update.applyAsFloat(0));
        return 0;
    }

    @Override
    public float computeIfAbsent(int key, IntToFloatFunction mapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        float value = mapping.applyAsFloat(key);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public float computeIfPresent(int key, IntFloatToFloatFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsFloat(key, page.values[node]);
    }

    @Override
    public float merge(int key, float value, FloatBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsFloat(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(IntFloatConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(IntFloatPredicate filter) {
        int before = size;
        for (Int2FloatCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Integer, Float> asMap() {
        return new Int2FloatMapView(this);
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
    public void clear() {
        if (size != 0) {
            tree.clear();
            size = 0;
        }
    }

    @Override
    public boolean forEachWhile(IntFloatPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(IntFloatPredicate action, boolean descending) {
        var cursor = new Cursor(descending);
        while (cursor.hasNext()) {
            cursor.next();
            if (!action.test(cursor.key(), cursor.value())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public IntStream keyStream() {
        return keyStream(false);
    }

    private IntStream keyStream(boolean descending) {
        return StreamSupport.intStream(new Spliterators.AbstractIntSpliterator(size,
                        Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.SIZED) {

                    private final Cursor cursor = new Cursor(descending);

                    @Override
                    public boolean tryAdvance(IntConsumer action) {
                        if (!cursor.hasNext()) {
                            return false;
                        }
                        cursor.next();
                        action.accept(cursor.key());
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

                    private final Cursor cursor = new Cursor(descending);

                    @Override
                    public boolean tryAdvance(DoubleConsumer action) {
                        if (!cursor.hasNext()) {
                            return false;
                        }
                        cursor.next();
                        action.accept(cursor.value());
                        return true;
                    }

                },
                false);
    }

    @Override
    public Int2FloatCursor cursor() {
        return new Cursor(false);
    }

    @Override
    public int firstKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public int lastKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public int floorKey(int key, int fallback) {
        return bound(key, true, true, fallback);
    }

    @Override
    public int ceilingKey(int key, int fallback) {
        return bound(key, false, true, fallback);
    }

    @Override
    public int lowerKey(int key, int fallback) {
        return bound(key, true, false, fallback);
    }

    @Override
    public int higherKey(int key, int fallback) {
        return bound(key, false, false, fallback);
    }

    @Override
    public IntComparator comparator() {
        return comparator;
    }

    @Override
    public Int2FloatSortedMap reversed() {
        return new Reversed();
    }

    private Page<int[], float[]> leaf(int key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<int[], float[]> page, int count, int key) {
        if (comparator == null) {
            return Arrays.binarySearch(page.keys, 0, count, key);
        }
        int low = 0;
        int high = count - 1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            int c = comparator.compare(key, page.keys[mid]);
            if (c == 0) {
                return mid;
            }
            if (c < 0) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return ~low;
    }

    private void insert(Page<int[], float[]> page, int i, int key, float value) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        page.values[i] = value;
        tree.inserted(page, i);
        size++;
    }

    private int bound(int key, boolean floor, boolean inclusive, int fallback) {
        var page = leaf(key);
        int i = search(page, page.count, key);
        if (i < 0) {
            i = floor ? ~i - 1 : ~i;
        } else if (!inclusive) {
            i += floor ? -1 : 1;
        }
        if (i < 0) {
            page = page.previous;
            return page == null ? fallback : page.keys[page.count - 1];
        }
        if (i == page.count) {
            page = page.next;
            return page == null ? fallback : page.keys[0];
        }
        return page.keys[i];
    }

    private final class Cursor extends BPlusTree.Traversal<int[], float[]> implements Int2FloatCursor {

        Cursor(boolean descending) {
            super(Int2FloatTreeMap.this.tree, descending);
        }

        @Override
        public void next() {
            advance();
        }

        @Override
        public int key() {
            return current().keys[slot];
        }

        @Override
        public float value() {
            return current().values[slot];
        }

        @Override
        public void value(float value) {
            current().values[slot] = value;
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements Int2FloatSortedMap {

        @Override
        public int size() {
            return Int2FloatTreeMap.this.size();
        }

        @Override
        public float get(int key) {
            return Int2FloatTreeMap.this.get(key);
        }

        @Override
        public float getOrDefault(int key, float fallback) {
            return Int2FloatTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalDouble getOptional(int key) {
            return Int2FloatTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(int key) {
            return Int2FloatTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(float value) {
            return Int2FloatTreeMap.this.containsValue(value);
        }

        @Override
        public float put(int key, float value) {
            return Int2FloatTreeMap.this.put(key, value);
        }

        @Override
        public float putIfAbsent(int key, float value) {
            return Int2FloatTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public float remove(int key) {
            return Int2FloatTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Int2FloatTreeMap.this.clear();
        }

        @Override
        public float addAndGet(int key, float delta) {
            return Int2FloatTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public float getAndAdd(int key, float delta) {
            return Int2FloatTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public float updateAndGet(int key, FloatUnaryOperator update) {
            return Int2FloatTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public float getAndUpdate(int key, FloatUnaryOperator update) {
            return Int2FloatTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public float computeIfAbsent(int key, IntToFloatFunction mapping) {
            return Int2FloatTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public float computeIfPresent(int key, IntFloatToFloatFunction remapping) {
            return Int2FloatTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public float merge(int key, float value, FloatBinaryOperator remapping) {
            return Int2FloatTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(IntFloatPredicate filter) {
            return Int2FloatTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(IntFloatConsumer action) {
            Int2FloatTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(IntFloatPredicate action) {
            return Int2FloatTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public IntStream keyStream() {
            return Int2FloatTreeMap.this.keyStream(true);
        }

        @Override
        public DoubleStream valueStream() {
            return Int2FloatTreeMap.this.valueStream(true);
        }

        @Override
        public Int2FloatCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Integer, Float> asMap() {
            return new Int2FloatMapView(this);
        }

        @Override
        public int firstKey() {
            return Int2FloatTreeMap.this.lastKey();
        }

        @Override
        public int lastKey() {
            return Int2FloatTreeMap.this.firstKey();
        }

        @Override
        public int floorKey(int key, int fallback) {
            return Int2FloatTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public int ceilingKey(int key, int fallback) {
            return Int2FloatTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public int lowerKey(int key, int fallback) {
            return Int2FloatTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public int higherKey(int key, int fallback) {
            return Int2FloatTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public IntComparator comparator() {
            return comparator == null ? (a, b) -> Integer.compare(b, a) : comparator.reversed();
        }

        @Override
        public Int2FloatSortedMap reversed() {
            return Int2FloatTreeMap.this;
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
