/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.bimap.bytes.Byte2LongBiMap;
import com.cleanroommc.vectra.api.bimap.longs.Long2ByteBiMap;
import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.LongByteConsumer;
import com.cleanroommc.vectra.api.function.LongBytePredicate;
import com.cleanroommc.vectra.api.function.LongByteToByteFunction;
import com.cleanroommc.vectra.api.function.LongToByteFunction;
import com.cleanroommc.vectra.api.map.longs.Long2ByteCursor;
import com.cleanroommc.vectra.api.map.longs.Long2ByteMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.longs.Long2ByteHashBiMap;
import com.cleanroommc.vectra.immutable.bytes.ImmutableByte2LongBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class ImmutableLong2ByteBiMap implements Long2ByteBiMap, Immutable {

    private static final Long2ByteBiMap EMPTY = new ImmutableLong2ByteBiMap(new Long2ByteHashBiMap());

    private final Long2ByteBiMap delegate;

    private ImmutableLong2ByteBiMap(Long2ByteBiMap delegate) {
        this.delegate = delegate;
    }

    public static Long2ByteBiMap of() {
        return EMPTY;
    }

    public static Long2ByteBiMap copyOf(Long2ByteMap source) {
        if (source instanceof ImmutableLong2ByteBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableLong2ByteBiMap(new Long2ByteHashBiMap(source));
    }

    public static Long2ByteBiMap wrap(Long2ByteBiMap target) {
        if (target instanceof ImmutableLong2ByteBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLong2ByteBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(long key) {
        return delegate.get(key);
    }

    @Override
    public byte getOrDefault(long key, byte fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(long key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(long key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(byte value) {
        return delegate.containsValue(value);
    }

    @Override
    public byte put(long key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte putIfAbsent(long key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Long2ByteMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(long key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAdd(long key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte updateAndGet(long key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndUpdate(long key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte incrementAndGet(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndIncrement(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte decrementAndGet(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndDecrement(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte accumulateAndGet(long key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAccumulate(long key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(long key, LongToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfPresent(long key, LongByteToByteFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte merge(long key, byte value, ByteBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongBytePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongBytePredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public LongStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public IntStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Long2ByteCursor cursor() {
        Long2ByteCursor cursor = delegate.cursor();
        return new Long2ByteCursor() {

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
            public long key() {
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
    public Map<Long, Byte> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Byte2LongBiMap inverse() {
        return ImmutableByte2LongBiMap.wrap(delegate.inverse());
    }

    @Override
    public byte forcePut(long key, byte value) {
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
