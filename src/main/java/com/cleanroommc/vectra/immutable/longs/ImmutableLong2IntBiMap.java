/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.bimap.ints.Int2LongBiMap;
import com.cleanroommc.vectra.api.bimap.longs.Long2IntBiMap;
import com.cleanroommc.vectra.api.function.LongIntConsumer;
import com.cleanroommc.vectra.api.function.LongIntPredicate;
import com.cleanroommc.vectra.api.function.LongIntToIntFunction;
import com.cleanroommc.vectra.api.map.longs.Long2IntCursor;
import com.cleanroommc.vectra.api.map.longs.Long2IntMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.longs.Long2IntHashBiMap;
import com.cleanroommc.vectra.immutable.ints.ImmutableInt2LongBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.LongToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class ImmutableLong2IntBiMap implements Long2IntBiMap, Immutable {

    private static final Long2IntBiMap EMPTY = new ImmutableLong2IntBiMap(new Long2IntHashBiMap());

    private final Long2IntBiMap delegate;

    private ImmutableLong2IntBiMap(Long2IntBiMap delegate) {
        this.delegate = delegate;
    }

    public static Long2IntBiMap of() {
        return EMPTY;
    }

    public static Long2IntBiMap copyOf(Long2IntMap source) {
        if (source instanceof ImmutableLong2IntBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableLong2IntBiMap(new Long2IntHashBiMap(source));
    }

    public static Long2IntBiMap wrap(Long2IntBiMap target) {
        if (target instanceof ImmutableLong2IntBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLong2IntBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(long key) {
        return delegate.get(key);
    }

    @Override
    public int getOrDefault(long key, int fallback) {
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
    public boolean containsValue(int value) {
        return delegate.containsValue(value);
    }

    @Override
    public int put(long key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int putIfAbsent(long key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Long2IntMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(long key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAdd(long key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int updateAndGet(long key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndUpdate(long key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int incrementAndGet(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndIncrement(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int decrementAndGet(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndDecrement(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int accumulateAndGet(long key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAccumulate(long key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(long key, LongToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfPresent(long key, LongIntToIntFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int merge(long key, int value, IntBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongIntPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongIntPredicate filter) {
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
    public Long2IntCursor cursor() {
        Long2IntCursor cursor = delegate.cursor();
        return new Long2IntCursor() {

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
    public Map<Long, Integer> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Int2LongBiMap inverse() {
        return ImmutableInt2LongBiMap.wrap(delegate.inverse());
    }

    @Override
    public int forcePut(long key, int value) {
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
