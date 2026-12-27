/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteFloatConsumer;
import com.cleanroommc.vectra.api.function.ByteFloatPredicate;
import com.cleanroommc.vectra.api.function.ByteFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.ByteToFloatFunction;
import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2FloatCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2FloatMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2FloatOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.bytes.Byte2FloatLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableByte2FloatOrderedMap implements Byte2FloatOrderedMap, Immutable {

    private static final Byte2FloatOrderedMap EMPTY = new ImmutableByte2FloatOrderedMap(new Byte2FloatLinkedMap());

    private final Byte2FloatOrderedMap delegate;

    private ImmutableByte2FloatOrderedMap(Byte2FloatOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Byte2FloatOrderedMap of() {
        return EMPTY;
    }

    public static Byte2FloatOrderedMap copyOf(Byte2FloatMap source) {
        if (source instanceof ImmutableByte2FloatOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableByte2FloatOrderedMap(new Byte2FloatLinkedMap(source));
    }

    public static Byte2FloatOrderedMap wrap(Byte2FloatOrderedMap target) {
        if (target instanceof ImmutableByte2FloatOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByte2FloatOrderedMap(target);
    }

    @Override
    public Byte2FloatOrderedMap reversed() {
        return new ImmutableByte2FloatOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(byte key) {
        return delegate.get(key);
    }

    @Override
    public float getOrDefault(byte key, float fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(byte key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(byte key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(float value) {
        return delegate.containsValue(value);
    }

    @Override
    public float put(byte key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float putIfAbsent(byte key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Byte2FloatMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(byte key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAdd(byte key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float updateAndGet(byte key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndUpdate(byte key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float incrementAndGet(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndIncrement(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float decrementAndGet(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndDecrement(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float accumulateAndGet(byte key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAccumulate(byte key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(byte key, ByteToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfPresent(byte key, ByteFloatToFloatFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float merge(byte key, float value, FloatBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteFloatPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteFloatPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public DoubleStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Byte2FloatCursor cursor() {
        Byte2FloatCursor cursor = delegate.cursor();
        return new Byte2FloatCursor() {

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
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Byte, Float> asMap() {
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
