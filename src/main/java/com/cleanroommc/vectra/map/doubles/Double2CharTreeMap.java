/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.doubles;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.DoubleCharConsumer;
import com.cleanroommc.vectra.api.function.DoubleCharPredicate;
import com.cleanroommc.vectra.api.function.DoubleCharToCharFunction;
import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.function.DoubleToCharFunction;
import com.cleanroommc.vectra.api.map.doubles.Double2CharCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2CharMap;
import com.cleanroommc.vectra.api.map.doubles.Double2CharSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.doubles.Double2CharMapView;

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
 * B+ tree {@link Double2CharSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Double2CharHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Double2CharTreeMap implements Double2CharSortedMap {

    private final DoubleComparator comparator;
    private final BPlusTree<double[], char[]> tree = new BPlusTree<>(double[]::new, char[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Double2CharTreeMap() {
        this((DoubleComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Double2CharTreeMap(DoubleComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Double2CharTreeMap(Double2CharMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public char get(double key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public char getOrDefault(double key, char fallback) {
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
    public boolean containsValue(char value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public char put(double key, char value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            char old = page.values[node];
            page.values[node] = value;
            return old;
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public char putIfAbsent(double key, char value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public char remove(double key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        char old = page.values[node];
        tree.removeAt(page, node);
        size--;
        return old;
    }

    @Override
    public char addAndGet(double key, char delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public char getAndAdd(double key, char delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            char old = page.values[node];
            page.values[node] = (char) (old + delta);
            return old;
        }
        insert(page, ~node, key, delta);
        return 0;
    }

    @Override
    public char updateAndGet(double key, CharUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = update.applyAsChar(page.values[node]);
        }
        char value = update.applyAsChar((char) 0);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public char getAndUpdate(double key, CharUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            char old = page.values[node];
            page.values[node] = update.applyAsChar(old);
            return old;
        }
        insert(page, ~node, key, update.applyAsChar((char) 0));
        return 0;
    }

    @Override
    public char computeIfAbsent(double key, DoubleToCharFunction mapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        char value = mapping.applyAsChar(key);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public char computeIfPresent(double key, DoubleCharToCharFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsChar(key, page.values[node]);
    }

    @Override
    public char merge(double key, char value, CharBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsChar(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(DoubleCharConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(DoubleCharPredicate filter) {
        int before = size;
        for (Double2CharCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Double, Character> asMap() {
        return new Double2CharMapView(this);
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
    public boolean forEachWhile(DoubleCharPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(DoubleCharPredicate action, boolean descending) {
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
    public Double2CharCursor cursor() {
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
    public Double2CharSortedMap reversed() {
        return new Reversed();
    }

    private Page<double[], char[]> leaf(double key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<double[], char[]> page, int count, double key) {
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

    private void insert(Page<double[], char[]> page, int i, double key, char value) {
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

    private final class Cursor extends BPlusTree.Traversal<double[], char[]> implements Double2CharCursor {

        Cursor(boolean descending) {
            super(Double2CharTreeMap.this.tree, descending);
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
        public char value() {
            return current().values[slot];
        }

        @Override
        public void value(char value) {
            current().values[slot] = value;
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements Double2CharSortedMap {

        @Override
        public int size() {
            return Double2CharTreeMap.this.size();
        }

        @Override
        public char get(double key) {
            return Double2CharTreeMap.this.get(key);
        }

        @Override
        public char getOrDefault(double key, char fallback) {
            return Double2CharTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(double key) {
            return Double2CharTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(double key) {
            return Double2CharTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(char value) {
            return Double2CharTreeMap.this.containsValue(value);
        }

        @Override
        public char put(double key, char value) {
            return Double2CharTreeMap.this.put(key, value);
        }

        @Override
        public char putIfAbsent(double key, char value) {
            return Double2CharTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public char remove(double key) {
            return Double2CharTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Double2CharTreeMap.this.clear();
        }

        @Override
        public char addAndGet(double key, char delta) {
            return Double2CharTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public char getAndAdd(double key, char delta) {
            return Double2CharTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public char updateAndGet(double key, CharUnaryOperator update) {
            return Double2CharTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public char getAndUpdate(double key, CharUnaryOperator update) {
            return Double2CharTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public char computeIfAbsent(double key, DoubleToCharFunction mapping) {
            return Double2CharTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public char computeIfPresent(double key, DoubleCharToCharFunction remapping) {
            return Double2CharTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public char merge(double key, char value, CharBinaryOperator remapping) {
            return Double2CharTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(DoubleCharPredicate filter) {
            return Double2CharTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(DoubleCharConsumer action) {
            Double2CharTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(DoubleCharPredicate action) {
            return Double2CharTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public DoubleStream keyStream() {
            return Double2CharTreeMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Double2CharTreeMap.this.valueStream(true);
        }

        @Override
        public Double2CharCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Double, Character> asMap() {
            return new Double2CharMapView(this);
        }

        @Override
        public double firstKey() {
            return Double2CharTreeMap.this.lastKey();
        }

        @Override
        public double lastKey() {
            return Double2CharTreeMap.this.firstKey();
        }

        @Override
        public double floorKey(double key, double fallback) {
            return Double2CharTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public double ceilingKey(double key, double fallback) {
            return Double2CharTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public double lowerKey(double key, double fallback) {
            return Double2CharTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public double higherKey(double key, double fallback) {
            return Double2CharTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public DoubleComparator comparator() {
            return comparator == null ? (a, b) -> Double.compare(b, a) : comparator.reversed();
        }

        @Override
        public Double2CharSortedMap reversed() {
            return Double2CharTreeMap.this;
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
