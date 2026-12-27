/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteCharConsumer;
import com.cleanroommc.vectra.api.function.ByteCharPredicate;
import com.cleanroommc.vectra.api.function.ByteCharToCharFunction;
import com.cleanroommc.vectra.api.function.ByteToCharFunction;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2CharCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2CharMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2CharOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.bytes.Byte2CharLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableByte2CharOrderedMap implements Byte2CharOrderedMap, Immutable {

    private static final Byte2CharOrderedMap EMPTY = new ImmutableByte2CharOrderedMap(new Byte2CharLinkedMap());

    private final Byte2CharOrderedMap delegate;

    private ImmutableByte2CharOrderedMap(Byte2CharOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Byte2CharOrderedMap of() {
        return EMPTY;
    }

    public static Byte2CharOrderedMap copyOf(Byte2CharMap source) {
        if (source instanceof ImmutableByte2CharOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableByte2CharOrderedMap(new Byte2CharLinkedMap(source));
    }

    public static Byte2CharOrderedMap wrap(Byte2CharOrderedMap target) {
        if (target instanceof ImmutableByte2CharOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByte2CharOrderedMap(target);
    }

    @Override
    public Byte2CharOrderedMap reversed() {
        return new ImmutableByte2CharOrderedMap(delegate.reversed());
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
