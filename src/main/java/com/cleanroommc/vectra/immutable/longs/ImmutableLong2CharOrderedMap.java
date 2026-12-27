/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.LongCharConsumer;
import com.cleanroommc.vectra.api.function.LongCharPredicate;
import com.cleanroommc.vectra.api.function.LongCharToCharFunction;
import com.cleanroommc.vectra.api.function.LongToCharFunction;
import com.cleanroommc.vectra.api.map.longs.Long2CharCursor;
import com.cleanroommc.vectra.api.map.longs.Long2CharMap;
import com.cleanroommc.vectra.api.map.longs.Long2CharOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.longs.Long2CharLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class ImmutableLong2CharOrderedMap implements Long2CharOrderedMap, Immutable {

    private static final Long2CharOrderedMap EMPTY = new ImmutableLong2CharOrderedMap(new Long2CharLinkedMap());

    private final Long2CharOrderedMap delegate;

    private ImmutableLong2CharOrderedMap(Long2CharOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Long2CharOrderedMap of() {
        return EMPTY;
    }

    public static Long2CharOrderedMap copyOf(Long2CharMap source) {
        if (source instanceof ImmutableLong2CharOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableLong2CharOrderedMap(new Long2CharLinkedMap(source));
    }

    public static Long2CharOrderedMap wrap(Long2CharOrderedMap target) {
        if (target instanceof ImmutableLong2CharOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLong2CharOrderedMap(target);
    }

    @Override
    public Long2CharOrderedMap reversed() {
        return new ImmutableLong2CharOrderedMap(delegate.reversed());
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
