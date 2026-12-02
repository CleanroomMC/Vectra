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
import com.cleanroommc.vectra.api.function.FloatComparator;
import com.cleanroommc.vectra.api.function.FloatToBooleanFunction;
import com.cleanroommc.vectra.api.map.floats.Float2BooleanCursor;
import com.cleanroommc.vectra.api.map.floats.Float2BooleanMap;
import com.cleanroommc.vectra.api.map.floats.Float2BooleanSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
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
 * B+ tree {@link Float2BooleanSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Float2BooleanHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Float2BooleanTreeMap implements Float2BooleanSortedMap {

    private final FloatComparator comparator;
    private final BPlusTree<float[], boolean[]> tree = new BPlusTree<>(float[]::new, boolean[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Float2BooleanTreeMap() {
        this((FloatComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Float2BooleanTreeMap(FloatComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Float2BooleanTreeMap(Float2BooleanMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean get(float key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? false : page.values[node];
    }

    @Override
    public boolean getOrDefault(float key, boolean fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalInt getOptional(float key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalInt.empty() : OptionalInt.of((page.values[node] ? 1 : 0));
    }

    @Override
    public boolean containsKey(float key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(boolean value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public boolean put(float key, boolean value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            boolean old = page.values[node];
            page.values[node] = value;
            return old;
        }
        insert(page, ~node, key, value);
        return false;
    }

    @Override
    public boolean putIfAbsent(float key, boolean value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return false;
    }

    @Override
    public boolean remove(float key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return false;
        }
        boolean old = page.values[node];
        tree.removeAt(page, node);
        size--;
        return old;
    }

    @Override
    public boolean updateAndGet(float key, BooleanUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = update.applyAsBoolean(page.values[node]);
        }
        boolean value = update.applyAsBoolean(false);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public boolean getAndUpdate(float key, BooleanUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            boolean old = page.values[node];
            page.values[node] = update.applyAsBoolean(old);
            return old;
        }
        insert(page, ~node, key, update.applyAsBoolean(false));
        return false;
    }

    @Override
    public boolean computeIfAbsent(float key, FloatToBooleanFunction mapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        boolean value = mapping.applyAsBoolean(key);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public boolean computeIfPresent(float key, FloatBooleanToBooleanFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return false;
        }
        return page.values[node] = remapping.applyAsBoolean(key, page.values[node]);
    }

    @Override
    public boolean merge(float key, boolean value, BooleanBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsBoolean(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(FloatBooleanConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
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

    @Override
    public void clear() {
        if (size != 0) {
            tree.clear();
            size = 0;
        }
    }

    @Override
    public boolean forEachWhile(FloatBooleanPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(FloatBooleanPredicate action, boolean descending) {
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
                        action.accept(cursor.value() ? 1 : 0);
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
    public Float2BooleanSortedMap reversed() {
        return new Reversed();
    }

    private Page<float[], boolean[]> leaf(float key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<float[], boolean[]> page, int count, float key) {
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

    private void insert(Page<float[], boolean[]> page, int i, float key, boolean value) {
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

    private final class Cursor extends BPlusTree.Traversal<float[], boolean[]> implements Float2BooleanCursor {

        Cursor(boolean descending) {
            super(Float2BooleanTreeMap.this.tree, descending);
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
        public boolean value() {
            return current().values[slot];
        }

        @Override
        public void value(boolean value) {
            current().values[slot] = value;
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements Float2BooleanSortedMap {

        @Override
        public int size() {
            return Float2BooleanTreeMap.this.size();
        }

        @Override
        public boolean get(float key) {
            return Float2BooleanTreeMap.this.get(key);
        }

        @Override
        public boolean getOrDefault(float key, boolean fallback) {
            return Float2BooleanTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(float key) {
            return Float2BooleanTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(float key) {
            return Float2BooleanTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(boolean value) {
            return Float2BooleanTreeMap.this.containsValue(value);
        }

        @Override
        public boolean put(float key, boolean value) {
            return Float2BooleanTreeMap.this.put(key, value);
        }

        @Override
        public boolean putIfAbsent(float key, boolean value) {
            return Float2BooleanTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public boolean remove(float key) {
            return Float2BooleanTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Float2BooleanTreeMap.this.clear();
        }

        @Override
        public boolean updateAndGet(float key, BooleanUnaryOperator update) {
            return Float2BooleanTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public boolean getAndUpdate(float key, BooleanUnaryOperator update) {
            return Float2BooleanTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public boolean computeIfAbsent(float key, FloatToBooleanFunction mapping) {
            return Float2BooleanTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public boolean computeIfPresent(float key, FloatBooleanToBooleanFunction remapping) {
            return Float2BooleanTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public boolean merge(float key, boolean value, BooleanBinaryOperator remapping) {
            return Float2BooleanTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(FloatBooleanPredicate filter) {
            return Float2BooleanTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(FloatBooleanConsumer action) {
            Float2BooleanTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(FloatBooleanPredicate action) {
            return Float2BooleanTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public DoubleStream keyStream() {
            return Float2BooleanTreeMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Float2BooleanTreeMap.this.valueStream(true);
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
            return Float2BooleanTreeMap.this.lastKey();
        }

        @Override
        public float lastKey() {
            return Float2BooleanTreeMap.this.firstKey();
        }

        @Override
        public float floorKey(float key, float fallback) {
            return Float2BooleanTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public float ceilingKey(float key, float fallback) {
            return Float2BooleanTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public float lowerKey(float key, float fallback) {
            return Float2BooleanTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public float higherKey(float key, float fallback) {
            return Float2BooleanTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public FloatComparator comparator() {
            return comparator == null ? (a, b) -> Float.compare(b, a) : comparator.reversed();
        }

        @Override
        public Float2BooleanSortedMap reversed() {
            return Float2BooleanTreeMap.this;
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
