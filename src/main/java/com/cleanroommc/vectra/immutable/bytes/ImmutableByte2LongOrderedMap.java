/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteLongConsumer;
import com.cleanroommc.vectra.api.function.ByteLongPredicate;
import com.cleanroommc.vectra.api.function.ByteLongToLongFunction;
import com.cleanroommc.vectra.api.function.ByteToLongFunction;
import com.cleanroommc.vectra.api.map.bytes.Byte2LongCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2LongMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2LongOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.bytes.Byte2LongLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class ImmutableByte2LongOrderedMap implements Byte2LongOrderedMap, Immutable {

    private static final Byte2LongOrderedMap EMPTY = new ImmutableByte2LongOrderedMap(new Byte2LongLinkedMap());

    private final Byte2LongOrderedMap delegate;

    private ImmutableByte2LongOrderedMap(Byte2LongOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Byte2LongOrderedMap of() {
        return EMPTY;
    }

    public static Byte2LongOrderedMap copyOf(Byte2LongMap source) {
        if (source instanceof ImmutableByte2LongOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableByte2LongOrderedMap(new Byte2LongLinkedMap(source));
    }

    public static Byte2LongOrderedMap wrap(Byte2LongOrderedMap target) {
        if (target instanceof ImmutableByte2LongOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByte2LongOrderedMap(target);
    }

    @Override
    public Byte2LongOrderedMap reversed() {
        return new ImmutableByte2LongOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(byte key) {
        return delegate.get(key);
    }

    @Override
    public long getOrDefault(byte key, long fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalLong getOptional(byte key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(byte key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(long value) {
        return delegate.containsValue(value);
    }

    @Override
    public long put(byte key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long putIfAbsent(byte key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Byte2LongMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(byte key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAdd(byte key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long updateAndGet(byte key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndUpdate(byte key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long incrementAndGet(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndIncrement(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long decrementAndGet(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndDecrement(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long accumulateAndGet(byte key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAccumulate(byte key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(byte key, ByteToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfPresent(byte key, ByteLongToLongFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long merge(byte key, long value, LongBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteLongPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteLongPredicate filter) {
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
    public Byte2LongCursor cursor() {
        Byte2LongCursor cursor = delegate.cursor();
        return new Byte2LongCursor() {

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
    public Map<Byte, Long> asMap() {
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
