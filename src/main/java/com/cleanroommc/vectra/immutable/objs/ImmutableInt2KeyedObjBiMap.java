/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.bimap.ints.Int2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2IntBiMap;
import com.cleanroommc.vectra.api.function.IntObjConsumer;
import com.cleanroommc.vectra.api.function.IntObjFunction;
import com.cleanroommc.vectra.api.function.IntObjPredicate;
import com.cleanroommc.vectra.api.map.ints.Int2ObjCursor;
import com.cleanroommc.vectra.api.map.ints.Int2ObjMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.ints.Int2ObjMapView;

import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * The inverse of a bimap copy of an identity or custom strategy map.
 */
final class ImmutableInt2KeyedObjBiMap<V> implements Int2ObjBiMap<V>, Immutable {

    private final Int2ObjMap<V> delegate;
    private final Obj2IntBiMap<V> inverse;

    ImmutableInt2KeyedObjBiMap(Int2ObjMap<V> delegate, Obj2IntBiMap<V> inverse) {
        this.delegate = delegate;
        this.inverse = inverse;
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
        return inverse.containsKey(value);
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
        return new Int2ObjMapView<>(this);
    }

    @Override
    public Obj2IntBiMap<V> inverse() {
        return inverse;
    }

    @Override
    public V forcePut(int key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.equals(this, o);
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
