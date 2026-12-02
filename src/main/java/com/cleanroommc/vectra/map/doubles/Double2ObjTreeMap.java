/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.doubles;

import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.function.DoubleObjConsumer;
import com.cleanroommc.vectra.api.function.DoubleObjFunction;
import com.cleanroommc.vectra.api.function.DoubleObjPredicate;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjMap;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.doubles.Double2ObjMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Double2ObjSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Double2ObjHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 *
 * @param <V> the value type
 */
@SuppressWarnings("unchecked")
public final class Double2ObjTreeMap<V> implements Double2ObjSortedMap<V> {

    private final DoubleComparator comparator;
    private final BPlusTree<double[], Object[]> tree = new BPlusTree<>(double[]::new, Object[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Double2ObjTreeMap() {
        this((DoubleComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Double2ObjTreeMap(DoubleComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Double2ObjTreeMap(Double2ObjMap<? extends V> map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public V get(double key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? null : (V) page.values[node];
    }

    @Override
    public V getOrDefault(double key, V fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : (V) page.values[node];
    }

    @Override
    public boolean containsKey(double key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(V value) {
        return !forEachWhile((_, v) -> !v.equals(value));
    }

    @Override
    public V put(double key, V value) {
        Objects.requireNonNull(value);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            V old = (V) page.values[node];
            page.values[node] = value;
            return old;
        }
        insert(page, ~node, key, value);
        return null;
    }

    @Override
    public V putIfAbsent(double key, V value) {
        Objects.requireNonNull(value);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return (V) page.values[node];
        }
        insert(page, ~node, key, value);
        return null;
    }

    @Override
    public V remove(double key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return null;
        }
        V old = (V) page.values[node];
        tree.removeAt(page, node);
        size--;
        return old;
    }

    @Override
    public V computeIfAbsent(double key, DoubleFunction<? extends V> mapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return (V) page.values[node];
        }
        V value = mapping.apply(key);
        if (value != null) {
            insert(page, ~node, key, value);
        }
        return value;
    }

    @Override
    public V computeIfPresent(double key, DoubleObjFunction<? super V, ? extends V> remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? null : remapAt(page, node, remapping.apply(key, (V) page.values[node]));
    }

    @Override
    public V compute(double key, DoubleObjFunction<? super V, ? extends V> remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return remapAt(page, node, remapping.apply(key, (V) page.values[node]));
        }
        V value = remapping.apply(key, null);
        if (value != null) {
            insert(page, ~node, key, value);
        }
        return value;
    }

    @Override
    public V merge(double key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(value);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return remapAt(page, node, remapping.apply((V) page.values[node], value));
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(DoubleObjConsumer<? super V> action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], (V) page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(DoubleObjPredicate<? super V> filter) {
        int before = size;
        for (Double2ObjCursor<V> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Double, V> asMap() {
        return new Double2ObjMapView<>(this);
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
    public boolean forEachWhile(DoubleObjPredicate<? super V> action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(DoubleObjPredicate<? super V> action, boolean descending) {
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
    public Stream<V> valueStream() {
        return valueStream(false);
    }

    private Stream<V> valueStream(boolean descending) {
        return StreamSupport.stream(new Spliterators.AbstractSpliterator<V>(size,
                        Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.SIZED) {

                    private final Cursor cursor = new Cursor(descending);

                    @Override
                    public boolean tryAdvance(Consumer<? super V> action) {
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
    public Double2ObjCursor<V> cursor() {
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
    public Double2ObjSortedMap<V> reversed() {
        return new Reversed();
    }

    private V remapAt(Page<double[], Object[]> page, int node, V value) {
        if (value == null) {
            tree.removeAt(page, node);
            size--;
        } else {
            page.values[node] = value;
        }
        return value;
    }

    private Page<double[], Object[]> leaf(double key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<double[], Object[]> page, int count, double key) {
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

    private void insert(Page<double[], Object[]> page, int i, double key, V value) {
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

    private final class Cursor extends BPlusTree.Traversal<double[], Object[]> implements Double2ObjCursor<V> {

        Cursor(boolean descending) {
            super(Double2ObjTreeMap.this.tree, descending);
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
        public V value() {
            return (V) current().values[slot];
        }

        @Override
        public void value(V value) {
            Objects.requireNonNull(value);
            current().values[slot] = value;
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements Double2ObjSortedMap<V> {

        @Override
        public int size() {
            return Double2ObjTreeMap.this.size();
        }

        @Override
        public V get(double key) {
            return Double2ObjTreeMap.this.get(key);
        }

        @Override
        public V getOrDefault(double key, V fallback) {
            return Double2ObjTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public boolean containsKey(double key) {
            return Double2ObjTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(V value) {
            return Double2ObjTreeMap.this.containsValue(value);
        }

        @Override
        public V put(double key, V value) {
            return Double2ObjTreeMap.this.put(key, value);
        }

        @Override
        public V putIfAbsent(double key, V value) {
            return Double2ObjTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public V remove(double key) {
            return Double2ObjTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Double2ObjTreeMap.this.clear();
        }

        @Override
        public V computeIfAbsent(double key, DoubleFunction<? extends V> mapping) {
            return Double2ObjTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public V computeIfPresent(double key, DoubleObjFunction<? super V, ? extends V> remapping) {
            return Double2ObjTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public V compute(double key, DoubleObjFunction<? super V, ? extends V> remapping) {
            return Double2ObjTreeMap.this.compute(key, remapping);
        }

        @Override
        public V merge(double key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
            return Double2ObjTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(DoubleObjPredicate<? super V> filter) {
            return Double2ObjTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(DoubleObjConsumer<? super V> action) {
            Double2ObjTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(DoubleObjPredicate<? super V> action) {
            return Double2ObjTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public DoubleStream keyStream() {
            return Double2ObjTreeMap.this.keyStream(true);
        }

        @Override
        public Stream<V> valueStream() {
            return Double2ObjTreeMap.this.valueStream(true);
        }

        @Override
        public Double2ObjCursor<V> cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Double, V> asMap() {
            return new Double2ObjMapView<>(this);
        }

        @Override
        public double firstKey() {
            return Double2ObjTreeMap.this.lastKey();
        }

        @Override
        public double lastKey() {
            return Double2ObjTreeMap.this.firstKey();
        }

        @Override
        public double floorKey(double key, double fallback) {
            return Double2ObjTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public double ceilingKey(double key, double fallback) {
            return Double2ObjTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public double lowerKey(double key, double fallback) {
            return Double2ObjTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public double higherKey(double key, double fallback) {
            return Double2ObjTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public DoubleComparator comparator() {
            return comparator == null ? (a, b) -> Double.compare(b, a) : comparator.reversed();
        }

        @Override
        public Double2ObjSortedMap<V> reversed() {
            return Double2ObjTreeMap.this;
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
