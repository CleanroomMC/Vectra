/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.function.IntLongConsumer;
import com.cleanroommc.vectra.api.function.IntLongPredicate;
import com.cleanroommc.vectra.api.function.IntLongToLongFunction;
import com.cleanroommc.vectra.api.map.ints.Int2LongCursor;
import com.cleanroommc.vectra.api.map.ints.Int2LongMap;
import com.cleanroommc.vectra.api.map.ints.Int2LongSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.ints.Int2LongTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.IntToLongFunction;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class ImmutableInt2LongSortedMap implements Int2LongSortedMap, Immutable {

    private final Int2LongSortedMap delegate;

    private ImmutableInt2LongSortedMap(Int2LongSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Int2LongSortedMap of() {
        return new ImmutableInt2LongSortedMap(new Int2LongTreeMap());
    }

    public static Int2LongSortedMap copyOf(Int2LongMap source) {
        if (source instanceof ImmutableInt2LongSortedMap immutable) {
            return immutable;
        }
        Int2LongTreeMap copy = new Int2LongTreeMap(source instanceof Int2LongSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableInt2LongSortedMap(copy);
    }

    public static Int2LongSortedMap wrap(Int2LongSortedMap target) {
        if (target instanceof ImmutableInt2LongSortedMap) {
            return target;
        }
        return new ImmutableInt2LongSortedMap(target);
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
    public int firstKey() {
        return delegate.firstKey();
    }

    @Override
    public int lastKey() {
        return delegate.lastKey();
    }

    @Override
    public int floorKey(int key, int fallback) {
        return delegate.floorKey(key, fallback);
    }

    @Override
    public int ceilingKey(int key, int fallback) {
        return delegate.ceilingKey(key, fallback);
    }

    @Override
    public int lowerKey(int key, int fallback) {
        return delegate.lowerKey(key, fallback);
    }

    @Override
    public int higherKey(int key, int fallback) {
        return delegate.higherKey(key, fallback);
    }

    @Override
    public IntComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public Int2LongSortedMap reversed() {
        return new ImmutableInt2LongSortedMap(delegate.reversed());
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
