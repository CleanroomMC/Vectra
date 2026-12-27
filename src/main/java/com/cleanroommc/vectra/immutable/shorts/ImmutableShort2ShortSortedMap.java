/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortComparator;
import com.cleanroommc.vectra.api.function.ShortShortConsumer;
import com.cleanroommc.vectra.api.function.ShortShortPredicate;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.shorts.Short2ShortCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2ShortMap;
import com.cleanroommc.vectra.api.map.shorts.Short2ShortSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.shorts.Short2ShortTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableShort2ShortSortedMap implements Short2ShortSortedMap, Immutable {

    private final Short2ShortSortedMap delegate;

    private ImmutableShort2ShortSortedMap(Short2ShortSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Short2ShortSortedMap of() {
        return new ImmutableShort2ShortSortedMap(new Short2ShortTreeMap());
    }

    public static Short2ShortSortedMap copyOf(Short2ShortMap source) {
        if (source instanceof ImmutableShort2ShortSortedMap immutable) {
            return immutable;
        }
        Short2ShortTreeMap copy = new Short2ShortTreeMap(source instanceof Short2ShortSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableShort2ShortSortedMap(copy);
    }

    public static Short2ShortSortedMap wrap(Short2ShortSortedMap target) {
        if (target instanceof ImmutableShort2ShortSortedMap) {
            return target;
        }
        return new ImmutableShort2ShortSortedMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(short key) {
        return delegate.get(key);
    }

    @Override
    public short getOrDefault(short key, short fallback) {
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
    public boolean containsValue(short value) {
        return delegate.containsValue(value);
    }

    @Override
    public short put(short key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short putIfAbsent(short key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Short2ShortMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(short key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAdd(short key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short updateAndGet(short key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndUpdate(short key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short incrementAndGet(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndIncrement(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short decrementAndGet(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndDecrement(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short accumulateAndGet(short key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAccumulate(short key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(short key, ShortUnaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfPresent(short key, ShortBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short merge(short key, short value, ShortBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortShortPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortShortPredicate filter) {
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
    public Short2ShortCursor cursor() {
        Short2ShortCursor cursor = delegate.cursor();
        return new Short2ShortCursor() {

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
    public Map<Short, Short> asMap() {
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
    public Short2ShortSortedMap reversed() {
        return new ImmutableShort2ShortSortedMap(delegate.reversed());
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
