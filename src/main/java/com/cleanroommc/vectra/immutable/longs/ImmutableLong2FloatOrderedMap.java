/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.LongFloatConsumer;
import com.cleanroommc.vectra.api.function.LongFloatPredicate;
import com.cleanroommc.vectra.api.function.LongFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.LongToFloatFunction;
import com.cleanroommc.vectra.api.map.longs.Long2FloatCursor;
import com.cleanroommc.vectra.api.map.longs.Long2FloatMap;
import com.cleanroommc.vectra.api.map.longs.Long2FloatOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.longs.Long2FloatLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.DoubleStream;
import java.util.stream.LongStream;

public final class ImmutableLong2FloatOrderedMap implements Long2FloatOrderedMap, Immutable {

    private static final Long2FloatOrderedMap EMPTY = new ImmutableLong2FloatOrderedMap(new Long2FloatLinkedMap());

    private final Long2FloatOrderedMap delegate;

    private ImmutableLong2FloatOrderedMap(Long2FloatOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Long2FloatOrderedMap of() {
        return EMPTY;
    }

    public static Long2FloatOrderedMap copyOf(Long2FloatMap source) {
        if (source instanceof ImmutableLong2FloatOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableLong2FloatOrderedMap(new Long2FloatLinkedMap(source));
    }

    public static Long2FloatOrderedMap wrap(Long2FloatOrderedMap target) {
        if (target instanceof ImmutableLong2FloatOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLong2FloatOrderedMap(target);
    }

    @Override
    public Long2FloatOrderedMap reversed() {
        return new ImmutableLong2FloatOrderedMap(delegate.reversed());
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
    public long firstKey() {
        return delegate.firstKey();
    }

    @Override
    public long lastKey() {
        return delegate.lastKey();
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
