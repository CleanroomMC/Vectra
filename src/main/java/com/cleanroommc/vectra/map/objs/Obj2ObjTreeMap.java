/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.objs;

import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.objs.Obj2ObjMapView;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Obj2ObjSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Obj2ObjHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
@SuppressWarnings("unchecked")
public final class Obj2ObjTreeMap<K, V> implements Obj2ObjSortedMap<K, V> {

    private final Comparator<? super K> comparator;
    private final BPlusTree<Object[], Object[]> tree = new BPlusTree<>(Object[]::new, Object[]::new, 64, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Obj2ObjTreeMap() {
        this((Comparator<? super K>) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Obj2ObjTreeMap(Comparator<? super K> comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Obj2ObjTreeMap(Obj2ObjMap<? extends K, ? extends V> map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public V get(K key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? null : (V) page.values[node];
    }

    @Override
    public V getOrDefault(K key, V fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : (V) page.values[node];
    }

    @Override
    public boolean containsKey(K key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(V value) {
        return !forEachWhile((_, v) -> !v.equals(value));
    }

    @Override
    public V put(K key, V value) {
        Objects.requireNonNull(value);
        Objects.requireNonNull(key);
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
    public V putIfAbsent(K key, V value) {
        Objects.requireNonNull(value);
        Objects.requireNonNull(key);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return (V) page.values[node];
        }
        insert(page, ~node, key, value);
        return null;
    }

    @Override
    public V remove(K key) {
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
    public V computeIfAbsent(K key, Function<? super K, ? extends V> mapping) {
        Objects.requireNonNull(key);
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
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? null : remapAt(page, node, remapping.apply(key, (V) page.values[node]));
    }

    @Override
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(key);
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
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(value);
        Objects.requireNonNull(key);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return remapAt(page, node, remapping.apply((V) page.values[node], value));
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(BiConsumer<? super K, ? super V> action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept((K) page.keys[i], (V) page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(BiPredicate<? super K, ? super V> filter) {
        int before = size;
        for (Obj2ObjCursor<K, V> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<K, V> asMap() {
        return new Obj2ObjMapView<>(this);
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
    public boolean forEachWhile(BiPredicate<? super K, ? super V> action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(BiPredicate<? super K, ? super V> action, boolean descending) {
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
    public Obj2ObjCursor<K, V> cursor() {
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
    public Obj2ObjSortedMap<K, V> reversed() {
        return new Reversed();
    }

    private V remapAt(Page<Object[], Object[]> page, int node, V value) {
        if (value == null) {
            tree.removeAt(page, node);
            size--;
        } else {
            page.values[node] = value;
        }
        return value;
    }

    private Page<Object[], Object[]> leaf(K key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<Object[], Object[]> page, int count, K key) {
        return Arrays.binarySearch((K[]) page.keys, 0, count, key, comparator);
    }

    private void insert(Page<Object[], Object[]> page, int i, K key, V value) {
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

    private final class Cursor extends BPlusTree.Traversal<Object[], Object[]> implements Obj2ObjCursor<K, V> {

        Cursor(boolean descending) {
            super(Obj2ObjTreeMap.this.tree, descending);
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

    private final class Reversed implements Obj2ObjSortedMap<K, V> {

        @Override
        public int size() {
            return Obj2ObjTreeMap.this.size();
        }

        @Override
        public V get(K key) {
            return Obj2ObjTreeMap.this.get(key);
        }

        @Override
        public V getOrDefault(K key, V fallback) {
            return Obj2ObjTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public boolean containsKey(K key) {
            return Obj2ObjTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(V value) {
            return Obj2ObjTreeMap.this.containsValue(value);
        }

        @Override
        public V put(K key, V value) {
            return Obj2ObjTreeMap.this.put(key, value);
        }

        @Override
        public V putIfAbsent(K key, V value) {
            return Obj2ObjTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public V remove(K key) {
            return Obj2ObjTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Obj2ObjTreeMap.this.clear();
        }

        @Override
        public V computeIfAbsent(K key, Function<? super K, ? extends V> mapping) {
            return Obj2ObjTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
            return Obj2ObjTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
            return Obj2ObjTreeMap.this.compute(key, remapping);
        }

        @Override
        public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
            return Obj2ObjTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(BiPredicate<? super K, ? super V> filter) {
            return Obj2ObjTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(BiConsumer<? super K, ? super V> action) {
            Obj2ObjTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(BiPredicate<? super K, ? super V> action) {
            return Obj2ObjTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public Stream<K> keyStream() {
            return Obj2ObjTreeMap.this.keyStream(true);
        }

        @Override
        public Stream<V> valueStream() {
            return Obj2ObjTreeMap.this.valueStream(true);
        }

        @Override
        public Obj2ObjCursor<K, V> cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<K, V> asMap() {
            return new Obj2ObjMapView<>(this);
        }

        @Override
        public K firstKey() {
            return Obj2ObjTreeMap.this.lastKey();
        }

        @Override
        public K lastKey() {
            return Obj2ObjTreeMap.this.firstKey();
        }

        @Override
        public K floorKey(K key) {
            return Obj2ObjTreeMap.this.ceilingKey(key);
        }

        @Override
        public K ceilingKey(K key) {
            return Obj2ObjTreeMap.this.floorKey(key);
        }

        @Override
        public K lowerKey(K key) {
            return Obj2ObjTreeMap.this.higherKey(key);
        }

        @Override
        public K higherKey(K key) {
            return Obj2ObjTreeMap.this.lowerKey(key);
        }

        @Override
        public Comparator<? super K> comparator() {
            return Collections.reverseOrder(comparator);
        }

        @Override
        public Obj2ObjSortedMap<K, V> reversed() {
            return Obj2ObjTreeMap.this;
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
