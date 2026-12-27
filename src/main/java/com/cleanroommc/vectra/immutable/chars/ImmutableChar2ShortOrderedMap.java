/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharShortConsumer;
import com.cleanroommc.vectra.api.function.CharShortPredicate;
import com.cleanroommc.vectra.api.function.CharShortToShortFunction;
import com.cleanroommc.vectra.api.function.CharToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.chars.Char2ShortCursor;
import com.cleanroommc.vectra.api.map.chars.Char2ShortMap;
import com.cleanroommc.vectra.api.map.chars.Char2ShortOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.chars.Char2ShortLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableChar2ShortOrderedMap implements Char2ShortOrderedMap, Immutable {

    private static final Char2ShortOrderedMap EMPTY = new ImmutableChar2ShortOrderedMap(new Char2ShortLinkedMap());

    private final Char2ShortOrderedMap delegate;

    private ImmutableChar2ShortOrderedMap(Char2ShortOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Char2ShortOrderedMap of() {
        return EMPTY;
    }

    public static Char2ShortOrderedMap copyOf(Char2ShortMap source) {
        if (source instanceof ImmutableChar2ShortOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableChar2ShortOrderedMap(new Char2ShortLinkedMap(source));
    }

    public static Char2ShortOrderedMap wrap(Char2ShortOrderedMap target) {
        if (target instanceof ImmutableChar2ShortOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableChar2ShortOrderedMap(target);
    }

    @Override
    public Char2ShortOrderedMap reversed() {
        return new ImmutableChar2ShortOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(char key) {
        return delegate.get(key);
    }

    @Override
    public short getOrDefault(char key, short fallback) {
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
    public boolean containsValue(short value) {
        return delegate.containsValue(value);
    }

    @Override
    public short put(char key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short putIfAbsent(char key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Char2ShortMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(char key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAdd(char key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short updateAndGet(char key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndUpdate(char key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short incrementAndGet(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndIncrement(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short decrementAndGet(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndDecrement(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short accumulateAndGet(char key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAccumulate(char key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(char key, CharToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfPresent(char key, CharShortToShortFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short merge(char key, short value, ShortBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharShortPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharShortPredicate filter) {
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
    public Char2ShortCursor cursor() {
        Char2ShortCursor cursor = delegate.cursor();
        return new Char2ShortCursor() {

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
    public Map<Character, Short> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public char firstKey() {
        return delegate.firstKey();
    }

    @Override
    public char lastKey() {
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
