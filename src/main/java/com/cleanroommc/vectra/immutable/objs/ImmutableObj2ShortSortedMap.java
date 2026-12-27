/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjShortConsumer;
import com.cleanroommc.vectra.api.function.ObjShortPredicate;
import com.cleanroommc.vectra.api.function.ObjShortToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.function.ToShortFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2ShortCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ShortMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ShortSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.objs.Obj2ShortTreeMap;

import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableObj2ShortSortedMap<K> implements Obj2ShortSortedMap<K>, Immutable {

    private final Obj2ShortSortedMap<K> delegate;

    private ImmutableObj2ShortSortedMap(Obj2ShortSortedMap<K> delegate) {
        this.delegate = delegate;
    }

    public static <K> Obj2ShortSortedMap<K> of() {
        return new ImmutableObj2ShortSortedMap<>(new Obj2ShortTreeMap<>());
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2ShortSortedMap<K> copyOf(Obj2ShortMap<K> source) {
        if (source instanceof ImmutableObj2ShortSortedMap<?> immutable) {
            return (Obj2ShortSortedMap<K>) immutable;
        }
        Obj2ShortTreeMap<K> copy = new Obj2ShortTreeMap<>(source instanceof Obj2ShortSortedMap<K> ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableObj2ShortSortedMap<>(copy);
    }

    public static <K> Obj2ShortSortedMap<K> wrap(Obj2ShortSortedMap<K> target) {
        if (target instanceof ImmutableObj2ShortSortedMap<?>) {
            return target;
        }
        return new ImmutableObj2ShortSortedMap<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(K key) {
        return delegate.get(key);
    }

    @Override
    public short getOrDefault(K key, short fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(K key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(K key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(short value) {
        return delegate.containsValue(value);
    }

    @Override
    public short put(K key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short putIfAbsent(K key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2ShortMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(K key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAdd(K key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short updateAndGet(K key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndUpdate(K key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short incrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndIncrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short decrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndDecrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short accumulateAndGet(K key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAccumulate(K key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(K key, ToShortFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfPresent(K key, ObjShortToShortFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short merge(K key, short value, ShortBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjShortConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjShortPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjShortPredicate<? super K> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<K> keyStream() {
        return delegate.keyStream();
    }

    @Override
    public IntStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Obj2ShortCursor<K> cursor() {
        Obj2ShortCursor<K> cursor = delegate.cursor();
        return new Obj2ShortCursor<>() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<K, Short> asMap() {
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
    public Obj2ShortSortedMap<K> reversed() {
        return new ImmutableObj2ShortSortedMap<>(delegate.reversed());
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
