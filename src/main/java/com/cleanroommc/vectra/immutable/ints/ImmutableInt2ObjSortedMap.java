/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.function.IntObjConsumer;
import com.cleanroommc.vectra.api.function.IntObjFunction;
import com.cleanroommc.vectra.api.function.IntObjPredicate;
import com.cleanroommc.vectra.api.map.ints.Int2ObjCursor;
import com.cleanroommc.vectra.api.map.ints.Int2ObjMap;
import com.cleanroommc.vectra.api.map.ints.Int2ObjSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.ints.Int2ObjTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableInt2ObjSortedMap<V> implements Int2ObjSortedMap<V>, Immutable {

    private final Int2ObjSortedMap<V> delegate;

    private ImmutableInt2ObjSortedMap(Int2ObjSortedMap<V> delegate) {
        this.delegate = delegate;
    }

    public static <V> Int2ObjSortedMap<V> of() {
        return new ImmutableInt2ObjSortedMap<>(new Int2ObjTreeMap<>());
    }

    @SuppressWarnings("unchecked")
    public static <V> Int2ObjSortedMap<V> copyOf(Int2ObjMap<V> source) {
        if (source instanceof ImmutableInt2ObjSortedMap<?> immutable) {
            return (Int2ObjSortedMap<V>) immutable;
        }
        Int2ObjTreeMap<V> copy = new Int2ObjTreeMap<>(source instanceof Int2ObjSortedMap<V> ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableInt2ObjSortedMap<>(copy);
    }

    public static <V> Int2ObjSortedMap<V> wrap(Int2ObjSortedMap<V> target) {
        if (target instanceof ImmutableInt2ObjSortedMap<?>) {
            return target;
        }
        return new ImmutableInt2ObjSortedMap<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(int key) {
        return delegate.get(key);
    }

    @Override
    public V getOrDefault(int key, V fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public boolean containsKey(int key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(V value) {
        return delegate.containsValue(value);
    }

    @Override
    public V put(int key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V putIfAbsent(int key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Int2ObjMap<? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(int key, IntFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfPresent(int key, IntObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V compute(int key, IntObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V merge(int key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntObjPredicate<? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntObjPredicate<? super V> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public Stream<V> valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Int2ObjCursor<V> cursor() {
        Int2ObjCursor<V> cursor = delegate.cursor();
        return new Int2ObjCursor<>() {

            @Override
            public boolean hasNext() {
                return cursor.hasNext();
            }

            @Override
            public void next() {
                cursor.next();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

            @Override
            public int key() {
                return cursor.key();
            }

            @Override
            public V value() {
                return cursor.value();
            }

            @Override
            public void value(V value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Integer, V> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public int firstKey() {
        return delegate.firstKey();
    }

    @Override
    public int lastKey() {
        return delegate.lastKey();
    }

    @Override
    public int floorKey(int key, int fallback) {
        return delegate.floorKey(key, fallback);
    }

    @Override
    public int ceilingKey(int key, int fallback) {
        return delegate.ceilingKey(key, fallback);
    }

    @Override
    public int lowerKey(int key, int fallback) {
        return delegate.lowerKey(key, fallback);
    }

    @Override
    public int higherKey(int key, int fallback) {
        return delegate.higherKey(key, fallback);
    }

    @Override
    public IntComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public Int2ObjSortedMap<V> reversed() {
        return new ImmutableInt2ObjSortedMap<>(delegate.reversed());
    }

    @Override
    public boolean equals(Object o) {
        return o == this || delegate.equals(o);
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }

    @Override
    public String toString() {
        return delegate.toString();
    }

}
