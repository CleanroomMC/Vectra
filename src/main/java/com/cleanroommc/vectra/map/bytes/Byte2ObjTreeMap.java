/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.bytes;

import com.cleanroommc.vectra.api.function.ByteComparator;
import com.cleanroommc.vectra.api.function.ByteFunction;
import com.cleanroommc.vectra.api.function.ByteObjConsumer;
import com.cleanroommc.vectra.api.function.ByteObjFunction;
import com.cleanroommc.vectra.api.function.ByteObjPredicate;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.bytes.Byte2ObjMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Byte2ObjSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Byte2ObjHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 *
 * @param <V> the value type
 */
@SuppressWarnings("unchecked")
public final class Byte2ObjTreeMap<V> implements Byte2ObjSortedMap<V> {

    private final ByteComparator comparator;
    private final BPlusTree<byte[], Object[]> tree = new BPlusTree<>(byte[]::new, Object[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Byte2ObjTreeMap() {
        this((ByteComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Byte2ObjTreeMap(ByteComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Byte2ObjTreeMap(Byte2ObjMap<? extends V> map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public V get(byte key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? null : (V) page.values[node];
    }

    @Override
    public V getOrDefault(byte key, V fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : (V) page.values[node];
    }

    @Override
    public boolean containsKey(byte key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(V value) {
        return !forEachWhile((_, v) -> !v.equals(value));
    }

    @Override
    public V put(byte key, V value) {
        Objects.requireNonNull(value);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            V old = (V) page.values[node];
            page.values[node] = value;
            return old;
        }
        insert(page, ~node, key, value);
        return null;
    }

    @Override
    public V putIfAbsent(byte key, V value) {
        Objects.requireNonNull(value);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return (V) page.values[node];
        }
        insert(page, ~node, key, value);
        return null;
    }

    @Override
    public V remove(byte key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return null;
        }
        V old = (V) page.values[node];
        tree.removeAt(page, node);
        size--;
        return old;
    }

    @Override
    public V computeIfAbsent(byte key, ByteFunction<? extends V> mapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return (V) page.values[node];
        }
        V value = mapping.apply(key);
        if (value != null) {
            insert(page, ~node, key, value);
        }
        return value;
    }

    @Override
    public V computeIfPresent(byte key, ByteObjFunction<? super V, ? extends V> remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? null : remapAt(page, node, remapping.apply(key, (V) page.values[node]));
    }

    @Override
    public V compute(byte key, ByteObjFunction<? super V, ? extends V> remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return remapAt(page, node, remapping.apply(key, (V) page.values[node]));
        }
        V value = remapping.apply(key, null);
        if (value != null) {
            insert(page, ~node, key, value);
        }
        return value;
    }

    @Override
    public V merge(byte key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(value);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return remapAt(page, node, remapping.apply((V) page.values[node], value));
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(ByteObjConsumer<? super V> action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], (V) page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(ByteObjPredicate<? super V> filter) {
        int before = size;
        for (Byte2ObjCursor<V> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Byte, V> asMap() {
        return new Byte2ObjMapView<>(this);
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
    public boolean forEachWhile(ByteObjPredicate<? super V> action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(ByteObjPredicate<? super V> action, boolean descending) {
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
    public Stream<V> valueStream() {
        return valueStream(false);
    }

    private Stream<V> valueStream(boolean descending) {
        return StreamSupport.stream(new Spliterators.AbstractSpliterator<V>(size,
                        Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.SIZED) {

                    private final Cursor cursor = new Cursor(descending);

                    @Override
                    public boolean tryAdvance(Consumer<? super V> action) {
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
    public Byte2ObjCursor<V> cursor() {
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
    public Byte2ObjSortedMap<V> reversed() {
        return new Reversed();
    }

    private V remapAt(Page<byte[], Object[]> page, int node, V value) {
        if (value == null) {
            tree.removeAt(page, node);
            size--;
        } else {
            page.values[node] = value;
        }
        return value;
    }

    private Page<byte[], Object[]> leaf(byte key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<byte[], Object[]> page, int count, byte key) {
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

    private void insert(Page<byte[], Object[]> page, int i, byte key, V value) {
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

    private final class Cursor extends BPlusTree.Traversal<byte[], Object[]> implements Byte2ObjCursor<V> {

        Cursor(boolean descending) {
            super(Byte2ObjTreeMap.this.tree, descending);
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
        public V value() {
            return (V) current().values[slot];
        }

        @Override
        public void value(V value) {
            Objects.requireNonNull(value);
            current().values[slot] = value;
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements Byte2ObjSortedMap<V> {

        @Override
        public int size() {
            return Byte2ObjTreeMap.this.size();
        }

        @Override
        public V get(byte key) {
            return Byte2ObjTreeMap.this.get(key);
        }

        @Override
        public V getOrDefault(byte key, V fallback) {
            return Byte2ObjTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public boolean containsKey(byte key) {
            return Byte2ObjTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(V value) {
            return Byte2ObjTreeMap.this.containsValue(value);
        }

        @Override
        public V put(byte key, V value) {
            return Byte2ObjTreeMap.this.put(key, value);
        }

        @Override
        public V putIfAbsent(byte key, V value) {
            return Byte2ObjTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public V remove(byte key) {
            return Byte2ObjTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Byte2ObjTreeMap.this.clear();
        }

        @Override
        public V computeIfAbsent(byte key, ByteFunction<? extends V> mapping) {
            return Byte2ObjTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public V computeIfPresent(byte key, ByteObjFunction<? super V, ? extends V> remapping) {
            return Byte2ObjTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public V compute(byte key, ByteObjFunction<? super V, ? extends V> remapping) {
            return Byte2ObjTreeMap.this.compute(key, remapping);
        }

        @Override
        public V merge(byte key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
            return Byte2ObjTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(ByteObjPredicate<? super V> filter) {
            return Byte2ObjTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(ByteObjConsumer<? super V> action) {
            Byte2ObjTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(ByteObjPredicate<? super V> action) {
            return Byte2ObjTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public IntStream keyStream() {
            return Byte2ObjTreeMap.this.keyStream(true);
        }

        @Override
        public Stream<V> valueStream() {
            return Byte2ObjTreeMap.this.valueStream(true);
        }

        @Override
        public Byte2ObjCursor<V> cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Byte, V> asMap() {
            return new Byte2ObjMapView<>(this);
        }

        @Override
        public byte firstKey() {
            return Byte2ObjTreeMap.this.lastKey();
        }

        @Override
        public byte lastKey() {
            return Byte2ObjTreeMap.this.firstKey();
        }

        @Override
        public byte floorKey(byte key, byte fallback) {
            return Byte2ObjTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public byte ceilingKey(byte key, byte fallback) {
            return Byte2ObjTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public byte lowerKey(byte key, byte fallback) {
            return Byte2ObjTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public byte higherKey(byte key, byte fallback) {
            return Byte2ObjTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public ByteComparator comparator() {
            return comparator == null ? (a, b) -> Byte.compare(b, a) : comparator.reversed();
        }

        @Override
        public Byte2ObjSortedMap<V> reversed() {
            return Byte2ObjTreeMap.this;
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
