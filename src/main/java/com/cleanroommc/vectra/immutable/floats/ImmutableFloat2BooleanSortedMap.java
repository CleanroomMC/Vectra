/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.FloatBooleanConsumer;
import com.cleanroommc.vectra.api.function.FloatBooleanPredicate;
import com.cleanroommc.vectra.api.function.FloatBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.FloatComparator;
import com.cleanroommc.vectra.api.function.FloatToBooleanFunction;
import com.cleanroommc.vectra.api.map.floats.Float2BooleanCursor;
import com.cleanroommc.vectra.api.map.floats.Float2BooleanMap;
import com.cleanroommc.vectra.api.map.floats.Float2BooleanSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.floats.Float2BooleanTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableFloat2BooleanSortedMap implements Float2BooleanSortedMap, Immutable {

    private final Float2BooleanSortedMap delegate;

    private ImmutableFloat2BooleanSortedMap(Float2BooleanSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Float2BooleanSortedMap of() {
        return new ImmutableFloat2BooleanSortedMap(new Float2BooleanTreeMap());
    }

    public static Float2BooleanSortedMap copyOf(Float2BooleanMap source) {
        if (source instanceof ImmutableFloat2BooleanSortedMap immutable) {
            return immutable;
        }
        Float2BooleanTreeMap copy = new Float2BooleanTreeMap(source instanceof Float2BooleanSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableFloat2BooleanSortedMap(copy);
    }

    public static Float2BooleanSortedMap wrap(Float2BooleanSortedMap target) {
        if (target instanceof ImmutableFloat2BooleanSortedMap) {
            return target;
        }
        return new ImmutableFloat2BooleanSortedMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(float key) {
        return delegate.get(key);
    }

    @Override
    public boolean getOrDefault(float key, boolean fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(float key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(float key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(boolean value) {
        return delegate.containsValue(value);
    }

    @Override
    public boolean put(float key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean putIfAbsent(float key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Float2BooleanMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean updateAndGet(float key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndUpdate(float key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean accumulateAndGet(float key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndAccumulate(float key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(float key, FloatToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfPresent(float key, FloatBooleanToBooleanFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean merge(float key, boolean value, BooleanBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatBooleanPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatBooleanPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public IntStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Float2BooleanCursor cursor() {
        Float2BooleanCursor cursor = delegate.cursor();
        return new Float2BooleanCursor() {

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
            public float key() {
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
    public Map<Float, Boolean> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public float firstKey() {
        return delegate.firstKey();
    }

    @Override
    public float lastKey() {
        return delegate.lastKey();
    }

    @Override
    public float floorKey(float key, float fallback) {
        return delegate.floorKey(key, fallback);
    }

    @Override
    public float ceilingKey(float key, float fallback) {
        return delegate.ceilingKey(key, fallback);
    }

    @Override
    public float lowerKey(float key, float fallback) {
        return delegate.lowerKey(key, fallback);
    }

    @Override
    public float higherKey(float key, float fallback) {
        return delegate.higherKey(key, fallback);
    }

    @Override
    public FloatComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public Float2BooleanSortedMap reversed() {
        return new ImmutableFloat2BooleanSortedMap(delegate.reversed());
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
