/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.objs;

import com.cleanroommc.vectra.api.function.ObjShortConsumer;
import com.cleanroommc.vectra.api.function.ObjShortPredicate;
import com.cleanroommc.vectra.api.function.ObjShortToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.function.ToShortFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2ShortCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ShortMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ShortSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.objs.Obj2ShortMapView;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Obj2ShortSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Obj2ShortHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 *
 * @param <K> the key type
 */
@SuppressWarnings("unchecked")
public final class Obj2ShortTreeMap<K> implements Obj2ShortSortedMap<K> {

    private final Comparator<? super K> comparator;
    private final BPlusTree<Object[], short[]> tree = new BPlusTree<>(Object[]::new, short[]::new, 64, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Obj2ShortTreeMap() {
        this((Comparator<? super K>) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Obj2ShortTreeMap(Comparator<? super K> comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Obj2ShortTreeMap(Obj2ShortMap<? extends K> map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public short get(K key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public short getOrDefault(K key, short fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalInt getOptional(K key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalInt.empty() : OptionalInt.of(page.values[node]);
    }

    @Override
    public boolean containsKey(K key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(short value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public short put(K key, short value) {
        Objects.requireNonNull(key);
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
    public short putIfAbsent(K key, short value) {
        Objects.requireNonNull(key);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public short remove(K key) {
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
    public short addAndGet(K key, short delta) {
        Objects.requireNonNull(key);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public short getAndAdd(K key, short delta) {
        Objects.requireNonNull(key);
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
    public short updateAndGet(K key, ShortUnaryOperator update) {
        Objects.requireNonNull(key);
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
    public short getAndUpdate(K key, ShortUnaryOperator update) {
        Objects.requireNonNull(key);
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
    public short computeIfAbsent(K key, ToShortFunction<? super K> mapping) {
        Objects.requireNonNull(key);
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
    public short computeIfPresent(K key, ObjShortToShortFunction<? super K> remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsShort(key, page.values[node]);
    }

    @Override
    public short merge(K key, short value, ShortBinaryOperator remapping) {
        Objects.requireNonNull(key);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsShort(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(ObjShortConsumer<? super K> action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept((K) page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(ObjShortPredicate<? super K> filter) {
        int before = size;
        for (Obj2ShortCursor<K> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<K, Short> asMap() {
        return new Obj2ShortMapView<>(this);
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
    public boolean forEachWhile(ObjShortPredicate<? super K> action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(ObjShortPredicate<? super K> action, boolean descending) {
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
    public Stream<K> keyStream() {
        return keyStream(false);
    }

    private Stream<K> keyStream(boolean descending) {
        return StreamSupport.stream(new Spliterators.AbstractSpliterator<K>(size,
                        Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.SIZED) {

                    private final Cursor cursor = new Cursor(descending);

                    @Override
                    public boolean tryAdvance(Consumer<? super K> action) {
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
    public Obj2ShortCursor<K> cursor() {
        return new Cursor(false);
    }

    @Override
    public K firstKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return (K) tree.first.keys[0];
    }

    @Override
    public K lastKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return (K) tree.last.keys[tree.last.count - 1];
    }

    @Override
    public K floorKey(K key) {
        return bound(key, true, true);
    }

    @Override
    public K ceilingKey(K key) {
        return bound(key, false, true);
    }

    @Override
    public K lowerKey(K key) {
        return bound(key, true, false);
    }

    @Override
    public K higherKey(K key) {
        return bound(key, false, false);
    }

    @Override
    public Comparator<? super K> comparator() {
        return comparator;
    }

    @Override
    public Obj2ShortSortedMap<K> reversed() {
        return new Reversed();
    }

    private Page<Object[], short[]> leaf(K key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<Object[], short[]> page, int count, K key) {
        return Arrays.binarySearch((K[]) page.keys, 0, count, key, comparator);
    }

    private void insert(Page<Object[], short[]> page, int i, K key, short value) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        page.values[i] = value;
        tree.inserted(page, i);
        size++;
    }

    private K bound(K key, boolean floor, boolean inclusive) {
        var page = leaf(key);
        int i = search(page, page.count, key);
        if (i < 0) {
            i = floor ? ~i - 1 : ~i;
        } else if (!inclusive) {
            i += floor ? -1 : 1;
        }
        if (i < 0) {
            page = page.previous;
            return page == null ? null : (K) page.keys[page.count - 1];
        }
        if (i == page.count) {
            page = page.next;
            return page == null ? null : (K) page.keys[0];
        }
        return (K) page.keys[i];
    }

    private final class Cursor extends BPlusTree.Traversal<Object[], short[]> implements Obj2ShortCursor<K> {

        Cursor(boolean descending) {
            super(Obj2ShortTreeMap.this.tree, descending);
        }

        @Override
        public void next() {
            advance();
        }

        @Override
        public K key() {
            return (K) current().keys[slot];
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

    private final class Reversed implements Obj2ShortSortedMap<K> {

        @Override
        public int size() {
            return Obj2ShortTreeMap.this.size();
        }

        @Override
        public short get(K key) {
            return Obj2ShortTreeMap.this.get(key);
        }

        @Override
        public short getOrDefault(K key, short fallback) {
            return Obj2ShortTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(K key) {
            return Obj2ShortTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(K key) {
            return Obj2ShortTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(short value) {
            return Obj2ShortTreeMap.this.containsValue(value);
        }

        @Override
        public short put(K key, short value) {
            return Obj2ShortTreeMap.this.put(key, value);
        }

        @Override
        public short putIfAbsent(K key, short value) {
            return Obj2ShortTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public short remove(K key) {
            return Obj2ShortTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Obj2ShortTreeMap.this.clear();
        }

        @Override
        public short addAndGet(K key, short delta) {
            return Obj2ShortTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public short getAndAdd(K key, short delta) {
            return Obj2ShortTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public short updateAndGet(K key, ShortUnaryOperator update) {
            return Obj2ShortTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public short getAndUpdate(K key, ShortUnaryOperator update) {
            return Obj2ShortTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public short computeIfAbsent(K key, ToShortFunction<? super K> mapping) {
            return Obj2ShortTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public short computeIfPresent(K key, ObjShortToShortFunction<? super K> remapping) {
            return Obj2ShortTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public short merge(K key, short value, ShortBinaryOperator remapping) {
            return Obj2ShortTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(ObjShortPredicate<? super K> filter) {
            return Obj2ShortTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(ObjShortConsumer<? super K> action) {
            Obj2ShortTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(ObjShortPredicate<? super K> action) {
            return Obj2ShortTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public Stream<K> keyStream() {
            return Obj2ShortTreeMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Obj2ShortTreeMap.this.valueStream(true);
        }

        @Override
        public Obj2ShortCursor<K> cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<K, Short> asMap() {
            return new Obj2ShortMapView<>(this);
        }

        @Override
        public K firstKey() {
            return Obj2ShortTreeMap.this.lastKey();
        }

        @Override
        public K lastKey() {
            return Obj2ShortTreeMap.this.firstKey();
        }

        @Override
        public K floorKey(K key) {
            return Obj2ShortTreeMap.this.ceilingKey(key);
        }

        @Override
        public K ceilingKey(K key) {
            return Obj2ShortTreeMap.this.floorKey(key);
        }

        @Override
        public K lowerKey(K key) {
            return Obj2ShortTreeMap.this.higherKey(key);
        }

        @Override
        public K higherKey(K key) {
            return Obj2ShortTreeMap.this.lowerKey(key);
        }

        @Override
        public Comparator<? super K> comparator() {
            return Collections.reverseOrder(comparator);
        }

        @Override
        public Obj2ShortSortedMap<K> reversed() {
            return Obj2ShortTreeMap.this;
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
