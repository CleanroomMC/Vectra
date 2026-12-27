/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteByteConsumer;
import com.cleanroommc.vectra.api.function.ByteBytePredicate;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2ByteCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2ByteMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2ByteOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.bytes.Byte2ByteLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class ImmutableByte2ByteOrderedMap implements Byte2ByteOrderedMap, Immutable {

    private static final Byte2ByteOrderedMap EMPTY = new ImmutableByte2ByteOrderedMap(new Byte2ByteLinkedMap());

    private final Byte2ByteOrderedMap delegate;

    private ImmutableByte2ByteOrderedMap(Byte2ByteOrderedMap delegate) {
        this.delegate = delegate;
    }

    public static Byte2ByteOrderedMap of() {
        return EMPTY;
    }

    public static Byte2ByteOrderedMap copyOf(Byte2ByteMap source) {
        if (source instanceof ImmutableByte2ByteOrderedMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableByte2ByteOrderedMap(new Byte2ByteLinkedMap(source));
    }

    public static Byte2ByteOrderedMap wrap(Byte2ByteOrderedMap target) {
        if (target instanceof ImmutableByte2ByteOrderedMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByte2ByteOrderedMap(target);
    }

    @Override
    public Byte2ByteOrderedMap reversed() {
        return new ImmutableByte2ByteOrderedMap(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(byte key) {
        return delegate.get(key);
    }

    @Override
    public byte getOrDefault(byte key, byte fallback) {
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
    public boolean containsValue(byte value) {
        return delegate.containsValue(value);
    }

    @Override
    public byte put(byte key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte putIfAbsent(byte key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Byte2ByteMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(byte key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAdd(byte key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte updateAndGet(byte key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndUpdate(byte key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte incrementAndGet(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndIncrement(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte decrementAndGet(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndDecrement(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte accumulateAndGet(byte key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAccumulate(byte key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(byte key, ByteUnaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfPresent(byte key, ByteBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte merge(byte key, byte value, ByteBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteBytePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteBytePredicate filter) {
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
    public Byte2ByteCursor cursor() {
        Byte2ByteCursor cursor = delegate.cursor();
        return new Byte2ByteCursor() {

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
    public Map<Byte, Byte> asMap() {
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
