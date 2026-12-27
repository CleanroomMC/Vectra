/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.LongBooleanConsumer;
import com.cleanroommc.vectra.api.function.LongBooleanPredicate;
import com.cleanroommc.vectra.api.function.LongBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.LongToBooleanFunction;
import com.cleanroommc.vectra.api.map.longs.Long2BooleanCursor;
import com.cleanroommc.vectra.api.map.longs.Long2BooleanMap;
import com.cleanroommc.vectra.api.map.longs.Long2BooleanOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.longs.Long2BooleanLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class ImmutableLong2BooleanOrderedMap implements Long2BooleanOrderedMap, Immutable {

    private static final Long2BooleanOrderedMap EMPTY = new ImmutableLong2BooleanOrderedMap(new Long2BooleanLinkedMap());

    private final Long2BooleanOrderedMap delegate;

    private ImmutableLong2BooleanOrderedMap(Long2BooleanOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Long2BooleanOrderedMap of() {
        return EMPTY;
    }

    public static Long2BooleanOrderedMap copyOf(Long2BooleanMap source) {
        if (source instanceof ImmutableLong2BooleanOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableLong2BooleanOrderedMap(new Long2BooleanLinkedMap(source));
    }

    public static Long2BooleanOrderedMap wrap(Long2BooleanOrderedMap target) {
        if (target instanceof ImmutableLong2BooleanOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLong2BooleanOrderedMap(target);
    }

    @Override
    public Long2BooleanOrderedMap reversed() {
        return new ImmutableLong2BooleanOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(long key) {
        return delegate.get(key);
    }

    @Override
    public boolean getOrDefault(long key, boolean fallback) {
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
    public boolean containsValue(boolean value) {
        return delegate.containsValue(value);
    }

    @Override
    public boolean put(long key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean putIfAbsent(long key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Long2BooleanMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean updateAndGet(long key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndUpdate(long key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean accumulateAndGet(long key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndAccumulate(long key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(long key, LongToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfPresent(long key, LongBooleanToBooleanFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean merge(long key, boolean value, BooleanBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongBooleanPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongBooleanPredicate filter) {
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
    public Long2BooleanCursor cursor() {
        Long2BooleanCursor cursor = delegate.cursor();
        return new Long2BooleanCursor() {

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
    public Map<Long, Boolean> asMap() {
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
