/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.shorts;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.ShortByteConsumer;
import com.cleanroommc.vectra.api.function.ShortBytePredicate;
import com.cleanroommc.vectra.api.function.ShortByteToByteFunction;
import com.cleanroommc.vectra.api.function.ShortComparator;
import com.cleanroommc.vectra.api.function.ShortToByteFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2ByteCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2ByteMap;
import com.cleanroommc.vectra.api.map.shorts.Short2ByteSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.shorts.Short2ByteMapView;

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
 * B+ tree {@link Short2ByteSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Short2ByteHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Short2ByteTreeMap implements Short2ByteSortedMap {

    private final ShortComparator comparator;
    private final BPlusTree<short[], byte[]> tree = new BPlusTree<>(short[]::new, byte[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Short2ByteTreeMap() {
        this((ShortComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Short2ByteTreeMap(ShortComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Short2ByteTreeMap(Short2ByteMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public byte get(short key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public byte getOrDefault(short key, byte fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalInt getOptional(short key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalInt.empty() : OptionalInt.of(page.values[node]);
    }

    @Override
    public boolean containsKey(short key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(byte value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public byte put(short key, byte value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            byte old = page.values[node];
            page.values[node] = value;
            return old;
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public byte putIfAbsent(short key, byte value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public byte remove(short key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        byte old = page.values[node];
        tree.removeAt(page, node);
        size--;
        return old;
    }

    @Override
    public byte addAndGet(short key, byte delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public byte getAndAdd(short key, byte delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            byte old = page.values[node];
            page.values[node] = (byte) (old + delta);
            return old;
        }
        insert(page, ~node, key, delta);
        return 0;
    }

    @Override
    public byte updateAndGet(short key, ByteUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = update.applyAsByte(page.values[node]);
        }
        byte value = update.applyAsByte((byte) 0);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public byte getAndUpdate(short key, ByteUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            byte old = page.values[node];
            page.values[node] = update.applyAsByte(old);
            return old;
        }
        insert(page, ~node, key, update.applyAsByte((byte) 0));
        return 0;
    }

    @Override
    public byte computeIfAbsent(short key, ShortToByteFunction mapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        byte value = mapping.applyAsByte(key);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public byte computeIfPresent(short key, ShortByteToByteFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsByte(key, page.values[node]);
    }

    @Override
    public byte merge(short key, byte value, ByteBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsByte(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(ShortByteConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(ShortBytePredicate filter) {
        int before = size;
        for (Short2ByteCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Short, Byte> asMap() {
        return new Short2ByteMapView(this);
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
    public boolean forEachWhile(ShortBytePredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(ShortBytePredicate action, boolean descending) {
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
    public Short2ByteCursor cursor() {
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
    public Short2ByteSortedMap reversed() {
        return new Reversed();
    }

    private Page<short[], byte[]> leaf(short key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<short[], byte[]> page, int count, short key) {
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

    private void insert(Page<short[], byte[]> page, int i, short key, byte value) {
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

    private final class Cursor extends BPlusTree.Traversal<short[], byte[]> implements Short2ByteCursor {

        Cursor(boolean descending) {
            super(Short2ByteTreeMap.this.tree, descending);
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
        public byte value() {
            return current().values[slot];
        }

        @Override
        public void value(byte value) {
            current().values[slot] = value;
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements Short2ByteSortedMap {

        @Override
        public int size() {
            return Short2ByteTreeMap.this.size();
        }

        @Override
        public byte get(short key) {
            return Short2ByteTreeMap.this.get(key);
        }

        @Override
        public byte getOrDefault(short key, byte fallback) {
            return Short2ByteTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(short key) {
            return Short2ByteTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(short key) {
            return Short2ByteTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(byte value) {
            return Short2ByteTreeMap.this.containsValue(value);
        }

        @Override
        public byte put(short key, byte value) {
            return Short2ByteTreeMap.this.put(key, value);
        }

        @Override
        public byte putIfAbsent(short key, byte value) {
            return Short2ByteTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public byte remove(short key) {
            return Short2ByteTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Short2ByteTreeMap.this.clear();
        }

        @Override
        public byte addAndGet(short key, byte delta) {
            return Short2ByteTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public byte getAndAdd(short key, byte delta) {
            return Short2ByteTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public byte updateAndGet(short key, ByteUnaryOperator update) {
            return Short2ByteTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public byte getAndUpdate(short key, ByteUnaryOperator update) {
            return Short2ByteTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public byte computeIfAbsent(short key, ShortToByteFunction mapping) {
            return Short2ByteTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public byte computeIfPresent(short key, ShortByteToByteFunction remapping) {
            return Short2ByteTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public byte merge(short key, byte value, ByteBinaryOperator remapping) {
            return Short2ByteTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(ShortBytePredicate filter) {
            return Short2ByteTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(ShortByteConsumer action) {
            Short2ByteTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(ShortBytePredicate action) {
            return Short2ByteTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public IntStream keyStream() {
            return Short2ByteTreeMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Short2ByteTreeMap.this.valueStream(true);
        }

        @Override
        public Short2ByteCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Short, Byte> asMap() {
            return new Short2ByteMapView(this);
        }

        @Override
        public short firstKey() {
            return Short2ByteTreeMap.this.lastKey();
        }

        @Override
        public short lastKey() {
            return Short2ByteTreeMap.this.firstKey();
        }

        @Override
        public short floorKey(short key, short fallback) {
            return Short2ByteTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public short ceilingKey(short key, short fallback) {
            return Short2ByteTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public short lowerKey(short key, short fallback) {
            return Short2ByteTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public short higherKey(short key, short fallback) {
            return Short2ByteTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public ShortComparator comparator() {
            return comparator == null ? (a, b) -> Short.compare(b, a) : comparator.reversed();
        }

        @Override
        public Short2ByteSortedMap reversed() {
            return Short2ByteTreeMap.this;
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
