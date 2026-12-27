/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.DoubleByteConsumer;
import com.cleanroommc.vectra.api.function.DoubleBytePredicate;
import com.cleanroommc.vectra.api.function.DoubleByteToByteFunction;
import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.function.DoubleToByteFunction;
import com.cleanroommc.vectra.api.map.doubles.Double2ByteCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2ByteMap;
import com.cleanroommc.vectra.api.map.doubles.Double2ByteSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.doubles.Double2ByteTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableDouble2ByteSortedMap implements Double2ByteSortedMap, Immutable {

    private final Double2ByteSortedMap delegate;

    private ImmutableDouble2ByteSortedMap(Double2ByteSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Double2ByteSortedMap of() {
        return new ImmutableDouble2ByteSortedMap(new Double2ByteTreeMap());
    }

    public static Double2ByteSortedMap copyOf(Double2ByteMap source) {
        if (source instanceof ImmutableDouble2ByteSortedMap immutable) {
            return immutable;
        }
        Double2ByteTreeMap copy = new Double2ByteTreeMap(source instanceof Double2ByteSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableDouble2ByteSortedMap(copy);
    }

    public static Double2ByteSortedMap wrap(Double2ByteSortedMap target) {
        if (target instanceof ImmutableDouble2ByteSortedMap) {
            return target;
        }
        return new ImmutableDouble2ByteSortedMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(double key) {
        return delegate.get(key);
    }

    @Override
    public byte getOrDefault(double key, byte fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(double key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(double key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(byte value) {
        return delegate.containsValue(value);
    }

    @Override
    public byte put(double key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte putIfAbsent(double key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Double2ByteMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(double key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAdd(double key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte updateAndGet(double key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndUpdate(double key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte incrementAndGet(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndIncrement(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte decrementAndGet(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndDecrement(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte accumulateAndGet(double key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAccumulate(double key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(double key, DoubleToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfPresent(double key, DoubleByteToByteFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte merge(double key, byte value, ByteBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleBytePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleBytePredicate filter) {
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
    public Double2ByteCursor cursor() {
        Double2ByteCursor cursor = delegate.cursor();
        return new Double2ByteCursor() {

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
            public double key() {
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
    public Map<Double, Byte> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public double firstKey() {
        return delegate.firstKey();
    }

    @Override
    public double lastKey() {
        return delegate.lastKey();
    }

    @Override
    public double floorKey(double key, double fallback) {
        return delegate.floorKey(key, fallback);
    }

    @Override
    public double ceilingKey(double key, double fallback) {
        return delegate.ceilingKey(key, fallback);
    }

    @Override
    public double lowerKey(double key, double fallback) {
        return delegate.lowerKey(key, fallback);
    }

    @Override
    public double higherKey(double key, double fallback) {
        return delegate.higherKey(key, fallback);
    }

    @Override
    public DoubleComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public Double2ByteSortedMap reversed() {
        return new ImmutableDouble2ByteSortedMap(delegate.reversed());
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
