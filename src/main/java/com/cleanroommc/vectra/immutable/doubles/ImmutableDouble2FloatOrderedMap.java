/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleFloatConsumer;
import com.cleanroommc.vectra.api.function.DoubleFloatPredicate;
import com.cleanroommc.vectra.api.function.DoubleFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.DoubleToFloatFunction;
import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.map.doubles.Double2FloatCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2FloatMap;
import com.cleanroommc.vectra.api.map.doubles.Double2FloatOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.doubles.Double2FloatLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.DoubleStream;

public final class ImmutableDouble2FloatOrderedMap implements Double2FloatOrderedMap, Immutable {

    private static final Double2FloatOrderedMap EMPTY = new ImmutableDouble2FloatOrderedMap(new Double2FloatLinkedMap());

    private final Double2FloatOrderedMap delegate;

    private ImmutableDouble2FloatOrderedMap(Double2FloatOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Double2FloatOrderedMap of() {
        return EMPTY;
    }

    public static Double2FloatOrderedMap copyOf(Double2FloatMap source) {
        if (source instanceof ImmutableDouble2FloatOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableDouble2FloatOrderedMap(new Double2FloatLinkedMap(source));
    }

    public static Double2FloatOrderedMap wrap(Double2FloatOrderedMap target) {
        if (target instanceof ImmutableDouble2FloatOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDouble2FloatOrderedMap(target);
    }

    @Override
    public Double2FloatOrderedMap reversed() {
        return new ImmutableDouble2FloatOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(double key) {
        return delegate.get(key);
    }

    @Override
    public float getOrDefault(double key, float fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(double key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(double key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(float value) {
        return delegate.containsValue(value);
    }

    @Override
    public float put(double key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float putIfAbsent(double key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Double2FloatMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(double key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAdd(double key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float updateAndGet(double key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndUpdate(double key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float incrementAndGet(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndIncrement(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float decrementAndGet(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndDecrement(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float accumulateAndGet(double key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAccumulate(double key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(double key, DoubleToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfPresent(double key, DoubleFloatToFloatFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float merge(double key, float value, FloatBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleFloatPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleFloatPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public DoubleStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Double2FloatCursor cursor() {
        Double2FloatCursor cursor = delegate.cursor();
        return new Double2FloatCursor() {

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
    public Map<Double, Float> asMap() {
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
