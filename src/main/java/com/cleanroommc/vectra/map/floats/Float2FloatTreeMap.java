/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.floats;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatComparator;
import com.cleanroommc.vectra.api.function.FloatFloatConsumer;
import com.cleanroommc.vectra.api.function.FloatFloatPredicate;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.map.floats.Float2FloatCursor;
import com.cleanroommc.vectra.api.map.floats.Float2FloatMap;
import com.cleanroommc.vectra.api.map.floats.Float2FloatSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.floats.Float2FloatMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.DoubleConsumer;
import java.util.stream.DoubleStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Float2FloatSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Float2FloatHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Float2FloatTreeMap implements Float2FloatSortedMap {

    private final FloatComparator comparator;
    private final BPlusTree<float[], float[]> tree = new BPlusTree<>(float[]::new, float[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Float2FloatTreeMap() {
        this((FloatComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Float2FloatTreeMap(FloatComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Float2FloatTreeMap(Float2FloatMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public float get(float key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public float getOrDefault(float key, float fallback) {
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
    public boolean containsValue(float value) {
        return !forEachWhile((_, v) -> Float.floatToIntBits(v) != Float.floatToIntBits(value));
    }

    @Override
    public float put(float key, float value) {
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
    public float putIfAbsent(float key, float value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public float remove(float key) {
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
    public float addAndGet(float key, float delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public float getAndAdd(float key, float delta) {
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
    public float updateAndGet(float key, FloatUnaryOperator update) {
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
    public float getAndUpdate(float key, FloatUnaryOperator update) {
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
    public float computeIfAbsent(float key, FloatUnaryOperator mapping) {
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
    public float computeIfPresent(float key, FloatBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsFloat(key, page.values[node]);
    }

    @Override
    public float merge(float key, float value, FloatBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsFloat(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(FloatFloatConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(FloatFloatPredicate filter) {
        int before = size;
        for (Float2FloatCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Float, Float> asMap() {
        return new Float2FloatMapView(this);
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
    public boolean forEachWhile(FloatFloatPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(FloatFloatPredicate action, boolean descending) {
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
    public Float2FloatCursor cursor() {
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
    public Float2FloatSortedMap reversed() {
        return new Reversed();
    }

    private Page<float[], float[]> leaf(float key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<float[], float[]> page, int count, float key) {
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

    private void insert(Page<float[], float[]> page, int i, float key, float value) {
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

    private final class Cursor extends BPlusTree.Traversal<float[], float[]> implements Float2FloatCursor {

        Cursor(boolean descending) {
            super(Float2FloatTreeMap.this.tree, descending);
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

    private final class Reversed implements Float2FloatSortedMap {

        @Override
        public int size() {
            return Float2FloatTreeMap.this.size();
        }

        @Override
        public float get(float key) {
            return Float2FloatTreeMap.this.get(key);
        }

        @Override
        public float getOrDefault(float key, float fallback) {
            return Float2FloatTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalDouble getOptional(float key) {
            return Float2FloatTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(float key) {
            return Float2FloatTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(float value) {
            return Float2FloatTreeMap.this.containsValue(value);
        }

        @Override
        public float put(float key, float value) {
            return Float2FloatTreeMap.this.put(key, value);
        }

        @Override
        public float putIfAbsent(float key, float value) {
            return Float2FloatTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public float remove(float key) {
            return Float2FloatTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Float2FloatTreeMap.this.clear();
        }

        @Override
        public float addAndGet(float key, float delta) {
            return Float2FloatTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public float getAndAdd(float key, float delta) {
            return Float2FloatTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public float updateAndGet(float key, FloatUnaryOperator update) {
            return Float2FloatTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public float getAndUpdate(float key, FloatUnaryOperator update) {
            return Float2FloatTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public float computeIfAbsent(float key, FloatUnaryOperator mapping) {
            return Float2FloatTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public float computeIfPresent(float key, FloatBinaryOperator remapping) {
            return Float2FloatTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public float merge(float key, float value, FloatBinaryOperator remapping) {
            return Float2FloatTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(FloatFloatPredicate filter) {
            return Float2FloatTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(FloatFloatConsumer action) {
            Float2FloatTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(FloatFloatPredicate action) {
            return Float2FloatTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public DoubleStream keyStream() {
            return Float2FloatTreeMap.this.keyStream(true);
        }

        @Override
        public DoubleStream valueStream() {
            return Float2FloatTreeMap.this.valueStream(true);
        }

        @Override
        public Float2FloatCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Float, Float> asMap() {
            return new Float2FloatMapView(this);
        }

        @Override
        public float firstKey() {
            return Float2FloatTreeMap.this.lastKey();
        }

        @Override
        public float lastKey() {
            return Float2FloatTreeMap.this.firstKey();
        }

        @Override
        public float floorKey(float key, float fallback) {
            return Float2FloatTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public float ceilingKey(float key, float fallback) {
            return Float2FloatTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public float lowerKey(float key, float fallback) {
            return Float2FloatTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public float higherKey(float key, float fallback) {
            return Float2FloatTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public FloatComparator comparator() {
            return comparator == null ? (a, b) -> Float.compare(b, a) : comparator.reversed();
        }

        @Override
        public Float2FloatSortedMap reversed() {
            return Float2FloatTreeMap.this;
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
