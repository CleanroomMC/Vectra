/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.ShortBooleanConsumer;
import com.cleanroommc.vectra.api.function.ShortBooleanPredicate;
import com.cleanroommc.vectra.api.function.ShortBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.ShortToBooleanFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2BooleanCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2BooleanMap;
import com.cleanroommc.vectra.api.map.shorts.Short2BooleanOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.shorts.Short2BooleanLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableShort2BooleanOrderedMap implements Short2BooleanOrderedMap, Immutable {

    private static final Short2BooleanOrderedMap EMPTY = new ImmutableShort2BooleanOrderedMap(new Short2BooleanLinkedMap());

    private final Short2BooleanOrderedMap delegate;

    private ImmutableShort2BooleanOrderedMap(Short2BooleanOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Short2BooleanOrderedMap of() {
        return EMPTY;
    }

    public static Short2BooleanOrderedMap copyOf(Short2BooleanMap source) {
        if (source instanceof ImmutableShort2BooleanOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableShort2BooleanOrderedMap(new Short2BooleanLinkedMap(source));
    }

    public static Short2BooleanOrderedMap wrap(Short2BooleanOrderedMap target) {
        if (target instanceof ImmutableShort2BooleanOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShort2BooleanOrderedMap(target);
    }

    @Override
    public Short2BooleanOrderedMap reversed() {
        return new ImmutableShort2BooleanOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(short key) {
        return delegate.get(key);
    }

    @Override
    public boolean getOrDefault(short key, boolean fallback) {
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
    public boolean containsValue(boolean value) {
        return delegate.containsValue(value);
    }

    @Override
    public boolean put(short key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean putIfAbsent(short key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Short2BooleanMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean updateAndGet(short key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndUpdate(short key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean accumulateAndGet(short key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndAccumulate(short key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(short key, ShortToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfPresent(short key, ShortBooleanToBooleanFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean merge(short key, boolean value, BooleanBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortBooleanPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortBooleanPredicate filter) {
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
    public Short2BooleanCursor cursor() {
        Short2BooleanCursor cursor = delegate.cursor();
        return new Short2BooleanCursor() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Short, Boolean> asMap() {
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
