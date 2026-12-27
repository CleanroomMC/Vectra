/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteComparator;
import com.cleanroommc.vectra.api.function.ByteIntConsumer;
import com.cleanroommc.vectra.api.function.ByteIntPredicate;
import com.cleanroommc.vectra.api.function.ByteIntToIntFunction;
import com.cleanroommc.vectra.api.function.ByteToIntFunction;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.bytes.Byte2IntTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

public final class ImmutableByte2IntSortedMap implements Byte2IntSortedMap, Immutable {

    private final Byte2IntSortedMap delegate;

    private ImmutableByte2IntSortedMap(Byte2IntSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Byte2IntSortedMap of() {
        return new ImmutableByte2IntSortedMap(new Byte2IntTreeMap());
    }

    public static Byte2IntSortedMap copyOf(Byte2IntMap source) {
        if (source instanceof ImmutableByte2IntSortedMap immutable) {
            return immutable;
        }
        Byte2IntTreeMap copy = new Byte2IntTreeMap(source instanceof Byte2IntSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableByte2IntSortedMap(copy);
    }

    public static Byte2IntSortedMap wrap(Byte2IntSortedMap target) {
        if (target instanceof ImmutableByte2IntSortedMap) {
            return target;
        }
        return new ImmutableByte2IntSortedMap(target);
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
    public Byte2IntSortedMap reversed() {
        return new ImmutableByte2IntSortedMap(delegate.reversed());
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
