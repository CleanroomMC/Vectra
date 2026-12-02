/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.doubles;

import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.function.DoubleShortConsumer;
import com.cleanroommc.vectra.api.function.DoubleShortPredicate;
import com.cleanroommc.vectra.api.function.DoubleShortToShortFunction;
import com.cleanroommc.vectra.api.function.DoubleToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.doubles.Double2ShortCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2ShortMap;
import com.cleanroommc.vectra.api.map.doubles.Double2ShortSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.doubles.Double2ShortMapView;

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
 * B+ tree {@link Double2ShortSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Double2ShortHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Double2ShortTreeMap implements Double2ShortSortedMap {

    private final DoubleComparator comparator;
    private final BPlusTree<double[], short[]> tree = new BPlusTree<>(double[]::new, short[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Double2ShortTreeMap() {
        this((DoubleComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Double2ShortTreeMap(DoubleComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Double2ShortTreeMap(Double2ShortMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public short get(double key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public short getOrDefault(double key, short fallback) {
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
    public boolean containsValue(short value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public short put(double key, short value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            short old = page.values[node];
            page.values[node] = value;
            return old;
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public short putIfAbsent(double key, short value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public short remove(double key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        short old = page.values[node];
        tree.removeAt(page, node);
        size--;
        return old;
    }

    @Override
    public short addAndGet(double key, short delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public short getAndAdd(double key, short delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            short old = page.values[node];
            page.values[node] = (short) (old + delta);
            return old;
        }
        insert(page, ~node, key, delta);
        return 0;
    }

    @Override
    public short updateAndGet(double key, ShortUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = update.applyAsShort(page.values[node]);
        }
        short value = update.applyAsShort((short) 0);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public short getAndUpdate(double key, ShortUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            short old = page.values[node];
            page.values[node] = update.applyAsShort(old);
            return old;
        }
        insert(page, ~node, key, update.applyAsShort((short) 0));
        return 0;
    }

    @Override
    public short computeIfAbsent(double key, DoubleToShortFunction mapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        short value = mapping.applyAsShort(key);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public short computeIfPresent(double key, DoubleShortToShortFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsShort(key, page.values[node]);
    }

    @Override
    public short merge(double key, short value, ShortBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsShort(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(DoubleShortConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(DoubleShortPredicate filter) {
        int before = size;
        for (Double2ShortCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Double, Short> asMap() {
        return new Double2ShortMapView(this);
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
    public boolean forEachWhile(DoubleShortPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(DoubleShortPredicate action, boolean descending) {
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
    public Double2ShortCursor cursor() {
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
    public Double2ShortSortedMap reversed() {
        return new Reversed();
    }

    private Page<double[], short[]> leaf(double key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<double[], short[]> page, int count, double key) {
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

    private void insert(Page<double[], short[]> page, int i, double key, short value) {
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

    private final class Cursor extends BPlusTree.Traversal<double[], short[]> implements Double2ShortCursor {

        Cursor(boolean descending) {
            super(Double2ShortTreeMap.this.tree, descending);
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
        public short value() {
            return current().values[slot];
        }

        @Override
        public void value(short value) {
            current().values[slot] = value;
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements Double2ShortSortedMap {

        @Override
        public int size() {
            return Double2ShortTreeMap.this.size();
        }

        @Override
        public short get(double key) {
            return Double2ShortTreeMap.this.get(key);
        }

        @Override
        public short getOrDefault(double key, short fallback) {
            return Double2ShortTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(double key) {
            return Double2ShortTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(double key) {
            return Double2ShortTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(short value) {
            return Double2ShortTreeMap.this.containsValue(value);
        }

        @Override
        public short put(double key, short value) {
            return Double2ShortTreeMap.this.put(key, value);
        }

        @Override
        public short putIfAbsent(double key, short value) {
            return Double2ShortTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public short remove(double key) {
            return Double2ShortTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Double2ShortTreeMap.this.clear();
        }

        @Override
        public short addAndGet(double key, short delta) {
            return Double2ShortTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public short getAndAdd(double key, short delta) {
            return Double2ShortTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public short updateAndGet(double key, ShortUnaryOperator update) {
            return Double2ShortTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public short getAndUpdate(double key, ShortUnaryOperator update) {
            return Double2ShortTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public short computeIfAbsent(double key, DoubleToShortFunction mapping) {
            return Double2ShortTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public short computeIfPresent(double key, DoubleShortToShortFunction remapping) {
            return Double2ShortTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public short merge(double key, short value, ShortBinaryOperator remapping) {
            return Double2ShortTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(DoubleShortPredicate filter) {
            return Double2ShortTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(DoubleShortConsumer action) {
            Double2ShortTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(DoubleShortPredicate action) {
            return Double2ShortTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public DoubleStream keyStream() {
            return Double2ShortTreeMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Double2ShortTreeMap.this.valueStream(true);
        }

        @Override
        public Double2ShortCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Double, Short> asMap() {
            return new Double2ShortMapView(this);
        }

        @Override
        public double firstKey() {
            return Double2ShortTreeMap.this.lastKey();
        }

        @Override
        public double lastKey() {
            return Double2ShortTreeMap.this.firstKey();
        }

        @Override
        public double floorKey(double key, double fallback) {
            return Double2ShortTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public double ceilingKey(double key, double fallback) {
            return Double2ShortTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public double lowerKey(double key, double fallback) {
            return Double2ShortTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public double higherKey(double key, double fallback) {
            return Double2ShortTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public DoubleComparator comparator() {
            return comparator == null ? (a, b) -> Double.compare(b, a) : comparator.reversed();
        }

        @Override
        public Double2ShortSortedMap reversed() {
            return Double2ShortTreeMap.this;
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
