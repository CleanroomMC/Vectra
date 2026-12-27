/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.bimap.chars.Char2IntBiMap;
import com.cleanroommc.vectra.api.bimap.ints.Int2CharBiMap;
import com.cleanroommc.vectra.api.function.CharIntConsumer;
import com.cleanroommc.vectra.api.function.CharIntPredicate;
import com.cleanroommc.vectra.api.function.CharIntToIntFunction;
import com.cleanroommc.vectra.api.function.CharToIntFunction;
import com.cleanroommc.vectra.api.map.chars.Char2IntCursor;
import com.cleanroommc.vectra.api.map.chars.Char2IntMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.chars.Char2IntHashBiMap;
import com.cleanroommc.vectra.immutable.ints.ImmutableInt2CharBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

public final class ImmutableChar2IntBiMap implements Char2IntBiMap, Immutable {

    private static final Char2IntBiMap EMPTY = new ImmutableChar2IntBiMap(new Char2IntHashBiMap());

    private final Char2IntBiMap delegate;

    private ImmutableChar2IntBiMap(Char2IntBiMap delegate) {
        this.delegate = delegate;
    }

    public static Char2IntBiMap of() {
        return EMPTY;
    }

    public static Char2IntBiMap copyOf(Char2IntMap source) {
        if (source instanceof ImmutableChar2IntBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableChar2IntBiMap(new Char2IntHashBiMap(source));
    }

    public static Char2IntBiMap wrap(Char2IntBiMap target) {
        if (target instanceof ImmutableChar2IntBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableChar2IntBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(char key) {
        return delegate.get(key);
    }

    @Override
    public int getOrDefault(char key, int fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(char key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(char key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(int value) {
        return delegate.containsValue(value);
    }

    @Override
    public int put(char key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int putIfAbsent(char key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Char2IntMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(char key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAdd(char key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int updateAndGet(char key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndUpdate(char key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int incrementAndGet(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndIncrement(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int decrementAndGet(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndDecrement(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int accumulateAndGet(char key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAccumulate(char key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(char key, CharToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfPresent(char key, CharIntToIntFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int merge(char key, int value, IntBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharIntPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharIntPredicate filter) {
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
    public Char2IntCursor cursor() {
        Char2IntCursor cursor = delegate.cursor();
        return new Char2IntCursor() {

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
    public Map<Character, Integer> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Int2CharBiMap inverse() {
        return ImmutableInt2CharBiMap.wrap(delegate.inverse());
    }

    @Override
    public int forcePut(char key, int value) {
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
