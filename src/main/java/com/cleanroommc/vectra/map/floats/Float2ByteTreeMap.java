/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.floats;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.FloatByteConsumer;
import com.cleanroommc.vectra.api.function.FloatBytePredicate;
import com.cleanroommc.vectra.api.function.FloatByteToByteFunction;
import com.cleanroommc.vectra.api.function.FloatComparator;
import com.cleanroommc.vectra.api.function.FloatToByteFunction;
import com.cleanroommc.vectra.api.map.floats.Float2ByteCursor;
import com.cleanroommc.vectra.api.map.floats.Float2ByteMap;
import com.cleanroommc.vectra.api.map.floats.Float2ByteSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.floats.Float2ByteMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Float2ByteSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Float2ByteHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Float2ByteTreeMap implements Float2ByteSortedMap {

    private final FloatComparator comparator;
    private final BPlusTree<float[], byte[]> tree = new BPlusTree<>(float[]::new, byte[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Float2ByteTreeMap() {
        this((FloatComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Float2ByteTreeMap(FloatComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Float2ByteTreeMap(Float2ByteMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public byte get(float key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public byte getOrDefault(float key, byte fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalInt getOptional(float key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalInt.empty() : OptionalInt.of(page.values[node]);
    }

    @Override
    public boolean containsKey(float key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(byte value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public byte put(float key, byte value) {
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
    public byte putIfAbsent(float key, byte value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public byte remove(float key) {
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
    public byte addAndGet(float key, byte delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public byte getAndAdd(float key, byte delta) {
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
    public byte updateAndGet(float key, ByteUnaryOperator update) {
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
    public byte getAndUpdate(float key, ByteUnaryOperator update) {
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
    public byte computeIfAbsent(float key, FloatToByteFunction mapping) {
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
    public byte computeIfPresent(float key, FloatByteToByteFunction remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsByte(key, page.values[node]);
    }

    @Override
    public byte merge(float key, byte value, ByteBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsByte(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(FloatByteConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(FloatBytePredicate filter) {
        int before = size;
        for (Float2ByteCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Float, Byte> asMap() {
        return new Float2ByteMapView(this);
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
    public boolean forEachWhile(FloatBytePredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(FloatBytePredicate action, boolean descending) {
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
    public DoubleStream keyStream() {
        return keyStream(false);
    }

    private DoubleStream keyStream(boolean descending) {
        return StreamSupport.doubleStream(new Spliterators.AbstractDoubleSpliterator(size,
                        Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.SIZED) {

                    private final Cursor cursor = new Cursor(descending);

                    @Override
                    public boolean tryAdvance(DoubleConsumer action) {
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
    public Float2ByteCursor cursor() {
        return new Cursor(false);
    }

    @Override
    public float firstKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public float lastKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public float floorKey(float key, float fallback) {
        return bound(key, true, true, fallback);
    }

    @Override
    public float ceilingKey(float key, float fallback) {
        return bound(key, false, true, fallback);
    }

    @Override
    public float lowerKey(float key, float fallback) {
        return bound(key, true, false, fallback);
    }

    @Override
    public float higherKey(float key, float fallback) {
        return bound(key, false, false, fallback);
    }

    @Override
    public FloatComparator comparator() {
        return comparator;
    }

    @Override
    public Float2ByteSortedMap reversed() {
        return new Reversed();
    }

    private Page<float[], byte[]> leaf(float key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<float[], byte[]> page, int count, float key) {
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

    private void insert(Page<float[], byte[]> page, int i, float key, byte value) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        page.values[i] = value;
        tree.inserted(page, i);
        size++;
    }

    private float bound(float key, boolean floor, boolean inclusive, float fallback) {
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

    private final class Cursor extends BPlusTree.Traversal<float[], byte[]> implements Float2ByteCursor {

        Cursor(boolean descending) {
            super(Float2ByteTreeMap.this.tree, descending);
        }

        @Override
        public void next() {
            advance();
        }

        @Override
        public float key() {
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

    private final class Reversed implements Float2ByteSortedMap {

        @Override
        public int size() {
            return Float2ByteTreeMap.this.size();
        }

        @Override
        public byte get(float key) {
            return Float2ByteTreeMap.this.get(key);
        }

        @Override
        public byte getOrDefault(float key, byte fallback) {
            return Float2ByteTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(float key) {
            return Float2ByteTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(float key) {
            return Float2ByteTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(byte value) {
            return Float2ByteTreeMap.this.containsValue(value);
        }

        @Override
        public byte put(float key, byte value) {
            return Float2ByteTreeMap.this.put(key, value);
        }

        @Override
        public byte putIfAbsent(float key, byte value) {
            return Float2ByteTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public byte remove(float key) {
            return Float2ByteTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Float2ByteTreeMap.this.clear();
        }

        @Override
        public byte addAndGet(float key, byte delta) {
            return Float2ByteTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public byte getAndAdd(float key, byte delta) {
            return Float2ByteTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public byte updateAndGet(float key, ByteUnaryOperator update) {
            return Float2ByteTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public byte getAndUpdate(float key, ByteUnaryOperator update) {
            return Float2ByteTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public byte computeIfAbsent(float key, FloatToByteFunction mapping) {
            return Float2ByteTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public byte computeIfPresent(float key, FloatByteToByteFunction remapping) {
            return Float2ByteTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public byte merge(float key, byte value, ByteBinaryOperator remapping) {
            return Float2ByteTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(FloatBytePredicate filter) {
            return Float2ByteTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(FloatByteConsumer action) {
            Float2ByteTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(FloatBytePredicate action) {
            return Float2ByteTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public DoubleStream keyStream() {
            return Float2ByteTreeMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Float2ByteTreeMap.this.valueStream(true);
        }

        @Override
        public Float2ByteCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Float, Byte> asMap() {
            return new Float2ByteMapView(this);
        }

        @Override
        public float firstKey() {
            return Float2ByteTreeMap.this.lastKey();
        }

        @Override
        public float lastKey() {
            return Float2ByteTreeMap.this.firstKey();
        }

        @Override
        public float floorKey(float key, float fallback) {
            return Float2ByteTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public float ceilingKey(float key, float fallback) {
            return Float2ByteTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public float lowerKey(float key, float fallback) {
            return Float2ByteTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public float higherKey(float key, float fallback) {
            return Float2ByteTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public FloatComparator comparator() {
            return comparator == null ? (a, b) -> Float.compare(b, a) : comparator.reversed();
        }

        @Override
        public Float2ByteSortedMap reversed() {
            return Float2ByteTreeMap.this;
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
