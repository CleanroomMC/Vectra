/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongComparator;
import com.cleanroommc.vectra.api.function.LongObjConsumer;
import com.cleanroommc.vectra.api.function.LongObjFunction;
import com.cleanroommc.vectra.api.function.LongObjPredicate;
import com.cleanroommc.vectra.api.map.longs.Long2ObjCursor;
import com.cleanroommc.vectra.api.map.longs.Long2ObjMap;
import com.cleanroommc.vectra.api.map.longs.Long2ObjSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.longs.Long2ObjTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.LongFunction;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public final class ImmutableLong2ObjSortedMap<V> implements Long2ObjSortedMap<V>, Immutable {

    private final Long2ObjSortedMap<V> delegate;

    private ImmutableLong2ObjSortedMap(Long2ObjSortedMap<V> delegate) {
        this.delegate = delegate;
    }

    public static <V> Long2ObjSortedMap<V> of() {
        return new ImmutableLong2ObjSortedMap<>(new Long2ObjTreeMap<>());
    }

    @SuppressWarnings("unchecked")
    public static <V> Long2ObjSortedMap<V> copyOf(Long2ObjMap<V> source) {
        if (source instanceof ImmutableLong2ObjSortedMap<?> immutable) {
            return (Long2ObjSortedMap<V>) immutable;
        }
        Long2ObjTreeMap<V> copy = new Long2ObjTreeMap<>(source instanceof Long2ObjSortedMap<V> ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableLong2ObjSortedMap<>(copy);
    }

    public static <V> Long2ObjSortedMap<V> wrap(Long2ObjSortedMap<V> target) {
        if (target instanceof ImmutableLong2ObjSortedMap<?>) {
            return target;
        }
        return new ImmutableLong2ObjSortedMap<>(target);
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
        return delegate.containsValue(value);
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
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public long firstKey() {
        return delegate.firstKey();
    }

    @Override
    public long lastKey() {
        return delegate.lastKey();
    }

    @Override
    public long floorKey(long key, long fallback) {
        return delegate.floorKey(key, fallback);
    }

    @Override
    public long ceilingKey(long key, long fallback) {
        return delegate.ceilingKey(key, fallback);
    }

    @Override
    public long lowerKey(long key, long fallback) {
        return delegate.lowerKey(key, fallback);
    }

    @Override
    public long higherKey(long key, long fallback) {
        return delegate.higherKey(key, fallback);
    }

    @Override
    public LongComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public Long2ObjSortedMap<V> reversed() {
        return new ImmutableLong2ObjSortedMap<>(delegate.reversed());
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
