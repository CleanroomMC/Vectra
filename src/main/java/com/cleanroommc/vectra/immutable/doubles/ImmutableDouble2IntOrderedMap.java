/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleIntConsumer;
import com.cleanroommc.vectra.api.function.DoubleIntPredicate;
import com.cleanroommc.vectra.api.function.DoubleIntToIntFunction;
import com.cleanroommc.vectra.api.map.doubles.Double2IntCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2IntMap;
import com.cleanroommc.vectra.api.map.doubles.Double2IntOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.doubles.Double2IntLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.DoubleToIntFunction;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableDouble2IntOrderedMap implements Double2IntOrderedMap, Immutable {

    private static final Double2IntOrderedMap EMPTY = new ImmutableDouble2IntOrderedMap(new Double2IntLinkedMap());

    private final Double2IntOrderedMap delegate;

    private ImmutableDouble2IntOrderedMap(Double2IntOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Double2IntOrderedMap of() {
        return EMPTY;
    }

    public static Double2IntOrderedMap copyOf(Double2IntMap source) {
        if (source instanceof ImmutableDouble2IntOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableDouble2IntOrderedMap(new Double2IntLinkedMap(source));
    }

    public static Double2IntOrderedMap wrap(Double2IntOrderedMap target) {
        if (target instanceof ImmutableDouble2IntOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDouble2IntOrderedMap(target);
    }

    @Override
    public Double2IntOrderedMap reversed() {
        return new ImmutableDouble2IntOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(double key) {
        return delegate.get(key);
    }

    @Override
    public int getOrDefault(double key, int fallback) {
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
    public boolean containsValue(int value) {
        return delegate.containsValue(value);
    }

    @Override
    public int put(double key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int putIfAbsent(double key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Double2IntMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(double key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAdd(double key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int updateAndGet(double key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndUpdate(double key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int incrementAndGet(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndIncrement(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int decrementAndGet(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndDecrement(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int accumulateAndGet(double key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAccumulate(double key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(double key, DoubleToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfPresent(double key, DoubleIntToIntFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int merge(double key, int value, IntBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleIntPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleIntPredicate filter) {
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
    public Double2IntCursor cursor() {
        Double2IntCursor cursor = delegate.cursor();
        return new Double2IntCursor() {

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
            public int value() {
                return cursor.value();
            }

            @Override
            public void value(int value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Double, Integer> asMap() {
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
