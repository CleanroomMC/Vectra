/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.bimap.chars.Char2LongBiMap;
import com.cleanroommc.vectra.api.bimap.longs.Long2CharBiMap;
import com.cleanroommc.vectra.api.function.CharLongConsumer;
import com.cleanroommc.vectra.api.function.CharLongPredicate;
import com.cleanroommc.vectra.api.function.CharLongToLongFunction;
import com.cleanroommc.vectra.api.function.CharToLongFunction;
import com.cleanroommc.vectra.api.map.chars.Char2LongCursor;
import com.cleanroommc.vectra.api.map.chars.Char2LongMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.chars.Char2LongHashBiMap;
import com.cleanroommc.vectra.immutable.longs.ImmutableLong2CharBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class ImmutableChar2LongBiMap implements Char2LongBiMap, Immutable {

    private static final Char2LongBiMap EMPTY = new ImmutableChar2LongBiMap(new Char2LongHashBiMap());

    private final Char2LongBiMap delegate;

    private ImmutableChar2LongBiMap(Char2LongBiMap delegate) {
        this.delegate = delegate;
    }

    public static Char2LongBiMap of() {
        return EMPTY;
    }

    public static Char2LongBiMap copyOf(Char2LongMap source) {
        if (source instanceof ImmutableChar2LongBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableChar2LongBiMap(new Char2LongHashBiMap(source));
    }

    public static Char2LongBiMap wrap(Char2LongBiMap target) {
        if (target instanceof ImmutableChar2LongBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableChar2LongBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(char key) {
        return delegate.get(key);
    }

    @Override
    public long getOrDefault(char key, long fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalLong getOptional(char key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(char key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(long value) {
        return delegate.containsValue(value);
    }

    @Override
    public long put(char key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long putIfAbsent(char key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Char2LongMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(char key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAdd(char key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long updateAndGet(char key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndUpdate(char key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long incrementAndGet(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndIncrement(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long decrementAndGet(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndDecrement(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long accumulateAndGet(char key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAccumulate(char key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(char key, CharToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfPresent(char key, CharLongToLongFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long merge(char key, long value, LongBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharLongPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharLongPredicate filter) {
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
    public Char2LongCursor cursor() {
        Char2LongCursor cursor = delegate.cursor();
        return new Char2LongCursor() {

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
            public char key() {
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
    public Map<Character, Long> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Long2CharBiMap inverse() {
        return ImmutableLong2CharBiMap.wrap(delegate.inverse());
    }

    @Override
    public long forcePut(char key, long value) {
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
