/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjLongPredicate;
import com.cleanroommc.vectra.api.function.ObjLongToLongFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2LongCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;
import com.cleanroommc.vectra.api.map.objs.Obj2LongSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.objs.Obj2LongTreeMap;

import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.function.ObjLongConsumer;
import java.util.function.ToLongFunction;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public final class ImmutableObj2LongSortedMap<K> implements Obj2LongSortedMap<K>, Immutable {

    private final Obj2LongSortedMap<K> delegate;

    private ImmutableObj2LongSortedMap(Obj2LongSortedMap<K> delegate) {
        this.delegate = delegate;
    }

    public static <K> Obj2LongSortedMap<K> of() {
        return new ImmutableObj2LongSortedMap<>(new Obj2LongTreeMap<>());
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2LongSortedMap<K> copyOf(Obj2LongMap<K> source) {
        if (source instanceof ImmutableObj2LongSortedMap<?> immutable) {
            return (Obj2LongSortedMap<K>) immutable;
        }
        Obj2LongTreeMap<K> copy = new Obj2LongTreeMap<>(source instanceof Obj2LongSortedMap<K> ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableObj2LongSortedMap<>(copy);
    }

    public static <K> Obj2LongSortedMap<K> wrap(Obj2LongSortedMap<K> target) {
        if (target instanceof ImmutableObj2LongSortedMap<?>) {
            return target;
        }
        return new ImmutableObj2LongSortedMap<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(K key) {
        return delegate.get(key);
    }

    @Override
    public long getOrDefault(K key, long fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalLong getOptional(K key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(K key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(long value) {
        return delegate.containsValue(value);
    }

    @Override
    public long put(K key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long putIfAbsent(K key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2LongMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(K key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAdd(K key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long updateAndGet(K key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndUpdate(K key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long incrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndIncrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long decrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndDecrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long accumulateAndGet(K key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAccumulate(K key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(K key, ToLongFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfPresent(K key, ObjLongToLongFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long merge(K key, long value, LongBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjLongConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjLongPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjLongPredicate<? super K> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<K> keyStream() {
        return delegate.keyStream();
    }

    @Override
    public LongStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Obj2LongCursor<K> cursor() {
        Obj2LongCursor<K> cursor = delegate.cursor();
        return new Obj2LongCursor<>() {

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
            public K key() {
                return cursor.key();
            }

            @Override
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<K, Long> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public K firstKey() {
        return delegate.firstKey();
    }

    @Override
    public K lastKey() {
        return delegate.lastKey();
    }

    @Override
    public K floorKey(K key) {
        return delegate.floorKey(key);
    }

    @Override
    public K ceilingKey(K key) {
        return delegate.ceilingKey(key);
    }

    @Override
    public K lowerKey(K key) {
        return delegate.lowerKey(key);
    }

    @Override
    public K higherKey(K key) {
        return delegate.higherKey(key);
    }

    @Override
    public Comparator<? super K> comparator() {
        return delegate.comparator();
    }

    @Override
    public Obj2LongSortedMap<K> reversed() {
        return new ImmutableObj2LongSortedMap<>(delegate.reversed());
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
