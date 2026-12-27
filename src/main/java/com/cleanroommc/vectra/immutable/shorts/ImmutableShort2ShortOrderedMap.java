/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortShortConsumer;
import com.cleanroommc.vectra.api.function.ShortShortPredicate;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.shorts.Short2ShortCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2ShortMap;
import com.cleanroommc.vectra.api.map.shorts.Short2ShortOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.shorts.Short2ShortLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableShort2ShortOrderedMap implements Short2ShortOrderedMap, Immutable {

    private static final Short2ShortOrderedMap EMPTY = new ImmutableShort2ShortOrderedMap(new Short2ShortLinkedMap());

    private final Short2ShortOrderedMap delegate;

    private ImmutableShort2ShortOrderedMap(Short2ShortOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Short2ShortOrderedMap of() {
        return EMPTY;
    }

    public static Short2ShortOrderedMap copyOf(Short2ShortMap source) {
        if (source instanceof ImmutableShort2ShortOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableShort2ShortOrderedMap(new Short2ShortLinkedMap(source));
    }

    public static Short2ShortOrderedMap wrap(Short2ShortOrderedMap target) {
        if (target instanceof ImmutableShort2ShortOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShort2ShortOrderedMap(target);
    }

    @Override
    public Short2ShortOrderedMap reversed() {
        return new ImmutableShort2ShortOrderedMap(delegate.reversed());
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
