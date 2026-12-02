/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.longs;

import com.cleanroommc.vectra.api.function.LongComparator;
import com.cleanroommc.vectra.api.function.LongLongConsumer;
import com.cleanroommc.vectra.api.function.LongLongPredicate;
import com.cleanroommc.vectra.api.map.longs.Long2LongCursor;
import com.cleanroommc.vectra.api.map.longs.Long2LongMap;
import com.cleanroommc.vectra.api.map.longs.Long2LongSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.longs.Long2LongMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalLong;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.LongBinaryOperator;
import java.util.function.LongConsumer;
import java.util.function.LongUnaryOperator;
import java.util.stream.LongStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Long2LongSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Long2LongHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Long2LongTreeMap implements Long2LongSortedMap {

    private final LongComparator comparator;
    private final BPlusTree<long[], long[]> tree = new BPlusTree<>(long[]::new, long[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Long2LongTreeMap() {
        this((LongComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Long2LongTreeMap(LongComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Long2LongTreeMap(Long2LongMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public long get(long key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public long getOrDefault(long key, long fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalLong getOptional(long key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalLong.empty() : OptionalLong.of(page.values[node]);
    }

    @Override
    public boolean containsKey(long key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(long value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public long put(long key, long value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            long old = page.values[node];
            page.values[node] = value;
            return old;
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public long putIfAbsent(long key, long value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public long remove(long key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        long old = page.values[node];
        tree.removeAt(page, node);
        size--;
        return old;
    }

    @Override
    public long addAndGet(long key, long delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public long getAndAdd(long key, long delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            long old = page.values[node];
            page.values[node] = old + delta;
            return old;
        }
        insert(page, ~node, key, delta);
        return 0;
    }

    @Override
    public long updateAndGet(long key, LongUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = update.applyAsLong(page.values[node]);
        }
        long value = update.applyAsLong(0);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public long getAndUpdate(long key, LongUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            long old = page.values[node];
            page.values[node] = update.applyAsLong(old);
            return old;
        }
        insert(page, ~node, key, update.applyAsLong(0));
        return 0;
    }

    @Override
    public long computeIfAbsent(long key, LongUnaryOperator mapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        long value = mapping.applyAsLong(key);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public long computeIfPresent(long key, LongBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsLong(key, page.values[node]);
    }

    @Override
    public long merge(long key, long value, LongBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsLong(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(LongLongConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(LongLongPredicate filter) {
        int before = size;
        for (Long2LongCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Long, Long> asMap() {
        return new Long2LongMapView(this);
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
    public boolean forEachWhile(LongLongPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(LongLongPredicate action, boolean descending) {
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
    public LongStream valueStream() {
        return valueStream(false);
    }

    private LongStream valueStream(boolean descending) {
        return StreamSupport.longStream(new Spliterators.AbstractLongSpliterator(size,
                        Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.SIZED) {

                    private final Cursor cursor = new Cursor(descending);

                    @Override
                    public boolean tryAdvance(LongConsumer action) {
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
    public Long2LongCursor cursor() {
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
    public Long2LongSortedMap reversed() {
        return new Reversed();
    }

    private Page<long[], long[]> leaf(long key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<long[], long[]> page, int count, long key) {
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

    private void insert(Page<long[], long[]> page, int i, long key, long value) {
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

    private final class Cursor extends BPlusTree.Traversal<long[], long[]> implements Long2LongCursor {

        Cursor(boolean descending) {
            super(Long2LongTreeMap.this.tree, descending);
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
        public long value() {
            return current().values[slot];
        }

        @Override
        public void value(long value) {
            current().values[slot] = value;
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements Long2LongSortedMap {

        @Override
        public int size() {
            return Long2LongTreeMap.this.size();
        }

        @Override
        public long get(long key) {
            return Long2LongTreeMap.this.get(key);
        }

        @Override
        public long getOrDefault(long key, long fallback) {
            return Long2LongTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalLong getOptional(long key) {
            return Long2LongTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(long key) {
            return Long2LongTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(long value) {
            return Long2LongTreeMap.this.containsValue(value);
        }

        @Override
        public long put(long key, long value) {
            return Long2LongTreeMap.this.put(key, value);
        }

        @Override
        public long putIfAbsent(long key, long value) {
            return Long2LongTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public long remove(long key) {
            return Long2LongTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Long2LongTreeMap.this.clear();
        }

        @Override
        public long addAndGet(long key, long delta) {
            return Long2LongTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public long getAndAdd(long key, long delta) {
            return Long2LongTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public long updateAndGet(long key, LongUnaryOperator update) {
            return Long2LongTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public long getAndUpdate(long key, LongUnaryOperator update) {
            return Long2LongTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public long computeIfAbsent(long key, LongUnaryOperator mapping) {
            return Long2LongTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public long computeIfPresent(long key, LongBinaryOperator remapping) {
            return Long2LongTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public long merge(long key, long value, LongBinaryOperator remapping) {
            return Long2LongTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(LongLongPredicate filter) {
            return Long2LongTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(LongLongConsumer action) {
            Long2LongTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(LongLongPredicate action) {
            return Long2LongTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public LongStream keyStream() {
            return Long2LongTreeMap.this.keyStream(true);
        }

        @Override
        public LongStream valueStream() {
            return Long2LongTreeMap.this.valueStream(true);
        }

        @Override
        public Long2LongCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Long, Long> asMap() {
            return new Long2LongMapView(this);
        }

        @Override
        public long firstKey() {
            return Long2LongTreeMap.this.lastKey();
        }

        @Override
        public long lastKey() {
            return Long2LongTreeMap.this.firstKey();
        }

        @Override
        public long floorKey(long key, long fallback) {
            return Long2LongTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public long ceilingKey(long key, long fallback) {
            return Long2LongTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public long lowerKey(long key, long fallback) {
            return Long2LongTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public long higherKey(long key, long fallback) {
            return Long2LongTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public LongComparator comparator() {
            return comparator == null ? (a, b) -> Long.compare(b, a) : comparator.reversed();
        }

        @Override
        public Long2LongSortedMap reversed() {
            return Long2LongTreeMap.this;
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
