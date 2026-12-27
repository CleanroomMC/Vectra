/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.function.DoubleIntConsumer;
import com.cleanroommc.vectra.api.function.DoubleIntPredicate;
import com.cleanroommc.vectra.api.function.DoubleIntToIntFunction;
import com.cleanroommc.vectra.api.map.doubles.Double2IntCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2IntMap;
import com.cleanroommc.vectra.api.map.doubles.Double2IntSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.doubles.Double2IntTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.DoubleToIntFunction;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableDouble2IntSortedMap implements Double2IntSortedMap, Immutable {

    private final Double2IntSortedMap delegate;

    private ImmutableDouble2IntSortedMap(Double2IntSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Double2IntSortedMap of() {
        return new ImmutableDouble2IntSortedMap(new Double2IntTreeMap());
    }

    public static Double2IntSortedMap copyOf(Double2IntMap source) {
        if (source instanceof ImmutableDouble2IntSortedMap immutable) {
            return immutable;
        }
        Double2IntTreeMap copy = new Double2IntTreeMap(source instanceof Double2IntSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableDouble2IntSortedMap(copy);
    }

    public static Double2IntSortedMap wrap(Double2IntSortedMap target) {
        if (target instanceof ImmutableDouble2IntSortedMap) {
            return target;
        }
        return new ImmutableDouble2IntSortedMap(target);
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
    public Double2IntSortedMap reversed() {
        return new ImmutableDouble2IntSortedMap(delegate.reversed());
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
