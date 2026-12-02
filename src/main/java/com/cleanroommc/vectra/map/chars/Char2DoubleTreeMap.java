/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.chars;

import com.cleanroommc.vectra.api.function.CharComparator;
import com.cleanroommc.vectra.api.function.CharDoubleConsumer;
import com.cleanroommc.vectra.api.function.CharDoublePredicate;
import com.cleanroommc.vectra.api.function.CharDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.function.CharToDoubleFunction;
import com.cleanroommc.vectra.api.map.chars.Char2DoubleCursor;
import com.cleanroommc.vectra.api.map.chars.Char2DoubleMap;
import com.cleanroommc.vectra.api.map.chars.Char2DoubleSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.chars.Char2DoubleMapView;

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
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Char2DoubleSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Char2DoubleHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Char2DoubleTreeMap implements Char2DoubleSortedMap {

    private final CharComparator comparator;
    private final BPlusTree<char[], double[]> tree = new BPlusTree<>(char[]::new, double[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Char2DoubleTreeMap() {
        this((CharComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Char2DoubleTreeMap(CharComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Char2DoubleTreeMap(Char2DoubleMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public double get(char key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public double getOrDefault(char key, double fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalDouble getOptional(char key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalDouble.empty() : OptionalDouble.of(page.values[node]);
    }

    @Override
    public boolean containsKey(char key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(double value) {
        return !forEachWhile((_, v) -> Double.doubleToLongBits(v) != Double.doubleToLongBits(value));
    }

    @Override
    public double put(char key, double value) {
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
    public double putIfAbsent(char key, double value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public double remove(char key) {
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
    public double addAndGet(char key, double delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public double getAndAdd(char key, double delta) {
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
    public double updateAndGet(char key, DoubleUnaryOperator update) {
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
    public double getAndUpdate(char key, DoubleUnaryOperator update) {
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
    public double computeIfAbsent(char key, CharToDoubleFunction mapping) {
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
    public double computeIfPresent(char key, CharDoubleToDoubleFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsDouble(key, page.values[node]);
    }

    @Override
    public double merge(char key, double value, DoubleBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsDouble(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(CharDoubleConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(CharDoublePredicate filter) {
        int before = size;
        for (Char2DoubleCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Character, Double> asMap() {
        return new Char2DoubleMapView(this);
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
    public boolean forEachWhile(CharDoublePredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(CharDoublePredicate action, boolean descending) {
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
    public Char2DoubleCursor cursor() {
        return new Cursor(false);
    }

    @Override
    public char firstKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public char lastKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public char floorKey(char key, char fallback) {
        return bound(key, true, true, fallback);
    }

    @Override
    public char ceilingKey(char key, char fallback) {
        return bound(key, false, true, fallback);
    }

    @Override
    public char lowerKey(char key, char fallback) {
        return bound(key, true, false, fallback);
    }

    @Override
    public char higherKey(char key, char fallback) {
        return bound(key, false, false, fallback);
    }

    @Override
    public CharComparator comparator() {
        return comparator;
    }

    @Override
    public Char2DoubleSortedMap reversed() {
        return new Reversed();
    }

    private Page<char[], double[]> leaf(char key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<char[], double[]> page, int count, char key) {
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

    private void insert(Page<char[], double[]> page, int i, char key, double value) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        page.values[i] = value;
        tree.inserted(page, i);
        size++;
    }

    private char bound(char key, boolean floor, boolean inclusive, char fallback) {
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

    private final class Cursor extends BPlusTree.Traversal<char[], double[]> implements Char2DoubleCursor {

        Cursor(boolean descending) {
            super(Char2DoubleTreeMap.this.tree, descending);
        }

        @Override
        public void next() {
            advance();
        }

        @Override
        public char key() {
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

    private final class Reversed implements Char2DoubleSortedMap {

        @Override
        public int size() {
            return Char2DoubleTreeMap.this.size();
        }

        @Override
        public double get(char key) {
            return Char2DoubleTreeMap.this.get(key);
        }

        @Override
        public double getOrDefault(char key, double fallback) {
            return Char2DoubleTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalDouble getOptional(char key) {
            return Char2DoubleTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(char key) {
            return Char2DoubleTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(double value) {
            return Char2DoubleTreeMap.this.containsValue(value);
        }

        @Override
        public double put(char key, double value) {
            return Char2DoubleTreeMap.this.put(key, value);
        }

        @Override
        public double putIfAbsent(char key, double value) {
            return Char2DoubleTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public double remove(char key) {
            return Char2DoubleTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Char2DoubleTreeMap.this.clear();
        }

        @Override
        public double addAndGet(char key, double delta) {
            return Char2DoubleTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public double getAndAdd(char key, double delta) {
            return Char2DoubleTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public double updateAndGet(char key, DoubleUnaryOperator update) {
            return Char2DoubleTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public double getAndUpdate(char key, DoubleUnaryOperator update) {
            return Char2DoubleTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public double computeIfAbsent(char key, CharToDoubleFunction mapping) {
            return Char2DoubleTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public double computeIfPresent(char key, CharDoubleToDoubleFunction remapping) {
            return Char2DoubleTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public double merge(char key, double value, DoubleBinaryOperator remapping) {
            return Char2DoubleTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(CharDoublePredicate filter) {
            return Char2DoubleTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(CharDoubleConsumer action) {
            Char2DoubleTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(CharDoublePredicate action) {
            return Char2DoubleTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public IntStream keyStream() {
            return Char2DoubleTreeMap.this.keyStream(true);
        }

        @Override
        public DoubleStream valueStream() {
            return Char2DoubleTreeMap.this.valueStream(true);
        }

        @Override
        public Char2DoubleCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Character, Double> asMap() {
            return new Char2DoubleMapView(this);
        }

        @Override
        public char firstKey() {
            return Char2DoubleTreeMap.this.lastKey();
        }

        @Override
        public char lastKey() {
            return Char2DoubleTreeMap.this.firstKey();
        }

        @Override
        public char floorKey(char key, char fallback) {
            return Char2DoubleTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public char ceilingKey(char key, char fallback) {
            return Char2DoubleTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public char lowerKey(char key, char fallback) {
            return Char2DoubleTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public char higherKey(char key, char fallback) {
            return Char2DoubleTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public CharComparator comparator() {
            return comparator == null ? (a, b) -> Character.compare(b, a) : comparator.reversed();
        }

        @Override
        public Char2DoubleSortedMap reversed() {
            return Char2DoubleTreeMap.this;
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
