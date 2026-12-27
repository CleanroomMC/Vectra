/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.bimap.longs.Long2LongBiMap;
import com.cleanroommc.vectra.api.function.LongLongConsumer;
import com.cleanroommc.vectra.api.function.LongLongPredicate;
import com.cleanroommc.vectra.api.map.longs.Long2LongCursor;
import com.cleanroommc.vectra.api.map.longs.Long2LongMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.longs.Long2LongHashBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.LongStream;

public final class ImmutableLong2LongBiMap implements Long2LongBiMap, Immutable {

    private static final Long2LongBiMap EMPTY = new ImmutableLong2LongBiMap(new Long2LongHashBiMap());

    private final Long2LongBiMap delegate;

    private ImmutableLong2LongBiMap(Long2LongBiMap delegate) {
        this.delegate = delegate;
    }

    public static Long2LongBiMap of() {
        return EMPTY;
    }

    public static Long2LongBiMap copyOf(Long2LongMap source) {
        if (source instanceof ImmutableLong2LongBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableLong2LongBiMap(new Long2LongHashBiMap(source));
    }

    public static Long2LongBiMap wrap(Long2LongBiMap target) {
        if (target instanceof ImmutableLong2LongBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLong2LongBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(long key) {
        return delegate.get(key);
    }

    @Override
    public long getOrDefault(long key, long fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalLong getOptional(long key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(long key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(long value) {
        return delegate.containsValue(value);
    }

    @Override
    public long put(long key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long putIfAbsent(long key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Long2LongMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(long key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAdd(long key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long updateAndGet(long key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndUpdate(long key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long incrementAndGet(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndIncrement(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long decrementAndGet(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndDecrement(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long accumulateAndGet(long key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAccumulate(long key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(long key, LongUnaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfPresent(long key, LongBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long merge(long key, long value, LongBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongLongPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongLongPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public LongStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public LongStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Long2LongCursor cursor() {
        Long2LongCursor cursor = delegate.cursor();
        return new Long2LongCursor() {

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
    public Map<Long, Long> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Long2LongBiMap inverse() {
        return new ImmutableLong2LongBiMap(delegate.inverse());
    }

    @Override
    public long forcePut(long key, long value) {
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
