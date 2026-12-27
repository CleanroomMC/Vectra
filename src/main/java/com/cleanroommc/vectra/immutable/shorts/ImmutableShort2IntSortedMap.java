/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortComparator;
import com.cleanroommc.vectra.api.function.ShortIntConsumer;
import com.cleanroommc.vectra.api.function.ShortIntPredicate;
import com.cleanroommc.vectra.api.function.ShortIntToIntFunction;
import com.cleanroommc.vectra.api.function.ShortToIntFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2IntCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2IntMap;
import com.cleanroommc.vectra.api.map.shorts.Short2IntSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.shorts.Short2IntTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

public final class ImmutableShort2IntSortedMap implements Short2IntSortedMap, Immutable {

    private final Short2IntSortedMap delegate;

    private ImmutableShort2IntSortedMap(Short2IntSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Short2IntSortedMap of() {
        return new ImmutableShort2IntSortedMap(new Short2IntTreeMap());
    }

    public static Short2IntSortedMap copyOf(Short2IntMap source) {
        if (source instanceof ImmutableShort2IntSortedMap immutable) {
            return immutable;
        }
        Short2IntTreeMap copy = new Short2IntTreeMap(source instanceof Short2IntSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableShort2IntSortedMap(copy);
    }

    public static Short2IntSortedMap wrap(Short2IntSortedMap target) {
        if (target instanceof ImmutableShort2IntSortedMap) {
            return target;
        }
        return new ImmutableShort2IntSortedMap(target);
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
    public Short2IntSortedMap reversed() {
        return new ImmutableShort2IntSortedMap(delegate.reversed());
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
