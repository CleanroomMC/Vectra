/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.DoubleCharConsumer;
import com.cleanroommc.vectra.api.function.DoubleCharPredicate;
import com.cleanroommc.vectra.api.function.DoubleCharToCharFunction;
import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.function.DoubleToCharFunction;
import com.cleanroommc.vectra.api.map.doubles.Double2CharCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2CharMap;
import com.cleanroommc.vectra.api.map.doubles.Double2CharSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.doubles.Double2CharTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableDouble2CharSortedMap implements Double2CharSortedMap, Immutable {

    private final Double2CharSortedMap delegate;

    private ImmutableDouble2CharSortedMap(Double2CharSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Double2CharSortedMap of() {
        return new ImmutableDouble2CharSortedMap(new Double2CharTreeMap());
    }

    public static Double2CharSortedMap copyOf(Double2CharMap source) {
        if (source instanceof ImmutableDouble2CharSortedMap immutable) {
            return immutable;
        }
        Double2CharTreeMap copy = new Double2CharTreeMap(source instanceof Double2CharSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableDouble2CharSortedMap(copy);
    }

    public static Double2CharSortedMap wrap(Double2CharSortedMap target) {
        if (target instanceof ImmutableDouble2CharSortedMap) {
            return target;
        }
        return new ImmutableDouble2CharSortedMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(double key) {
        return delegate.get(key);
    }

    @Override
    public char getOrDefault(double key, char fallback) {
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
    public boolean containsValue(char value) {
        return delegate.containsValue(value);
    }

    @Override
    public char put(double key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char putIfAbsent(double key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Double2CharMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(double key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAdd(double key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char updateAndGet(double key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndUpdate(double key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char incrementAndGet(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndIncrement(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char decrementAndGet(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndDecrement(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char accumulateAndGet(double key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAccumulate(double key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(double key, DoubleToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfPresent(double key, DoubleCharToCharFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char merge(double key, char value, CharBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleCharPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleCharPredicate filter) {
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
    public Double2CharCursor cursor() {
        Double2CharCursor cursor = delegate.cursor();
        return new Double2CharCursor() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Double, Character> asMap() {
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
    public Double2CharSortedMap reversed() {
        return new ImmutableDouble2CharSortedMap(delegate.reversed());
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
