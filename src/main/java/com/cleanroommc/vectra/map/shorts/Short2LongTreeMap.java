/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.shorts;

import com.cleanroommc.vectra.api.function.ShortComparator;
import com.cleanroommc.vectra.api.function.ShortLongConsumer;
import com.cleanroommc.vectra.api.function.ShortLongPredicate;
import com.cleanroommc.vectra.api.function.ShortLongToLongFunction;
import com.cleanroommc.vectra.api.function.ShortToLongFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2LongCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2LongMap;
import com.cleanroommc.vectra.api.map.shorts.Short2LongSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.shorts.Short2LongMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalLong;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntConsumer;
import java.util.function.LongBinaryOperator;
import java.util.function.LongConsumer;
import java.util.function.LongUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Short2LongSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Short2LongHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Short2LongTreeMap implements Short2LongSortedMap {

    private final ShortComparator comparator;
    private final BPlusTree<short[], long[]> tree = new BPlusTree<>(short[]::new, long[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Short2LongTreeMap() {
        this((ShortComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Short2LongTreeMap(ShortComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Short2LongTreeMap(Short2LongMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public long get(short key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public long getOrDefault(short key, long fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalLong getOptional(short key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalLong.empty() : OptionalLong.of(page.values[node]);
    }

    @Override
    public boolean containsKey(short key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(long value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public long put(short key, long value) {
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
    public long putIfAbsent(short key, long value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public long remove(short key) {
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
    public long addAndGet(short key, long delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public long getAndAdd(short key, long delta) {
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
    public long updateAndGet(short key, LongUnaryOperator update) {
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
    public long getAndUpdate(short key, LongUnaryOperator update) {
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
    public long computeIfAbsent(short key, ShortToLongFunction mapping) {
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
    public long computeIfPresent(short key, ShortLongToLongFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsLong(key, page.values[node]);
    }

    @Override
    public long merge(short key, long value, LongBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsLong(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(ShortLongConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(ShortLongPredicate filter) {
        int before = size;
        for (Short2LongCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Short, Long> asMap() {
        return new Short2LongMapView(this);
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
    public boolean forEachWhile(ShortLongPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(ShortLongPredicate action, boolean descending) {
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
    public Short2LongCursor cursor() {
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
    public Short2LongSortedMap reversed() {
        return new Reversed();
    }

    private Page<short[], long[]> leaf(short key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<short[], long[]> page, int count, short key) {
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

    private void insert(Page<short[], long[]> page, int i, short key, long value) {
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

    private final class Cursor extends BPlusTree.Traversal<short[], long[]> implements Short2LongCursor {

        Cursor(boolean descending) {
            super(Short2LongTreeMap.this.tree, descending);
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

    private final class Reversed implements Short2LongSortedMap {

        @Override
        public int size() {
            return Short2LongTreeMap.this.size();
        }

        @Override
        public long get(short key) {
            return Short2LongTreeMap.this.get(key);
        }

        @Override
        public long getOrDefault(short key, long fallback) {
            return Short2LongTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalLong getOptional(short key) {
            return Short2LongTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(short key) {
            return Short2LongTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(long value) {
            return Short2LongTreeMap.this.containsValue(value);
        }

        @Override
        public long put(short key, long value) {
            return Short2LongTreeMap.this.put(key, value);
        }

        @Override
        public long putIfAbsent(short key, long value) {
            return Short2LongTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public long remove(short key) {
            return Short2LongTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Short2LongTreeMap.this.clear();
        }

        @Override
        public long addAndGet(short key, long delta) {
            return Short2LongTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public long getAndAdd(short key, long delta) {
            return Short2LongTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public long updateAndGet(short key, LongUnaryOperator update) {
            return Short2LongTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public long getAndUpdate(short key, LongUnaryOperator update) {
            return Short2LongTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public long computeIfAbsent(short key, ShortToLongFunction mapping) {
            return Short2LongTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public long computeIfPresent(short key, ShortLongToLongFunction remapping) {
            return Short2LongTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public long merge(short key, long value, LongBinaryOperator remapping) {
            return Short2LongTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(ShortLongPredicate filter) {
            return Short2LongTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(ShortLongConsumer action) {
            Short2LongTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(ShortLongPredicate action) {
            return Short2LongTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public IntStream keyStream() {
            return Short2LongTreeMap.this.keyStream(true);
        }

        @Override
        public LongStream valueStream() {
            return Short2LongTreeMap.this.valueStream(true);
        }

        @Override
        public Short2LongCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Short, Long> asMap() {
            return new Short2LongMapView(this);
        }

        @Override
        public short firstKey() {
            return Short2LongTreeMap.this.lastKey();
        }

        @Override
        public short lastKey() {
            return Short2LongTreeMap.this.firstKey();
        }

        @Override
        public short floorKey(short key, short fallback) {
            return Short2LongTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public short ceilingKey(short key, short fallback) {
            return Short2LongTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public short lowerKey(short key, short fallback) {
            return Short2LongTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public short higherKey(short key, short fallback) {
            return Short2LongTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public ShortComparator comparator() {
            return comparator == null ? (a, b) -> Short.compare(b, a) : comparator.reversed();
        }

        @Override
        public Short2LongSortedMap reversed() {
            return Short2LongTreeMap.this;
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
