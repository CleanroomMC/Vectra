/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.FloatCharConsumer;
import com.cleanroommc.vectra.api.function.FloatCharPredicate;
import com.cleanroommc.vectra.api.function.FloatCharToCharFunction;
import com.cleanroommc.vectra.api.function.FloatToCharFunction;
import com.cleanroommc.vectra.api.map.floats.Float2CharCursor;
import com.cleanroommc.vectra.api.map.floats.Float2CharMap;
import com.cleanroommc.vectra.api.map.floats.Float2CharOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.floats.Float2CharLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableFloat2CharOrderedMap implements Float2CharOrderedMap, Immutable {

    private static final Float2CharOrderedMap EMPTY = new ImmutableFloat2CharOrderedMap(new Float2CharLinkedMap());

    private final Float2CharOrderedMap delegate;

    private ImmutableFloat2CharOrderedMap(Float2CharOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Float2CharOrderedMap of() {
        return EMPTY;
    }

    public static Float2CharOrderedMap copyOf(Float2CharMap source) {
        if (source instanceof ImmutableFloat2CharOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableFloat2CharOrderedMap(new Float2CharLinkedMap(source));
    }

    public static Float2CharOrderedMap wrap(Float2CharOrderedMap target) {
        if (target instanceof ImmutableFloat2CharOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloat2CharOrderedMap(target);
    }

    @Override
    public Float2CharOrderedMap reversed() {
        return new ImmutableFloat2CharOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(float key) {
        return delegate.get(key);
    }

    @Override
    public char getOrDefault(float key, char fallback) {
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
    public boolean containsValue(char value) {
        return delegate.containsValue(value);
    }

    @Override
    public char put(float key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char putIfAbsent(float key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Float2CharMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(float key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAdd(float key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char updateAndGet(float key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndUpdate(float key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char incrementAndGet(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndIncrement(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char decrementAndGet(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndDecrement(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char accumulateAndGet(float key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAccumulate(float key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(float key, FloatToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfPresent(float key, FloatCharToCharFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char merge(float key, char value, CharBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatCharPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatCharPredicate filter) {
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
    public Float2CharCursor cursor() {
        Float2CharCursor cursor = delegate.cursor();
        return new Float2CharCursor() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Float, Character> asMap() {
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
