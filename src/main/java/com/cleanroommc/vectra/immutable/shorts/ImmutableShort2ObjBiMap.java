/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.bimap.objs.Obj2ShortBiMap;
import com.cleanroommc.vectra.api.bimap.shorts.Short2ObjBiMap;
import com.cleanroommc.vectra.api.function.ShortFunction;
import com.cleanroommc.vectra.api.function.ShortObjConsumer;
import com.cleanroommc.vectra.api.function.ShortObjFunction;
import com.cleanroommc.vectra.api.function.ShortObjPredicate;
import com.cleanroommc.vectra.api.map.shorts.Short2ObjCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2ObjMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.shorts.Short2ObjHashBiMap;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2ShortBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableShort2ObjBiMap<V> implements Short2ObjBiMap<V>, Immutable {

    private static final Short2ObjBiMap<?> EMPTY = new ImmutableShort2ObjBiMap<>(new Short2ObjHashBiMap<>());

    private final Short2ObjBiMap<V> delegate;

    private ImmutableShort2ObjBiMap(Short2ObjBiMap<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> Short2ObjBiMap<V> of() {
        return (Short2ObjBiMap<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> Short2ObjBiMap<V> copyOf(Short2ObjMap<V> source) {
        if (source instanceof Immutable && source instanceof Short2ObjBiMap<?> immutable) {
            return (Short2ObjBiMap<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableShort2ObjBiMap<>(new Short2ObjHashBiMap<>(source));
    }

    public static <V> Short2ObjBiMap<V> wrap(Short2ObjBiMap<V> target) {
        if (target instanceof ImmutableShort2ObjBiMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShort2ObjBiMap<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(short key) {
        return delegate.get(key);
    }

    @Override
    public V getOrDefault(short key, V fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public boolean containsKey(short key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(V value) {
        return delegate.containsValue(value);
    }

    @Override
    public V put(short key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V putIfAbsent(short key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Short2ObjMap<? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(short key, ShortFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfPresent(short key, ShortObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V compute(short key, ShortObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V merge(short key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortObjPredicate<? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortObjPredicate<? super V> filter) {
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
    public Short2ObjCursor<V> cursor() {
        Short2ObjCursor<V> cursor = delegate.cursor();
        return new Short2ObjCursor<>() {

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
            public short key() {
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
    public Map<Short, V> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Obj2ShortBiMap<V> inverse() {
        return ImmutableObj2ShortBiMap.wrap(delegate.inverse());
    }

    @Override
    public V forcePut(short key, V value) {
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
