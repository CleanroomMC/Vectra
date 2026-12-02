/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.bytes;

import com.cleanroommc.vectra.api.function.ByteComparator;
import com.cleanroommc.vectra.api.function.ByteShortConsumer;
import com.cleanroommc.vectra.api.function.ByteShortPredicate;
import com.cleanroommc.vectra.api.function.ByteShortToShortFunction;
import com.cleanroommc.vectra.api.function.ByteToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2ShortCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2ShortMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2ShortSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.bytes.Byte2ShortMapView;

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
 * B+ tree {@link Byte2ShortSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Byte2ShortHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Byte2ShortTreeMap implements Byte2ShortSortedMap {

    private final ByteComparator comparator;
    private final BPlusTree<byte[], short[]> tree = new BPlusTree<>(byte[]::new, short[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Byte2ShortTreeMap() {
        this((ByteComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Byte2ShortTreeMap(ByteComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Byte2ShortTreeMap(Byte2ShortMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public short get(byte key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public short getOrDefault(byte key, short fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalInt getOptional(byte key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalInt.empty() : OptionalInt.of(page.values[node]);
    }

    @Override
    public boolean containsKey(byte key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(short value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public short put(byte key, short value) {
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
    public short putIfAbsent(byte key, short value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public short remove(byte key) {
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
    public short addAndGet(byte key, short delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public short getAndAdd(byte key, short delta) {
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
    public short updateAndGet(byte key, ShortUnaryOperator update) {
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
    public short getAndUpdate(byte key, ShortUnaryOperator update) {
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
    public short computeIfAbsent(byte key, ByteToShortFunction mapping) {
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
    public short computeIfPresent(byte key, ByteShortToShortFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsShort(key, page.values[node]);
    }

    @Override
    public short merge(byte key, short value, ShortBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsShort(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(ByteShortConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(ByteShortPredicate filter) {
        int before = size;
        for (Byte2ShortCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Byte, Short> asMap() {
        return new Byte2ShortMapView(this);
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
    public boolean forEachWhile(ByteShortPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(ByteShortPredicate action, boolean descending) {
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
    public Byte2ShortCursor cursor() {
        return new Cursor(false);
    }

    @Override
    public byte firstKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public byte lastKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public byte floorKey(byte key, byte fallback) {
        return bound(key, true, true, fallback);
    }

    @Override
    public byte ceilingKey(byte key, byte fallback) {
        return bound(key, false, true, fallback);
    }

    @Override
    public byte lowerKey(byte key, byte fallback) {
        return bound(key, true, false, fallback);
    }

    @Override
    public byte higherKey(byte key, byte fallback) {
        return bound(key, false, false, fallback);
    }

    @Override
    public ByteComparator comparator() {
        return comparator;
    }

    @Override
    public Byte2ShortSortedMap reversed() {
        return new Reversed();
    }

    private Page<byte[], short[]> leaf(byte key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<byte[], short[]> page, int count, byte key) {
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

    private void insert(Page<byte[], short[]> page, int i, byte key, short value) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        page.values[i] = value;
        tree.inserted(page, i);
        size++;
    }

    private byte bound(byte key, boolean floor, boolean inclusive, byte fallback) {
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

    private final class Cursor extends BPlusTree.Traversal<byte[], short[]> implements Byte2ShortCursor {

        Cursor(boolean descending) {
            super(Byte2ShortTreeMap.this.tree, descending);
        }

        @Override
        public void next() {
            advance();
        }

        @Override
        public byte key() {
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

    private final class Reversed implements Byte2ShortSortedMap {

        @Override
        public int size() {
            return Byte2ShortTreeMap.this.size();
        }

        @Override
        public short get(byte key) {
            return Byte2ShortTreeMap.this.get(key);
        }

        @Override
        public short getOrDefault(byte key, short fallback) {
            return Byte2ShortTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(byte key) {
            return Byte2ShortTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(byte key) {
            return Byte2ShortTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(short value) {
            return Byte2ShortTreeMap.this.containsValue(value);
        }

        @Override
        public short put(byte key, short value) {
            return Byte2ShortTreeMap.this.put(key, value);
        }

        @Override
        public short putIfAbsent(byte key, short value) {
            return Byte2ShortTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public short remove(byte key) {
            return Byte2ShortTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Byte2ShortTreeMap.this.clear();
        }

        @Override
        public short addAndGet(byte key, short delta) {
            return Byte2ShortTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public short getAndAdd(byte key, short delta) {
            return Byte2ShortTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public short updateAndGet(byte key, ShortUnaryOperator update) {
            return Byte2ShortTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public short getAndUpdate(byte key, ShortUnaryOperator update) {
            return Byte2ShortTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public short computeIfAbsent(byte key, ByteToShortFunction mapping) {
            return Byte2ShortTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public short computeIfPresent(byte key, ByteShortToShortFunction remapping) {
            return Byte2ShortTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public short merge(byte key, short value, ShortBinaryOperator remapping) {
            return Byte2ShortTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(ByteShortPredicate filter) {
            return Byte2ShortTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(ByteShortConsumer action) {
            Byte2ShortTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(ByteShortPredicate action) {
            return Byte2ShortTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public IntStream keyStream() {
            return Byte2ShortTreeMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Byte2ShortTreeMap.this.valueStream(true);
        }

        @Override
        public Byte2ShortCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Byte, Short> asMap() {
            return new Byte2ShortMapView(this);
        }

        @Override
        public byte firstKey() {
            return Byte2ShortTreeMap.this.lastKey();
        }

        @Override
        public byte lastKey() {
            return Byte2ShortTreeMap.this.firstKey();
        }

        @Override
        public byte floorKey(byte key, byte fallback) {
            return Byte2ShortTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public byte ceilingKey(byte key, byte fallback) {
            return Byte2ShortTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public byte lowerKey(byte key, byte fallback) {
            return Byte2ShortTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public byte higherKey(byte key, byte fallback) {
            return Byte2ShortTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public ByteComparator comparator() {
            return comparator == null ? (a, b) -> Byte.compare(b, a) : comparator.reversed();
        }

        @Override
        public Byte2ShortSortedMap reversed() {
            return Byte2ShortTreeMap.this;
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
