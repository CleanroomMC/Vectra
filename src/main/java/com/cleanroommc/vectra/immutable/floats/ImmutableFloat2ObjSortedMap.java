/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatComparator;
import com.cleanroommc.vectra.api.function.FloatFunction;
import com.cleanroommc.vectra.api.function.FloatObjConsumer;
import com.cleanroommc.vectra.api.function.FloatObjFunction;
import com.cleanroommc.vectra.api.function.FloatObjPredicate;
import com.cleanroommc.vectra.api.map.floats.Float2ObjCursor;
import com.cleanroommc.vectra.api.map.floats.Float2ObjMap;
import com.cleanroommc.vectra.api.map.floats.Float2ObjSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.floats.Float2ObjTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

public final class ImmutableFloat2ObjSortedMap<V> implements Float2ObjSortedMap<V>, Immutable {

    private final Float2ObjSortedMap<V> delegate;

    private ImmutableFloat2ObjSortedMap(Float2ObjSortedMap<V> delegate) {
        this.delegate = delegate;
    }

    public static <V> Float2ObjSortedMap<V> of() {
        return new ImmutableFloat2ObjSortedMap<>(new Float2ObjTreeMap<>());
    }

    @SuppressWarnings("unchecked")
    public static <V> Float2ObjSortedMap<V> copyOf(Float2ObjMap<V> source) {
        if (source instanceof ImmutableFloat2ObjSortedMap<?> immutable) {
            return (Float2ObjSortedMap<V>) immutable;
        }
        Float2ObjTreeMap<V> copy = new Float2ObjTreeMap<>(source instanceof Float2ObjSortedMap<V> ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableFloat2ObjSortedMap<>(copy);
    }

    public static <V> Float2ObjSortedMap<V> wrap(Float2ObjSortedMap<V> target) {
        if (target instanceof ImmutableFloat2ObjSortedMap<?>) {
            return target;
        }
        return new ImmutableFloat2ObjSortedMap<>(target);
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
        return delegate.containsValue(value);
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
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public float firstKey() {
        return delegate.firstKey();
    }

    @Override
    public float lastKey() {
        return delegate.lastKey();
    }

    @Override
    public float floorKey(float key, float fallback) {
        return delegate.floorKey(key, fallback);
    }

    @Override
    public float ceilingKey(float key, float fallback) {
        return delegate.ceilingKey(key, fallback);
    }

    @Override
    public float lowerKey(float key, float fallback) {
        return delegate.lowerKey(key, fallback);
    }

    @Override
    public float higherKey(float key, float fallback) {
        return delegate.higherKey(key, fallback);
    }

    @Override
    public FloatComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public Float2ObjSortedMap<V> reversed() {
        return new ImmutableFloat2ObjSortedMap<>(delegate.reversed());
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
