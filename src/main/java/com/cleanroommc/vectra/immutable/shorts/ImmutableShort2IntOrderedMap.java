/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortIntConsumer;
import com.cleanroommc.vectra.api.function.ShortIntPredicate;
import com.cleanroommc.vectra.api.function.ShortIntToIntFunction;
import com.cleanroommc.vectra.api.function.ShortToIntFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2IntCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2IntMap;
import com.cleanroommc.vectra.api.map.shorts.Short2IntOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.shorts.Short2IntLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

public final class ImmutableShort2IntOrderedMap implements Short2IntOrderedMap, Immutable {

    private static final Short2IntOrderedMap EMPTY = new ImmutableShort2IntOrderedMap(new Short2IntLinkedMap());

    private final Short2IntOrderedMap delegate;

    private ImmutableShort2IntOrderedMap(Short2IntOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Short2IntOrderedMap of() {
        return EMPTY;
    }

    public static Short2IntOrderedMap copyOf(Short2IntMap source) {
        if (source instanceof ImmutableShort2IntOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableShort2IntOrderedMap(new Short2IntLinkedMap(source));
    }

    public static Short2IntOrderedMap wrap(Short2IntOrderedMap target) {
        if (target instanceof ImmutableShort2IntOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShort2IntOrderedMap(target);
    }

    @Override
    public Short2IntOrderedMap reversed() {
        return new ImmutableShort2IntOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(short key) {
        return delegate.get(key);
    }

    @Override
    public int getOrDefault(short key, int fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(short key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(short key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(int value) {
        return delegate.containsValue(value);
    }

    @Override
    public int put(short key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int putIfAbsent(short key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Short2IntMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(short key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAdd(short key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int updateAndGet(short key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndUpdate(short key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int incrementAndGet(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndIncrement(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int decrementAndGet(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndDecrement(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int accumulateAndGet(short key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAccumulate(short key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(short key, ShortToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfPresent(short key, ShortIntToIntFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int merge(short key, int value, IntBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortIntPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortIntPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public IntStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Short2IntCursor cursor() {
        Short2IntCursor cursor = delegate.cursor();
        return new Short2IntCursor() {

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
    public Map<Short, Integer> asMap() {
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
