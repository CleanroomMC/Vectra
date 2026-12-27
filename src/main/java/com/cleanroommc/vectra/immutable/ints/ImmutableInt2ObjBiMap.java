/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.bimap.ints.Int2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2IntBiMap;
import com.cleanroommc.vectra.api.function.IntObjConsumer;
import com.cleanroommc.vectra.api.function.IntObjFunction;
import com.cleanroommc.vectra.api.function.IntObjPredicate;
import com.cleanroommc.vectra.api.map.ints.Int2ObjCursor;
import com.cleanroommc.vectra.api.map.ints.Int2ObjMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.ints.Int2ObjHashBiMap;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2IntBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableInt2ObjBiMap<V> implements Int2ObjBiMap<V>, Immutable {

    private static final Int2ObjBiMap<?> EMPTY = new ImmutableInt2ObjBiMap<>(new Int2ObjHashBiMap<>());

    private final Int2ObjBiMap<V> delegate;

    private ImmutableInt2ObjBiMap(Int2ObjBiMap<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> Int2ObjBiMap<V> of() {
        return (Int2ObjBiMap<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> Int2ObjBiMap<V> copyOf(Int2ObjMap<V> source) {
        if (source instanceof Immutable && source instanceof Int2ObjBiMap<?> immutable) {
            return (Int2ObjBiMap<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableInt2ObjBiMap<>(new Int2ObjHashBiMap<>(source));
    }

    public static <V> Int2ObjBiMap<V> wrap(Int2ObjBiMap<V> target) {
        if (target instanceof ImmutableInt2ObjBiMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableInt2ObjBiMap<>(target);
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
    public Obj2IntBiMap<V> inverse() {
        return ImmutableObj2IntBiMap.wrap(delegate.inverse());
    }

    @Override
    public V forcePut(int key, V value) {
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
