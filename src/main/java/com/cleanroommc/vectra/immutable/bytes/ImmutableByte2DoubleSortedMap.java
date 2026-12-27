/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteComparator;
import com.cleanroommc.vectra.api.function.ByteDoubleConsumer;
import com.cleanroommc.vectra.api.function.ByteDoublePredicate;
import com.cleanroommc.vectra.api.function.ByteDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.function.ByteToDoubleFunction;
import com.cleanroommc.vectra.api.map.bytes.Byte2DoubleCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2DoubleMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2DoubleSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.bytes.Byte2DoubleTreeMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public final class ImmutableByte2DoubleSortedMap implements Byte2DoubleSortedMap, Immutable {

    private final Byte2DoubleSortedMap delegate;

    private ImmutableByte2DoubleSortedMap(Byte2DoubleSortedMap delegate) {
        this.delegate = delegate;
    }

    public static Byte2DoubleSortedMap of() {
        return new ImmutableByte2DoubleSortedMap(new Byte2DoubleTreeMap());
    }

    public static Byte2DoubleSortedMap copyOf(Byte2DoubleMap source) {
        if (source instanceof ImmutableByte2DoubleSortedMap immutable) {
            return immutable;
        }
        Byte2DoubleTreeMap copy = new Byte2DoubleTreeMap(source instanceof Byte2DoubleSortedMap ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableByte2DoubleSortedMap(copy);
    }

    public static Byte2DoubleSortedMap wrap(Byte2DoubleSortedMap target) {
        if (target instanceof ImmutableByte2DoubleSortedMap) {
            return target;
        }
        return new ImmutableByte2DoubleSortedMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(byte key) {
        return delegate.get(key);
    }

    @Override
    public double getOrDefault(byte key, double fallback) {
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
    public boolean containsValue(double value) {
        return delegate.containsValue(value);
    }

    @Override
    public double put(byte key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double putIfAbsent(byte key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Byte2DoubleMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(byte key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAdd(byte key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double updateAndGet(byte key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndUpdate(byte key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double incrementAndGet(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndIncrement(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double decrementAndGet(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndDecrement(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double accumulateAndGet(byte key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAccumulate(byte key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(byte key, ByteToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfPresent(byte key, ByteDoubleToDoubleFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double merge(byte key, double value, DoubleBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteDoublePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteDoublePredicate filter) {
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
    public Byte2DoubleCursor cursor() {
        Byte2DoubleCursor cursor = delegate.cursor();
        return new Byte2DoubleCursor() {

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
            public double value() {
                return cursor.value();
            }

            @Override
            public void value(double value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Byte, Double> asMap() {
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
    public Byte2DoubleSortedMap reversed() {
        return new ImmutableByte2DoubleSortedMap(delegate.reversed());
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
