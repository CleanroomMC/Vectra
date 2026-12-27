/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.function.IntShortConsumer;
import com.cleanroommc.vectra.api.function.IntShortPredicate;
import com.cleanroommc.vectra.api.function.IntShortToShortFunction;
import com.cleanroommc.vectra.api.function.IntToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.ints.Int2ShortCursor;
import com.cleanroommc.vectra.api.map.ints.Int2ShortMap;
import com.cleanroommc.vectra.api.map.ints.Int2ShortSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.ints.Int2ShortTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableInt2ShortSortedMap implements Int2ShortSortedMap, Immutable {

    private final Int2ShortSortedMap delegate;

    private ImmutableInt2ShortSortedMap(Int2ShortSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Int2ShortSortedMap of() {
        return new ImmutableInt2ShortSortedMap(new Int2ShortTreeMap());
    }

    public static Int2ShortSortedMap copyOf(Int2ShortMap source) {
        if (source instanceof ImmutableInt2ShortSortedMap immutable) {
            return immutable;
        }
        Int2ShortTreeMap copy = new Int2ShortTreeMap(source instanceof Int2ShortSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableInt2ShortSortedMap(copy);
    }

    public static Int2ShortSortedMap wrap(Int2ShortSortedMap target) {
        if (target instanceof ImmutableInt2ShortSortedMap) {
            return target;
        }
        return new ImmutableInt2ShortSortedMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(int key) {
        return delegate.get(key);
    }

    @Override
    public short getOrDefault(int key, short fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(int key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(int key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(short value) {
        return delegate.containsValue(value);
    }

    @Override
    public short put(int key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short putIfAbsent(int key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Int2ShortMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(int key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAdd(int key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short updateAndGet(int key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndUpdate(int key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short incrementAndGet(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndIncrement(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short decrementAndGet(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndDecrement(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short accumulateAndGet(int key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAccumulate(int key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(int key, IntToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfPresent(int key, IntShortToShortFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short merge(int key, short value, ShortBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntShortPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntShortPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public IntStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Int2ShortCursor cursor() {
        Int2ShortCursor cursor = delegate.cursor();
        return new Int2ShortCursor() {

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
    public Map<Integer, Short> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public int firstKey() {
        return delegate.firstKey();
    }

    @Override
    public int lastKey() {
        return delegate.lastKey();
    }

    @Override
    public int floorKey(int key, int fallback) {
        return delegate.floorKey(key, fallback);
    }

    @Override
    public int ceilingKey(int key, int fallback) {
        return delegate.ceilingKey(key, fallback);
    }

    @Override
    public int lowerKey(int key, int fallback) {
        return delegate.lowerKey(key, fallback);
    }

    @Override
    public int higherKey(int key, int fallback) {
        return delegate.higherKey(key, fallback);
    }

    @Override
    public IntComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public Int2ShortSortedMap reversed() {
        return new ImmutableInt2ShortSortedMap(delegate.reversed());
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
