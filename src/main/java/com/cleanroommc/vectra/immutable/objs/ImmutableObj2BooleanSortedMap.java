/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjBooleanPredicate;
import com.cleanroommc.vectra.api.function.ObjBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.ToBooleanFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanMap;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.objs.Obj2BooleanTreeMap;

import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableObj2BooleanSortedMap<K> implements Obj2BooleanSortedMap<K>, Immutable {

    private final Obj2BooleanSortedMap<K> delegate;

    private ImmutableObj2BooleanSortedMap(Obj2BooleanSortedMap<K> delegate) {
        this.delegate = delegate;
    }

    public static <K> Obj2BooleanSortedMap<K> of() {
        return new ImmutableObj2BooleanSortedMap<>(new Obj2BooleanTreeMap<>());
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2BooleanSortedMap<K> copyOf(Obj2BooleanMap<K> source) {
        if (source instanceof ImmutableObj2BooleanSortedMap<?> immutable) {
            return (Obj2BooleanSortedMap<K>) immutable;
        }
        Obj2BooleanTreeMap<K> copy = new Obj2BooleanTreeMap<>(source instanceof Obj2BooleanSortedMap<K> ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableObj2BooleanSortedMap<>(copy);
    }

    public static <K> Obj2BooleanSortedMap<K> wrap(Obj2BooleanSortedMap<K> target) {
        if (target instanceof ImmutableObj2BooleanSortedMap<?>) {
            return target;
        }
        return new ImmutableObj2BooleanSortedMap<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(K key) {
        return delegate.get(key);
    }

    @Override
    public boolean getOrDefault(K key, boolean fallback) {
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
    public boolean containsValue(boolean value) {
        return delegate.containsValue(value);
    }

    @Override
    public boolean put(K key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean putIfAbsent(K key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2BooleanMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean updateAndGet(K key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndUpdate(K key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean accumulateAndGet(K key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndAccumulate(K key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(K key, ToBooleanFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfPresent(K key, ObjBooleanToBooleanFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean merge(K key, boolean value, BooleanBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjBooleanConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjBooleanPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjBooleanPredicate<? super K> filter) {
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
    public Obj2BooleanCursor<K> cursor() {
        Obj2BooleanCursor<K> cursor = delegate.cursor();
        return new Obj2BooleanCursor<>() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<K, Boolean> asMap() {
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
    public Obj2BooleanSortedMap<K> reversed() {
        return new ImmutableObj2BooleanSortedMap<>(delegate.reversed());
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
