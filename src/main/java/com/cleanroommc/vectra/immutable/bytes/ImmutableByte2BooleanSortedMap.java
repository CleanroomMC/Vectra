/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.ByteBooleanConsumer;
import com.cleanroommc.vectra.api.function.ByteBooleanPredicate;
import com.cleanroommc.vectra.api.function.ByteBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.ByteComparator;
import com.cleanroommc.vectra.api.function.ByteToBooleanFunction;
import com.cleanroommc.vectra.api.map.bytes.Byte2BooleanCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2BooleanMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2BooleanSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.bytes.Byte2BooleanTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableByte2BooleanSortedMap implements Byte2BooleanSortedMap, Immutable {

    private final Byte2BooleanSortedMap delegate;

    private ImmutableByte2BooleanSortedMap(Byte2BooleanSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Byte2BooleanSortedMap of() {
        return new ImmutableByte2BooleanSortedMap(new Byte2BooleanTreeMap());
    }

    public static Byte2BooleanSortedMap copyOf(Byte2BooleanMap source) {
        if (source instanceof ImmutableByte2BooleanSortedMap immutable) {
            return immutable;
        }
        Byte2BooleanTreeMap copy = new Byte2BooleanTreeMap(source instanceof Byte2BooleanSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableByte2BooleanSortedMap(copy);
    }

    public static Byte2BooleanSortedMap wrap(Byte2BooleanSortedMap target) {
        if (target instanceof ImmutableByte2BooleanSortedMap) {
            return target;
        }
        return new ImmutableByte2BooleanSortedMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(byte key) {
        return delegate.get(key);
    }

    @Override
    public boolean getOrDefault(byte key, boolean fallback) {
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
    public boolean containsValue(boolean value) {
        return delegate.containsValue(value);
    }

    @Override
    public boolean put(byte key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean putIfAbsent(byte key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Byte2BooleanMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean updateAndGet(byte key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndUpdate(byte key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean accumulateAndGet(byte key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndAccumulate(byte key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(byte key, ByteToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfPresent(byte key, ByteBooleanToBooleanFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean merge(byte key, boolean value, BooleanBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteBooleanPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteBooleanPredicate filter) {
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
    public Byte2BooleanCursor cursor() {
        Byte2BooleanCursor cursor = delegate.cursor();
        return new Byte2BooleanCursor() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Byte, Boolean> asMap() {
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
    public Byte2BooleanSortedMap reversed() {
        return new ImmutableByte2BooleanSortedMap(delegate.reversed());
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
