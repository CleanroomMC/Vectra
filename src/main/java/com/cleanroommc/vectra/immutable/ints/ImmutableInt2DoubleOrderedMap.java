/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntDoubleConsumer;
import com.cleanroommc.vectra.api.function.IntDoublePredicate;
import com.cleanroommc.vectra.api.function.IntDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.map.ints.Int2DoubleCursor;
import com.cleanroommc.vectra.api.map.ints.Int2DoubleMap;
import com.cleanroommc.vectra.api.map.ints.Int2DoubleOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.ints.Int2DoubleLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.function.IntToDoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableInt2DoubleOrderedMap implements Int2DoubleOrderedMap, Immutable {

    private static final Int2DoubleOrderedMap EMPTY = new ImmutableInt2DoubleOrderedMap(new Int2DoubleLinkedMap());

    private final Int2DoubleOrderedMap delegate;

    private ImmutableInt2DoubleOrderedMap(Int2DoubleOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Int2DoubleOrderedMap of() {
        return EMPTY;
    }

    public static Int2DoubleOrderedMap copyOf(Int2DoubleMap source) {
        if (source instanceof ImmutableInt2DoubleOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableInt2DoubleOrderedMap(new Int2DoubleLinkedMap(source));
    }

    public static Int2DoubleOrderedMap wrap(Int2DoubleOrderedMap target) {
        if (target instanceof ImmutableInt2DoubleOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableInt2DoubleOrderedMap(target);
    }

    @Override
    public Int2DoubleOrderedMap reversed() {
        return new ImmutableInt2DoubleOrderedMap(delegate.reversed());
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
