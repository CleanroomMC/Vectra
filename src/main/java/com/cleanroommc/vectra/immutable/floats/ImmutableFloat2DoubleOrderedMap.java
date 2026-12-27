/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatDoubleConsumer;
import com.cleanroommc.vectra.api.function.FloatDoublePredicate;
import com.cleanroommc.vectra.api.function.FloatDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.function.FloatToDoubleFunction;
import com.cleanroommc.vectra.api.map.floats.Float2DoubleCursor;
import com.cleanroommc.vectra.api.map.floats.Float2DoubleMap;
import com.cleanroommc.vectra.api.map.floats.Float2DoubleOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.floats.Float2DoubleLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;

public final class ImmutableFloat2DoubleOrderedMap implements Float2DoubleOrderedMap, Immutable {

    private static final Float2DoubleOrderedMap EMPTY = new ImmutableFloat2DoubleOrderedMap(new Float2DoubleLinkedMap());

    private final Float2DoubleOrderedMap delegate;

    private ImmutableFloat2DoubleOrderedMap(Float2DoubleOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Float2DoubleOrderedMap of() {
        return EMPTY;
    }

    public static Float2DoubleOrderedMap copyOf(Float2DoubleMap source) {
        if (source instanceof ImmutableFloat2DoubleOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableFloat2DoubleOrderedMap(new Float2DoubleLinkedMap(source));
    }

    public static Float2DoubleOrderedMap wrap(Float2DoubleOrderedMap target) {
        if (target instanceof ImmutableFloat2DoubleOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloat2DoubleOrderedMap(target);
    }

    @Override
    public Float2DoubleOrderedMap reversed() {
        return new ImmutableFloat2DoubleOrderedMap(delegate.reversed());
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
    public float firstKey() {
        return delegate.firstKey();
    }

    @Override
    public float lastKey() {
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
