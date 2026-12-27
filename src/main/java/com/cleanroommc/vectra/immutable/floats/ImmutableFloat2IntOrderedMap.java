/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatIntConsumer;
import com.cleanroommc.vectra.api.function.FloatIntPredicate;
import com.cleanroommc.vectra.api.function.FloatIntToIntFunction;
import com.cleanroommc.vectra.api.function.FloatToIntFunction;
import com.cleanroommc.vectra.api.map.floats.Float2IntCursor;
import com.cleanroommc.vectra.api.map.floats.Float2IntMap;
import com.cleanroommc.vectra.api.map.floats.Float2IntOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.floats.Float2IntLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableFloat2IntOrderedMap implements Float2IntOrderedMap, Immutable {

    private static final Float2IntOrderedMap EMPTY = new ImmutableFloat2IntOrderedMap(new Float2IntLinkedMap());

    private final Float2IntOrderedMap delegate;

    private ImmutableFloat2IntOrderedMap(Float2IntOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Float2IntOrderedMap of() {
        return EMPTY;
    }

    public static Float2IntOrderedMap copyOf(Float2IntMap source) {
        if (source instanceof ImmutableFloat2IntOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableFloat2IntOrderedMap(new Float2IntLinkedMap(source));
    }

    public static Float2IntOrderedMap wrap(Float2IntOrderedMap target) {
        if (target instanceof ImmutableFloat2IntOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloat2IntOrderedMap(target);
    }

    @Override
    public Float2IntOrderedMap reversed() {
        return new ImmutableFloat2IntOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(float key) {
        return delegate.get(key);
    }

    @Override
    public int getOrDefault(float key, int fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(float key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(float key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(int value) {
        return delegate.containsValue(value);
    }

    @Override
    public int put(float key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int putIfAbsent(float key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Float2IntMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(float key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAdd(float key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int updateAndGet(float key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndUpdate(float key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int incrementAndGet(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndIncrement(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int decrementAndGet(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndDecrement(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int accumulateAndGet(float key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAccumulate(float key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(float key, FloatToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfPresent(float key, FloatIntToIntFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int merge(float key, int value, IntBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatIntPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatIntPredicate filter) {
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
    public Float2IntCursor cursor() {
        Float2IntCursor cursor = delegate.cursor();
        return new Float2IntCursor() {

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
    public Map<Float, Integer> asMap() {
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
