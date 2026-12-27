/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.text;

import com.cleanroommc.vectra.api.function.ObjIntPredicate;
import com.cleanroommc.vectra.api.function.ObjIntToIntFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2IntCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.api.text.Suffix2IntMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.text.Suffix2IntGramMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableSuffix2IntMap implements Suffix2IntMap, Immutable {

    private static final Suffix2IntMap EMPTY = new ImmutableSuffix2IntMap(new Suffix2IntGramMap());

    private final Suffix2IntMap delegate;

    private ImmutableSuffix2IntMap(Suffix2IntMap delegate) {
        this.delegate = delegate;
    }

    public static Suffix2IntMap of() {
        return EMPTY;
    }

    public static Suffix2IntMap copyOf(Obj2IntMap<? extends String> source) {
        if (source instanceof ImmutableSuffix2IntMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableSuffix2IntMap(new Suffix2IntGramMap(source));
    }

    public static Suffix2IntMap wrap(Suffix2IntMap target) {
        if (target instanceof ImmutableSuffix2IntMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableSuffix2IntMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(String key) {
        return delegate.get(key);
    }

    @Override
    public int getOrDefault(String key, int fallback) {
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
    public boolean containsValue(int value) {
        return delegate.containsValue(value);
    }

    @Override
    public int put(String key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int putIfAbsent(String key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2IntMap<? extends String> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(String key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAdd(String key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int updateAndGet(String key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndUpdate(String key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int incrementAndGet(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndIncrement(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int decrementAndGet(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndDecrement(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int accumulateAndGet(String key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAccumulate(String key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(String key, ToIntFunction<? super String> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfPresent(String key, ObjIntToIntFunction<? super String> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int merge(String key, int value, IntBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjIntConsumer<? super String> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjIntPredicate<? super String> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjIntPredicate<? super String> filter) {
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
    public Obj2IntCursor<String> cursor() {
        Obj2IntCursor<String> cursor = delegate.cursor();
        return new Obj2IntCursor<>() {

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
            public int value() {
                return cursor.value();
            }

            @Override
            public void value(int value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<String, Integer> asMap() {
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
    public void forEachContaining(String part, ObjIntConsumer<? super String> action) {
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
