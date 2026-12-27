/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.text;

import com.cleanroommc.vectra.api.function.ObjShortConsumer;
import com.cleanroommc.vectra.api.function.ObjShortPredicate;
import com.cleanroommc.vectra.api.function.ObjShortToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.function.ToShortFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2ShortCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ShortMap;
import com.cleanroommc.vectra.api.text.Prefix2ShortMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.text.Prefix2ShortArrayMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutablePrefix2ShortMap implements Prefix2ShortMap, Immutable {

    private static final Prefix2ShortMap EMPTY = new ImmutablePrefix2ShortMap(new Prefix2ShortArrayMap());

    private final Prefix2ShortMap delegate;

    private ImmutablePrefix2ShortMap(Prefix2ShortMap delegate) {
        this.delegate = delegate;
    }

    public static Prefix2ShortMap of() {
        return EMPTY;
    }

    public static Prefix2ShortMap copyOf(Obj2ShortMap<? extends String> source) {
        if (source instanceof ImmutablePrefix2ShortMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutablePrefix2ShortMap(new Prefix2ShortArrayMap(source));
    }

    public static Prefix2ShortMap wrap(Prefix2ShortMap target) {
        if (target instanceof ImmutablePrefix2ShortMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutablePrefix2ShortMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(String key) {
        return delegate.get(key);
    }

    @Override
    public short getOrDefault(String key, short fallback) {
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
    public boolean containsValue(short value) {
        return delegate.containsValue(value);
    }

    @Override
    public short put(String key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short putIfAbsent(String key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2ShortMap<? extends String> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(String key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAdd(String key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short updateAndGet(String key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndUpdate(String key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short incrementAndGet(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndIncrement(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short decrementAndGet(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndDecrement(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short accumulateAndGet(String key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAccumulate(String key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(String key, ToShortFunction<? super String> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfPresent(String key, ObjShortToShortFunction<? super String> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short merge(String key, short value, ShortBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjShortConsumer<? super String> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjShortPredicate<? super String> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjShortPredicate<? super String> filter) {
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
    public Obj2ShortCursor<String> cursor() {
        Obj2ShortCursor<String> cursor = delegate.cursor();
        return new Obj2ShortCursor<>() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<String, Short> asMap() {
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
    public void forEachStartingWith(String prefix, ObjShortConsumer<? super String> action) {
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
