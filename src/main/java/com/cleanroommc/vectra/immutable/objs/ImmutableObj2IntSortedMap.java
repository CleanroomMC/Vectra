/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjIntPredicate;
import com.cleanroommc.vectra.api.function.ObjIntToIntFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2IntCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.api.map.objs.Obj2IntSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.objs.Obj2IntTreeMap;

import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableObj2IntSortedMap<K> implements Obj2IntSortedMap<K>, Immutable {

    private final Obj2IntSortedMap<K> delegate;

    private ImmutableObj2IntSortedMap(Obj2IntSortedMap<K> delegate) {
        this.delegate = delegate;
    }

    public static <K> Obj2IntSortedMap<K> of() {
        return new ImmutableObj2IntSortedMap<>(new Obj2IntTreeMap<>());
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2IntSortedMap<K> copyOf(Obj2IntMap<K> source) {
        if (source instanceof ImmutableObj2IntSortedMap<?> immutable) {
            return (Obj2IntSortedMap<K>) immutable;
        }
        Obj2IntTreeMap<K> copy = new Obj2IntTreeMap<>(source instanceof Obj2IntSortedMap<K> ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableObj2IntSortedMap<>(copy);
    }

    public static <K> Obj2IntSortedMap<K> wrap(Obj2IntSortedMap<K> target) {
        if (target instanceof ImmutableObj2IntSortedMap<?>) {
            return target;
        }
        return new ImmutableObj2IntSortedMap<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(K key) {
        return delegate.get(key);
    }

    @Override
    public int getOrDefault(K key, int fallback) {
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
    public boolean containsValue(int value) {
        return delegate.containsValue(value);
    }

    @Override
    public int put(K key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int putIfAbsent(K key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2IntMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(K key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAdd(K key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int updateAndGet(K key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndUpdate(K key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int incrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndIncrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int decrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndDecrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int accumulateAndGet(K key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAccumulate(K key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(K key, ToIntFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfPresent(K key, ObjIntToIntFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int merge(K key, int value, IntBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjIntConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjIntPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjIntPredicate<? super K> filter) {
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
    public Obj2IntCursor<K> cursor() {
        Obj2IntCursor<K> cursor = delegate.cursor();
        return new Obj2IntCursor<>() {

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
            public int value() {
                return cursor.value();
            }

            @Override
            public void value(int value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<K, Integer> asMap() {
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
    public Obj2IntSortedMap<K> reversed() {
        return new ImmutableObj2IntSortedMap<>(delegate.reversed());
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
