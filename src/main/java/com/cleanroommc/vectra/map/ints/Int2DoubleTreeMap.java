/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.ints;

import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.function.IntDoubleConsumer;
import com.cleanroommc.vectra.api.function.IntDoublePredicate;
import com.cleanroommc.vectra.api.function.IntDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.map.ints.Int2DoubleCursor;
import com.cleanroommc.vectra.api.map.ints.Int2DoubleMap;
import com.cleanroommc.vectra.api.map.ints.Int2DoubleSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.ints.Int2DoubleMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleUnaryOperator;
import java.util.function.IntConsumer;
import java.util.function.IntToDoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Int2DoubleSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Int2DoubleHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Int2DoubleTreeMap implements Int2DoubleSortedMap {

    private final IntComparator comparator;
    private final BPlusTree<int[], double[]> tree = new BPlusTree<>(int[]::new, double[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Int2DoubleTreeMap() {
        this((IntComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Int2DoubleTreeMap(IntComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Int2DoubleTreeMap(Int2DoubleMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public double get(int key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public double getOrDefault(int key, double fallback) {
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
    public boolean containsValue(double value) {
        return !forEachWhile((_, v) -> Double.doubleToLongBits(v) != Double.doubleToLongBits(value));
    }

    @Override
    public double put(int key, double value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            double old = page.values[node];
            page.values[node] = value;
            return old;
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public double putIfAbsent(int key, double value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public double remove(int key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        double old = page.values[node];
        tree.removeAt(page, node);
        size--;
        return old;
    }

    @Override
    public double addAndGet(int key, double delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public double getAndAdd(int key, double delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            double old = page.values[node];
            page.values[node] = old + delta;
            return old;
        }
        insert(page, ~node, key, delta);
        return 0;
    }

    @Override
    public double updateAndGet(int key, DoubleUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = update.applyAsDouble(page.values[node]);
        }
        double value = update.applyAsDouble(0);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public double getAndUpdate(int key, DoubleUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            double old = page.values[node];
            page.values[node] = update.applyAsDouble(old);
            return old;
        }
        insert(page, ~node, key, update.applyAsDouble(0));
        return 0;
    }

    @Override
    public double computeIfAbsent(int key, IntToDoubleFunction mapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        double value = mapping.applyAsDouble(key);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public double computeIfPresent(int key, IntDoubleToDoubleFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsDouble(key, page.values[node]);
    }

    @Override
    public double merge(int key, double value, DoubleBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsDouble(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(IntDoubleConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(IntDoublePredicate filter) {
        int before = size;
        for (Int2DoubleCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Integer, Double> asMap() {
        return new Int2DoubleMapView(this);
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
    public boolean forEachWhile(IntDoublePredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(IntDoublePredicate action, boolean descending) {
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
    public Int2DoubleCursor cursor() {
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
    public Int2DoubleSortedMap reversed() {
        return new Reversed();
    }

    private Page<int[], double[]> leaf(int key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<int[], double[]> page, int count, int key) {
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

    private void insert(Page<int[], double[]> page, int i, int key, double value) {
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

    private final class Cursor extends BPlusTree.Traversal<int[], double[]> implements Int2DoubleCursor {

        Cursor(boolean descending) {
            super(Int2DoubleTreeMap.this.tree, descending);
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
        public double value() {
            return current().values[slot];
        }

        @Override
        public void value(double value) {
            current().values[slot] = value;
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements Int2DoubleSortedMap {

        @Override
        public int size() {
            return Int2DoubleTreeMap.this.size();
        }

        @Override
        public double get(int key) {
            return Int2DoubleTreeMap.this.get(key);
        }

        @Override
        public double getOrDefault(int key, double fallback) {
            return Int2DoubleTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalDouble getOptional(int key) {
            return Int2DoubleTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(int key) {
            return Int2DoubleTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(double value) {
            return Int2DoubleTreeMap.this.containsValue(value);
        }

        @Override
        public double put(int key, double value) {
            return Int2DoubleTreeMap.this.put(key, value);
        }

        @Override
        public double putIfAbsent(int key, double value) {
            return Int2DoubleTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public double remove(int key) {
            return Int2DoubleTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Int2DoubleTreeMap.this.clear();
        }

        @Override
        public double addAndGet(int key, double delta) {
            return Int2DoubleTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public double getAndAdd(int key, double delta) {
            return Int2DoubleTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public double updateAndGet(int key, DoubleUnaryOperator update) {
            return Int2DoubleTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public double getAndUpdate(int key, DoubleUnaryOperator update) {
            return Int2DoubleTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public double computeIfAbsent(int key, IntToDoubleFunction mapping) {
            return Int2DoubleTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public double computeIfPresent(int key, IntDoubleToDoubleFunction remapping) {
            return Int2DoubleTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public double merge(int key, double value, DoubleBinaryOperator remapping) {
            return Int2DoubleTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(IntDoublePredicate filter) {
            return Int2DoubleTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(IntDoubleConsumer action) {
            Int2DoubleTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(IntDoublePredicate action) {
            return Int2DoubleTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public IntStream keyStream() {
            return Int2DoubleTreeMap.this.keyStream(true);
        }

        @Override
        public DoubleStream valueStream() {
            return Int2DoubleTreeMap.this.valueStream(true);
        }

        @Override
        public Int2DoubleCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Integer, Double> asMap() {
            return new Int2DoubleMapView(this);
        }

        @Override
        public int firstKey() {
            return Int2DoubleTreeMap.this.lastKey();
        }

        @Override
        public int lastKey() {
            return Int2DoubleTreeMap.this.firstKey();
        }

        @Override
        public int floorKey(int key, int fallback) {
            return Int2DoubleTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public int ceilingKey(int key, int fallback) {
            return Int2DoubleTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public int lowerKey(int key, int fallback) {
            return Int2DoubleTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public int higherKey(int key, int fallback) {
            return Int2DoubleTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public IntComparator comparator() {
            return comparator == null ? (a, b) -> Integer.compare(b, a) : comparator.reversed();
        }

        @Override
        public Int2DoubleSortedMap reversed() {
            return Int2DoubleTreeMap.this;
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
