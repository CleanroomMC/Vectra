/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteComparator;
import com.cleanroommc.vectra.api.function.ByteShortConsumer;
import com.cleanroommc.vectra.api.function.ByteShortPredicate;
import com.cleanroommc.vectra.api.function.ByteShortToShortFunction;
import com.cleanroommc.vectra.api.function.ByteToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2ShortCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2ShortMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2ShortSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.bytes.Byte2ShortTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableByte2ShortSortedMap implements Byte2ShortSortedMap, Immutable {

    private final Byte2ShortSortedMap delegate;

    private ImmutableByte2ShortSortedMap(Byte2ShortSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Byte2ShortSortedMap of() {
        return new ImmutableByte2ShortSortedMap(new Byte2ShortTreeMap());
    }

    public static Byte2ShortSortedMap copyOf(Byte2ShortMap source) {
        if (source instanceof ImmutableByte2ShortSortedMap immutable) {
            return immutable;
        }
        Byte2ShortTreeMap copy = new Byte2ShortTreeMap(source instanceof Byte2ShortSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableByte2ShortSortedMap(copy);
    }

    public static Byte2ShortSortedMap wrap(Byte2ShortSortedMap target) {
        if (target instanceof ImmutableByte2ShortSortedMap) {
            return target;
        }
        return new ImmutableByte2ShortSortedMap(target);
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
    public Byte2ShortSortedMap reversed() {
        return new ImmutableByte2ShortSortedMap(delegate.reversed());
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
