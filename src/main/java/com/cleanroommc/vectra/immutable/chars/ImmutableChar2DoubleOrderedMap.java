/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharDoubleConsumer;
import com.cleanroommc.vectra.api.function.CharDoublePredicate;
import com.cleanroommc.vectra.api.function.CharDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.function.CharToDoubleFunction;
import com.cleanroommc.vectra.api.map.chars.Char2DoubleCursor;
import com.cleanroommc.vectra.api.map.chars.Char2DoubleMap;
import com.cleanroommc.vectra.api.map.chars.Char2DoubleOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.chars.Char2DoubleLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableChar2DoubleOrderedMap implements Char2DoubleOrderedMap, Immutable {

    private static final Char2DoubleOrderedMap EMPTY = new ImmutableChar2DoubleOrderedMap(new Char2DoubleLinkedMap());

    private final Char2DoubleOrderedMap delegate;

    private ImmutableChar2DoubleOrderedMap(Char2DoubleOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Char2DoubleOrderedMap of() {
        return EMPTY;
    }

    public static Char2DoubleOrderedMap copyOf(Char2DoubleMap source) {
        if (source instanceof ImmutableChar2DoubleOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableChar2DoubleOrderedMap(new Char2DoubleLinkedMap(source));
    }

    public static Char2DoubleOrderedMap wrap(Char2DoubleOrderedMap target) {
        if (target instanceof ImmutableChar2DoubleOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableChar2DoubleOrderedMap(target);
    }

    @Override
    public Char2DoubleOrderedMap reversed() {
        return new ImmutableChar2DoubleOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(char key) {
        return delegate.get(key);
    }

    @Override
    public double getOrDefault(char key, double fallback) {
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
    public boolean containsValue(double value) {
        return delegate.containsValue(value);
    }

    @Override
    public double put(char key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double putIfAbsent(char key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Char2DoubleMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(char key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAdd(char key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double updateAndGet(char key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndUpdate(char key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double incrementAndGet(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndIncrement(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double decrementAndGet(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndDecrement(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double accumulateAndGet(char key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAccumulate(char key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(char key, CharToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfPresent(char key, CharDoubleToDoubleFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double merge(char key, double value, DoubleBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharDoublePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharDoublePredicate filter) {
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
    public Char2DoubleCursor cursor() {
        Char2DoubleCursor cursor = delegate.cursor();
        return new Char2DoubleCursor() {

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
    public Map<Character, Double> asMap() {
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
