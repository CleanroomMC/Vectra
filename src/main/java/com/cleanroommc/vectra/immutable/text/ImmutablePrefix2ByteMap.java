/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.text;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjByteConsumer;
import com.cleanroommc.vectra.api.function.ObjBytePredicate;
import com.cleanroommc.vectra.api.function.ObjByteToByteFunction;
import com.cleanroommc.vectra.api.function.ToByteFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2ByteCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ByteMap;
import com.cleanroommc.vectra.api.text.Prefix2ByteMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.text.Prefix2ByteArrayMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutablePrefix2ByteMap implements Prefix2ByteMap, Immutable {

    private static final Prefix2ByteMap EMPTY = new ImmutablePrefix2ByteMap(new Prefix2ByteArrayMap());

    private final Prefix2ByteMap delegate;

    private ImmutablePrefix2ByteMap(Prefix2ByteMap delegate) {
        this.delegate = delegate;
    }

    public static Prefix2ByteMap of() {
        return EMPTY;
    }

    public static Prefix2ByteMap copyOf(Obj2ByteMap<? extends String> source) {
        if (source instanceof ImmutablePrefix2ByteMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutablePrefix2ByteMap(new Prefix2ByteArrayMap(source));
    }

    public static Prefix2ByteMap wrap(Prefix2ByteMap target) {
        if (target instanceof ImmutablePrefix2ByteMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutablePrefix2ByteMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(String key) {
        return delegate.get(key);
    }

    @Override
    public byte getOrDefault(String key, byte fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(String key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(String key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(byte value) {
        return delegate.containsValue(value);
    }

    @Override
    public byte put(String key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte putIfAbsent(String key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2ByteMap<? extends String> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(String key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAdd(String key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte updateAndGet(String key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndUpdate(String key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte incrementAndGet(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndIncrement(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte decrementAndGet(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndDecrement(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte accumulateAndGet(String key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAccumulate(String key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(String key, ToByteFunction<? super String> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfPresent(String key, ObjByteToByteFunction<? super String> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte merge(String key, byte value, ByteBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjByteConsumer<? super String> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjBytePredicate<? super String> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjBytePredicate<? super String> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<String> keyStream() {
        return delegate.keyStream();
    }

    @Override
    public IntStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Obj2ByteCursor<String> cursor() {
        Obj2ByteCursor<String> cursor = delegate.cursor();
        return new Obj2ByteCursor<>() {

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
            public String key() {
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
    public Map<String, Byte> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public boolean anyStartsWith(String prefix) {
        return delegate.anyStartsWith(prefix);
    }

    @Override
    public int countStartingWith(String prefix) {
        return delegate.countStartingWith(prefix);
    }

    @Override
    public void forEachStartingWith(String prefix, ObjByteConsumer<? super String> action) {
        delegate.forEachStartingWith(prefix, action);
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
