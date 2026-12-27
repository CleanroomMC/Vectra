/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.bimap.bytes.Byte2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2ByteBiMap;
import com.cleanroommc.vectra.api.function.ByteFunction;
import com.cleanroommc.vectra.api.function.ByteObjConsumer;
import com.cleanroommc.vectra.api.function.ByteObjFunction;
import com.cleanroommc.vectra.api.function.ByteObjPredicate;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.bytes.Byte2ObjHashBiMap;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2ByteBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableByte2ObjBiMap<V> implements Byte2ObjBiMap<V>, Immutable {

    private static final Byte2ObjBiMap<?> EMPTY = new ImmutableByte2ObjBiMap<>(new Byte2ObjHashBiMap<>());

    private final Byte2ObjBiMap<V> delegate;

    private ImmutableByte2ObjBiMap(Byte2ObjBiMap<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> Byte2ObjBiMap<V> of() {
        return (Byte2ObjBiMap<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> Byte2ObjBiMap<V> copyOf(Byte2ObjMap<V> source) {
        if (source instanceof Immutable && source instanceof Byte2ObjBiMap<?> immutable) {
            return (Byte2ObjBiMap<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableByte2ObjBiMap<>(new Byte2ObjHashBiMap<>(source));
    }

    public static <V> Byte2ObjBiMap<V> wrap(Byte2ObjBiMap<V> target) {
        if (target instanceof ImmutableByte2ObjBiMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByte2ObjBiMap<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(byte key) {
        return delegate.get(key);
    }

    @Override
    public V getOrDefault(byte key, V fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public boolean containsKey(byte key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(V value) {
        return delegate.containsValue(value);
    }

    @Override
    public V put(byte key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V putIfAbsent(byte key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Byte2ObjMap<? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(byte key, ByteFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfPresent(byte key, ByteObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V compute(byte key, ByteObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V merge(byte key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteObjPredicate<? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteObjPredicate<? super V> filter) {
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
    public Byte2ObjCursor<V> cursor() {
        Byte2ObjCursor<V> cursor = delegate.cursor();
        return new Byte2ObjCursor<>() {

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
            public byte key() {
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
    public Map<Byte, V> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Obj2ByteBiMap<V> inverse() {
        return ImmutableObj2ByteBiMap.wrap(delegate.inverse());
    }

    @Override
    public V forcePut(byte key, V value) {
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
