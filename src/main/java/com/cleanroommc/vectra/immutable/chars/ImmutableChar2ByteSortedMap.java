/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.CharByteConsumer;
import com.cleanroommc.vectra.api.function.CharBytePredicate;
import com.cleanroommc.vectra.api.function.CharByteToByteFunction;
import com.cleanroommc.vectra.api.function.CharComparator;
import com.cleanroommc.vectra.api.function.CharToByteFunction;
import com.cleanroommc.vectra.api.map.chars.Char2ByteCursor;
import com.cleanroommc.vectra.api.map.chars.Char2ByteMap;
import com.cleanroommc.vectra.api.map.chars.Char2ByteSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.chars.Char2ByteTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableChar2ByteSortedMap implements Char2ByteSortedMap, Immutable {

    private final Char2ByteSortedMap delegate;

    private ImmutableChar2ByteSortedMap(Char2ByteSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Char2ByteSortedMap of() {
        return new ImmutableChar2ByteSortedMap(new Char2ByteTreeMap());
    }

    public static Char2ByteSortedMap copyOf(Char2ByteMap source) {
        if (source instanceof ImmutableChar2ByteSortedMap immutable) {
            return immutable;
        }
        Char2ByteTreeMap copy = new Char2ByteTreeMap(source instanceof Char2ByteSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableChar2ByteSortedMap(copy);
    }

    public static Char2ByteSortedMap wrap(Char2ByteSortedMap target) {
        if (target instanceof ImmutableChar2ByteSortedMap) {
            return target;
        }
        return new ImmutableChar2ByteSortedMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(char key) {
        return delegate.get(key);
    }

    @Override
    public byte getOrDefault(char key, byte fallback) {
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
    public boolean containsValue(byte value) {
        return delegate.containsValue(value);
    }

    @Override
    public byte put(char key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte putIfAbsent(char key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Char2ByteMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(char key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAdd(char key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte updateAndGet(char key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndUpdate(char key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte incrementAndGet(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndIncrement(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte decrementAndGet(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndDecrement(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte accumulateAndGet(char key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAccumulate(char key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(char key, CharToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfPresent(char key, CharByteToByteFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte merge(char key, byte value, ByteBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharBytePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharBytePredicate filter) {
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
    public Char2ByteCursor cursor() {
        Char2ByteCursor cursor = delegate.cursor();
        return new Char2ByteCursor() {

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
            public byte value() {
                return cursor.value();
            }

            @Override
            public void value(byte value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Character, Byte> asMap() {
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
    public Char2ByteSortedMap reversed() {
        return new ImmutableChar2ByteSortedMap(delegate.reversed());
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
