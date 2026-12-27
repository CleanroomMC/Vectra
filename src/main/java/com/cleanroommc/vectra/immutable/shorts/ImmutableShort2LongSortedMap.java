/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortComparator;
import com.cleanroommc.vectra.api.function.ShortLongConsumer;
import com.cleanroommc.vectra.api.function.ShortLongPredicate;
import com.cleanroommc.vectra.api.function.ShortLongToLongFunction;
import com.cleanroommc.vectra.api.function.ShortToLongFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2LongCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2LongMap;
import com.cleanroommc.vectra.api.map.shorts.Short2LongSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.shorts.Short2LongTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class ImmutableShort2LongSortedMap implements Short2LongSortedMap, Immutable {

    private final Short2LongSortedMap delegate;

    private ImmutableShort2LongSortedMap(Short2LongSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Short2LongSortedMap of() {
        return new ImmutableShort2LongSortedMap(new Short2LongTreeMap());
    }

    public static Short2LongSortedMap copyOf(Short2LongMap source) {
        if (source instanceof ImmutableShort2LongSortedMap immutable) {
            return immutable;
        }
        Short2LongTreeMap copy = new Short2LongTreeMap(source instanceof Short2LongSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableShort2LongSortedMap(copy);
    }

    public static Short2LongSortedMap wrap(Short2LongSortedMap target) {
        if (target instanceof ImmutableShort2LongSortedMap) {
            return target;
        }
        return new ImmutableShort2LongSortedMap(target);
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
    public short floorKey(short key, short fallback) {
        return delegate.floorKey(key, fallback);
    }

    @Override
    public short ceilingKey(short key, short fallback) {
        return delegate.ceilingKey(key, fallback);
    }

    @Override
    public short lowerKey(short key, short fallback) {
        return delegate.lowerKey(key, fallback);
    }

    @Override
    public short higherKey(short key, short fallback) {
        return delegate.higherKey(key, fallback);
    }

    @Override
    public ShortComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public Short2LongSortedMap reversed() {
        return new ImmutableShort2LongSortedMap(delegate.reversed());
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
