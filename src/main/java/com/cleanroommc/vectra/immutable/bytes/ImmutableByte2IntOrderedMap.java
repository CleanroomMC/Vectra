/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteIntConsumer;
import com.cleanroommc.vectra.api.function.ByteIntPredicate;
import com.cleanroommc.vectra.api.function.ByteIntToIntFunction;
import com.cleanroommc.vectra.api.function.ByteToIntFunction;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.bytes.Byte2IntLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

public final class ImmutableByte2IntOrderedMap implements Byte2IntOrderedMap, Immutable {

    private static final Byte2IntOrderedMap EMPTY = new ImmutableByte2IntOrderedMap(new Byte2IntLinkedMap());

    private final Byte2IntOrderedMap delegate;

    private ImmutableByte2IntOrderedMap(Byte2IntOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Byte2IntOrderedMap of() {
        return EMPTY;
    }

    public static Byte2IntOrderedMap copyOf(Byte2IntMap source) {
        if (source instanceof ImmutableByte2IntOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableByte2IntOrderedMap(new Byte2IntLinkedMap(source));
    }

    public static Byte2IntOrderedMap wrap(Byte2IntOrderedMap target) {
        if (target instanceof ImmutableByte2IntOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByte2IntOrderedMap(target);
    }

    @Override
    public Byte2IntOrderedMap reversed() {
        return new ImmutableByte2IntOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(byte key) {
        return delegate.get(key);
    }

    @Override
    public int getOrDefault(byte key, int fallback) {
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
    public boolean containsValue(int value) {
        return delegate.containsValue(value);
    }

    @Override
    public int put(byte key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int putIfAbsent(byte key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Byte2IntMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(byte key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAdd(byte key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int updateAndGet(byte key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndUpdate(byte key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int incrementAndGet(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndIncrement(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int decrementAndGet(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndDecrement(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int accumulateAndGet(byte key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAccumulate(byte key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(byte key, ByteToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfPresent(byte key, ByteIntToIntFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int merge(byte key, int value, IntBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteIntPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteIntPredicate filter) {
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
    public Byte2IntCursor cursor() {
        Byte2IntCursor cursor = delegate.cursor();
        return new Byte2IntCursor() {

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
    public Map<Byte, Integer> asMap() {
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
