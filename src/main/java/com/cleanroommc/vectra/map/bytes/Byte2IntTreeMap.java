/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.bytes;

import com.cleanroommc.vectra.api.function.ByteComparator;
import com.cleanroommc.vectra.api.function.ByteIntConsumer;
import com.cleanroommc.vectra.api.function.ByteIntPredicate;
import com.cleanroommc.vectra.api.function.ByteIntToIntFunction;
import com.cleanroommc.vectra.api.function.ByteToIntFunction;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.bytes.Byte2IntMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntBinaryOperator;
import java.util.function.IntConsumer;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Byte2IntSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Byte2IntHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Byte2IntTreeMap implements Byte2IntSortedMap {

    private final ByteComparator comparator;
    private final BPlusTree<byte[], int[]> tree = new BPlusTree<>(byte[]::new, int[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Byte2IntTreeMap() {
        this((ByteComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Byte2IntTreeMap(ByteComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Byte2IntTreeMap(Byte2IntMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public int get(byte key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public int getOrDefault(byte key, int fallback) {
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
    public boolean containsValue(int value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public int put(byte key, int value) {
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
    public int putIfAbsent(byte key, int value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public int remove(byte key) {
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
    public int addAndGet(byte key, int delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public int getAndAdd(byte key, int delta) {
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
    public int updateAndGet(byte key, IntUnaryOperator update) {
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
    public int getAndUpdate(byte key, IntUnaryOperator update) {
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
    public int computeIfAbsent(byte key, ByteToIntFunction mapping) {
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
    public int computeIfPresent(byte key, ByteIntToIntFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsInt(key, page.values[node]);
    }

    @Override
    public int merge(byte key, int value, IntBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsInt(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(ByteIntConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(ByteIntPredicate filter) {
        int before = size;
        for (Byte2IntCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Byte, Integer> asMap() {
        return new Byte2IntMapView(this);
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
    public boolean forEachWhile(ByteIntPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(ByteIntPredicate action, boolean descending) {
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
    public Byte2IntCursor cursor() {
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
    public Byte2IntSortedMap reversed() {
        return new Reversed();
    }

    private Page<byte[], int[]> leaf(byte key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<byte[], int[]> page, int count, byte key) {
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

    private void insert(Page<byte[], int[]> page, int i, byte key, int value) {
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

    private final class Cursor extends BPlusTree.Traversal<byte[], int[]> implements Byte2IntCursor {

        Cursor(boolean descending) {
            super(Byte2IntTreeMap.this.tree, descending);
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

    private final class Reversed implements Byte2IntSortedMap {

        @Override
        public int size() {
            return Byte2IntTreeMap.this.size();
        }

        @Override
        public int get(byte key) {
            return Byte2IntTreeMap.this.get(key);
        }

        @Override
        public int getOrDefault(byte key, int fallback) {
            return Byte2IntTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(byte key) {
            return Byte2IntTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(byte key) {
            return Byte2IntTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(int value) {
            return Byte2IntTreeMap.this.containsValue(value);
        }

        @Override
        public int put(byte key, int value) {
            return Byte2IntTreeMap.this.put(key, value);
        }

        @Override
        public int putIfAbsent(byte key, int value) {
            return Byte2IntTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public int remove(byte key) {
            return Byte2IntTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Byte2IntTreeMap.this.clear();
        }

        @Override
        public int addAndGet(byte key, int delta) {
            return Byte2IntTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public int getAndAdd(byte key, int delta) {
            return Byte2IntTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public int updateAndGet(byte key, IntUnaryOperator update) {
            return Byte2IntTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public int getAndUpdate(byte key, IntUnaryOperator update) {
            return Byte2IntTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public int computeIfAbsent(byte key, ByteToIntFunction mapping) {
            return Byte2IntTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public int computeIfPresent(byte key, ByteIntToIntFunction remapping) {
            return Byte2IntTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public int merge(byte key, int value, IntBinaryOperator remapping) {
            return Byte2IntTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(ByteIntPredicate filter) {
            return Byte2IntTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(ByteIntConsumer action) {
            Byte2IntTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(ByteIntPredicate action) {
            return Byte2IntTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public IntStream keyStream() {
            return Byte2IntTreeMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Byte2IntTreeMap.this.valueStream(true);
        }

        @Override
        public Byte2IntCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Byte, Integer> asMap() {
            return new Byte2IntMapView(this);
        }

        @Override
        public byte firstKey() {
            return Byte2IntTreeMap.this.lastKey();
        }

        @Override
        public byte lastKey() {
            return Byte2IntTreeMap.this.firstKey();
        }

        @Override
        public byte floorKey(byte key, byte fallback) {
            return Byte2IntTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public byte ceilingKey(byte key, byte fallback) {
            return Byte2IntTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public byte lowerKey(byte key, byte fallback) {
            return Byte2IntTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public byte higherKey(byte key, byte fallback) {
            return Byte2IntTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public ByteComparator comparator() {
            return comparator == null ? (a, b) -> Byte.compare(b, a) : comparator.reversed();
        }

        @Override
        public Byte2IntSortedMap reversed() {
            return Byte2IntTreeMap.this;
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
