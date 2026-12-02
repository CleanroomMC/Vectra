/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.ints;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.IntCharConsumer;
import com.cleanroommc.vectra.api.function.IntCharPredicate;
import com.cleanroommc.vectra.api.function.IntCharToCharFunction;
import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.function.IntToCharFunction;
import com.cleanroommc.vectra.api.map.ints.Int2CharCursor;
import com.cleanroommc.vectra.api.map.ints.Int2CharMap;
import com.cleanroommc.vectra.api.map.ints.Int2CharSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.ints.Int2CharMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Int2CharSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Int2CharHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Int2CharTreeMap implements Int2CharSortedMap {

    private final IntComparator comparator;
    private final BPlusTree<int[], char[]> tree = new BPlusTree<>(int[]::new, char[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Int2CharTreeMap() {
        this((IntComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Int2CharTreeMap(IntComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Int2CharTreeMap(Int2CharMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public char get(int key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public char getOrDefault(int key, char fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalInt getOptional(int key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalInt.empty() : OptionalInt.of(page.values[node]);
    }

    @Override
    public boolean containsKey(int key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(char value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public char put(int key, char value) {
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
    public char putIfAbsent(int key, char value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public char remove(int key) {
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
    public char addAndGet(int key, char delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public char getAndAdd(int key, char delta) {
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
    public char updateAndGet(int key, CharUnaryOperator update) {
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
    public char getAndUpdate(int key, CharUnaryOperator update) {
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
    public char computeIfAbsent(int key, IntToCharFunction mapping) {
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
    public char computeIfPresent(int key, IntCharToCharFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsChar(key, page.values[node]);
    }

    @Override
    public char merge(int key, char value, CharBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsChar(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(IntCharConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(IntCharPredicate filter) {
        int before = size;
        for (Int2CharCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Integer, Character> asMap() {
        return new Int2CharMapView(this);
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
    public boolean forEachWhile(IntCharPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(IntCharPredicate action, boolean descending) {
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
    public Int2CharCursor cursor() {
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
    public Int2CharSortedMap reversed() {
        return new Reversed();
    }

    private Page<int[], char[]> leaf(int key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<int[], char[]> page, int count, int key) {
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

    private void insert(Page<int[], char[]> page, int i, int key, char value) {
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

    private final class Cursor extends BPlusTree.Traversal<int[], char[]> implements Int2CharCursor {

        Cursor(boolean descending) {
            super(Int2CharTreeMap.this.tree, descending);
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

    private final class Reversed implements Int2CharSortedMap {

        @Override
        public int size() {
            return Int2CharTreeMap.this.size();
        }

        @Override
        public char get(int key) {
            return Int2CharTreeMap.this.get(key);
        }

        @Override
        public char getOrDefault(int key, char fallback) {
            return Int2CharTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(int key) {
            return Int2CharTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(int key) {
            return Int2CharTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(char value) {
            return Int2CharTreeMap.this.containsValue(value);
        }

        @Override
        public char put(int key, char value) {
            return Int2CharTreeMap.this.put(key, value);
        }

        @Override
        public char putIfAbsent(int key, char value) {
            return Int2CharTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public char remove(int key) {
            return Int2CharTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Int2CharTreeMap.this.clear();
        }

        @Override
        public char addAndGet(int key, char delta) {
            return Int2CharTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public char getAndAdd(int key, char delta) {
            return Int2CharTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public char updateAndGet(int key, CharUnaryOperator update) {
            return Int2CharTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public char getAndUpdate(int key, CharUnaryOperator update) {
            return Int2CharTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public char computeIfAbsent(int key, IntToCharFunction mapping) {
            return Int2CharTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public char computeIfPresent(int key, IntCharToCharFunction remapping) {
            return Int2CharTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public char merge(int key, char value, CharBinaryOperator remapping) {
            return Int2CharTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(IntCharPredicate filter) {
            return Int2CharTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(IntCharConsumer action) {
            Int2CharTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(IntCharPredicate action) {
            return Int2CharTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public IntStream keyStream() {
            return Int2CharTreeMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Int2CharTreeMap.this.valueStream(true);
        }

        @Override
        public Int2CharCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Integer, Character> asMap() {
            return new Int2CharMapView(this);
        }

        @Override
        public int firstKey() {
            return Int2CharTreeMap.this.lastKey();
        }

        @Override
        public int lastKey() {
            return Int2CharTreeMap.this.firstKey();
        }

        @Override
        public int floorKey(int key, int fallback) {
            return Int2CharTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public int ceilingKey(int key, int fallback) {
            return Int2CharTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public int lowerKey(int key, int fallback) {
            return Int2CharTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public int higherKey(int key, int fallback) {
            return Int2CharTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public IntComparator comparator() {
            return comparator == null ? (a, b) -> Integer.compare(b, a) : comparator.reversed();
        }

        @Override
        public Int2CharSortedMap reversed() {
            return Int2CharTreeMap.this;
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
