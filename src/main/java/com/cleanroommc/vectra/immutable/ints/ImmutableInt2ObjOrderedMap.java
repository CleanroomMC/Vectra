/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntObjConsumer;
import com.cleanroommc.vectra.api.function.IntObjFunction;
import com.cleanroommc.vectra.api.function.IntObjPredicate;
import com.cleanroommc.vectra.api.map.ints.Int2ObjCursor;
import com.cleanroommc.vectra.api.map.ints.Int2ObjMap;
import com.cleanroommc.vectra.api.map.ints.Int2ObjOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.ints.Int2ObjLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableInt2ObjOrderedMap<V> implements Int2ObjOrderedMap<V>, Immutable {

    private static final Int2ObjOrderedMap<?> EMPTY = new ImmutableInt2ObjOrderedMap<>(new Int2ObjLinkedMap<>());

    private final Int2ObjOrderedMap<V> delegate;

    private ImmutableInt2ObjOrderedMap(Int2ObjOrderedMap<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> Int2ObjOrderedMap<V> of() {
        return (Int2ObjOrderedMap<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> Int2ObjOrderedMap<V> copyOf(Int2ObjMap<V> source) {
        if (source instanceof ImmutableInt2ObjOrderedMap<?> immutable) {
            return (Int2ObjOrderedMap<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableInt2ObjOrderedMap<>(new Int2ObjLinkedMap<>(source));
    }

    public static <V> Int2ObjOrderedMap<V> wrap(Int2ObjOrderedMap<V> target) {
        if (target instanceof ImmutableInt2ObjOrderedMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableInt2ObjOrderedMap<>(target);
    }

    @Override
    public Int2ObjOrderedMap<V> reversed() {
        return new ImmutableInt2ObjOrderedMap<>(delegate.reversed());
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
