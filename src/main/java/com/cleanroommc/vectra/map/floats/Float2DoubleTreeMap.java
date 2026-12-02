/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.floats;

import com.cleanroommc.vectra.api.function.FloatComparator;
import com.cleanroommc.vectra.api.function.FloatDoubleConsumer;
import com.cleanroommc.vectra.api.function.FloatDoublePredicate;
import com.cleanroommc.vectra.api.function.FloatDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.function.FloatToDoubleFunction;
import com.cleanroommc.vectra.api.map.floats.Float2DoubleCursor;
import com.cleanroommc.vectra.api.map.floats.Float2DoubleMap;
import com.cleanroommc.vectra.api.map.floats.Float2DoubleSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.floats.Float2DoubleMapView;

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
 * B+ tree {@link Float2DoubleSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Float2DoubleHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Float2DoubleTreeMap implements Float2DoubleSortedMap {

    private final FloatComparator comparator;
    private final BPlusTree<float[], double[]> tree = new BPlusTree<>(float[]::new, double[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Float2DoubleTreeMap() {
        this((FloatComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Float2DoubleTreeMap(FloatComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Float2DoubleTreeMap(Float2DoubleMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public double get(float key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public double getOrDefault(float key, double fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalDouble getOptional(float key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalDouble.empty() : OptionalDouble.of(page.values[node]);
    }

    @Override
    public boolean containsKey(float key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(double value) {
        return !forEachWhile((_, v) -> Double.doubleToLongBits(v) != Double.doubleToLongBits(value));
    }

    @Override
    public double put(float key, double value) {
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
    public double putIfAbsent(float key, double value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public double remove(float key) {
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
    public double addAndGet(float key, double delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public double getAndAdd(float key, double delta) {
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
    public double updateAndGet(float key, DoubleUnaryOperator update) {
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
    public double getAndUpdate(float key, DoubleUnaryOperator update) {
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
    public double computeIfAbsent(float key, FloatToDoubleFunction mapping) {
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
    public double computeIfPresent(float key, FloatDoubleToDoubleFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsDouble(key, page.values[node]);
    }

    @Override
    public double merge(float key, double value, DoubleBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsDouble(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(FloatDoubleConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(FloatDoublePredicate filter) {
        int before = size;
        for (Float2DoubleCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Float, Double> asMap() {
        return new Float2DoubleMapView(this);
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
    public boolean forEachWhile(FloatDoublePredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(FloatDoublePredicate action, boolean descending) {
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
    public Float2DoubleCursor cursor() {
        return new Cursor(false);
    }

    @Override
    public float firstKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public float lastKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public float floorKey(float key, float fallback) {
        return bound(key, true, true, fallback);
    }

    @Override
    public float ceilingKey(float key, float fallback) {
        return bound(key, false, true, fallback);
    }

    @Override
    public float lowerKey(float key, float fallback) {
        return bound(key, true, false, fallback);
    }

    @Override
    public float higherKey(float key, float fallback) {
        return bound(key, false, false, fallback);
    }

    @Override
    public FloatComparator comparator() {
        return comparator;
    }

    @Override
    public Float2DoubleSortedMap reversed() {
        return new Reversed();
    }

    private Page<float[], double[]> leaf(float key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<float[], double[]> page, int count, float key) {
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

    private void insert(Page<float[], double[]> page, int i, float key, double value) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        page.values[i] = value;
        tree.inserted(page, i);
        size++;
    }

    private float bound(float key, boolean floor, boolean inclusive, float fallback) {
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

    private final class Cursor extends BPlusTree.Traversal<float[], double[]> implements Float2DoubleCursor {

        Cursor(boolean descending) {
            super(Float2DoubleTreeMap.this.tree, descending);
        }

        @Override
        public void next() {
            advance();
        }

        @Override
        public float key() {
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

    private final class Reversed implements Float2DoubleSortedMap {

        @Override
        public int size() {
            return Float2DoubleTreeMap.this.size();
        }

        @Override
        public double get(float key) {
            return Float2DoubleTreeMap.this.get(key);
        }

        @Override
        public double getOrDefault(float key, double fallback) {
            return Float2DoubleTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalDouble getOptional(float key) {
            return Float2DoubleTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(float key) {
            return Float2DoubleTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(double value) {
            return Float2DoubleTreeMap.this.containsValue(value);
        }

        @Override
        public double put(float key, double value) {
            return Float2DoubleTreeMap.this.put(key, value);
        }

        @Override
        public double putIfAbsent(float key, double value) {
            return Float2DoubleTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public double remove(float key) {
            return Float2DoubleTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Float2DoubleTreeMap.this.clear();
        }

        @Override
        public double addAndGet(float key, double delta) {
            return Float2DoubleTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public double getAndAdd(float key, double delta) {
            return Float2DoubleTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public double updateAndGet(float key, DoubleUnaryOperator update) {
            return Float2DoubleTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public double getAndUpdate(float key, DoubleUnaryOperator update) {
            return Float2DoubleTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public double computeIfAbsent(float key, FloatToDoubleFunction mapping) {
            return Float2DoubleTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public double computeIfPresent(float key, FloatDoubleToDoubleFunction remapping) {
            return Float2DoubleTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public double merge(float key, double value, DoubleBinaryOperator remapping) {
            return Float2DoubleTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(FloatDoublePredicate filter) {
            return Float2DoubleTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(FloatDoubleConsumer action) {
            Float2DoubleTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(FloatDoublePredicate action) {
            return Float2DoubleTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public DoubleStream keyStream() {
            return Float2DoubleTreeMap.this.keyStream(true);
        }

        @Override
        public DoubleStream valueStream() {
            return Float2DoubleTreeMap.this.valueStream(true);
        }

        @Override
        public Float2DoubleCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Float, Double> asMap() {
            return new Float2DoubleMapView(this);
        }

        @Override
        public float firstKey() {
            return Float2DoubleTreeMap.this.lastKey();
        }

        @Override
        public float lastKey() {
            return Float2DoubleTreeMap.this.firstKey();
        }

        @Override
        public float floorKey(float key, float fallback) {
            return Float2DoubleTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public float ceilingKey(float key, float fallback) {
            return Float2DoubleTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public float lowerKey(float key, float fallback) {
            return Float2DoubleTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public float higherKey(float key, float fallback) {
            return Float2DoubleTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public FloatComparator comparator() {
            return comparator == null ? (a, b) -> Float.compare(b, a) : comparator.reversed();
        }

        @Override
        public Float2DoubleSortedMap reversed() {
            return Float2DoubleTreeMap.this;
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
