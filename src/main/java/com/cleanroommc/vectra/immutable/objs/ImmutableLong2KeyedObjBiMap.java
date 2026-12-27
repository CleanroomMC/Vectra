/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.bimap.longs.Long2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2LongBiMap;
import com.cleanroommc.vectra.api.function.LongObjConsumer;
import com.cleanroommc.vectra.api.function.LongObjFunction;
import com.cleanroommc.vectra.api.function.LongObjPredicate;
import com.cleanroommc.vectra.api.map.longs.Long2ObjCursor;
import com.cleanroommc.vectra.api.map.longs.Long2ObjMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.longs.Long2ObjMapView;

import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.LongFunction;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/**
 * The inverse of a bimap copy of an identity or custom strategy map.
 */
final class ImmutableLong2KeyedObjBiMap<V> implements Long2ObjBiMap<V>, Immutable {

    private final Long2ObjMap<V> delegate;
    private final Obj2LongBiMap<V> inverse;

    ImmutableLong2KeyedObjBiMap(Long2ObjMap<V> delegate, Obj2LongBiMap<V> inverse) {
        this.delegate = delegate;
        this.inverse = inverse;
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(long key) {
        return delegate.get(key);
    }

    @Override
    public V getOrDefault(long key, V fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public boolean containsKey(long key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(V value) {
        return inverse.containsKey(value);
    }

    @Override
    public V put(long key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V putIfAbsent(long key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Long2ObjMap<? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(long key, LongFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfPresent(long key, LongObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V compute(long key, LongObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V merge(long key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongObjPredicate<? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongObjPredicate<? super V> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public LongStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public Stream<V> valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Long2ObjCursor<V> cursor() {
        Long2ObjCursor<V> cursor = delegate.cursor();
        return new Long2ObjCursor<>() {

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
            public long key() {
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
    public Map<Long, V> asMap() {
        return new Long2ObjMapView<>(this);
    }

    @Override
    public Obj2LongBiMap<V> inverse() {
        return inverse;
    }

    @Override
    public V forcePut(long key, V value) {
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
