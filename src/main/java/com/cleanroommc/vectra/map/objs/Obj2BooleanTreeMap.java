/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.objs;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjBooleanPredicate;
import com.cleanroommc.vectra.api.function.ObjBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.ToBooleanFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanMap;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.objs.Obj2BooleanMapView;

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
 * B+ tree {@link Obj2BooleanSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Obj2BooleanHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 *
 * @param <K> the key type
 */
@SuppressWarnings("unchecked")
public final class Obj2BooleanTreeMap<K> implements Obj2BooleanSortedMap<K> {

    private final Comparator<? super K> comparator;
    private final BPlusTree<Object[], boolean[]> tree = new BPlusTree<>(Object[]::new, boolean[]::new, 64, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Obj2BooleanTreeMap() {
        this((Comparator<? super K>) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Obj2BooleanTreeMap(Comparator<? super K> comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Obj2BooleanTreeMap(Obj2BooleanMap<? extends K> map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean get(K key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? false : page.values[node];
    }

    @Override
    public boolean getOrDefault(K key, boolean fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalInt getOptional(K key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalInt.empty() : OptionalInt.of((page.values[node] ? 1 : 0));
    }

    @Override
    public boolean containsKey(K key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(boolean value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public boolean put(K key, boolean value) {
        Objects.requireNonNull(key);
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
    public boolean putIfAbsent(K key, boolean value) {
        Objects.requireNonNull(key);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return false;
    }

    @Override
    public boolean remove(K key) {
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
    public boolean updateAndGet(K key, BooleanUnaryOperator update) {
        Objects.requireNonNull(key);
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
    public boolean getAndUpdate(K key, BooleanUnaryOperator update) {
        Objects.requireNonNull(key);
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
    public boolean computeIfAbsent(K key, ToBooleanFunction<? super K> mapping) {
        Objects.requireNonNull(key);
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
    public boolean computeIfPresent(K key, ObjBooleanToBooleanFunction<? super K> remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return false;
        }
        return page.values[node] = remapping.applyAsBoolean(key, page.values[node]);
    }

    @Override
    public boolean merge(K key, boolean value, BooleanBinaryOperator remapping) {
        Objects.requireNonNull(key);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsBoolean(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(ObjBooleanConsumer<? super K> action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept((K) page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(ObjBooleanPredicate<? super K> filter) {
        int before = size;
        for (Obj2BooleanCursor<K> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<K, Boolean> asMap() {
        return new Obj2BooleanMapView<>(this);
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
    public boolean forEachWhile(ObjBooleanPredicate<? super K> action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(ObjBooleanPredicate<? super K> action, boolean descending) {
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
                        action.accept(cursor.value() ? 1 : 0);
                        return true;
                    }

                },
                false);
    }

    @Override
    public Obj2BooleanCursor<K> cursor() {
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
    public Obj2BooleanSortedMap<K> reversed() {
        return new Reversed();
    }

    private Page<Object[], boolean[]> leaf(K key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<Object[], boolean[]> page, int count, K key) {
        return Arrays.binarySearch((K[]) page.keys, 0, count, key, comparator);
    }

    private void insert(Page<Object[], boolean[]> page, int i, K key, boolean value) {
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

    private final class Cursor extends BPlusTree.Traversal<Object[], boolean[]> implements Obj2BooleanCursor<K> {

        Cursor(boolean descending) {
            super(Obj2BooleanTreeMap.this.tree, descending);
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

    private final class Reversed implements Obj2BooleanSortedMap<K> {

        @Override
        public int size() {
            return Obj2BooleanTreeMap.this.size();
        }

        @Override
        public boolean get(K key) {
            return Obj2BooleanTreeMap.this.get(key);
        }

        @Override
        public boolean getOrDefault(K key, boolean fallback) {
            return Obj2BooleanTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(K key) {
            return Obj2BooleanTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(K key) {
            return Obj2BooleanTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(boolean value) {
            return Obj2BooleanTreeMap.this.containsValue(value);
        }

        @Override
        public boolean put(K key, boolean value) {
            return Obj2BooleanTreeMap.this.put(key, value);
        }

        @Override
        public boolean putIfAbsent(K key, boolean value) {
            return Obj2BooleanTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public boolean remove(K key) {
            return Obj2BooleanTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Obj2BooleanTreeMap.this.clear();
        }

        @Override
        public boolean updateAndGet(K key, BooleanUnaryOperator update) {
            return Obj2BooleanTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public boolean getAndUpdate(K key, BooleanUnaryOperator update) {
            return Obj2BooleanTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public boolean computeIfAbsent(K key, ToBooleanFunction<? super K> mapping) {
            return Obj2BooleanTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public boolean computeIfPresent(K key, ObjBooleanToBooleanFunction<? super K> remapping) {
            return Obj2BooleanTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public boolean merge(K key, boolean value, BooleanBinaryOperator remapping) {
            return Obj2BooleanTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(ObjBooleanPredicate<? super K> filter) {
            return Obj2BooleanTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(ObjBooleanConsumer<? super K> action) {
            Obj2BooleanTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(ObjBooleanPredicate<? super K> action) {
            return Obj2BooleanTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public Stream<K> keyStream() {
            return Obj2BooleanTreeMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Obj2BooleanTreeMap.this.valueStream(true);
        }

        @Override
        public Obj2BooleanCursor<K> cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<K, Boolean> asMap() {
            return new Obj2BooleanMapView<>(this);
        }

        @Override
        public K firstKey() {
            return Obj2BooleanTreeMap.this.lastKey();
        }

        @Override
        public K lastKey() {
            return Obj2BooleanTreeMap.this.firstKey();
        }

        @Override
        public K floorKey(K key) {
            return Obj2BooleanTreeMap.this.ceilingKey(key);
        }

        @Override
        public K ceilingKey(K key) {
            return Obj2BooleanTreeMap.this.floorKey(key);
        }

        @Override
        public K lowerKey(K key) {
            return Obj2BooleanTreeMap.this.higherKey(key);
        }

        @Override
        public K higherKey(K key) {
            return Obj2BooleanTreeMap.this.lowerKey(key);
        }

        @Override
        public Comparator<? super K> comparator() {
            return Collections.reverseOrder(comparator);
        }

        @Override
        public Obj2BooleanSortedMap<K> reversed() {
            return Obj2BooleanTreeMap.this;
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
