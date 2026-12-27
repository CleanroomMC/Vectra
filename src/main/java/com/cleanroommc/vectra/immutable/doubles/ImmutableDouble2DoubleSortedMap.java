/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.function.DoubleDoubleConsumer;
import com.cleanroommc.vectra.api.function.DoubleDoublePredicate;
import com.cleanroommc.vectra.api.map.doubles.Double2DoubleCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2DoubleMap;
import com.cleanroommc.vectra.api.map.doubles.Double2DoubleSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.doubles.Double2DoubleTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;

public final class ImmutableDouble2DoubleSortedMap implements Double2DoubleSortedMap, Immutable {

    private final Double2DoubleSortedMap delegate;

    private ImmutableDouble2DoubleSortedMap(Double2DoubleSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Double2DoubleSortedMap of() {
        return new ImmutableDouble2DoubleSortedMap(new Double2DoubleTreeMap());
    }

    public static Double2DoubleSortedMap copyOf(Double2DoubleMap source) {
        if (source instanceof ImmutableDouble2DoubleSortedMap immutable) {
            return immutable;
        }
        Double2DoubleTreeMap copy = new Double2DoubleTreeMap(source instanceof Double2DoubleSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableDouble2DoubleSortedMap(copy);
    }

    public static Double2DoubleSortedMap wrap(Double2DoubleSortedMap target) {
        if (target instanceof ImmutableDouble2DoubleSortedMap) {
            return target;
        }
        return new ImmutableDouble2DoubleSortedMap(target);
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
    public double firstKey() {
        return delegate.firstKey();
    }

    @Override
    public double lastKey() {
        return delegate.lastKey();
    }

    @Override
    public double floorKey(double key, double fallback) {
        return delegate.floorKey(key, fallback);
    }

    @Override
    public double ceilingKey(double key, double fallback) {
        return delegate.ceilingKey(key, fallback);
    }

    @Override
    public double lowerKey(double key, double fallback) {
        return delegate.lowerKey(key, fallback);
    }

    @Override
    public double higherKey(double key, double fallback) {
        return delegate.higherKey(key, fallback);
    }

    @Override
    public DoubleComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public Double2DoubleSortedMap reversed() {
        return new ImmutableDouble2DoubleSortedMap(delegate.reversed());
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
