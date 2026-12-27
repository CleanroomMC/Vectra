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
import com.cleanroommc.vectra.api.text.Suffix2ShortMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.text.Suffix2ShortGramMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableSuffix2ShortMap implements Suffix2ShortMap, Immutable {

    private static final Suffix2ShortMap EMPTY = new ImmutableSuffix2ShortMap(new Suffix2ShortGramMap());

    private final Suffix2ShortMap delegate;

    private ImmutableSuffix2ShortMap(Suffix2ShortMap delegate) {
        this.delegate = delegate;
    }

    public static Suffix2ShortMap of() {
        return EMPTY;
    }

    public static Suffix2ShortMap copyOf(Obj2ShortMap<? extends String> source) {
        if (source instanceof ImmutableSuffix2ShortMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableSuffix2ShortMap(new Suffix2ShortGramMap(source));
    }

    public static Suffix2ShortMap wrap(Suffix2ShortMap target) {
        if (target instanceof ImmutableSuffix2ShortMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableSuffix2ShortMap(target);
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
    public boolean anyContains(String part) {
        return delegate.anyContains(part);
    }

    @Override
    public int countContaining(String part) {
        return delegate.countContaining(part);
    }

    @Override
    public void forEachContaining(String part, ObjShortConsumer<? super String> action) {
        delegate.forEachContaining(part, action);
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
