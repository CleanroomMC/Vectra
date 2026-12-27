/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharIntConsumer;
import com.cleanroommc.vectra.api.function.CharIntPredicate;
import com.cleanroommc.vectra.api.function.CharIntToIntFunction;
import com.cleanroommc.vectra.api.function.CharToIntFunction;
import com.cleanroommc.vectra.api.map.chars.Char2IntCursor;
import com.cleanroommc.vectra.api.map.chars.Char2IntMap;
import com.cleanroommc.vectra.api.map.chars.Char2IntOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.chars.Char2IntLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

public final class ImmutableChar2IntOrderedMap implements Char2IntOrderedMap, Immutable {

    private static final Char2IntOrderedMap EMPTY = new ImmutableChar2IntOrderedMap(new Char2IntLinkedMap());

    private final Char2IntOrderedMap delegate;

    private ImmutableChar2IntOrderedMap(Char2IntOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Char2IntOrderedMap of() {
        return EMPTY;
    }

    public static Char2IntOrderedMap copyOf(Char2IntMap source) {
        if (source instanceof ImmutableChar2IntOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableChar2IntOrderedMap(new Char2IntLinkedMap(source));
    }

    public static Char2IntOrderedMap wrap(Char2IntOrderedMap target) {
        if (target instanceof ImmutableChar2IntOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableChar2IntOrderedMap(target);
    }

    @Override
    public Char2IntOrderedMap reversed() {
        return new ImmutableChar2IntOrderedMap(delegate.reversed());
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
