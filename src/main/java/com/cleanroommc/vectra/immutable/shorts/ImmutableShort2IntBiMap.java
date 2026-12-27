/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.bimap.ints.Int2ShortBiMap;
import com.cleanroommc.vectra.api.bimap.shorts.Short2IntBiMap;
import com.cleanroommc.vectra.api.function.ShortIntConsumer;
import com.cleanroommc.vectra.api.function.ShortIntPredicate;
import com.cleanroommc.vectra.api.function.ShortIntToIntFunction;
import com.cleanroommc.vectra.api.function.ShortToIntFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2IntCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2IntMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.shorts.Short2IntHashBiMap;
import com.cleanroommc.vectra.immutable.ints.ImmutableInt2ShortBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

public final class ImmutableShort2IntBiMap implements Short2IntBiMap, Immutable {

    private static final Short2IntBiMap EMPTY = new ImmutableShort2IntBiMap(new Short2IntHashBiMap());

    private final Short2IntBiMap delegate;

    private ImmutableShort2IntBiMap(Short2IntBiMap delegate) {
        this.delegate = delegate;
    }

    public static Short2IntBiMap of() {
        return EMPTY;
    }

    public static Short2IntBiMap copyOf(Short2IntMap source) {
        if (source instanceof ImmutableShort2IntBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableShort2IntBiMap(new Short2IntHashBiMap(source));
    }

    public static Short2IntBiMap wrap(Short2IntBiMap target) {
        if (target instanceof ImmutableShort2IntBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShort2IntBiMap(target);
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
    public Int2ShortBiMap inverse() {
        return ImmutableInt2ShortBiMap.wrap(delegate.inverse());
    }

    @Override
    public int forcePut(short key, int value) {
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
