/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharCharConsumer;
import com.cleanroommc.vectra.api.function.CharCharPredicate;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.map.chars.Char2CharCursor;
import com.cleanroommc.vectra.api.map.chars.Char2CharMap;
import com.cleanroommc.vectra.api.map.chars.Char2CharOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.chars.Char2CharLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableChar2CharOrderedMap implements Char2CharOrderedMap, Immutable {

    private static final Char2CharOrderedMap EMPTY = new ImmutableChar2CharOrderedMap(new Char2CharLinkedMap());

    private final Char2CharOrderedMap delegate;

    private ImmutableChar2CharOrderedMap(Char2CharOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Char2CharOrderedMap of() {
        return EMPTY;
    }

    public static Char2CharOrderedMap copyOf(Char2CharMap source) {
        if (source instanceof ImmutableChar2CharOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableChar2CharOrderedMap(new Char2CharLinkedMap(source));
    }

    public static Char2CharOrderedMap wrap(Char2CharOrderedMap target) {
        if (target instanceof ImmutableChar2CharOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableChar2CharOrderedMap(target);
    }

    @Override
    public Char2CharOrderedMap reversed() {
        return new ImmutableChar2CharOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(char key) {
        return delegate.get(key);
    }

    @Override
    public char getOrDefault(char key, char fallback) {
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
    public boolean containsValue(char value) {
        return delegate.containsValue(value);
    }

    @Override
    public char put(char key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char putIfAbsent(char key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Char2CharMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(char key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAdd(char key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char updateAndGet(char key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndUpdate(char key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char incrementAndGet(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndIncrement(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char decrementAndGet(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndDecrement(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char accumulateAndGet(char key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAccumulate(char key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(char key, CharUnaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfPresent(char key, CharBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char merge(char key, char value, CharBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharCharPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharCharPredicate filter) {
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
    public Char2CharCursor cursor() {
        Char2CharCursor cursor = delegate.cursor();
        return new Char2CharCursor() {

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
    public Map<Character, Character> asMap() {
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
