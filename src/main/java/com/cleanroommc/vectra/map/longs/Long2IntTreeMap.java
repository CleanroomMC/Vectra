/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.longs;

import com.cleanroommc.vectra.api.function.LongComparator;
import com.cleanroommc.vectra.api.function.LongIntConsumer;
import com.cleanroommc.vectra.api.function.LongIntPredicate;
import com.cleanroommc.vectra.api.function.LongIntToIntFunction;
import com.cleanroommc.vectra.api.map.longs.Long2IntCursor;
import com.cleanroommc.vectra.api.map.longs.Long2IntMap;
import com.cleanroommc.vectra.api.map.longs.Long2IntSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.longs.Long2IntMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntBinaryOperator;
import java.util.function.IntConsumer;
import java.util.function.IntUnaryOperator;
import java.util.function.LongConsumer;
import java.util.function.LongToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Long2IntSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Long2IntHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Long2IntTreeMap implements Long2IntSortedMap {

    private final LongComparator comparator;
    private final BPlusTree<long[], int[]> tree = new BPlusTree<>(long[]::new, int[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Long2IntTreeMap() {
        this((LongComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Long2IntTreeMap(LongComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Long2IntTreeMap(Long2IntMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public int get(long key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public int getOrDefault(long key, int fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalInt getOptional(long key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalInt.empty() : OptionalInt.of(page.values[node]);
    }

    @Override
    public boolean containsKey(long key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(int value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public int put(long key, int value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            int old = page.values[node];
            page.values[node] = value;
            return old;
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public int putIfAbsent(long key, int value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public int remove(long key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        int old = page.values[node];
        tree.removeAt(page, node);
        size--;
        return old;
    }

    @Override
    public int addAndGet(long key, int delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public int getAndAdd(long key, int delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            int old = page.values[node];
            page.values[node] = old + delta;
            return old;
        }
        insert(page, ~node, key, delta);
        return 0;
    }

    @Override
    public int updateAndGet(long key, IntUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = update.applyAsInt(page.values[node]);
        }
        int value = update.applyAsInt(0);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public int getAndUpdate(long key, IntUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            int old = page.values[node];
            page.values[node] = update.applyAsInt(old);
            return old;
        }
        insert(page, ~node, key, update.applyAsInt(0));
        return 0;
    }

    @Override
    public int computeIfAbsent(long key, LongToIntFunction mapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        int value = mapping.applyAsInt(key);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public int computeIfPresent(long key, LongIntToIntFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsInt(key, page.values[node]);
    }

    @Override
    public int merge(long key, int value, IntBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsInt(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(LongIntConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(LongIntPredicate filter) {
        int before = size;
        for (Long2IntCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Long, Integer> asMap() {
        return new Long2IntMapView(this);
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
    public boolean forEachWhile(LongIntPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(LongIntPredicate action, boolean descending) {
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
    public LongStream keyStream() {
        return keyStream(false);
    }

    private LongStream keyStream(boolean descending) {
        return StreamSupport.longStream(new Spliterators.AbstractLongSpliterator(size,
                        Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.SIZED) {

                    private final Cursor cursor = new Cursor(descending);

                    @Override
                    public boolean tryAdvance(LongConsumer action) {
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
    public Long2IntCursor cursor() {
        return new Cursor(false);
    }

    @Override
    public long firstKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public long lastKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public long floorKey(long key, long fallback) {
        return bound(key, true, true, fallback);
    }

    @Override
    public long ceilingKey(long key, long fallback) {
        return bound(key, false, true, fallback);
    }

    @Override
    public long lowerKey(long key, long fallback) {
        return bound(key, true, false, fallback);
    }

    @Override
    public long higherKey(long key, long fallback) {
        return bound(key, false, false, fallback);
    }

    @Override
    public LongComparator comparator() {
        return comparator;
    }

    @Override
    public Long2IntSortedMap reversed() {
        return new Reversed();
    }

    private Page<long[], int[]> leaf(long key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<long[], int[]> page, int count, long key) {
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

    private void insert(Page<long[], int[]> page, int i, long key, int value) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        page.values[i] = value;
        tree.inserted(page, i);
        size++;
    }

    private long bound(long key, boolean floor, boolean inclusive, long fallback) {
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

    private final class Cursor extends BPlusTree.Traversal<long[], int[]> implements Long2IntCursor {

        Cursor(boolean descending) {
            super(Long2IntTreeMap.this.tree, descending);
        }

        @Override
        public void next() {
            advance();
        }

        @Override
        public long key() {
            return current().keys[slot];
        }

        @Override
        public int value() {
            return current().values[slot];
        }

        @Override
        public void value(int value) {
            current().values[slot] = value;
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements Long2IntSortedMap {

        @Override
        public int size() {
            return Long2IntTreeMap.this.size();
        }

        @Override
        public int get(long key) {
            return Long2IntTreeMap.this.get(key);
        }

        @Override
        public int getOrDefault(long key, int fallback) {
            return Long2IntTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(long key) {
            return Long2IntTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(long key) {
            return Long2IntTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(int value) {
            return Long2IntTreeMap.this.containsValue(value);
        }

        @Override
        public int put(long key, int value) {
            return Long2IntTreeMap.this.put(key, value);
        }

        @Override
        public int putIfAbsent(long key, int value) {
            return Long2IntTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public int remove(long key) {
            return Long2IntTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Long2IntTreeMap.this.clear();
        }

        @Override
        public int addAndGet(long key, int delta) {
            return Long2IntTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public int getAndAdd(long key, int delta) {
            return Long2IntTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public int updateAndGet(long key, IntUnaryOperator update) {
            return Long2IntTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public int getAndUpdate(long key, IntUnaryOperator update) {
            return Long2IntTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public int computeIfAbsent(long key, LongToIntFunction mapping) {
            return Long2IntTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public int computeIfPresent(long key, LongIntToIntFunction remapping) {
            return Long2IntTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public int merge(long key, int value, IntBinaryOperator remapping) {
            return Long2IntTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(LongIntPredicate filter) {
            return Long2IntTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(LongIntConsumer action) {
            Long2IntTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(LongIntPredicate action) {
            return Long2IntTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public LongStream keyStream() {
            return Long2IntTreeMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Long2IntTreeMap.this.valueStream(true);
        }

        @Override
        public Long2IntCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Long, Integer> asMap() {
            return new Long2IntMapView(this);
        }

        @Override
        public long firstKey() {
            return Long2IntTreeMap.this.lastKey();
        }

        @Override
        public long lastKey() {
            return Long2IntTreeMap.this.firstKey();
        }

        @Override
        public long floorKey(long key, long fallback) {
            return Long2IntTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public long ceilingKey(long key, long fallback) {
            return Long2IntTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public long lowerKey(long key, long fallback) {
            return Long2IntTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public long higherKey(long key, long fallback) {
            return Long2IntTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public LongComparator comparator() {
            return comparator == null ? (a, b) -> Long.compare(b, a) : comparator.reversed();
        }

        @Override
        public Long2IntSortedMap reversed() {
            return Long2IntTreeMap.this;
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
