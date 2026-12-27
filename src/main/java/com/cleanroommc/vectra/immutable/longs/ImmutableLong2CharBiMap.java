/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.bimap.chars.Char2LongBiMap;
import com.cleanroommc.vectra.api.bimap.longs.Long2CharBiMap;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.LongCharConsumer;
import com.cleanroommc.vectra.api.function.LongCharPredicate;
import com.cleanroommc.vectra.api.function.LongCharToCharFunction;
import com.cleanroommc.vectra.api.function.LongToCharFunction;
import com.cleanroommc.vectra.api.map.longs.Long2CharCursor;
import com.cleanroommc.vectra.api.map.longs.Long2CharMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.longs.Long2CharHashBiMap;
import com.cleanroommc.vectra.immutable.chars.ImmutableChar2LongBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class ImmutableLong2CharBiMap implements Long2CharBiMap, Immutable {

    private static final Long2CharBiMap EMPTY = new ImmutableLong2CharBiMap(new Long2CharHashBiMap());

    private final Long2CharBiMap delegate;

    private ImmutableLong2CharBiMap(Long2CharBiMap delegate) {
        this.delegate = delegate;
    }

    public static Long2CharBiMap of() {
        return EMPTY;
    }

    public static Long2CharBiMap copyOf(Long2CharMap source) {
        if (source instanceof ImmutableLong2CharBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableLong2CharBiMap(new Long2CharHashBiMap(source));
    }

    public static Long2CharBiMap wrap(Long2CharBiMap target) {
        if (target instanceof ImmutableLong2CharBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLong2CharBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(long key) {
        return delegate.get(key);
    }

    @Override
    public char getOrDefault(long key, char fallback) {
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
    public boolean containsValue(char value) {
        return delegate.containsValue(value);
    }

    @Override
    public char put(long key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char putIfAbsent(long key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Long2CharMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(long key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAdd(long key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char updateAndGet(long key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndUpdate(long key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char incrementAndGet(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndIncrement(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char decrementAndGet(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndDecrement(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char accumulateAndGet(long key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAccumulate(long key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(long key, LongToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfPresent(long key, LongCharToCharFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char merge(long key, char value, CharBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongCharPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongCharPredicate filter) {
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
    public Long2CharCursor cursor() {
        Long2CharCursor cursor = delegate.cursor();
        return new Long2CharCursor() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Long, Character> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Char2LongBiMap inverse() {
        return ImmutableChar2LongBiMap.wrap(delegate.inverse());
    }

    @Override
    public char forcePut(long key, char value) {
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
