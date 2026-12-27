/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.ShortByteConsumer;
import com.cleanroommc.vectra.api.function.ShortBytePredicate;
import com.cleanroommc.vectra.api.function.ShortByteToByteFunction;
import com.cleanroommc.vectra.api.function.ShortToByteFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2ByteCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2ByteMap;
import com.cleanroommc.vectra.api.map.shorts.Short2ByteOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.shorts.Short2ByteLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableShort2ByteOrderedMap implements Short2ByteOrderedMap, Immutable {

    private static final Short2ByteOrderedMap EMPTY = new ImmutableShort2ByteOrderedMap(new Short2ByteLinkedMap());

    private final Short2ByteOrderedMap delegate;

    private ImmutableShort2ByteOrderedMap(Short2ByteOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Short2ByteOrderedMap of() {
        return EMPTY;
    }

    public static Short2ByteOrderedMap copyOf(Short2ByteMap source) {
        if (source instanceof ImmutableShort2ByteOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableShort2ByteOrderedMap(new Short2ByteLinkedMap(source));
    }

    public static Short2ByteOrderedMap wrap(Short2ByteOrderedMap target) {
        if (target instanceof ImmutableShort2ByteOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShort2ByteOrderedMap(target);
    }

    @Override
    public Short2ByteOrderedMap reversed() {
        return new ImmutableShort2ByteOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(short key) {
        return delegate.get(key);
    }

    @Override
    public byte getOrDefault(short key, byte fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(short key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(short key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(byte value) {
        return delegate.containsValue(value);
    }

    @Override
    public byte put(short key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte putIfAbsent(short key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Short2ByteMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(short key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAdd(short key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte updateAndGet(short key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndUpdate(short key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte incrementAndGet(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndIncrement(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte decrementAndGet(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndDecrement(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte accumulateAndGet(short key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAccumulate(short key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(short key, ShortToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfPresent(short key, ShortByteToByteFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte merge(short key, byte value, ByteBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortBytePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortBytePredicate filter) {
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
    public Short2ByteCursor cursor() {
        Short2ByteCursor cursor = delegate.cursor();
        return new Short2ByteCursor() {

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
            public short key() {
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
    public Map<Short, Byte> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public short firstKey() {
        return delegate.firstKey();
    }

    @Override
    public short lastKey() {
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
