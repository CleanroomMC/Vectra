/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.bimap.doubles.Double2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2DoubleBiMap;
import com.cleanroommc.vectra.api.function.DoubleObjConsumer;
import com.cleanroommc.vectra.api.function.DoubleObjFunction;
import com.cleanroommc.vectra.api.function.DoubleObjPredicate;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.doubles.Double2ObjHashBiMap;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2DoubleBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.DoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

public final class ImmutableDouble2ObjBiMap<V> implements Double2ObjBiMap<V>, Immutable {

    private static final Double2ObjBiMap<?> EMPTY = new ImmutableDouble2ObjBiMap<>(new Double2ObjHashBiMap<>());

    private final Double2ObjBiMap<V> delegate;

    private ImmutableDouble2ObjBiMap(Double2ObjBiMap<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> Double2ObjBiMap<V> of() {
        return (Double2ObjBiMap<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> Double2ObjBiMap<V> copyOf(Double2ObjMap<V> source) {
        if (source instanceof Immutable && source instanceof Double2ObjBiMap<?> immutable) {
            return (Double2ObjBiMap<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableDouble2ObjBiMap<>(new Double2ObjHashBiMap<>(source));
    }

    public static <V> Double2ObjBiMap<V> wrap(Double2ObjBiMap<V> target) {
        if (target instanceof ImmutableDouble2ObjBiMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDouble2ObjBiMap<>(target);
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
    public Obj2DoubleBiMap<V> inverse() {
        return ImmutableObj2DoubleBiMap.wrap(delegate.inverse());
    }

    @Override
    public V forcePut(double key, V value) {
        throw new UnsupportedOperationException();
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
