/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.objs;

import com.cleanroommc.vectra.api.function.ObjIntPredicate;
import com.cleanroommc.vectra.api.function.ObjIntToIntFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2IntCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.api.map.objs.Obj2IntSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.objs.Obj2IntMapView;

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
import java.util.function.IntBinaryOperator;
import java.util.function.IntConsumer;
import java.util.function.IntUnaryOperator;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Obj2IntSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Obj2IntHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 *
 * @param <K> the key type
 */
@SuppressWarnings("unchecked")
public final class Obj2IntTreeMap<K> implements Obj2IntSortedMap<K> {

    private final Comparator<? super K> comparator;
    private final BPlusTree<Object[], int[]> tree = new BPlusTree<>(Object[]::new, int[]::new, 64, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Obj2IntTreeMap() {
        this((Comparator<? super K>) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Obj2IntTreeMap(Comparator<? super K> comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Obj2IntTreeMap(Obj2IntMap<? extends K> map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public int get(K key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public int getOrDefault(K key, int fallback) {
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
    public boolean containsValue(int value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public int put(K key, int value) {
        Objects.requireNonNull(key);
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
    public int putIfAbsent(K key, int value) {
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
    public int remove(K key) {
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
    public int addAndGet(K key, int delta) {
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
    public int getAndAdd(K key, int delta) {
        Objects.requireNonNull(key);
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
    public int updateAndGet(K key, IntUnaryOperator update) {
        Objects.requireNonNull(key);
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
    public int getAndUpdate(K key, IntUnaryOperator update) {
        Objects.requireNonNull(key);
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
    public int computeIfAbsent(K key, ToIntFunction<? super K> mapping) {
        Objects.requireNonNull(key);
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
    public int computeIfPresent(K key, ObjIntToIntFunction<? super K> remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsInt(key, page.values[node]);
    }

    @Override
    public int merge(K key, int value, IntBinaryOperator remapping) {
        Objects.requireNonNull(key);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsInt(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(ObjIntConsumer<? super K> action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept((K) page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(ObjIntPredicate<? super K> filter) {
        int before = size;
        for (Obj2IntCursor<K> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<K, Integer> asMap() {
        return new Obj2IntMapView<>(this);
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
    public boolean forEachWhile(ObjIntPredicate<? super K> action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(ObjIntPredicate<? super K> action, boolean descending) {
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
    public Obj2IntCursor<K> cursor() {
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
    public Obj2IntSortedMap<K> reversed() {
        return new Reversed();
    }

    private Page<Object[], int[]> leaf(K key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<Object[], int[]> page, int count, K key) {
        return Arrays.binarySearch((K[]) page.keys, 0, count, key, comparator);
    }

    private void insert(Page<Object[], int[]> page, int i, K key, int value) {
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

    private final class Cursor extends BPlusTree.Traversal<Object[], int[]> implements Obj2IntCursor<K> {

        Cursor(boolean descending) {
            super(Obj2IntTreeMap.this.tree, descending);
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

    private final class Reversed implements Obj2IntSortedMap<K> {

        @Override
        public int size() {
            return Obj2IntTreeMap.this.size();
        }

        @Override
        public int get(K key) {
            return Obj2IntTreeMap.this.get(key);
        }

        @Override
        public int getOrDefault(K key, int fallback) {
            return Obj2IntTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(K key) {
            return Obj2IntTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(K key) {
            return Obj2IntTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(int value) {
            return Obj2IntTreeMap.this.containsValue(value);
        }

        @Override
        public int put(K key, int value) {
            return Obj2IntTreeMap.this.put(key, value);
        }

        @Override
        public int putIfAbsent(K key, int value) {
            return Obj2IntTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public int remove(K key) {
            return Obj2IntTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Obj2IntTreeMap.this.clear();
        }

        @Override
        public int addAndGet(K key, int delta) {
            return Obj2IntTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public int getAndAdd(K key, int delta) {
            return Obj2IntTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public int updateAndGet(K key, IntUnaryOperator update) {
            return Obj2IntTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public int getAndUpdate(K key, IntUnaryOperator update) {
            return Obj2IntTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public int computeIfAbsent(K key, ToIntFunction<? super K> mapping) {
            return Obj2IntTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public int computeIfPresent(K key, ObjIntToIntFunction<? super K> remapping) {
            return Obj2IntTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public int merge(K key, int value, IntBinaryOperator remapping) {
            return Obj2IntTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(ObjIntPredicate<? super K> filter) {
            return Obj2IntTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(ObjIntConsumer<? super K> action) {
            Obj2IntTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(ObjIntPredicate<? super K> action) {
            return Obj2IntTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public Stream<K> keyStream() {
            return Obj2IntTreeMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Obj2IntTreeMap.this.valueStream(true);
        }

        @Override
        public Obj2IntCursor<K> cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<K, Integer> asMap() {
            return new Obj2IntMapView<>(this);
        }

        @Override
        public K firstKey() {
            return Obj2IntTreeMap.this.lastKey();
        }

        @Override
        public K lastKey() {
            return Obj2IntTreeMap.this.firstKey();
        }

        @Override
        public K floorKey(K key) {
            return Obj2IntTreeMap.this.ceilingKey(key);
        }

        @Override
        public K ceilingKey(K key) {
            return Obj2IntTreeMap.this.floorKey(key);
        }

        @Override
        public K lowerKey(K key) {
            return Obj2IntTreeMap.this.higherKey(key);
        }

        @Override
        public K higherKey(K key) {
            return Obj2IntTreeMap.this.lowerKey(key);
        }

        @Override
        public Comparator<? super K> comparator() {
            return Collections.reverseOrder(comparator);
        }

        @Override
        public Obj2IntSortedMap<K> reversed() {
            return Obj2IntTreeMap.this;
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
