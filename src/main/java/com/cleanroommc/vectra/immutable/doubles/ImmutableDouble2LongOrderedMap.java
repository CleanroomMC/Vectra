/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleLongConsumer;
import com.cleanroommc.vectra.api.function.DoubleLongPredicate;
import com.cleanroommc.vectra.api.function.DoubleLongToLongFunction;
import com.cleanroommc.vectra.api.map.doubles.Double2LongCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2LongMap;
import com.cleanroommc.vectra.api.map.doubles.Double2LongOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.doubles.Double2LongLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.DoubleToLongFunction;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.LongStream;

public final class ImmutableDouble2LongOrderedMap implements Double2LongOrderedMap, Immutable {

    private static final Double2LongOrderedMap EMPTY = new ImmutableDouble2LongOrderedMap(new Double2LongLinkedMap());

    private final Double2LongOrderedMap delegate;

    private ImmutableDouble2LongOrderedMap(Double2LongOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Double2LongOrderedMap of() {
        return EMPTY;
    }

    public static Double2LongOrderedMap copyOf(Double2LongMap source) {
        if (source instanceof ImmutableDouble2LongOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableDouble2LongOrderedMap(new Double2LongLinkedMap(source));
    }

    public static Double2LongOrderedMap wrap(Double2LongOrderedMap target) {
        if (target instanceof ImmutableDouble2LongOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDouble2LongOrderedMap(target);
    }

    @Override
    public Double2LongOrderedMap reversed() {
        return new ImmutableDouble2LongOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(double key) {
        return delegate.get(key);
    }

    @Override
    public long getOrDefault(double key, long fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalLong getOptional(double key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(double key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(long value) {
        return delegate.containsValue(value);
    }

    @Override
    public long put(double key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long putIfAbsent(double key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Double2LongMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(double key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAdd(double key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long updateAndGet(double key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndUpdate(double key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long incrementAndGet(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndIncrement(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long decrementAndGet(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndDecrement(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long accumulateAndGet(double key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAccumulate(double key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(double key, DoubleToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfPresent(double key, DoubleLongToLongFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long merge(double key, long value, LongBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleLongPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleLongPredicate filter) {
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
    public Double2LongCursor cursor() {
        Double2LongCursor cursor = delegate.cursor();
        return new Double2LongCursor() {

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
            public double key() {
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
    public Map<Double, Long> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public double firstKey() {
        return delegate.firstKey();
    }

    @Override
    public double lastKey() {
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
