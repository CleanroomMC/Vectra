/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.bimap.doubles.Double2DoubleBiMap;
import com.cleanroommc.vectra.api.function.DoubleDoubleConsumer;
import com.cleanroommc.vectra.api.function.DoubleDoublePredicate;
import com.cleanroommc.vectra.api.map.doubles.Double2DoubleCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2DoubleMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.doubles.Double2DoubleHashBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;

public final class ImmutableDouble2DoubleBiMap implements Double2DoubleBiMap, Immutable {

    private static final Double2DoubleBiMap EMPTY = new ImmutableDouble2DoubleBiMap(new Double2DoubleHashBiMap());

    private final Double2DoubleBiMap delegate;

    private ImmutableDouble2DoubleBiMap(Double2DoubleBiMap delegate) {
        this.delegate = delegate;
    }

    public static Double2DoubleBiMap of() {
        return EMPTY;
    }

    public static Double2DoubleBiMap copyOf(Double2DoubleMap source) {
        if (source instanceof ImmutableDouble2DoubleBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableDouble2DoubleBiMap(new Double2DoubleHashBiMap(source));
    }

    public static Double2DoubleBiMap wrap(Double2DoubleBiMap target) {
        if (target instanceof ImmutableDouble2DoubleBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDouble2DoubleBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(double key) {
        return delegate.get(key);
    }

    @Override
    public double getOrDefault(double key, double fallback) {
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
    public boolean containsValue(double value) {
        return delegate.containsValue(value);
    }

    @Override
    public double put(double key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double putIfAbsent(double key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Double2DoubleMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(double key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAdd(double key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double updateAndGet(double key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndUpdate(double key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double incrementAndGet(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndIncrement(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double decrementAndGet(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndDecrement(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double accumulateAndGet(double key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAccumulate(double key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(double key, DoubleUnaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfPresent(double key, DoubleBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double merge(double key, double value, DoubleBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleDoublePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleDoublePredicate filter) {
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
    public Double2DoubleCursor cursor() {
        Double2DoubleCursor cursor = delegate.cursor();
        return new Double2DoubleCursor() {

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
    public Map<Double, Double> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Double2DoubleBiMap inverse() {
        return new ImmutableDouble2DoubleBiMap(delegate.inverse());
    }

    @Override
    public double forcePut(double key, double value) {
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
