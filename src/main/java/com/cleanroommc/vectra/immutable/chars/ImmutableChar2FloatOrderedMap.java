/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharFloatConsumer;
import com.cleanroommc.vectra.api.function.CharFloatPredicate;
import com.cleanroommc.vectra.api.function.CharFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.CharToFloatFunction;
import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.map.chars.Char2FloatCursor;
import com.cleanroommc.vectra.api.map.chars.Char2FloatMap;
import com.cleanroommc.vectra.api.map.chars.Char2FloatOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.chars.Char2FloatLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableChar2FloatOrderedMap implements Char2FloatOrderedMap, Immutable {

    private static final Char2FloatOrderedMap EMPTY = new ImmutableChar2FloatOrderedMap(new Char2FloatLinkedMap());

    private final Char2FloatOrderedMap delegate;

    private ImmutableChar2FloatOrderedMap(Char2FloatOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Char2FloatOrderedMap of() {
        return EMPTY;
    }

    public static Char2FloatOrderedMap copyOf(Char2FloatMap source) {
        if (source instanceof ImmutableChar2FloatOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableChar2FloatOrderedMap(new Char2FloatLinkedMap(source));
    }

    public static Char2FloatOrderedMap wrap(Char2FloatOrderedMap target) {
        if (target instanceof ImmutableChar2FloatOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableChar2FloatOrderedMap(target);
    }

    @Override
    public Char2FloatOrderedMap reversed() {
        return new ImmutableChar2FloatOrderedMap(delegate.reversed());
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
    public char firstKey() {
        return delegate.firstKey();
    }

    @Override
    public char lastKey() {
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
