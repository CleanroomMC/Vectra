/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.DoubleBooleanConsumer;
import com.cleanroommc.vectra.api.function.DoubleBooleanPredicate;
import com.cleanroommc.vectra.api.function.DoubleBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.DoubleToBooleanFunction;
import com.cleanroommc.vectra.api.map.doubles.Double2BooleanCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2BooleanMap;
import com.cleanroommc.vectra.api.map.doubles.Double2BooleanOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.doubles.Double2BooleanLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableDouble2BooleanOrderedMap implements Double2BooleanOrderedMap, Immutable {

    private static final Double2BooleanOrderedMap EMPTY = new ImmutableDouble2BooleanOrderedMap(new Double2BooleanLinkedMap());

    private final Double2BooleanOrderedMap delegate;

    private ImmutableDouble2BooleanOrderedMap(Double2BooleanOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Double2BooleanOrderedMap of() {
        return EMPTY;
    }

    public static Double2BooleanOrderedMap copyOf(Double2BooleanMap source) {
        if (source instanceof ImmutableDouble2BooleanOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableDouble2BooleanOrderedMap(new Double2BooleanLinkedMap(source));
    }

    public static Double2BooleanOrderedMap wrap(Double2BooleanOrderedMap target) {
        if (target instanceof ImmutableDouble2BooleanOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDouble2BooleanOrderedMap(target);
    }

    @Override
    public Double2BooleanOrderedMap reversed() {
        return new ImmutableDouble2BooleanOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(double key) {
        return delegate.get(key);
    }

    @Override
    public boolean getOrDefault(double key, boolean fallback) {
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
    public boolean containsValue(boolean value) {
        return delegate.containsValue(value);
    }

    @Override
    public boolean put(double key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean putIfAbsent(double key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Double2BooleanMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean updateAndGet(double key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndUpdate(double key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean accumulateAndGet(double key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndAccumulate(double key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(double key, DoubleToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfPresent(double key, DoubleBooleanToBooleanFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean merge(double key, boolean value, BooleanBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleBooleanPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleBooleanPredicate filter) {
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
    public Double2BooleanCursor cursor() {
        Double2BooleanCursor cursor = delegate.cursor();
        return new Double2BooleanCursor() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Double, Boolean> asMap() {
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
