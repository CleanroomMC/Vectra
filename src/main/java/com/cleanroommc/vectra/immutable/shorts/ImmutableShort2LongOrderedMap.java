/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortLongConsumer;
import com.cleanroommc.vectra.api.function.ShortLongPredicate;
import com.cleanroommc.vectra.api.function.ShortLongToLongFunction;
import com.cleanroommc.vectra.api.function.ShortToLongFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2LongCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2LongMap;
import com.cleanroommc.vectra.api.map.shorts.Short2LongOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.shorts.Short2LongLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class ImmutableShort2LongOrderedMap implements Short2LongOrderedMap, Immutable {

    private static final Short2LongOrderedMap EMPTY = new ImmutableShort2LongOrderedMap(new Short2LongLinkedMap());

    private final Short2LongOrderedMap delegate;

    private ImmutableShort2LongOrderedMap(Short2LongOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Short2LongOrderedMap of() {
        return EMPTY;
    }

    public static Short2LongOrderedMap copyOf(Short2LongMap source) {
        if (source instanceof ImmutableShort2LongOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableShort2LongOrderedMap(new Short2LongLinkedMap(source));
    }

    public static Short2LongOrderedMap wrap(Short2LongOrderedMap target) {
        if (target instanceof ImmutableShort2LongOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShort2LongOrderedMap(target);
    }

    @Override
    public Short2LongOrderedMap reversed() {
        return new ImmutableShort2LongOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(short key) {
        return delegate.get(key);
    }

    @Override
    public long getOrDefault(short key, long fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalLong getOptional(short key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(short key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(long value) {
        return delegate.containsValue(value);
    }

    @Override
    public long put(short key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long putIfAbsent(short key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Short2LongMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(short key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAdd(short key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long updateAndGet(short key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndUpdate(short key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long incrementAndGet(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndIncrement(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long decrementAndGet(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndDecrement(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long accumulateAndGet(short key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAccumulate(short key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(short key, ShortToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfPresent(short key, ShortLongToLongFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long merge(short key, long value, LongBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortLongPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortLongPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public LongStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Short2LongCursor cursor() {
        Short2LongCursor cursor = delegate.cursor();
        return new Short2LongCursor() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Short, Long> asMap() {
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
