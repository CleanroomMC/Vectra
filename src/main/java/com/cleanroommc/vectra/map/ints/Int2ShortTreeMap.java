/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.ints;

import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.function.IntShortConsumer;
import com.cleanroommc.vectra.api.function.IntShortPredicate;
import com.cleanroommc.vectra.api.function.IntShortToShortFunction;
import com.cleanroommc.vectra.api.function.IntToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.ints.Int2ShortCursor;
import com.cleanroommc.vectra.api.map.ints.Int2ShortMap;
import com.cleanroommc.vectra.api.map.ints.Int2ShortSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.ints.Int2ShortMapView;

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
 * B+ tree {@link Int2ShortSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Int2ShortHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Int2ShortTreeMap implements Int2ShortSortedMap {

    private final IntComparator comparator;
    private final BPlusTree<int[], short[]> tree = new BPlusTree<>(int[]::new, short[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Int2ShortTreeMap() {
        this((IntComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Int2ShortTreeMap(IntComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Int2ShortTreeMap(Int2ShortMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public short get(int key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public short getOrDefault(int key, short fallback) {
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
    public boolean containsValue(short value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public short put(int key, short value) {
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
    public short putIfAbsent(int key, short value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public short remove(int key) {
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
    public short addAndGet(int key, short delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public short getAndAdd(int key, short delta) {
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
    public short updateAndGet(int key, ShortUnaryOperator update) {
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
    public short getAndUpdate(int key, ShortUnaryOperator update) {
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
    public short computeIfAbsent(int key, IntToShortFunction mapping) {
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
    public short computeIfPresent(int key, IntShortToShortFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsShort(key, page.values[node]);
    }

    @Override
    public short merge(int key, short value, ShortBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsShort(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(IntShortConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(IntShortPredicate filter) {
        int before = size;
        for (Int2ShortCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Integer, Short> asMap() {
        return new Int2ShortMapView(this);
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
    public boolean forEachWhile(IntShortPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(IntShortPredicate action, boolean descending) {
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
    public Int2ShortCursor cursor() {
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
    public Int2ShortSortedMap reversed() {
        return new Reversed();
    }

    private Page<int[], short[]> leaf(int key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<int[], short[]> page, int count, int key) {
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

    private void insert(Page<int[], short[]> page, int i, int key, short value) {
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

    private final class Cursor extends BPlusTree.Traversal<int[], short[]> implements Int2ShortCursor {

        Cursor(boolean descending) {
            super(Int2ShortTreeMap.this.tree, descending);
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

    private final class Reversed implements Int2ShortSortedMap {

        @Override
        public int size() {
            return Int2ShortTreeMap.this.size();
        }

        @Override
        public short get(int key) {
            return Int2ShortTreeMap.this.get(key);
        }

        @Override
        public short getOrDefault(int key, short fallback) {
            return Int2ShortTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(int key) {
            return Int2ShortTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(int key) {
            return Int2ShortTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(short value) {
            return Int2ShortTreeMap.this.containsValue(value);
        }

        @Override
        public short put(int key, short value) {
            return Int2ShortTreeMap.this.put(key, value);
        }

        @Override
        public short putIfAbsent(int key, short value) {
            return Int2ShortTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public short remove(int key) {
            return Int2ShortTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Int2ShortTreeMap.this.clear();
        }

        @Override
        public short addAndGet(int key, short delta) {
            return Int2ShortTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public short getAndAdd(int key, short delta) {
            return Int2ShortTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public short updateAndGet(int key, ShortUnaryOperator update) {
            return Int2ShortTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public short getAndUpdate(int key, ShortUnaryOperator update) {
            return Int2ShortTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public short computeIfAbsent(int key, IntToShortFunction mapping) {
            return Int2ShortTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public short computeIfPresent(int key, IntShortToShortFunction remapping) {
            return Int2ShortTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public short merge(int key, short value, ShortBinaryOperator remapping) {
            return Int2ShortTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(IntShortPredicate filter) {
            return Int2ShortTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(IntShortConsumer action) {
            Int2ShortTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(IntShortPredicate action) {
            return Int2ShortTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public IntStream keyStream() {
            return Int2ShortTreeMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Int2ShortTreeMap.this.valueStream(true);
        }

        @Override
        public Int2ShortCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Integer, Short> asMap() {
            return new Int2ShortMapView(this);
        }

        @Override
        public int firstKey() {
            return Int2ShortTreeMap.this.lastKey();
        }

        @Override
        public int lastKey() {
            return Int2ShortTreeMap.this.firstKey();
        }

        @Override
        public int floorKey(int key, int fallback) {
            return Int2ShortTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public int ceilingKey(int key, int fallback) {
            return Int2ShortTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public int lowerKey(int key, int fallback) {
            return Int2ShortTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public int higherKey(int key, int fallback) {
            return Int2ShortTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public IntComparator comparator() {
            return comparator == null ? (a, b) -> Integer.compare(b, a) : comparator.reversed();
        }

        @Override
        public Int2ShortSortedMap reversed() {
            return Int2ShortTreeMap.this;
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
