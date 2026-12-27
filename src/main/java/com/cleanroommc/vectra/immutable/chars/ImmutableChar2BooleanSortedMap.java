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
import com.cleanroommc.vectra.api.function.CharComparator;
import com.cleanroommc.vectra.api.function.CharToBooleanFunction;
import com.cleanroommc.vectra.api.map.chars.Char2BooleanCursor;
import com.cleanroommc.vectra.api.map.chars.Char2BooleanMap;
import com.cleanroommc.vectra.api.map.chars.Char2BooleanSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.chars.Char2BooleanTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableChar2BooleanSortedMap implements Char2BooleanSortedMap, Immutable {

    private final Char2BooleanSortedMap delegate;

    private ImmutableChar2BooleanSortedMap(Char2BooleanSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Char2BooleanSortedMap of() {
        return new ImmutableChar2BooleanSortedMap(new Char2BooleanTreeMap());
    }

    public static Char2BooleanSortedMap copyOf(Char2BooleanMap source) {
        if (source instanceof ImmutableChar2BooleanSortedMap immutable) {
            return immutable;
        }
        Char2BooleanTreeMap copy = new Char2BooleanTreeMap(source instanceof Char2BooleanSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableChar2BooleanSortedMap(copy);
    }

    public static Char2BooleanSortedMap wrap(Char2BooleanSortedMap target) {
        if (target instanceof ImmutableChar2BooleanSortedMap) {
            return target;
        }
        return new ImmutableChar2BooleanSortedMap(target);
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
    public Char2BooleanSortedMap reversed() {
        return new ImmutableChar2BooleanSortedMap(delegate.reversed());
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
