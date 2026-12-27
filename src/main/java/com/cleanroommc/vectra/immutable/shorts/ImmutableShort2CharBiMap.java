/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.bimap.chars.Char2ShortBiMap;
import com.cleanroommc.vectra.api.bimap.shorts.Short2CharBiMap;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.ShortCharConsumer;
import com.cleanroommc.vectra.api.function.ShortCharPredicate;
import com.cleanroommc.vectra.api.function.ShortCharToCharFunction;
import com.cleanroommc.vectra.api.function.ShortToCharFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2CharCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2CharMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.shorts.Short2CharHashBiMap;
import com.cleanroommc.vectra.immutable.chars.ImmutableChar2ShortBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableShort2CharBiMap implements Short2CharBiMap, Immutable {

    private static final Short2CharBiMap EMPTY = new ImmutableShort2CharBiMap(new Short2CharHashBiMap());

    private final Short2CharBiMap delegate;

    private ImmutableShort2CharBiMap(Short2CharBiMap delegate) {
        this.delegate = delegate;
    }

    public static Short2CharBiMap of() {
        return EMPTY;
    }

    public static Short2CharBiMap copyOf(Short2CharMap source) {
        if (source instanceof ImmutableShort2CharBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableShort2CharBiMap(new Short2CharHashBiMap(source));
    }

    public static Short2CharBiMap wrap(Short2CharBiMap target) {
        if (target instanceof ImmutableShort2CharBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShort2CharBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(short key) {
        return delegate.get(key);
    }

    @Override
    public char getOrDefault(short key, char fallback) {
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
    public boolean containsValue(char value) {
        return delegate.containsValue(value);
    }

    @Override
    public char put(short key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char putIfAbsent(short key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Short2CharMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(short key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAdd(short key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char updateAndGet(short key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndUpdate(short key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char incrementAndGet(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndIncrement(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char decrementAndGet(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndDecrement(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char accumulateAndGet(short key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAccumulate(short key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(short key, ShortToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfPresent(short key, ShortCharToCharFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char merge(short key, char value, CharBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortCharPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortCharPredicate filter) {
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
    public Short2CharCursor cursor() {
        Short2CharCursor cursor = delegate.cursor();
        return new Short2CharCursor() {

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
    public Map<Short, Character> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Char2ShortBiMap inverse() {
        return ImmutableChar2ShortBiMap.wrap(delegate.inverse());
    }

    @Override
    public char forcePut(short key, char value) {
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
