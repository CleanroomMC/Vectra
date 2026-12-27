/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.bimap.ints.Int2LongBiMap;
import com.cleanroommc.vectra.api.bimap.longs.Long2IntBiMap;
import com.cleanroommc.vectra.api.function.IntLongConsumer;
import com.cleanroommc.vectra.api.function.IntLongPredicate;
import com.cleanroommc.vectra.api.function.IntLongToLongFunction;
import com.cleanroommc.vectra.api.map.ints.Int2LongCursor;
import com.cleanroommc.vectra.api.map.ints.Int2LongMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.ints.Int2LongHashBiMap;
import com.cleanroommc.vectra.immutable.longs.ImmutableLong2IntBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.IntToLongFunction;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class ImmutableInt2LongBiMap implements Int2LongBiMap, Immutable {

    private static final Int2LongBiMap EMPTY = new ImmutableInt2LongBiMap(new Int2LongHashBiMap());

    private final Int2LongBiMap delegate;

    private ImmutableInt2LongBiMap(Int2LongBiMap delegate) {
        this.delegate = delegate;
    }

    public static Int2LongBiMap of() {
        return EMPTY;
    }

    public static Int2LongBiMap copyOf(Int2LongMap source) {
        if (source instanceof ImmutableInt2LongBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableInt2LongBiMap(new Int2LongHashBiMap(source));
    }

    public static Int2LongBiMap wrap(Int2LongBiMap target) {
        if (target instanceof ImmutableInt2LongBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableInt2LongBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(int key) {
        return delegate.get(key);
    }

    @Override
    public long getOrDefault(int key, long fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalLong getOptional(int key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(int key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(long value) {
        return delegate.containsValue(value);
    }

    @Override
    public long put(int key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long putIfAbsent(int key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Int2LongMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(int key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAdd(int key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long updateAndGet(int key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndUpdate(int key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long incrementAndGet(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndIncrement(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long decrementAndGet(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndDecrement(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long accumulateAndGet(int key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAccumulate(int key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(int key, IntToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfPresent(int key, IntLongToLongFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long merge(int key, long value, LongBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntLongPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntLongPredicate filter) {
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
    public Int2LongCursor cursor() {
        Int2LongCursor cursor = delegate.cursor();
        return new Int2LongCursor() {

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
            public int key() {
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
    public Map<Integer, Long> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Long2IntBiMap inverse() {
        return ImmutableLong2IntBiMap.wrap(delegate.inverse());
    }

    @Override
    public long forcePut(int key, long value) {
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
