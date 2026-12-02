/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.shorts;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.ShortBooleanConsumer;
import com.cleanroommc.vectra.api.function.ShortBooleanPredicate;
import com.cleanroommc.vectra.api.function.ShortBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.ShortComparator;
import com.cleanroommc.vectra.api.function.ShortToBooleanFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2BooleanCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2BooleanMap;
import com.cleanroommc.vectra.api.map.shorts.Short2BooleanSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.shorts.Short2BooleanMapView;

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
 * B+ tree {@link Short2BooleanSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Short2BooleanHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Short2BooleanTreeMap implements Short2BooleanSortedMap {

    private final ShortComparator comparator;
    private final BPlusTree<short[], boolean[]> tree = new BPlusTree<>(short[]::new, boolean[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Short2BooleanTreeMap() {
        this((ShortComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Short2BooleanTreeMap(ShortComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Short2BooleanTreeMap(Short2BooleanMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean get(short key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? false : page.values[node];
    }

    @Override
    public boolean getOrDefault(short key, boolean fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalInt getOptional(short key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalInt.empty() : OptionalInt.of((page.values[node] ? 1 : 0));
    }

    @Override
    public boolean containsKey(short key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(boolean value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public boolean put(short key, boolean value) {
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
    public boolean putIfAbsent(short key, boolean value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return false;
    }

    @Override
    public boolean remove(short key) {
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
    public boolean updateAndGet(short key, BooleanUnaryOperator update) {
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
    public boolean getAndUpdate(short key, BooleanUnaryOperator update) {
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
    public boolean computeIfAbsent(short key, ShortToBooleanFunction mapping) {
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
    public boolean computeIfPresent(short key, ShortBooleanToBooleanFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return false;
        }
        return page.values[node] = remapping.applyAsBoolean(key, page.values[node]);
    }

    @Override
    public boolean merge(short key, boolean value, BooleanBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsBoolean(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(ShortBooleanConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(ShortBooleanPredicate filter) {
        int before = size;
        for (Short2BooleanCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Short, Boolean> asMap() {
        return new Short2BooleanMapView(this);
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
    public boolean forEachWhile(ShortBooleanPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(ShortBooleanPredicate action, boolean descending) {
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
                        action.accept(cursor.value() ? 1 : 0);
                        return true;
                    }

                },
                false);
    }

    @Override
    public Short2BooleanCursor cursor() {
        return new Cursor(false);
    }

    @Override
    public short firstKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public short lastKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public short floorKey(short key, short fallback) {
        return bound(key, true, true, fallback);
    }

    @Override
    public short ceilingKey(short key, short fallback) {
        return bound(key, false, true, fallback);
    }

    @Override
    public short lowerKey(short key, short fallback) {
        return bound(key, true, false, fallback);
    }

    @Override
    public short higherKey(short key, short fallback) {
        return bound(key, false, false, fallback);
    }

    @Override
    public ShortComparator comparator() {
        return comparator;
    }

    @Override
    public Short2BooleanSortedMap reversed() {
        return new Reversed();
    }

    private Page<short[], boolean[]> leaf(short key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<short[], boolean[]> page, int count, short key) {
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

    private void insert(Page<short[], boolean[]> page, int i, short key, boolean value) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        page.values[i] = value;
        tree.inserted(page, i);
        size++;
    }

    private short bound(short key, boolean floor, boolean inclusive, short fallback) {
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

    private final class Cursor extends BPlusTree.Traversal<short[], boolean[]> implements Short2BooleanCursor {

        Cursor(boolean descending) {
            super(Short2BooleanTreeMap.this.tree, descending);
        }

        @Override
        public void next() {
            advance();
        }

        @Override
        public short key() {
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

    private final class Reversed implements Short2BooleanSortedMap {

        @Override
        public int size() {
            return Short2BooleanTreeMap.this.size();
        }

        @Override
        public boolean get(short key) {
            return Short2BooleanTreeMap.this.get(key);
        }

        @Override
        public boolean getOrDefault(short key, boolean fallback) {
            return Short2BooleanTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(short key) {
            return Short2BooleanTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(short key) {
            return Short2BooleanTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(boolean value) {
            return Short2BooleanTreeMap.this.containsValue(value);
        }

        @Override
        public boolean put(short key, boolean value) {
            return Short2BooleanTreeMap.this.put(key, value);
        }

        @Override
        public boolean putIfAbsent(short key, boolean value) {
            return Short2BooleanTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public boolean remove(short key) {
            return Short2BooleanTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Short2BooleanTreeMap.this.clear();
        }

        @Override
        public boolean updateAndGet(short key, BooleanUnaryOperator update) {
            return Short2BooleanTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public boolean getAndUpdate(short key, BooleanUnaryOperator update) {
            return Short2BooleanTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public boolean computeIfAbsent(short key, ShortToBooleanFunction mapping) {
            return Short2BooleanTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public boolean computeIfPresent(short key, ShortBooleanToBooleanFunction remapping) {
            return Short2BooleanTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public boolean merge(short key, boolean value, BooleanBinaryOperator remapping) {
            return Short2BooleanTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(ShortBooleanPredicate filter) {
            return Short2BooleanTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(ShortBooleanConsumer action) {
            Short2BooleanTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(ShortBooleanPredicate action) {
            return Short2BooleanTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public IntStream keyStream() {
            return Short2BooleanTreeMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Short2BooleanTreeMap.this.valueStream(true);
        }

        @Override
        public Short2BooleanCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Short, Boolean> asMap() {
            return new Short2BooleanMapView(this);
        }

        @Override
        public short firstKey() {
            return Short2BooleanTreeMap.this.lastKey();
        }

        @Override
        public short lastKey() {
            return Short2BooleanTreeMap.this.firstKey();
        }

        @Override
        public short floorKey(short key, short fallback) {
            return Short2BooleanTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public short ceilingKey(short key, short fallback) {
            return Short2BooleanTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public short lowerKey(short key, short fallback) {
            return Short2BooleanTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public short higherKey(short key, short fallback) {
            return Short2BooleanTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public ShortComparator comparator() {
            return comparator == null ? (a, b) -> Short.compare(b, a) : comparator.reversed();
        }

        @Override
        public Short2BooleanSortedMap reversed() {
            return Short2BooleanTreeMap.this;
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
