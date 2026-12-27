/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.bimap.chars.Char2FloatBiMap;
import com.cleanroommc.vectra.api.bimap.floats.Float2CharBiMap;
import com.cleanroommc.vectra.api.function.CharFloatConsumer;
import com.cleanroommc.vectra.api.function.CharFloatPredicate;
import com.cleanroommc.vectra.api.function.CharFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.CharToFloatFunction;
import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.map.chars.Char2FloatCursor;
import com.cleanroommc.vectra.api.map.chars.Char2FloatMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.chars.Char2FloatHashBiMap;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloat2CharBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableChar2FloatBiMap implements Char2FloatBiMap, Immutable {

    private static final Char2FloatBiMap EMPTY = new ImmutableChar2FloatBiMap(new Char2FloatHashBiMap());

    private final Char2FloatBiMap delegate;

    private ImmutableChar2FloatBiMap(Char2FloatBiMap delegate) {
        this.delegate = delegate;
    }

    public static Char2FloatBiMap of() {
        return EMPTY;
    }

    public static Char2FloatBiMap copyOf(Char2FloatMap source) {
        if (source instanceof ImmutableChar2FloatBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableChar2FloatBiMap(new Char2FloatHashBiMap(source));
    }

    public static Char2FloatBiMap wrap(Char2FloatBiMap target) {
        if (target instanceof ImmutableChar2FloatBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableChar2FloatBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(char key) {
        return delegate.get(key);
    }

    @Override
    public float getOrDefault(char key, float fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(char key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(char key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(float value) {
        return delegate.containsValue(value);
    }

    @Override
    public float put(char key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float putIfAbsent(char key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Char2FloatMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(char key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAdd(char key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float updateAndGet(char key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndUpdate(char key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float incrementAndGet(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndIncrement(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float decrementAndGet(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndDecrement(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float accumulateAndGet(char key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAccumulate(char key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(char key, CharToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfPresent(char key, CharFloatToFloatFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float merge(char key, float value, FloatBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharFloatPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharFloatPredicate filter) {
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
    public Char2FloatCursor cursor() {
        Char2FloatCursor cursor = delegate.cursor();
        return new Char2FloatCursor() {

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
            public char key() {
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
    public Map<Character, Float> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Float2CharBiMap inverse() {
        return ImmutableFloat2CharBiMap.wrap(delegate.inverse());
    }

    @Override
    public float forcePut(char key, float value) {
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
