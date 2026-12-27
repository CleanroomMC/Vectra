/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.IntCharConsumer;
import com.cleanroommc.vectra.api.function.IntCharPredicate;
import com.cleanroommc.vectra.api.function.IntCharToCharFunction;
import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.function.IntToCharFunction;
import com.cleanroommc.vectra.api.map.ints.Int2CharCursor;
import com.cleanroommc.vectra.api.map.ints.Int2CharMap;
import com.cleanroommc.vectra.api.map.ints.Int2CharSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.ints.Int2CharTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableInt2CharSortedMap implements Int2CharSortedMap, Immutable {

    private final Int2CharSortedMap delegate;

    private ImmutableInt2CharSortedMap(Int2CharSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Int2CharSortedMap of() {
        return new ImmutableInt2CharSortedMap(new Int2CharTreeMap());
    }

    public static Int2CharSortedMap copyOf(Int2CharMap source) {
        if (source instanceof ImmutableInt2CharSortedMap immutable) {
            return immutable;
        }
        Int2CharTreeMap copy = new Int2CharTreeMap(source instanceof Int2CharSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableInt2CharSortedMap(copy);
    }

    public static Int2CharSortedMap wrap(Int2CharSortedMap target) {
        if (target instanceof ImmutableInt2CharSortedMap) {
            return target;
        }
        return new ImmutableInt2CharSortedMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(int key) {
        return delegate.get(key);
    }

    @Override
    public char getOrDefault(int key, char fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(int key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(int key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(char value) {
        return delegate.containsValue(value);
    }

    @Override
    public char put(int key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char putIfAbsent(int key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Int2CharMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(int key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAdd(int key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char updateAndGet(int key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndUpdate(int key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char incrementAndGet(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndIncrement(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char decrementAndGet(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndDecrement(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char accumulateAndGet(int key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAccumulate(int key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(int key, IntToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfPresent(int key, IntCharToCharFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char merge(int key, char value, CharBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntCharPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntCharPredicate filter) {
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
    public Int2CharCursor cursor() {
        Int2CharCursor cursor = delegate.cursor();
        return new Int2CharCursor() {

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
            public int key() {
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
    public Map<Integer, Character> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public int firstKey() {
        return delegate.firstKey();
    }

    @Override
    public int lastKey() {
        return delegate.lastKey();
    }

    @Override
    public int floorKey(int key, int fallback) {
        return delegate.floorKey(key, fallback);
    }

    @Override
    public int ceilingKey(int key, int fallback) {
        return delegate.ceilingKey(key, fallback);
    }

    @Override
    public int lowerKey(int key, int fallback) {
        return delegate.lowerKey(key, fallback);
    }

    @Override
    public int higherKey(int key, int fallback) {
        return delegate.higherKey(key, fallback);
    }

    @Override
    public IntComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public Int2CharSortedMap reversed() {
        return new ImmutableInt2CharSortedMap(delegate.reversed());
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
