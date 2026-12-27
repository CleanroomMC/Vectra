/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.bimap.doubles.Double2LongBiMap;
import com.cleanroommc.vectra.api.bimap.longs.Long2DoubleBiMap;
import com.cleanroommc.vectra.api.function.LongDoubleConsumer;
import com.cleanroommc.vectra.api.function.LongDoublePredicate;
import com.cleanroommc.vectra.api.function.LongDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.map.longs.Long2DoubleCursor;
import com.cleanroommc.vectra.api.map.longs.Long2DoubleMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.longs.Long2DoubleHashBiMap;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDouble2LongBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.function.LongToDoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.LongStream;

public final class ImmutableLong2DoubleBiMap implements Long2DoubleBiMap, Immutable {

    private static final Long2DoubleBiMap EMPTY = new ImmutableLong2DoubleBiMap(new Long2DoubleHashBiMap());

    private final Long2DoubleBiMap delegate;

    private ImmutableLong2DoubleBiMap(Long2DoubleBiMap delegate) {
        this.delegate = delegate;
    }

    public static Long2DoubleBiMap of() {
        return EMPTY;
    }

    public static Long2DoubleBiMap copyOf(Long2DoubleMap source) {
        if (source instanceof ImmutableLong2DoubleBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableLong2DoubleBiMap(new Long2DoubleHashBiMap(source));
    }

    public static Long2DoubleBiMap wrap(Long2DoubleBiMap target) {
        if (target instanceof ImmutableLong2DoubleBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLong2DoubleBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(long key) {
        return delegate.get(key);
    }

    @Override
    public double getOrDefault(long key, double fallback) {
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
    public boolean containsValue(double value) {
        return delegate.containsValue(value);
    }

    @Override
    public double put(long key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double putIfAbsent(long key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Long2DoubleMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(long key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAdd(long key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double updateAndGet(long key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndUpdate(long key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double incrementAndGet(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndIncrement(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double decrementAndGet(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndDecrement(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double accumulateAndGet(long key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAccumulate(long key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(long key, LongToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfPresent(long key, LongDoubleToDoubleFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double merge(long key, double value, DoubleBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongDoublePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongDoublePredicate filter) {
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
    public Long2DoubleCursor cursor() {
        Long2DoubleCursor cursor = delegate.cursor();
        return new Long2DoubleCursor() {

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
            public double value() {
                return cursor.value();
            }

            @Override
            public void value(double value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Long, Double> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Double2LongBiMap inverse() {
        return ImmutableDouble2LongBiMap.wrap(delegate.inverse());
    }

    @Override
    public double forcePut(long key, double value) {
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
