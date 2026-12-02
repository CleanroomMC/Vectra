/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.doubles;

import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.function.DoubleLongConsumer;
import com.cleanroommc.vectra.api.function.DoubleLongPredicate;
import com.cleanroommc.vectra.api.function.DoubleLongToLongFunction;
import com.cleanroommc.vectra.api.map.doubles.Double2LongCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2LongMap;
import com.cleanroommc.vectra.api.map.doubles.Double2LongSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.doubles.Double2LongMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalLong;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleToLongFunction;
import java.util.function.LongBinaryOperator;
import java.util.function.LongConsumer;
import java.util.function.LongUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.LongStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Double2LongSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Double2LongHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Double2LongTreeMap implements Double2LongSortedMap {

    private final DoubleComparator comparator;
    private final BPlusTree<double[], long[]> tree = new BPlusTree<>(double[]::new, long[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Double2LongTreeMap() {
        this((DoubleComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Double2LongTreeMap(DoubleComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Double2LongTreeMap(Double2LongMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public long get(double key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public long getOrDefault(double key, long fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalLong getOptional(double key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalLong.empty() : OptionalLong.of(page.values[node]);
    }

    @Override
    public boolean containsKey(double key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(long value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public long put(double key, long value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            long old = page.values[node];
            page.values[node] = value;
            return old;
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public long putIfAbsent(double key, long value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public long remove(double key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        long old = page.values[node];
        tree.removeAt(page, node);
        size--;
        return old;
    }

    @Override
    public long addAndGet(double key, long delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public long getAndAdd(double key, long delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            long old = page.values[node];
            page.values[node] = old + delta;
            return old;
        }
        insert(page, ~node, key, delta);
        return 0;
    }

    @Override
    public long updateAndGet(double key, LongUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = update.applyAsLong(page.values[node]);
        }
        long value = update.applyAsLong(0);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public long getAndUpdate(double key, LongUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            long old = page.values[node];
            page.values[node] = update.applyAsLong(old);
            return old;
        }
        insert(page, ~node, key, update.applyAsLong(0));
        return 0;
    }

    @Override
    public long computeIfAbsent(double key, DoubleToLongFunction mapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        long value = mapping.applyAsLong(key);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public long computeIfPresent(double key, DoubleLongToLongFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsLong(key, page.values[node]);
    }

    @Override
    public long merge(double key, long value, LongBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsLong(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(DoubleLongConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(DoubleLongPredicate filter) {
        int before = size;
        for (Double2LongCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Double, Long> asMap() {
        return new Double2LongMapView(this);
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
    public boolean forEachWhile(DoubleLongPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(DoubleLongPredicate action, boolean descending) {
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
    public LongStream valueStream() {
        return valueStream(false);
    }

    private LongStream valueStream(boolean descending) {
        return StreamSupport.longStream(new Spliterators.AbstractLongSpliterator(size,
                        Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.SIZED) {

                    private final Cursor cursor = new Cursor(descending);

                    @Override
                    public boolean tryAdvance(LongConsumer action) {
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
    public Double2LongCursor cursor() {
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
    public Double2LongSortedMap reversed() {
        return new Reversed();
    }

    private Page<double[], long[]> leaf(double key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<double[], long[]> page, int count, double key) {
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

    private void insert(Page<double[], long[]> page, int i, double key, long value) {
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

    private final class Cursor extends BPlusTree.Traversal<double[], long[]> implements Double2LongCursor {

        Cursor(boolean descending) {
            super(Double2LongTreeMap.this.tree, descending);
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
        public long value() {
            return current().values[slot];
        }

        @Override
        public void value(long value) {
            current().values[slot] = value;
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements Double2LongSortedMap {

        @Override
        public int size() {
            return Double2LongTreeMap.this.size();
        }

        @Override
        public long get(double key) {
            return Double2LongTreeMap.this.get(key);
        }

        @Override
        public long getOrDefault(double key, long fallback) {
            return Double2LongTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalLong getOptional(double key) {
            return Double2LongTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(double key) {
            return Double2LongTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(long value) {
            return Double2LongTreeMap.this.containsValue(value);
        }

        @Override
        public long put(double key, long value) {
            return Double2LongTreeMap.this.put(key, value);
        }

        @Override
        public long putIfAbsent(double key, long value) {
            return Double2LongTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public long remove(double key) {
            return Double2LongTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Double2LongTreeMap.this.clear();
        }

        @Override
        public long addAndGet(double key, long delta) {
            return Double2LongTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public long getAndAdd(double key, long delta) {
            return Double2LongTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public long updateAndGet(double key, LongUnaryOperator update) {
            return Double2LongTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public long getAndUpdate(double key, LongUnaryOperator update) {
            return Double2LongTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public long computeIfAbsent(double key, DoubleToLongFunction mapping) {
            return Double2LongTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public long computeIfPresent(double key, DoubleLongToLongFunction remapping) {
            return Double2LongTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public long merge(double key, long value, LongBinaryOperator remapping) {
            return Double2LongTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(DoubleLongPredicate filter) {
            return Double2LongTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(DoubleLongConsumer action) {
            Double2LongTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(DoubleLongPredicate action) {
            return Double2LongTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public DoubleStream keyStream() {
            return Double2LongTreeMap.this.keyStream(true);
        }

        @Override
        public LongStream valueStream() {
            return Double2LongTreeMap.this.valueStream(true);
        }

        @Override
        public Double2LongCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Double, Long> asMap() {
            return new Double2LongMapView(this);
        }

        @Override
        public double firstKey() {
            return Double2LongTreeMap.this.lastKey();
        }

        @Override
        public double lastKey() {
            return Double2LongTreeMap.this.firstKey();
        }

        @Override
        public double floorKey(double key, double fallback) {
            return Double2LongTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public double ceilingKey(double key, double fallback) {
            return Double2LongTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public double lowerKey(double key, double fallback) {
            return Double2LongTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public double higherKey(double key, double fallback) {
            return Double2LongTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public DoubleComparator comparator() {
            return comparator == null ? (a, b) -> Double.compare(b, a) : comparator.reversed();
        }

        @Override
        public Double2LongSortedMap reversed() {
            return Double2LongTreeMap.this;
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
