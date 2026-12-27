/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.bimap.doubles.Double2ShortBiMap;
import com.cleanroommc.vectra.api.bimap.shorts.Short2DoubleBiMap;
import com.cleanroommc.vectra.api.function.DoubleShortConsumer;
import com.cleanroommc.vectra.api.function.DoubleShortPredicate;
import com.cleanroommc.vectra.api.function.DoubleShortToShortFunction;
import com.cleanroommc.vectra.api.function.DoubleToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.doubles.Double2ShortCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2ShortMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.doubles.Double2ShortHashBiMap;
import com.cleanroommc.vectra.immutable.shorts.ImmutableShort2DoubleBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableDouble2ShortBiMap implements Double2ShortBiMap, Immutable {

    private static final Double2ShortBiMap EMPTY = new ImmutableDouble2ShortBiMap(new Double2ShortHashBiMap());

    private final Double2ShortBiMap delegate;

    private ImmutableDouble2ShortBiMap(Double2ShortBiMap delegate) {
        this.delegate = delegate;
    }

    public static Double2ShortBiMap of() {
        return EMPTY;
    }

    public static Double2ShortBiMap copyOf(Double2ShortMap source) {
        if (source instanceof ImmutableDouble2ShortBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableDouble2ShortBiMap(new Double2ShortHashBiMap(source));
    }

    public static Double2ShortBiMap wrap(Double2ShortBiMap target) {
        if (target instanceof ImmutableDouble2ShortBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDouble2ShortBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(double key) {
        return delegate.get(key);
    }

    @Override
    public short getOrDefault(double key, short fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(double key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(double key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(short value) {
        return delegate.containsValue(value);
    }

    @Override
    public short put(double key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short putIfAbsent(double key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Double2ShortMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(double key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAdd(double key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short updateAndGet(double key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndUpdate(double key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short incrementAndGet(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndIncrement(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short decrementAndGet(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndDecrement(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short accumulateAndGet(double key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAccumulate(double key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(double key, DoubleToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfPresent(double key, DoubleShortToShortFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short merge(double key, short value, ShortBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleShortPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleShortPredicate filter) {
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
    public Double2ShortCursor cursor() {
        Double2ShortCursor cursor = delegate.cursor();
        return new Double2ShortCursor() {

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
    public Map<Double, Short> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Short2DoubleBiMap inverse() {
        return ImmutableShort2DoubleBiMap.wrap(delegate.inverse());
    }

    @Override
    public short forcePut(double key, short value) {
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
