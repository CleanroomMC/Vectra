/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.bimap.bytes.Byte2ShortBiMap;
import com.cleanroommc.vectra.api.bimap.shorts.Short2ByteBiMap;
import com.cleanroommc.vectra.api.function.ByteShortConsumer;
import com.cleanroommc.vectra.api.function.ByteShortPredicate;
import com.cleanroommc.vectra.api.function.ByteShortToShortFunction;
import com.cleanroommc.vectra.api.function.ByteToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2ShortCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2ShortMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.bytes.Byte2ShortHashBiMap;
import com.cleanroommc.vectra.immutable.shorts.ImmutableShort2ByteBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableByte2ShortBiMap implements Byte2ShortBiMap, Immutable {

    private static final Byte2ShortBiMap EMPTY = new ImmutableByte2ShortBiMap(new Byte2ShortHashBiMap());

    private final Byte2ShortBiMap delegate;

    private ImmutableByte2ShortBiMap(Byte2ShortBiMap delegate) {
        this.delegate = delegate;
    }

    public static Byte2ShortBiMap of() {
        return EMPTY;
    }

    public static Byte2ShortBiMap copyOf(Byte2ShortMap source) {
        if (source instanceof ImmutableByte2ShortBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableByte2ShortBiMap(new Byte2ShortHashBiMap(source));
    }

    public static Byte2ShortBiMap wrap(Byte2ShortBiMap target) {
        if (target instanceof ImmutableByte2ShortBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByte2ShortBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(byte key) {
        return delegate.get(key);
    }

    @Override
    public short getOrDefault(byte key, short fallback) {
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
    public boolean containsValue(short value) {
        return delegate.containsValue(value);
    }

    @Override
    public short put(byte key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short putIfAbsent(byte key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Byte2ShortMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(byte key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAdd(byte key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short updateAndGet(byte key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndUpdate(byte key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short incrementAndGet(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndIncrement(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short decrementAndGet(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndDecrement(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short accumulateAndGet(byte key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAccumulate(byte key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(byte key, ByteToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfPresent(byte key, ByteShortToShortFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short merge(byte key, short value, ShortBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteShortPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteShortPredicate filter) {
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
    public Byte2ShortCursor cursor() {
        Byte2ShortCursor cursor = delegate.cursor();
        return new Byte2ShortCursor() {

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
    public Map<Byte, Short> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Short2ByteBiMap inverse() {
        return ImmutableShort2ByteBiMap.wrap(delegate.inverse());
    }

    @Override
    public short forcePut(byte key, short value) {
        throw new UnsupportedOperationException();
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
