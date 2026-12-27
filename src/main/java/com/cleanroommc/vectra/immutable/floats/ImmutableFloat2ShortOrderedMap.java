/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatShortConsumer;
import com.cleanroommc.vectra.api.function.FloatShortPredicate;
import com.cleanroommc.vectra.api.function.FloatShortToShortFunction;
import com.cleanroommc.vectra.api.function.FloatToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.floats.Float2ShortCursor;
import com.cleanroommc.vectra.api.map.floats.Float2ShortMap;
import com.cleanroommc.vectra.api.map.floats.Float2ShortOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.floats.Float2ShortLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableFloat2ShortOrderedMap implements Float2ShortOrderedMap, Immutable {

    private static final Float2ShortOrderedMap EMPTY = new ImmutableFloat2ShortOrderedMap(new Float2ShortLinkedMap());

    private final Float2ShortOrderedMap delegate;

    private ImmutableFloat2ShortOrderedMap(Float2ShortOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Float2ShortOrderedMap of() {
        return EMPTY;
    }

    public static Float2ShortOrderedMap copyOf(Float2ShortMap source) {
        if (source instanceof ImmutableFloat2ShortOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableFloat2ShortOrderedMap(new Float2ShortLinkedMap(source));
    }

    public static Float2ShortOrderedMap wrap(Float2ShortOrderedMap target) {
        if (target instanceof ImmutableFloat2ShortOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloat2ShortOrderedMap(target);
    }

    @Override
    public Float2ShortOrderedMap reversed() {
        return new ImmutableFloat2ShortOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(float key) {
        return delegate.get(key);
    }

    @Override
    public short getOrDefault(float key, short fallback) {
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
    public boolean containsValue(short value) {
        return delegate.containsValue(value);
    }

    @Override
    public short put(float key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short putIfAbsent(float key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Float2ShortMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(float key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAdd(float key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short updateAndGet(float key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndUpdate(float key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short incrementAndGet(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndIncrement(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short decrementAndGet(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndDecrement(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short accumulateAndGet(float key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAccumulate(float key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(float key, FloatToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfPresent(float key, FloatShortToShortFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short merge(float key, short value, ShortBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatShortPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatShortPredicate filter) {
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
    public Float2ShortCursor cursor() {
        Float2ShortCursor cursor = delegate.cursor();
        return new Float2ShortCursor() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Float, Short> asMap() {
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
