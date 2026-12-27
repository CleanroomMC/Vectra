/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.bimap.floats.Float2LongBiMap;
import com.cleanroommc.vectra.api.bimap.longs.Long2FloatBiMap;
import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.LongFloatConsumer;
import com.cleanroommc.vectra.api.function.LongFloatPredicate;
import com.cleanroommc.vectra.api.function.LongFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.LongToFloatFunction;
import com.cleanroommc.vectra.api.map.longs.Long2FloatCursor;
import com.cleanroommc.vectra.api.map.longs.Long2FloatMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.longs.Long2FloatHashBiMap;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloat2LongBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.DoubleStream;
import java.util.stream.LongStream;

public final class ImmutableLong2FloatBiMap implements Long2FloatBiMap, Immutable {

    private static final Long2FloatBiMap EMPTY = new ImmutableLong2FloatBiMap(new Long2FloatHashBiMap());

    private final Long2FloatBiMap delegate;

    private ImmutableLong2FloatBiMap(Long2FloatBiMap delegate) {
        this.delegate = delegate;
    }

    public static Long2FloatBiMap of() {
        return EMPTY;
    }

    public static Long2FloatBiMap copyOf(Long2FloatMap source) {
        if (source instanceof ImmutableLong2FloatBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableLong2FloatBiMap(new Long2FloatHashBiMap(source));
    }

    public static Long2FloatBiMap wrap(Long2FloatBiMap target) {
        if (target instanceof ImmutableLong2FloatBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLong2FloatBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(long key) {
        return delegate.get(key);
    }

    @Override
    public float getOrDefault(long key, float fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(long key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(long key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(float value) {
        return delegate.containsValue(value);
    }

    @Override
    public float put(long key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float putIfAbsent(long key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Long2FloatMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(long key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAdd(long key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float updateAndGet(long key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndUpdate(long key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float incrementAndGet(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndIncrement(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float decrementAndGet(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndDecrement(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float accumulateAndGet(long key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAccumulate(long key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(long key, LongToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfPresent(long key, LongFloatToFloatFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float merge(long key, float value, FloatBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongFloatPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongFloatPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public LongStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public DoubleStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Long2FloatCursor cursor() {
        Long2FloatCursor cursor = delegate.cursor();
        return new Long2FloatCursor() {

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
    public Map<Long, Float> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Float2LongBiMap inverse() {
        return ImmutableFloat2LongBiMap.wrap(delegate.inverse());
    }

    @Override
    public float forcePut(long key, float value) {
        throw new UnsupportedOperationException();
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
