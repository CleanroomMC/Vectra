/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatFloatConsumer;
import com.cleanroommc.vectra.api.function.FloatFloatPredicate;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.map.floats.Float2FloatCursor;
import com.cleanroommc.vectra.api.map.floats.Float2FloatMap;
import com.cleanroommc.vectra.api.map.floats.Float2FloatOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.floats.Float2FloatLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.DoubleStream;

public final class ImmutableFloat2FloatOrderedMap implements Float2FloatOrderedMap, Immutable {

    private static final Float2FloatOrderedMap EMPTY = new ImmutableFloat2FloatOrderedMap(new Float2FloatLinkedMap());

    private final Float2FloatOrderedMap delegate;

    private ImmutableFloat2FloatOrderedMap(Float2FloatOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Float2FloatOrderedMap of() {
        return EMPTY;
    }

    public static Float2FloatOrderedMap copyOf(Float2FloatMap source) {
        if (source instanceof ImmutableFloat2FloatOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableFloat2FloatOrderedMap(new Float2FloatLinkedMap(source));
    }

    public static Float2FloatOrderedMap wrap(Float2FloatOrderedMap target) {
        if (target instanceof ImmutableFloat2FloatOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloat2FloatOrderedMap(target);
    }

    @Override
    public Float2FloatOrderedMap reversed() {
        return new ImmutableFloat2FloatOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(float key) {
        return delegate.get(key);
    }

    @Override
    public float getOrDefault(float key, float fallback) {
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
    public boolean containsValue(float value) {
        return delegate.containsValue(value);
    }

    @Override
    public float put(float key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float putIfAbsent(float key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Float2FloatMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(float key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAdd(float key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float updateAndGet(float key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndUpdate(float key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float incrementAndGet(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndIncrement(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float decrementAndGet(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndDecrement(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float accumulateAndGet(float key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAccumulate(float key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(float key, FloatUnaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfPresent(float key, FloatBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float merge(float key, float value, FloatBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatFloatPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatFloatPredicate filter) {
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
    public Float2FloatCursor cursor() {
        Float2FloatCursor cursor = delegate.cursor();
        return new Float2FloatCursor() {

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
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Float, Float> asMap() {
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
