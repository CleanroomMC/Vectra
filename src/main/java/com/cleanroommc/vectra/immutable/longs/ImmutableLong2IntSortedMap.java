/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongComparator;
import com.cleanroommc.vectra.api.function.LongIntConsumer;
import com.cleanroommc.vectra.api.function.LongIntPredicate;
import com.cleanroommc.vectra.api.function.LongIntToIntFunction;
import com.cleanroommc.vectra.api.map.longs.Long2IntCursor;
import com.cleanroommc.vectra.api.map.longs.Long2IntMap;
import com.cleanroommc.vectra.api.map.longs.Long2IntSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.longs.Long2IntTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.LongToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class ImmutableLong2IntSortedMap implements Long2IntSortedMap, Immutable {

    private final Long2IntSortedMap delegate;

    private ImmutableLong2IntSortedMap(Long2IntSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Long2IntSortedMap of() {
        return new ImmutableLong2IntSortedMap(new Long2IntTreeMap());
    }

    public static Long2IntSortedMap copyOf(Long2IntMap source) {
        if (source instanceof ImmutableLong2IntSortedMap immutable) {
            return immutable;
        }
        Long2IntTreeMap copy = new Long2IntTreeMap(source instanceof Long2IntSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableLong2IntSortedMap(copy);
    }

    public static Long2IntSortedMap wrap(Long2IntSortedMap target) {
        if (target instanceof ImmutableLong2IntSortedMap) {
            return target;
        }
        return new ImmutableLong2IntSortedMap(target);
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
    public Long2IntSortedMap reversed() {
        return new ImmutableLong2IntSortedMap(delegate.reversed());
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
