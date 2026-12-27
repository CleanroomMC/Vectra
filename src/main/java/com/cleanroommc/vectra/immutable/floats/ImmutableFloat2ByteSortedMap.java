/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.FloatByteConsumer;
import com.cleanroommc.vectra.api.function.FloatBytePredicate;
import com.cleanroommc.vectra.api.function.FloatByteToByteFunction;
import com.cleanroommc.vectra.api.function.FloatComparator;
import com.cleanroommc.vectra.api.function.FloatToByteFunction;
import com.cleanroommc.vectra.api.map.floats.Float2ByteCursor;
import com.cleanroommc.vectra.api.map.floats.Float2ByteMap;
import com.cleanroommc.vectra.api.map.floats.Float2ByteSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.floats.Float2ByteTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableFloat2ByteSortedMap implements Float2ByteSortedMap, Immutable {

    private final Float2ByteSortedMap delegate;

    private ImmutableFloat2ByteSortedMap(Float2ByteSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Float2ByteSortedMap of() {
        return new ImmutableFloat2ByteSortedMap(new Float2ByteTreeMap());
    }

    public static Float2ByteSortedMap copyOf(Float2ByteMap source) {
        if (source instanceof ImmutableFloat2ByteSortedMap immutable) {
            return immutable;
        }
        Float2ByteTreeMap copy = new Float2ByteTreeMap(source instanceof Float2ByteSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableFloat2ByteSortedMap(copy);
    }

    public static Float2ByteSortedMap wrap(Float2ByteSortedMap target) {
        if (target instanceof ImmutableFloat2ByteSortedMap) {
            return target;
        }
        return new ImmutableFloat2ByteSortedMap(target);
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
    public float firstKey() {
        return delegate.firstKey();
    }

    @Override
    public float lastKey() {
        return delegate.lastKey();
    }

    @Override
    public float floorKey(float key, float fallback) {
        return delegate.floorKey(key, fallback);
    }

    @Override
    public float ceilingKey(float key, float fallback) {
        return delegate.ceilingKey(key, fallback);
    }

    @Override
    public float lowerKey(float key, float fallback) {
        return delegate.lowerKey(key, fallback);
    }

    @Override
    public float higherKey(float key, float fallback) {
        return delegate.higherKey(key, fallback);
    }

    @Override
    public FloatComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public Float2ByteSortedMap reversed() {
        return new ImmutableFloat2ByteSortedMap(delegate.reversed());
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
