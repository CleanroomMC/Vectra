/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharComparator;
import com.cleanroommc.vectra.api.function.CharIntConsumer;
import com.cleanroommc.vectra.api.function.CharIntPredicate;
import com.cleanroommc.vectra.api.function.CharIntToIntFunction;
import com.cleanroommc.vectra.api.function.CharToIntFunction;
import com.cleanroommc.vectra.api.map.chars.Char2IntCursor;
import com.cleanroommc.vectra.api.map.chars.Char2IntMap;
import com.cleanroommc.vectra.api.map.chars.Char2IntSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.chars.Char2IntTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

public final class ImmutableChar2IntSortedMap implements Char2IntSortedMap, Immutable {

    private final Char2IntSortedMap delegate;

    private ImmutableChar2IntSortedMap(Char2IntSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Char2IntSortedMap of() {
        return new ImmutableChar2IntSortedMap(new Char2IntTreeMap());
    }

    public static Char2IntSortedMap copyOf(Char2IntMap source) {
        if (source instanceof ImmutableChar2IntSortedMap immutable) {
            return immutable;
        }
        Char2IntTreeMap copy = new Char2IntTreeMap(source instanceof Char2IntSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableChar2IntSortedMap(copy);
    }

    public static Char2IntSortedMap wrap(Char2IntSortedMap target) {
        if (target instanceof ImmutableChar2IntSortedMap) {
            return target;
        }
        return new ImmutableChar2IntSortedMap(target);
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
    public Char2IntSortedMap reversed() {
        return new ImmutableChar2IntSortedMap(delegate.reversed());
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
