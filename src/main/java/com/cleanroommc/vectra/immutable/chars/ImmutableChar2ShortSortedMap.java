/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharComparator;
import com.cleanroommc.vectra.api.function.CharShortConsumer;
import com.cleanroommc.vectra.api.function.CharShortPredicate;
import com.cleanroommc.vectra.api.function.CharShortToShortFunction;
import com.cleanroommc.vectra.api.function.CharToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.chars.Char2ShortCursor;
import com.cleanroommc.vectra.api.map.chars.Char2ShortMap;
import com.cleanroommc.vectra.api.map.chars.Char2ShortSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.chars.Char2ShortTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableChar2ShortSortedMap implements Char2ShortSortedMap, Immutable {

    private final Char2ShortSortedMap delegate;

    private ImmutableChar2ShortSortedMap(Char2ShortSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Char2ShortSortedMap of() {
        return new ImmutableChar2ShortSortedMap(new Char2ShortTreeMap());
    }

    public static Char2ShortSortedMap copyOf(Char2ShortMap source) {
        if (source instanceof ImmutableChar2ShortSortedMap immutable) {
            return immutable;
        }
        Char2ShortTreeMap copy = new Char2ShortTreeMap(source instanceof Char2ShortSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableChar2ShortSortedMap(copy);
    }

    public static Char2ShortSortedMap wrap(Char2ShortSortedMap target) {
        if (target instanceof ImmutableChar2ShortSortedMap) {
            return target;
        }
        return new ImmutableChar2ShortSortedMap(target);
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
    public Char2ShortSortedMap reversed() {
        return new ImmutableChar2ShortSortedMap(delegate.reversed());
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
