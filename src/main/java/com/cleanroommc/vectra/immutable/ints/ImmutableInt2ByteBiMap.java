/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.bimap.bytes.Byte2IntBiMap;
import com.cleanroommc.vectra.api.bimap.ints.Int2ByteBiMap;
import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.IntByteConsumer;
import com.cleanroommc.vectra.api.function.IntBytePredicate;
import com.cleanroommc.vectra.api.function.IntByteToByteFunction;
import com.cleanroommc.vectra.api.function.IntToByteFunction;
import com.cleanroommc.vectra.api.map.ints.Int2ByteCursor;
import com.cleanroommc.vectra.api.map.ints.Int2ByteMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.ints.Int2ByteHashBiMap;
import com.cleanroommc.vectra.immutable.bytes.ImmutableByte2IntBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableInt2ByteBiMap implements Int2ByteBiMap, Immutable {

    private static final Int2ByteBiMap EMPTY = new ImmutableInt2ByteBiMap(new Int2ByteHashBiMap());

    private final Int2ByteBiMap delegate;

    private ImmutableInt2ByteBiMap(Int2ByteBiMap delegate) {
        this.delegate = delegate;
    }

    public static Int2ByteBiMap of() {
        return EMPTY;
    }

    public static Int2ByteBiMap copyOf(Int2ByteMap source) {
        if (source instanceof ImmutableInt2ByteBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableInt2ByteBiMap(new Int2ByteHashBiMap(source));
    }

    public static Int2ByteBiMap wrap(Int2ByteBiMap target) {
        if (target instanceof ImmutableInt2ByteBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableInt2ByteBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(int key) {
        return delegate.get(key);
    }

    @Override
    public byte getOrDefault(int key, byte fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(int key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(int key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(byte value) {
        return delegate.containsValue(value);
    }

    @Override
    public byte put(int key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte putIfAbsent(int key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Int2ByteMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(int key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAdd(int key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte updateAndGet(int key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndUpdate(int key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte incrementAndGet(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndIncrement(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte decrementAndGet(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndDecrement(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte accumulateAndGet(int key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAccumulate(int key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(int key, IntToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfPresent(int key, IntByteToByteFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte merge(int key, byte value, ByteBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntBytePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntBytePredicate filter) {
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
    public Int2ByteCursor cursor() {
        Int2ByteCursor cursor = delegate.cursor();
        return new Int2ByteCursor() {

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
            public int key() {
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
    public Map<Integer, Byte> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Byte2IntBiMap inverse() {
        return ImmutableByte2IntBiMap.wrap(delegate.inverse());
    }

    @Override
    public byte forcePut(int key, byte value) {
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
