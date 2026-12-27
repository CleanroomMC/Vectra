/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharCharConsumer;
import com.cleanroommc.vectra.api.function.CharCharPredicate;
import com.cleanroommc.vectra.api.function.CharComparator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.map.chars.Char2CharCursor;
import com.cleanroommc.vectra.api.map.chars.Char2CharMap;
import com.cleanroommc.vectra.api.map.chars.Char2CharSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.chars.Char2CharTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableChar2CharSortedMap implements Char2CharSortedMap, Immutable {

    private final Char2CharSortedMap delegate;

    private ImmutableChar2CharSortedMap(Char2CharSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Char2CharSortedMap of() {
        return new ImmutableChar2CharSortedMap(new Char2CharTreeMap());
    }

    public static Char2CharSortedMap copyOf(Char2CharMap source) {
        if (source instanceof ImmutableChar2CharSortedMap immutable) {
            return immutable;
        }
        Char2CharTreeMap copy = new Char2CharTreeMap(source instanceof Char2CharSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableChar2CharSortedMap(copy);
    }

    public static Char2CharSortedMap wrap(Char2CharSortedMap target) {
        if (target instanceof ImmutableChar2CharSortedMap) {
            return target;
        }
        return new ImmutableChar2CharSortedMap(target);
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
    public char floorKey(char key, char fallback) {
        return delegate.floorKey(key, fallback);
    }

    @Override
    public char ceilingKey(char key, char fallback) {
        return delegate.ceilingKey(key, fallback);
    }

    @Override
    public char lowerKey(char key, char fallback) {
        return delegate.lowerKey(key, fallback);
    }

    @Override
    public char higherKey(char key, char fallback) {
        return delegate.higherKey(key, fallback);
    }

    @Override
    public CharComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public Char2CharSortedMap reversed() {
        return new ImmutableChar2CharSortedMap(delegate.reversed());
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
