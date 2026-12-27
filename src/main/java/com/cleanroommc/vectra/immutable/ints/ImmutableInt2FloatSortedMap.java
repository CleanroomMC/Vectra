/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.function.IntFloatConsumer;
import com.cleanroommc.vectra.api.function.IntFloatPredicate;
import com.cleanroommc.vectra.api.function.IntFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.IntToFloatFunction;
import com.cleanroommc.vectra.api.map.ints.Int2FloatCursor;
import com.cleanroommc.vectra.api.map.ints.Int2FloatMap;
import com.cleanroommc.vectra.api.map.ints.Int2FloatSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.ints.Int2FloatTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableInt2FloatSortedMap implements Int2FloatSortedMap, Immutable {

    private final Int2FloatSortedMap delegate;

    private ImmutableInt2FloatSortedMap(Int2FloatSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Int2FloatSortedMap of() {
        return new ImmutableInt2FloatSortedMap(new Int2FloatTreeMap());
    }

    public static Int2FloatSortedMap copyOf(Int2FloatMap source) {
        if (source instanceof ImmutableInt2FloatSortedMap immutable) {
            return immutable;
        }
        Int2FloatTreeMap copy = new Int2FloatTreeMap(source instanceof Int2FloatSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableInt2FloatSortedMap(copy);
    }

    public static Int2FloatSortedMap wrap(Int2FloatSortedMap target) {
        if (target instanceof ImmutableInt2FloatSortedMap) {
            return target;
        }
        return new ImmutableInt2FloatSortedMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(int key) {
        return delegate.get(key);
    }

    @Override
    public float getOrDefault(int key, float fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(int key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(int key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(float value) {
        return delegate.containsValue(value);
    }

    @Override
    public float put(int key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float putIfAbsent(int key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Int2FloatMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(int key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAdd(int key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float updateAndGet(int key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndUpdate(int key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float incrementAndGet(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndIncrement(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float decrementAndGet(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndDecrement(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float accumulateAndGet(int key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAccumulate(int key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(int key, IntToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfPresent(int key, IntFloatToFloatFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float merge(int key, float value, FloatBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntFloatPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntFloatPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public DoubleStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Int2FloatCursor cursor() {
        Int2FloatCursor cursor = delegate.cursor();
        return new Int2FloatCursor() {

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
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Integer, Float> asMap() {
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
    public Int2FloatSortedMap reversed() {
        return new ImmutableInt2FloatSortedMap(delegate.reversed());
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
