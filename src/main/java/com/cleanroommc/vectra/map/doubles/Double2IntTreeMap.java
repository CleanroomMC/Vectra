/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.doubles;

import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.function.DoubleIntConsumer;
import com.cleanroommc.vectra.api.function.DoubleIntPredicate;
import com.cleanroommc.vectra.api.function.DoubleIntToIntFunction;
import com.cleanroommc.vectra.api.map.doubles.Double2IntCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2IntMap;
import com.cleanroommc.vectra.api.map.doubles.Double2IntSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.doubles.Double2IntMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleToIntFunction;
import java.util.function.IntBinaryOperator;
import java.util.function.IntConsumer;
import java.util.function.IntUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Double2IntSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Double2IntHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Double2IntTreeMap implements Double2IntSortedMap {

    private final DoubleComparator comparator;
    private final BPlusTree<double[], int[]> tree = new BPlusTree<>(double[]::new, int[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Double2IntTreeMap() {
        this((DoubleComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Double2IntTreeMap(DoubleComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Double2IntTreeMap(Double2IntMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public int get(double key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public int getOrDefault(double key, int fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalInt getOptional(double key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalInt.empty() : OptionalInt.of(page.values[node]);
    }

    @Override
    public boolean containsKey(double key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(int value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public int put(double key, int value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            int old = page.values[node];
            page.values[node] = value;
            return old;
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public int putIfAbsent(double key, int value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public int remove(double key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        int old = page.values[node];
        tree.removeAt(page, node);
        size--;
        return old;
    }

    @Override
    public int addAndGet(double key, int delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public int getAndAdd(double key, int delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            int old = page.values[node];
            page.values[node] = old + delta;
            return old;
        }
        insert(page, ~node, key, delta);
        return 0;
    }

    @Override
    public int updateAndGet(double key, IntUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = update.applyAsInt(page.values[node]);
        }
        int value = update.applyAsInt(0);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public int getAndUpdate(double key, IntUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            int old = page.values[node];
            page.values[node] = update.applyAsInt(old);
            return old;
        }
        insert(page, ~node, key, update.applyAsInt(0));
        return 0;
    }

    @Override
    public int computeIfAbsent(double key, DoubleToIntFunction mapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        int value = mapping.applyAsInt(key);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public int computeIfPresent(double key, DoubleIntToIntFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsInt(key, page.values[node]);
    }

    @Override
    public int merge(double key, int value, IntBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsInt(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(DoubleIntConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(DoubleIntPredicate filter) {
        int before = size;
        for (Double2IntCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Double, Integer> asMap() {
        return new Double2IntMapView(this);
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
    public boolean forEachWhile(DoubleIntPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(DoubleIntPredicate action, boolean descending) {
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
    public DoubleStream keyStream() {
        return keyStream(false);
    }

    private DoubleStream keyStream(boolean descending) {
        return StreamSupport.doubleStream(new Spliterators.AbstractDoubleSpliterator(size,
                        Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.SIZED) {

                    private final Cursor cursor = new Cursor(descending);

                    @Override
                    public boolean tryAdvance(DoubleConsumer action) {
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
    public IntStream valueStream() {
        return valueStream(false);
    }

    private IntStream valueStream(boolean descending) {
        return StreamSupport.intStream(new Spliterators.AbstractIntSpliterator(size,
                        Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.SIZED) {

                    private final Cursor cursor = new Cursor(descending);

                    @Override
                    public boolean tryAdvance(IntConsumer action) {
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
    public Double2IntCursor cursor() {
        return new Cursor(false);
    }

    @Override
    public double firstKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public double lastKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public double floorKey(double key, double fallback) {
        return bound(key, true, true, fallback);
    }

    @Override
    public double ceilingKey(double key, double fallback) {
        return bound(key, false, true, fallback);
    }

    @Override
    public double lowerKey(double key, double fallback) {
        return bound(key, true, false, fallback);
    }

    @Override
    public double higherKey(double key, double fallback) {
        return bound(key, false, false, fallback);
    }

    @Override
    public DoubleComparator comparator() {
        return comparator;
    }

    @Override
    public Double2IntSortedMap reversed() {
        return new Reversed();
    }

    private Page<double[], int[]> leaf(double key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<double[], int[]> page, int count, double key) {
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

    private void insert(Page<double[], int[]> page, int i, double key, int value) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        page.values[i] = value;
        tree.inserted(page, i);
        size++;
    }

    private double bound(double key, boolean floor, boolean inclusive, double fallback) {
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

    private final class Cursor extends BPlusTree.Traversal<double[], int[]> implements Double2IntCursor {

        Cursor(boolean descending) {
            super(Double2IntTreeMap.this.tree, descending);
        }

        @Override
        public void next() {
            advance();
        }

        @Override
        public double key() {
            return current().keys[slot];
        }

        @Override
        public int value() {
            return current().values[slot];
        }

        @Override
        public void value(int value) {
            current().values[slot] = value;
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements Double2IntSortedMap {

        @Override
        public int size() {
            return Double2IntTreeMap.this.size();
        }

        @Override
        public int get(double key) {
            return Double2IntTreeMap.this.get(key);
        }

        @Override
        public int getOrDefault(double key, int fallback) {
            return Double2IntTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(double key) {
            return Double2IntTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(double key) {
            return Double2IntTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(int value) {
            return Double2IntTreeMap.this.containsValue(value);
        }

        @Override
        public int put(double key, int value) {
            return Double2IntTreeMap.this.put(key, value);
        }

        @Override
        public int putIfAbsent(double key, int value) {
            return Double2IntTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public int remove(double key) {
            return Double2IntTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Double2IntTreeMap.this.clear();
        }

        @Override
        public int addAndGet(double key, int delta) {
            return Double2IntTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public int getAndAdd(double key, int delta) {
            return Double2IntTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public int updateAndGet(double key, IntUnaryOperator update) {
            return Double2IntTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public int getAndUpdate(double key, IntUnaryOperator update) {
            return Double2IntTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public int computeIfAbsent(double key, DoubleToIntFunction mapping) {
            return Double2IntTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public int computeIfPresent(double key, DoubleIntToIntFunction remapping) {
            return Double2IntTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public int merge(double key, int value, IntBinaryOperator remapping) {
            return Double2IntTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(DoubleIntPredicate filter) {
            return Double2IntTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(DoubleIntConsumer action) {
            Double2IntTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(DoubleIntPredicate action) {
            return Double2IntTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public DoubleStream keyStream() {
            return Double2IntTreeMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Double2IntTreeMap.this.valueStream(true);
        }

        @Override
        public Double2IntCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Double, Integer> asMap() {
            return new Double2IntMapView(this);
        }

        @Override
        public double firstKey() {
            return Double2IntTreeMap.this.lastKey();
        }

        @Override
        public double lastKey() {
            return Double2IntTreeMap.this.firstKey();
        }

        @Override
        public double floorKey(double key, double fallback) {
            return Double2IntTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public double ceilingKey(double key, double fallback) {
            return Double2IntTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public double lowerKey(double key, double fallback) {
            return Double2IntTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public double higherKey(double key, double fallback) {
            return Double2IntTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public DoubleComparator comparator() {
            return comparator == null ? (a, b) -> Double.compare(b, a) : comparator.reversed();
        }

        @Override
        public Double2IntSortedMap reversed() {
            return Double2IntTreeMap.this;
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
