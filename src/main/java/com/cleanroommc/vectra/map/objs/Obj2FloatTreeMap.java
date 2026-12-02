/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.objs;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatPredicate;
import com.cleanroommc.vectra.api.function.ObjFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.ToFloatFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatMap;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.objs.Obj2FloatMapView;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Obj2FloatSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Obj2FloatHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 *
 * @param <K> the key type
 */
@SuppressWarnings("unchecked")
public final class Obj2FloatTreeMap<K> implements Obj2FloatSortedMap<K> {

    private final Comparator<? super K> comparator;
    private final BPlusTree<Object[], float[]> tree = new BPlusTree<>(Object[]::new, float[]::new, 64, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Obj2FloatTreeMap() {
        this((Comparator<? super K>) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Obj2FloatTreeMap(Comparator<? super K> comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Obj2FloatTreeMap(Obj2FloatMap<? extends K> map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public float get(K key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public float getOrDefault(K key, float fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalDouble getOptional(K key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalDouble.empty() : OptionalDouble.of(page.values[node]);
    }

    @Override
    public boolean containsKey(K key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(float value) {
        return !forEachWhile((_, v) -> Float.floatToIntBits(v) != Float.floatToIntBits(value));
    }

    @Override
    public float put(K key, float value) {
        Objects.requireNonNull(key);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            float old = page.values[node];
            page.values[node] = value;
            return old;
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public float putIfAbsent(K key, float value) {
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
    public float remove(K key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        float old = page.values[node];
        tree.removeAt(page, node);
        size--;
        return old;
    }

    @Override
    public float addAndGet(K key, float delta) {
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
    public float getAndAdd(K key, float delta) {
        Objects.requireNonNull(key);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            float old = page.values[node];
            page.values[node] = old + delta;
            return old;
        }
        insert(page, ~node, key, delta);
        return 0;
    }

    @Override
    public float updateAndGet(K key, FloatUnaryOperator update) {
        Objects.requireNonNull(key);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = update.applyAsFloat(page.values[node]);
        }
        float value = update.applyAsFloat(0);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public float getAndUpdate(K key, FloatUnaryOperator update) {
        Objects.requireNonNull(key);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            float old = page.values[node];
            page.values[node] = update.applyAsFloat(old);
            return old;
        }
        insert(page, ~node, key, update.applyAsFloat(0));
        return 0;
    }

    @Override
    public float computeIfAbsent(K key, ToFloatFunction<? super K> mapping) {
        Objects.requireNonNull(key);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        float value = mapping.applyAsFloat(key);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public float computeIfPresent(K key, ObjFloatToFloatFunction<? super K> remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsFloat(key, page.values[node]);
    }

    @Override
    public float merge(K key, float value, FloatBinaryOperator remapping) {
        Objects.requireNonNull(key);
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsFloat(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(ObjFloatConsumer<? super K> action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept((K) page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(ObjFloatPredicate<? super K> filter) {
        int before = size;
        for (Obj2FloatCursor<K> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<K, Float> asMap() {
        return new Obj2FloatMapView<>(this);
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
    public boolean forEachWhile(ObjFloatPredicate<? super K> action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(ObjFloatPredicate<? super K> action, boolean descending) {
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
    public DoubleStream valueStream() {
        return valueStream(false);
    }

    private DoubleStream valueStream(boolean descending) {
        return StreamSupport.doubleStream(new Spliterators.AbstractDoubleSpliterator(size,
                        Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.SIZED) {

                    private final Cursor cursor = new Cursor(descending);

                    @Override
                    public boolean tryAdvance(DoubleConsumer action) {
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
    public Obj2FloatCursor<K> cursor() {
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
    public Obj2FloatSortedMap<K> reversed() {
        return new Reversed();
    }

    private Page<Object[], float[]> leaf(K key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<Object[], float[]> page, int count, K key) {
        return Arrays.binarySearch((K[]) page.keys, 0, count, key, comparator);
    }

    private void insert(Page<Object[], float[]> page, int i, K key, float value) {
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

    private final class Cursor extends BPlusTree.Traversal<Object[], float[]> implements Obj2FloatCursor<K> {

        Cursor(boolean descending) {
            super(Obj2FloatTreeMap.this.tree, descending);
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
        public float value() {
            return current().values[slot];
        }

        @Override
        public void value(float value) {
            current().values[slot] = value;
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements Obj2FloatSortedMap<K> {

        @Override
        public int size() {
            return Obj2FloatTreeMap.this.size();
        }

        @Override
        public float get(K key) {
            return Obj2FloatTreeMap.this.get(key);
        }

        @Override
        public float getOrDefault(K key, float fallback) {
            return Obj2FloatTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalDouble getOptional(K key) {
            return Obj2FloatTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(K key) {
            return Obj2FloatTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(float value) {
            return Obj2FloatTreeMap.this.containsValue(value);
        }

        @Override
        public float put(K key, float value) {
            return Obj2FloatTreeMap.this.put(key, value);
        }

        @Override
        public float putIfAbsent(K key, float value) {
            return Obj2FloatTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public float remove(K key) {
            return Obj2FloatTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Obj2FloatTreeMap.this.clear();
        }

        @Override
        public float addAndGet(K key, float delta) {
            return Obj2FloatTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public float getAndAdd(K key, float delta) {
            return Obj2FloatTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public float updateAndGet(K key, FloatUnaryOperator update) {
            return Obj2FloatTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public float getAndUpdate(K key, FloatUnaryOperator update) {
            return Obj2FloatTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public float computeIfAbsent(K key, ToFloatFunction<? super K> mapping) {
            return Obj2FloatTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public float computeIfPresent(K key, ObjFloatToFloatFunction<? super K> remapping) {
            return Obj2FloatTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public float merge(K key, float value, FloatBinaryOperator remapping) {
            return Obj2FloatTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(ObjFloatPredicate<? super K> filter) {
            return Obj2FloatTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(ObjFloatConsumer<? super K> action) {
            Obj2FloatTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(ObjFloatPredicate<? super K> action) {
            return Obj2FloatTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public Stream<K> keyStream() {
            return Obj2FloatTreeMap.this.keyStream(true);
        }

        @Override
        public DoubleStream valueStream() {
            return Obj2FloatTreeMap.this.valueStream(true);
        }

        @Override
        public Obj2FloatCursor<K> cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<K, Float> asMap() {
            return new Obj2FloatMapView<>(this);
        }

        @Override
        public K firstKey() {
            return Obj2FloatTreeMap.this.lastKey();
        }

        @Override
        public K lastKey() {
            return Obj2FloatTreeMap.this.firstKey();
        }

        @Override
        public K floorKey(K key) {
            return Obj2FloatTreeMap.this.ceilingKey(key);
        }

        @Override
        public K ceilingKey(K key) {
            return Obj2FloatTreeMap.this.floorKey(key);
        }

        @Override
        public K lowerKey(K key) {
            return Obj2FloatTreeMap.this.higherKey(key);
        }

        @Override
        public K higherKey(K key) {
            return Obj2FloatTreeMap.this.lowerKey(key);
        }

        @Override
        public Comparator<? super K> comparator() {
            return Collections.reverseOrder(comparator);
        }

        @Override
        public Obj2FloatSortedMap<K> reversed() {
            return Obj2FloatTreeMap.this;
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
