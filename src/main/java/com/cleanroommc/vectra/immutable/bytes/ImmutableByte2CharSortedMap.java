/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteCharConsumer;
import com.cleanroommc.vectra.api.function.ByteCharPredicate;
import com.cleanroommc.vectra.api.function.ByteCharToCharFunction;
import com.cleanroommc.vectra.api.function.ByteComparator;
import com.cleanroommc.vectra.api.function.ByteToCharFunction;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2CharCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2CharMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2CharSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.bytes.Byte2CharTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableByte2CharSortedMap implements Byte2CharSortedMap, Immutable {

    private final Byte2CharSortedMap delegate;

    private ImmutableByte2CharSortedMap(Byte2CharSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Byte2CharSortedMap of() {
        return new ImmutableByte2CharSortedMap(new Byte2CharTreeMap());
    }

    public static Byte2CharSortedMap copyOf(Byte2CharMap source) {
        if (source instanceof ImmutableByte2CharSortedMap immutable) {
            return immutable;
        }
        Byte2CharTreeMap copy = new Byte2CharTreeMap(source instanceof Byte2CharSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableByte2CharSortedMap(copy);
    }

    public static Byte2CharSortedMap wrap(Byte2CharSortedMap target) {
        if (target instanceof ImmutableByte2CharSortedMap) {
            return target;
        }
        return new ImmutableByte2CharSortedMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(byte key) {
        return delegate.get(key);
    }

    @Override
    public char getOrDefault(byte key, char fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(byte key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(byte key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(char value) {
        return delegate.containsValue(value);
    }

    @Override
    public char put(byte key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char putIfAbsent(byte key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Byte2CharMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(byte key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAdd(byte key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char updateAndGet(byte key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndUpdate(byte key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char incrementAndGet(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndIncrement(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char decrementAndGet(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndDecrement(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char accumulateAndGet(byte key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAccumulate(byte key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(byte key, ByteToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfPresent(byte key, ByteCharToCharFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char merge(byte key, char value, CharBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteCharPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteCharPredicate filter) {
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
    public Byte2CharCursor cursor() {
        Byte2CharCursor cursor = delegate.cursor();
        return new Byte2CharCursor() {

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
            public byte key() {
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
    public Map<Byte, Character> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public byte firstKey() {
        return delegate.firstKey();
    }

    @Override
    public byte lastKey() {
        return delegate.lastKey();
    }

    @Override
    public byte floorKey(byte key, byte fallback) {
        return delegate.floorKey(key, fallback);
    }

    @Override
    public byte ceilingKey(byte key, byte fallback) {
        return delegate.ceilingKey(key, fallback);
    }

    @Override
    public byte lowerKey(byte key, byte fallback) {
        return delegate.lowerKey(key, fallback);
    }

    @Override
    public byte higherKey(byte key, byte fallback) {
        return delegate.higherKey(key, fallback);
    }

    @Override
    public ByteComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public Byte2CharSortedMap reversed() {
        return new ImmutableByte2CharSortedMap(delegate.reversed());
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
