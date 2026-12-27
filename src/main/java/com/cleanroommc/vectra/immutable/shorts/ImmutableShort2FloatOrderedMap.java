/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.ShortFloatConsumer;
import com.cleanroommc.vectra.api.function.ShortFloatPredicate;
import com.cleanroommc.vectra.api.function.ShortFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.ShortToFloatFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2FloatCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2FloatMap;
import com.cleanroommc.vectra.api.map.shorts.Short2FloatOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.shorts.Short2FloatLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableShort2FloatOrderedMap implements Short2FloatOrderedMap, Immutable {

    private static final Short2FloatOrderedMap EMPTY = new ImmutableShort2FloatOrderedMap(new Short2FloatLinkedMap());

    private final Short2FloatOrderedMap delegate;

    private ImmutableShort2FloatOrderedMap(Short2FloatOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Short2FloatOrderedMap of() {
        return EMPTY;
    }

    public static Short2FloatOrderedMap copyOf(Short2FloatMap source) {
        if (source instanceof ImmutableShort2FloatOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableShort2FloatOrderedMap(new Short2FloatLinkedMap(source));
    }

    public static Short2FloatOrderedMap wrap(Short2FloatOrderedMap target) {
        if (target instanceof ImmutableShort2FloatOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShort2FloatOrderedMap(target);
    }

    @Override
    public Short2FloatOrderedMap reversed() {
        return new ImmutableShort2FloatOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(short key) {
        return delegate.get(key);
    }

    @Override
    public float getOrDefault(short key, float fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(short key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(short key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(float value) {
        return delegate.containsValue(value);
    }

    @Override
    public float put(short key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float putIfAbsent(short key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Short2FloatMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(short key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAdd(short key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float updateAndGet(short key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndUpdate(short key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float incrementAndGet(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndIncrement(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float decrementAndGet(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndDecrement(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float accumulateAndGet(short key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAccumulate(short key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(short key, ShortToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfPresent(short key, ShortFloatToFloatFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float merge(short key, float value, FloatBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortFloatPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortFloatPredicate filter) {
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
    public Short2FloatCursor cursor() {
        Short2FloatCursor cursor = delegate.cursor();
        return new Short2FloatCursor() {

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
            public short key() {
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
    public Map<Short, Float> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public short firstKey() {
        return delegate.firstKey();
    }

    @Override
    public short lastKey() {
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
