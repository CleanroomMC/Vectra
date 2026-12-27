/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.bimap.floats.Float2IntBiMap;
import com.cleanroommc.vectra.api.bimap.ints.Int2FloatBiMap;
import com.cleanroommc.vectra.api.function.FloatIntConsumer;
import com.cleanroommc.vectra.api.function.FloatIntPredicate;
import com.cleanroommc.vectra.api.function.FloatIntToIntFunction;
import com.cleanroommc.vectra.api.function.FloatToIntFunction;
import com.cleanroommc.vectra.api.map.floats.Float2IntCursor;
import com.cleanroommc.vectra.api.map.floats.Float2IntMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.floats.Float2IntHashBiMap;
import com.cleanroommc.vectra.immutable.ints.ImmutableInt2FloatBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableFloat2IntBiMap implements Float2IntBiMap, Immutable {

    private static final Float2IntBiMap EMPTY = new ImmutableFloat2IntBiMap(new Float2IntHashBiMap());

    private final Float2IntBiMap delegate;

    private ImmutableFloat2IntBiMap(Float2IntBiMap delegate) {
        this.delegate = delegate;
    }

    public static Float2IntBiMap of() {
        return EMPTY;
    }

    public static Float2IntBiMap copyOf(Float2IntMap source) {
        if (source instanceof ImmutableFloat2IntBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableFloat2IntBiMap(new Float2IntHashBiMap(source));
    }

    public static Float2IntBiMap wrap(Float2IntBiMap target) {
        if (target instanceof ImmutableFloat2IntBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloat2IntBiMap(target);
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
    public Int2FloatBiMap inverse() {
        return ImmutableInt2FloatBiMap.wrap(delegate.inverse());
    }

    @Override
    public int forcePut(float key, int value) {
        throw new UnsupportedOperationException();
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
