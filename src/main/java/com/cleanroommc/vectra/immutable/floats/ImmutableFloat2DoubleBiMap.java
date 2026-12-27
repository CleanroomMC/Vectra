/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.bimap.doubles.Double2FloatBiMap;
import com.cleanroommc.vectra.api.bimap.floats.Float2DoubleBiMap;
import com.cleanroommc.vectra.api.function.FloatDoubleConsumer;
import com.cleanroommc.vectra.api.function.FloatDoublePredicate;
import com.cleanroommc.vectra.api.function.FloatDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.function.FloatToDoubleFunction;
import com.cleanroommc.vectra.api.map.floats.Float2DoubleCursor;
import com.cleanroommc.vectra.api.map.floats.Float2DoubleMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.floats.Float2DoubleHashBiMap;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDouble2FloatBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;

public final class ImmutableFloat2DoubleBiMap implements Float2DoubleBiMap, Immutable {

    private static final Float2DoubleBiMap EMPTY = new ImmutableFloat2DoubleBiMap(new Float2DoubleHashBiMap());

    private final Float2DoubleBiMap delegate;

    private ImmutableFloat2DoubleBiMap(Float2DoubleBiMap delegate) {
        this.delegate = delegate;
    }

    public static Float2DoubleBiMap of() {
        return EMPTY;
    }

    public static Float2DoubleBiMap copyOf(Float2DoubleMap source) {
        if (source instanceof ImmutableFloat2DoubleBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableFloat2DoubleBiMap(new Float2DoubleHashBiMap(source));
    }

    public static Float2DoubleBiMap wrap(Float2DoubleBiMap target) {
        if (target instanceof ImmutableFloat2DoubleBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloat2DoubleBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(float key) {
        return delegate.get(key);
    }

    @Override
    public double getOrDefault(float key, double fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(float key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(float key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(double value) {
        return delegate.containsValue(value);
    }

    @Override
    public double put(float key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double putIfAbsent(float key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Float2DoubleMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(float key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAdd(float key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double updateAndGet(float key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndUpdate(float key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double incrementAndGet(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndIncrement(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double decrementAndGet(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndDecrement(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double accumulateAndGet(float key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAccumulate(float key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(float key, FloatToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfPresent(float key, FloatDoubleToDoubleFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double merge(float key, double value, DoubleBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatDoublePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatDoublePredicate filter) {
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
    public Float2DoubleCursor cursor() {
        Float2DoubleCursor cursor = delegate.cursor();
        return new Float2DoubleCursor() {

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
    public Map<Float, Double> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Double2FloatBiMap inverse() {
        return ImmutableDouble2FloatBiMap.wrap(delegate.inverse());
    }

    @Override
    public double forcePut(float key, double value) {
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
