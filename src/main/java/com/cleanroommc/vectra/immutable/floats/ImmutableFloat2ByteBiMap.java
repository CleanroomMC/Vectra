/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.bimap.bytes.Byte2FloatBiMap;
import com.cleanroommc.vectra.api.bimap.floats.Float2ByteBiMap;
import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.FloatByteConsumer;
import com.cleanroommc.vectra.api.function.FloatBytePredicate;
import com.cleanroommc.vectra.api.function.FloatByteToByteFunction;
import com.cleanroommc.vectra.api.function.FloatToByteFunction;
import com.cleanroommc.vectra.api.map.floats.Float2ByteCursor;
import com.cleanroommc.vectra.api.map.floats.Float2ByteMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.floats.Float2ByteHashBiMap;
import com.cleanroommc.vectra.immutable.bytes.ImmutableByte2FloatBiMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableFloat2ByteBiMap implements Float2ByteBiMap, Immutable {

    private static final Float2ByteBiMap EMPTY = new ImmutableFloat2ByteBiMap(new Float2ByteHashBiMap());

    private final Float2ByteBiMap delegate;

    private ImmutableFloat2ByteBiMap(Float2ByteBiMap delegate) {
        this.delegate = delegate;
    }

    public static Float2ByteBiMap of() {
        return EMPTY;
    }

    public static Float2ByteBiMap copyOf(Float2ByteMap source) {
        if (source instanceof ImmutableFloat2ByteBiMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableFloat2ByteBiMap(new Float2ByteHashBiMap(source));
    }

    public static Float2ByteBiMap wrap(Float2ByteBiMap target) {
        if (target instanceof ImmutableFloat2ByteBiMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloat2ByteBiMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(float key) {
        return delegate.get(key);
    }

    @Override
    public byte getOrDefault(float key, byte fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(float key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(float key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(byte value) {
        return delegate.containsValue(value);
    }

    @Override
    public byte put(float key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte putIfAbsent(float key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Float2ByteMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(float key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAdd(float key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte updateAndGet(float key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndUpdate(float key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte incrementAndGet(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndIncrement(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte decrementAndGet(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndDecrement(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte accumulateAndGet(float key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAccumulate(float key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(float key, FloatToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfPresent(float key, FloatByteToByteFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte merge(float key, byte value, ByteBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatBytePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatBytePredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public IntStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Float2ByteCursor cursor() {
        Float2ByteCursor cursor = delegate.cursor();
        return new Float2ByteCursor() {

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
            public float key() {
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
    public Map<Float, Byte> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Byte2FloatBiMap inverse() {
        return ImmutableByte2FloatBiMap.wrap(delegate.inverse());
    }

    @Override
    public byte forcePut(float key, byte value) {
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
