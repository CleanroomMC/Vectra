/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.CharBooleanConsumer;
import com.cleanroommc.vectra.api.function.CharBooleanPredicate;
import com.cleanroommc.vectra.api.function.CharBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.CharToBooleanFunction;
import com.cleanroommc.vectra.api.map.chars.Char2BooleanCursor;
import com.cleanroommc.vectra.api.map.chars.Char2BooleanMap;
import com.cleanroommc.vectra.api.map.chars.Char2BooleanOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.chars.Char2BooleanLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableChar2BooleanOrderedMap implements Char2BooleanOrderedMap, Immutable {

    private static final Char2BooleanOrderedMap EMPTY = new ImmutableChar2BooleanOrderedMap(new Char2BooleanLinkedMap());

    private final Char2BooleanOrderedMap delegate;

    private ImmutableChar2BooleanOrderedMap(Char2BooleanOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Char2BooleanOrderedMap of() {
        return EMPTY;
    }

    public static Char2BooleanOrderedMap copyOf(Char2BooleanMap source) {
        if (source instanceof ImmutableChar2BooleanOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableChar2BooleanOrderedMap(new Char2BooleanLinkedMap(source));
    }

    public static Char2BooleanOrderedMap wrap(Char2BooleanOrderedMap target) {
        if (target instanceof ImmutableChar2BooleanOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableChar2BooleanOrderedMap(target);
    }

    @Override
    public Char2BooleanOrderedMap reversed() {
        return new ImmutableChar2BooleanOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(char key) {
        return delegate.get(key);
    }

    @Override
    public boolean getOrDefault(char key, boolean fallback) {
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
    public boolean containsValue(boolean value) {
        return delegate.containsValue(value);
    }

    @Override
    public boolean put(char key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean putIfAbsent(char key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Char2BooleanMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean updateAndGet(char key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndUpdate(char key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean accumulateAndGet(char key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndAccumulate(char key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(char key, CharToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfPresent(char key, CharBooleanToBooleanFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean merge(char key, boolean value, BooleanBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharBooleanPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharBooleanPredicate filter) {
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
    public Char2BooleanCursor cursor() {
        Char2BooleanCursor cursor = delegate.cursor();
        return new Char2BooleanCursor() {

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
    public Map<Character, Boolean> asMap() {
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
