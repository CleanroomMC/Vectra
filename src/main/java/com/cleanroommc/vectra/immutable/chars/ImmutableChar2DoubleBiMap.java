/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.bimap.chars.Char2DoubleBiMap;
import com.cleanroommc.vectra.api.bimap.doubles.Double2CharBiMap;
import com.cleanroommc.vectra.api.function.CharDoubleConsumer;
import com.cleanroommc.vectra.api.function.CharDoublePredicate;
import com.cleanroommc.vectra.api.function.CharDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.function.CharToDoubleFunction;
import com.cleanroommc.vectra.api.map.chars.Char2DoubleCursor;
import com.cleanroommc.vectra.api.map.chars.Char2DoubleMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.chars.Char2DoubleHashBiMap;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDouble2CharBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableChar2DoubleBiMap implements Char2DoubleBiMap, Immutable {

    private static final Char2DoubleBiMap EMPTY = new ImmutableChar2DoubleBiMap(new Char2DoubleHashBiMap());

    private final Char2DoubleBiMap delegate;

    private ImmutableChar2DoubleBiMap(Char2DoubleBiMap delegate) {
        this.delegate = delegate;
    }

    public static Char2DoubleBiMap of() {
        return EMPTY;
    }

    public static Char2DoubleBiMap copyOf(Char2DoubleMap source) {
        if (source instanceof ImmutableChar2DoubleBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableChar2DoubleBiMap(new Char2DoubleHashBiMap(source));
    }

    public static Char2DoubleBiMap wrap(Char2DoubleBiMap target) {
        if (target instanceof ImmutableChar2DoubleBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableChar2DoubleBiMap(target);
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
    public Double2CharBiMap inverse() {
        return ImmutableDouble2CharBiMap.wrap(delegate.inverse());
    }

    @Override
    public double forcePut(char key, double value) {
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
