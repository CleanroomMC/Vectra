/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleObjConsumer;
import com.cleanroommc.vectra.api.function.DoubleObjFunction;
import com.cleanroommc.vectra.api.function.DoubleObjPredicate;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjMap;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.doubles.Double2ObjLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.DoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

public final class ImmutableDouble2ObjOrderedMap<V> implements Double2ObjOrderedMap<V>, Immutable {

    private static final Double2ObjOrderedMap<?> EMPTY = new ImmutableDouble2ObjOrderedMap<>(new Double2ObjLinkedMap<>());

    private final Double2ObjOrderedMap<V> delegate;

    private ImmutableDouble2ObjOrderedMap(Double2ObjOrderedMap<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> Double2ObjOrderedMap<V> of() {
        return (Double2ObjOrderedMap<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> Double2ObjOrderedMap<V> copyOf(Double2ObjMap<V> source) {
        if (source instanceof ImmutableDouble2ObjOrderedMap<?> immutable) {
            return (Double2ObjOrderedMap<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableDouble2ObjOrderedMap<>(new Double2ObjLinkedMap<>(source));
    }

    public static <V> Double2ObjOrderedMap<V> wrap(Double2ObjOrderedMap<V> target) {
        if (target instanceof ImmutableDouble2ObjOrderedMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDouble2ObjOrderedMap<>(target);
    }

    @Override
    public Double2ObjOrderedMap<V> reversed() {
        return new ImmutableDouble2ObjOrderedMap<>(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(double key) {
        return delegate.get(key);
    }

    @Override
    public V getOrDefault(double key, V fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public boolean containsKey(double key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(V value) {
        return delegate.containsValue(value);
    }

    @Override
    public V put(double key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V putIfAbsent(double key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Double2ObjMap<? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(double key, DoubleFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfPresent(double key, DoubleObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V compute(double key, DoubleObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V merge(double key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleObjPredicate<? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleObjPredicate<? super V> filter) {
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
    public Double2ObjCursor<V> cursor() {
        Double2ObjCursor<V> cursor = delegate.cursor();
        return new Double2ObjCursor<>() {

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
            public double key() {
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
    public Map<Double, V> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public double firstKey() {
        return delegate.firstKey();
    }

    @Override
    public double lastKey() {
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
