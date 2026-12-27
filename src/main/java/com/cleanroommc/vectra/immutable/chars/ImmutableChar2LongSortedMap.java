/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharComparator;
import com.cleanroommc.vectra.api.function.CharLongConsumer;
import com.cleanroommc.vectra.api.function.CharLongPredicate;
import com.cleanroommc.vectra.api.function.CharLongToLongFunction;
import com.cleanroommc.vectra.api.function.CharToLongFunction;
import com.cleanroommc.vectra.api.map.chars.Char2LongCursor;
import com.cleanroommc.vectra.api.map.chars.Char2LongMap;
import com.cleanroommc.vectra.api.map.chars.Char2LongSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.chars.Char2LongTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class ImmutableChar2LongSortedMap implements Char2LongSortedMap, Immutable {

    private final Char2LongSortedMap delegate;

    private ImmutableChar2LongSortedMap(Char2LongSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Char2LongSortedMap of() {
        return new ImmutableChar2LongSortedMap(new Char2LongTreeMap());
    }

    public static Char2LongSortedMap copyOf(Char2LongMap source) {
        if (source instanceof ImmutableChar2LongSortedMap immutable) {
            return immutable;
        }
        Char2LongTreeMap copy = new Char2LongTreeMap(source instanceof Char2LongSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableChar2LongSortedMap(copy);
    }

    public static Char2LongSortedMap wrap(Char2LongSortedMap target) {
        if (target instanceof ImmutableChar2LongSortedMap) {
            return target;
        }
        return new ImmutableChar2LongSortedMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(char key) {
        return delegate.get(key);
    }

    @Override
    public long getOrDefault(char key, long fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalLong getOptional(char key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(char key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(long value) {
        return delegate.containsValue(value);
    }

    @Override
    public long put(char key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long putIfAbsent(char key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Char2LongMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(char key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAdd(char key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long updateAndGet(char key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndUpdate(char key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long incrementAndGet(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndIncrement(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long decrementAndGet(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndDecrement(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long accumulateAndGet(char key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAccumulate(char key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(char key, CharToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfPresent(char key, CharLongToLongFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long merge(char key, long value, LongBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharLongPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharLongPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public LongStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Char2LongCursor cursor() {
        Char2LongCursor cursor = delegate.cursor();
        return new Char2LongCursor() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Character, Long> asMap() {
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
    public Char2LongSortedMap reversed() {
        return new ImmutableChar2LongSortedMap(delegate.reversed());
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
