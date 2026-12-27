/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.bimap.floats.Float2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2FloatBiMap;
import com.cleanroommc.vectra.api.function.FloatFunction;
import com.cleanroommc.vectra.api.function.FloatObjConsumer;
import com.cleanroommc.vectra.api.function.FloatObjFunction;
import com.cleanroommc.vectra.api.function.FloatObjPredicate;
import com.cleanroommc.vectra.api.map.floats.Float2ObjCursor;
import com.cleanroommc.vectra.api.map.floats.Float2ObjMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.floats.Float2ObjMapView;

import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

/**
 * The inverse of a bimap copy of an identity or custom strategy map.
 */
final class ImmutableFloat2KeyedObjBiMap<V> implements Float2ObjBiMap<V>, Immutable {

    private final Float2ObjMap<V> delegate;
    private final Obj2FloatBiMap<V> inverse;

    ImmutableFloat2KeyedObjBiMap(Float2ObjMap<V> delegate, Obj2FloatBiMap<V> inverse) {
        this.delegate = delegate;
        this.inverse = inverse;
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(float key) {
        return delegate.get(key);
    }

    @Override
    public V getOrDefault(float key, V fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public boolean containsKey(float key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(V value) {
        return inverse.containsKey(value);
    }

    @Override
    public V put(float key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V putIfAbsent(float key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Float2ObjMap<? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(float key, FloatFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfPresent(float key, FloatObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V compute(float key, FloatObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V merge(float key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatObjPredicate<? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatObjPredicate<? super V> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public Stream<V> valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Float2ObjCursor<V> cursor() {
        Float2ObjCursor<V> cursor = delegate.cursor();
        return new Float2ObjCursor<>() {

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
            public float key() {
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
    public Map<Float, V> asMap() {
        return new Float2ObjMapView<>(this);
    }

    @Override
    public Obj2FloatBiMap<V> inverse() {
        return inverse;
    }

    @Override
    public V forcePut(float key, V value) {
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
