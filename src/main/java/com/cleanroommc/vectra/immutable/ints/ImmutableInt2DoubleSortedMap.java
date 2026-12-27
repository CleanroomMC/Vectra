/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.function.IntDoubleConsumer;
import com.cleanroommc.vectra.api.function.IntDoublePredicate;
import com.cleanroommc.vectra.api.function.IntDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.map.ints.Int2DoubleCursor;
import com.cleanroommc.vectra.api.map.ints.Int2DoubleMap;
import com.cleanroommc.vectra.api.map.ints.Int2DoubleSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.ints.Int2DoubleTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.function.IntToDoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableInt2DoubleSortedMap implements Int2DoubleSortedMap, Immutable {

    private final Int2DoubleSortedMap delegate;

    private ImmutableInt2DoubleSortedMap(Int2DoubleSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Int2DoubleSortedMap of() {
        return new ImmutableInt2DoubleSortedMap(new Int2DoubleTreeMap());
    }

    public static Int2DoubleSortedMap copyOf(Int2DoubleMap source) {
        if (source instanceof ImmutableInt2DoubleSortedMap immutable) {
            return immutable;
        }
        Int2DoubleTreeMap copy = new Int2DoubleTreeMap(source instanceof Int2DoubleSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableInt2DoubleSortedMap(copy);
    }

    public static Int2DoubleSortedMap wrap(Int2DoubleSortedMap target) {
        if (target instanceof ImmutableInt2DoubleSortedMap) {
            return target;
        }
        return new ImmutableInt2DoubleSortedMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(int key) {
        return delegate.get(key);
    }

    @Override
    public double getOrDefault(int key, double fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(int key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(int key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(double value) {
        return delegate.containsValue(value);
    }

    @Override
    public double put(int key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double putIfAbsent(int key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Int2DoubleMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(int key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAdd(int key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double updateAndGet(int key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndUpdate(int key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double incrementAndGet(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndIncrement(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double decrementAndGet(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndDecrement(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double accumulateAndGet(int key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAccumulate(int key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(int key, IntToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfPresent(int key, IntDoubleToDoubleFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double merge(int key, double value, DoubleBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntDoublePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntDoublePredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public DoubleStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Int2DoubleCursor cursor() {
        Int2DoubleCursor cursor = delegate.cursor();
        return new Int2DoubleCursor() {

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
            public int key() {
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
    public Map<Integer, Double> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public int firstKey() {
        return delegate.firstKey();
    }

    @Override
    public int lastKey() {
        return delegate.lastKey();
    }

    @Override
    public int floorKey(int key, int fallback) {
        return delegate.floorKey(key, fallback);
    }

    @Override
    public int ceilingKey(int key, int fallback) {
        return delegate.ceilingKey(key, fallback);
    }

    @Override
    public int lowerKey(int key, int fallback) {
        return delegate.lowerKey(key, fallback);
    }

    @Override
    public int higherKey(int key, int fallback) {
        return delegate.higherKey(key, fallback);
    }

    @Override
    public IntComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public Int2DoubleSortedMap reversed() {
        return new ImmutableInt2DoubleSortedMap(delegate.reversed());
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
