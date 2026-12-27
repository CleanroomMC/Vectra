/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.bimap.longs.Long2ShortBiMap;
import com.cleanroommc.vectra.api.bimap.shorts.Short2LongBiMap;
import com.cleanroommc.vectra.api.function.LongShortConsumer;
import com.cleanroommc.vectra.api.function.LongShortPredicate;
import com.cleanroommc.vectra.api.function.LongShortToShortFunction;
import com.cleanroommc.vectra.api.function.LongToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.longs.Long2ShortCursor;
import com.cleanroommc.vectra.api.map.longs.Long2ShortMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.longs.Long2ShortHashBiMap;
import com.cleanroommc.vectra.immutable.shorts.ImmutableShort2LongBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class ImmutableLong2ShortBiMap implements Long2ShortBiMap, Immutable {

    private static final Long2ShortBiMap EMPTY = new ImmutableLong2ShortBiMap(new Long2ShortHashBiMap());

    private final Long2ShortBiMap delegate;

    private ImmutableLong2ShortBiMap(Long2ShortBiMap delegate) {
        this.delegate = delegate;
    }

    public static Long2ShortBiMap of() {
        return EMPTY;
    }

    public static Long2ShortBiMap copyOf(Long2ShortMap source) {
        if (source instanceof ImmutableLong2ShortBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableLong2ShortBiMap(new Long2ShortHashBiMap(source));
    }

    public static Long2ShortBiMap wrap(Long2ShortBiMap target) {
        if (target instanceof ImmutableLong2ShortBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLong2ShortBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(long key) {
        return delegate.get(key);
    }

    @Override
    public short getOrDefault(long key, short fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(long key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(long key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(short value) {
        return delegate.containsValue(value);
    }

    @Override
    public short put(long key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short putIfAbsent(long key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Long2ShortMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(long key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAdd(long key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short updateAndGet(long key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndUpdate(long key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short incrementAndGet(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndIncrement(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short decrementAndGet(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndDecrement(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short accumulateAndGet(long key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAccumulate(long key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(long key, LongToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfPresent(long key, LongShortToShortFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short merge(long key, short value, ShortBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongShortPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongShortPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public LongStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public IntStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Long2ShortCursor cursor() {
        Long2ShortCursor cursor = delegate.cursor();
        return new Long2ShortCursor() {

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
            public long key() {
                return cursor.key();
            }

            @Override
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Long, Short> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Short2LongBiMap inverse() {
        return ImmutableShort2LongBiMap.wrap(delegate.inverse());
    }

    @Override
    public short forcePut(long key, short value) {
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
