/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.IntBooleanConsumer;
import com.cleanroommc.vectra.api.function.IntBooleanPredicate;
import com.cleanroommc.vectra.api.function.IntBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.function.IntToBooleanFunction;
import com.cleanroommc.vectra.api.map.ints.Int2BooleanCursor;
import com.cleanroommc.vectra.api.map.ints.Int2BooleanMap;
import com.cleanroommc.vectra.api.map.ints.Int2BooleanSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.ints.Int2BooleanTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableInt2BooleanSortedMap implements Int2BooleanSortedMap, Immutable {

    private final Int2BooleanSortedMap delegate;

    private ImmutableInt2BooleanSortedMap(Int2BooleanSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Int2BooleanSortedMap of() {
        return new ImmutableInt2BooleanSortedMap(new Int2BooleanTreeMap());
    }

    public static Int2BooleanSortedMap copyOf(Int2BooleanMap source) {
        if (source instanceof ImmutableInt2BooleanSortedMap immutable) {
            return immutable;
        }
        Int2BooleanTreeMap copy = new Int2BooleanTreeMap(source instanceof Int2BooleanSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableInt2BooleanSortedMap(copy);
    }

    public static Int2BooleanSortedMap wrap(Int2BooleanSortedMap target) {
        if (target instanceof ImmutableInt2BooleanSortedMap) {
            return target;
        }
        return new ImmutableInt2BooleanSortedMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(int key) {
        return delegate.get(key);
    }

    @Override
    public boolean getOrDefault(int key, boolean fallback) {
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
    public boolean containsValue(boolean value) {
        return delegate.containsValue(value);
    }

    @Override
    public boolean put(int key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean putIfAbsent(int key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Int2BooleanMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean updateAndGet(int key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndUpdate(int key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean accumulateAndGet(int key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndAccumulate(int key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(int key, IntToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfPresent(int key, IntBooleanToBooleanFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean merge(int key, boolean value, BooleanBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntBooleanPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntBooleanPredicate filter) {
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
    public Int2BooleanCursor cursor() {
        Int2BooleanCursor cursor = delegate.cursor();
        return new Int2BooleanCursor() {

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
    public Map<Integer, Boolean> asMap() {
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
    public Int2BooleanSortedMap reversed() {
        return new ImmutableInt2BooleanSortedMap(delegate.reversed());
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
