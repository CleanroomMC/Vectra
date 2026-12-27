/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongComparator;
import com.cleanroommc.vectra.api.function.LongLongConsumer;
import com.cleanroommc.vectra.api.function.LongLongPredicate;
import com.cleanroommc.vectra.api.map.longs.Long2LongCursor;
import com.cleanroommc.vectra.api.map.longs.Long2LongMap;
import com.cleanroommc.vectra.api.map.longs.Long2LongSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.longs.Long2LongTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.LongStream;

public final class ImmutableLong2LongSortedMap implements Long2LongSortedMap, Immutable {

    private final Long2LongSortedMap delegate;

    private ImmutableLong2LongSortedMap(Long2LongSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Long2LongSortedMap of() {
        return new ImmutableLong2LongSortedMap(new Long2LongTreeMap());
    }

    public static Long2LongSortedMap copyOf(Long2LongMap source) {
        if (source instanceof ImmutableLong2LongSortedMap immutable) {
            return immutable;
        }
        Long2LongTreeMap copy = new Long2LongTreeMap(source instanceof Long2LongSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableLong2LongSortedMap(copy);
    }

    public static Long2LongSortedMap wrap(Long2LongSortedMap target) {
        if (target instanceof ImmutableLong2LongSortedMap) {
            return target;
        }
        return new ImmutableLong2LongSortedMap(target);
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
    public long firstKey() {
        return delegate.firstKey();
    }

    @Override
    public long lastKey() {
        return delegate.lastKey();
    }

    @Override
    public long floorKey(long key, long fallback) {
        return delegate.floorKey(key, fallback);
    }

    @Override
    public long ceilingKey(long key, long fallback) {
        return delegate.ceilingKey(key, fallback);
    }

    @Override
    public long lowerKey(long key, long fallback) {
        return delegate.lowerKey(key, fallback);
    }

    @Override
    public long higherKey(long key, long fallback) {
        return delegate.higherKey(key, fallback);
    }

    @Override
    public LongComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public Long2LongSortedMap reversed() {
        return new ImmutableLong2LongSortedMap(delegate.reversed());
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
