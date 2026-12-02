/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.chars;

import com.cleanroommc.vectra.api.function.CharComparator;
import com.cleanroommc.vectra.api.function.CharFunction;
import com.cleanroommc.vectra.api.function.CharObjConsumer;
import com.cleanroommc.vectra.api.function.CharObjFunction;
import com.cleanroommc.vectra.api.function.CharObjPredicate;
import com.cleanroommc.vectra.api.map.chars.Char2ObjCursor;
import com.cleanroommc.vectra.api.map.chars.Char2ObjMap;
import com.cleanroommc.vectra.api.map.chars.Char2ObjSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.chars.Char2ObjMapView;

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
 * B+ tree {@link Char2ObjSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Char2ObjHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 *
 * @param <V> the value type
 */
@SuppressWarnings("unchecked")
public final class Char2ObjTreeMap<V> implements Char2ObjSortedMap<V> {

    private final CharComparator comparator;
    private final BPlusTree<char[], Object[]> tree = new BPlusTree<>(char[]::new, Object[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Char2ObjTreeMap() {
        this((CharComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Char2ObjTreeMap(CharComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Char2ObjTreeMap(Char2ObjMap<? extends V> map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public V get(char key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? null : (V) page.values[node];
    }

    @Override
    public V getOrDefault(char key, V fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : (V) page.values[node];
    }

    @Override
    public boolean containsKey(char key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(V value) {
        return !forEachWhile((_, v) -> !v.equals(value));
    }

    @Override
    public V put(char key, V value) {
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
    public V putIfAbsent(char key, V value) {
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
    public V remove(char key) {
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
    public V computeIfAbsent(char key, CharFunction<? extends V> mapping) {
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
    public V computeIfPresent(char key, CharObjFunction<? super V, ? extends V> remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? null : remapAt(page, node, remapping.apply(key, (V) page.values[node]));
    }

    @Override
    public V compute(char key, CharObjFunction<? super V, ? extends V> remapping) {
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
    public V merge(char key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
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
    public void forEach(CharObjConsumer<? super V> action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], (V) page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(CharObjPredicate<? super V> filter) {
        int before = size;
        for (Char2ObjCursor<V> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Character, V> asMap() {
        return new Char2ObjMapView<>(this);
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
    public boolean forEachWhile(CharObjPredicate<? super V> action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(CharObjPredicate<? super V> action, boolean descending) {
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
    public Char2ObjCursor<V> cursor() {
        return new Cursor(false);
    }

    @Override
    public char firstKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public char lastKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public char floorKey(char key, char fallback) {
        return bound(key, true, true, fallback);
    }

    @Override
    public char ceilingKey(char key, char fallback) {
        return bound(key, false, true, fallback);
    }

    @Override
    public char lowerKey(char key, char fallback) {
        return bound(key, true, false, fallback);
    }

    @Override
    public char higherKey(char key, char fallback) {
        return bound(key, false, false, fallback);
    }

    @Override
    public CharComparator comparator() {
        return comparator;
    }

    @Override
    public Char2ObjSortedMap<V> reversed() {
        return new Reversed();
    }

    private V remapAt(Page<char[], Object[]> page, int node, V value) {
        if (value == null) {
            tree.removeAt(page, node);
            size--;
        } else {
            page.values[node] = value;
        }
        return value;
    }

    private Page<char[], Object[]> leaf(char key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<char[], Object[]> page, int count, char key) {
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

    private void insert(Page<char[], Object[]> page, int i, char key, V value) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        page.values[i] = value;
        tree.inserted(page, i);
        size++;
    }

    private char bound(char key, boolean floor, boolean inclusive, char fallback) {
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

    private final class Cursor extends BPlusTree.Traversal<char[], Object[]> implements Char2ObjCursor<V> {

        Cursor(boolean descending) {
            super(Char2ObjTreeMap.this.tree, descending);
        }

        @Override
        public void next() {
            advance();
        }

        @Override
        public char key() {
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

    private final class Reversed implements Char2ObjSortedMap<V> {

        @Override
        public int size() {
            return Char2ObjTreeMap.this.size();
        }

        @Override
        public V get(char key) {
            return Char2ObjTreeMap.this.get(key);
        }

        @Override
        public V getOrDefault(char key, V fallback) {
            return Char2ObjTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public boolean containsKey(char key) {
            return Char2ObjTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(V value) {
            return Char2ObjTreeMap.this.containsValue(value);
        }

        @Override
        public V put(char key, V value) {
            return Char2ObjTreeMap.this.put(key, value);
        }

        @Override
        public V putIfAbsent(char key, V value) {
            return Char2ObjTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public V remove(char key) {
            return Char2ObjTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Char2ObjTreeMap.this.clear();
        }

        @Override
        public V computeIfAbsent(char key, CharFunction<? extends V> mapping) {
            return Char2ObjTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public V computeIfPresent(char key, CharObjFunction<? super V, ? extends V> remapping) {
            return Char2ObjTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public V compute(char key, CharObjFunction<? super V, ? extends V> remapping) {
            return Char2ObjTreeMap.this.compute(key, remapping);
        }

        @Override
        public V merge(char key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
            return Char2ObjTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(CharObjPredicate<? super V> filter) {
            return Char2ObjTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(CharObjConsumer<? super V> action) {
            Char2ObjTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(CharObjPredicate<? super V> action) {
            return Char2ObjTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public IntStream keyStream() {
            return Char2ObjTreeMap.this.keyStream(true);
        }

        @Override
        public Stream<V> valueStream() {
            return Char2ObjTreeMap.this.valueStream(true);
        }

        @Override
        public Char2ObjCursor<V> cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Character, V> asMap() {
            return new Char2ObjMapView<>(this);
        }

        @Override
        public char firstKey() {
            return Char2ObjTreeMap.this.lastKey();
        }

        @Override
        public char lastKey() {
            return Char2ObjTreeMap.this.firstKey();
        }

        @Override
        public char floorKey(char key, char fallback) {
            return Char2ObjTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public char ceilingKey(char key, char fallback) {
            return Char2ObjTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public char lowerKey(char key, char fallback) {
            return Char2ObjTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public char higherKey(char key, char fallback) {
            return Char2ObjTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public CharComparator comparator() {
            return comparator == null ? (a, b) -> Character.compare(b, a) : comparator.reversed();
        }

        @Override
        public Char2ObjSortedMap<V> reversed() {
            return Char2ObjTreeMap.this;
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
