/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortDoubleConsumer;
import com.cleanroommc.vectra.api.function.ShortDoublePredicate;
import com.cleanroommc.vectra.api.function.ShortDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.function.ShortToDoubleFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2DoubleCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2DoubleMap;
import com.cleanroommc.vectra.api.map.shorts.Short2DoubleOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.shorts.Short2DoubleLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableShort2DoubleOrderedMap implements Short2DoubleOrderedMap, Immutable {

    private static final Short2DoubleOrderedMap EMPTY = new ImmutableShort2DoubleOrderedMap(new Short2DoubleLinkedMap());

    private final Short2DoubleOrderedMap delegate;

    private ImmutableShort2DoubleOrderedMap(Short2DoubleOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Short2DoubleOrderedMap of() {
        return EMPTY;
    }

    public static Short2DoubleOrderedMap copyOf(Short2DoubleMap source) {
        if (source instanceof ImmutableShort2DoubleOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableShort2DoubleOrderedMap(new Short2DoubleLinkedMap(source));
    }

    public static Short2DoubleOrderedMap wrap(Short2DoubleOrderedMap target) {
        if (target instanceof ImmutableShort2DoubleOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShort2DoubleOrderedMap(target);
    }

    @Override
    public Short2DoubleOrderedMap reversed() {
        return new ImmutableShort2DoubleOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(short key) {
        return delegate.get(key);
    }

    @Override
    public double getOrDefault(short key, double fallback) {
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
    public boolean containsValue(double value) {
        return delegate.containsValue(value);
    }

    @Override
    public double put(short key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double putIfAbsent(short key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Short2DoubleMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(short key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAdd(short key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double updateAndGet(short key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndUpdate(short key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double incrementAndGet(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndIncrement(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double decrementAndGet(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndDecrement(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double accumulateAndGet(short key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAccumulate(short key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(short key, ShortToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfPresent(short key, ShortDoubleToDoubleFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double merge(short key, double value, DoubleBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortDoublePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortDoublePredicate filter) {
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
    public Short2DoubleCursor cursor() {
        Short2DoubleCursor cursor = delegate.cursor();
        return new Short2DoubleCursor() {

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
    public Map<Short, Double> asMap() {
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
