/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatComparator;
import com.cleanroommc.vectra.api.function.FloatLongConsumer;
import com.cleanroommc.vectra.api.function.FloatLongPredicate;
import com.cleanroommc.vectra.api.function.FloatLongToLongFunction;
import com.cleanroommc.vectra.api.function.FloatToLongFunction;
import com.cleanroommc.vectra.api.map.floats.Float2LongCursor;
import com.cleanroommc.vectra.api.map.floats.Float2LongMap;
import com.cleanroommc.vectra.api.map.floats.Float2LongSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.floats.Float2LongTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.LongStream;

public final class ImmutableFloat2LongSortedMap implements Float2LongSortedMap, Immutable {

    private final Float2LongSortedMap delegate;

    private ImmutableFloat2LongSortedMap(Float2LongSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Float2LongSortedMap of() {
        return new ImmutableFloat2LongSortedMap(new Float2LongTreeMap());
    }

    public static Float2LongSortedMap copyOf(Float2LongMap source) {
        if (source instanceof ImmutableFloat2LongSortedMap immutable) {
            return immutable;
        }
        Float2LongTreeMap copy = new Float2LongTreeMap(source instanceof Float2LongSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableFloat2LongSortedMap(copy);
    }

    public static Float2LongSortedMap wrap(Float2LongSortedMap target) {
        if (target instanceof ImmutableFloat2LongSortedMap) {
            return target;
        }
        return new ImmutableFloat2LongSortedMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(float key) {
        return delegate.get(key);
    }

    @Override
    public long getOrDefault(float key, long fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalLong getOptional(float key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(float key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(long value) {
        return delegate.containsValue(value);
    }

    @Override
    public long put(float key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long putIfAbsent(float key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Float2LongMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(float key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAdd(float key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long updateAndGet(float key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndUpdate(float key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long incrementAndGet(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndIncrement(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long decrementAndGet(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndDecrement(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long accumulateAndGet(float key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAccumulate(float key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(float key, FloatToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfPresent(float key, FloatLongToLongFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long merge(float key, long value, LongBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatLongPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatLongPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public LongStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Float2LongCursor cursor() {
        Float2LongCursor cursor = delegate.cursor();
        return new Float2LongCursor() {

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
    public Map<Float, Long> asMap() {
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
    public Float2LongSortedMap reversed() {
        return new ImmutableFloat2LongSortedMap(delegate.reversed());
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
