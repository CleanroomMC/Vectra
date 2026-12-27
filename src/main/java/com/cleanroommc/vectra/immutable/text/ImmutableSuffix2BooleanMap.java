/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.text;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjBooleanPredicate;
import com.cleanroommc.vectra.api.function.ObjBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.ToBooleanFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanMap;
import com.cleanroommc.vectra.api.text.Suffix2BooleanMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.text.Suffix2BooleanGramMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableSuffix2BooleanMap implements Suffix2BooleanMap, Immutable {

    private static final Suffix2BooleanMap EMPTY = new ImmutableSuffix2BooleanMap(new Suffix2BooleanGramMap());

    private final Suffix2BooleanMap delegate;

    private ImmutableSuffix2BooleanMap(Suffix2BooleanMap delegate) {
        this.delegate = delegate;
    }

    public static Suffix2BooleanMap of() {
        return EMPTY;
    }

    public static Suffix2BooleanMap copyOf(Obj2BooleanMap<? extends String> source) {
        if (source instanceof ImmutableSuffix2BooleanMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableSuffix2BooleanMap(new Suffix2BooleanGramMap(source));
    }

    public static Suffix2BooleanMap wrap(Suffix2BooleanMap target) {
        if (target instanceof ImmutableSuffix2BooleanMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableSuffix2BooleanMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(String key) {
        return delegate.get(key);
    }

    @Override
    public boolean getOrDefault(String key, boolean fallback) {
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
    public boolean containsValue(boolean value) {
        return delegate.containsValue(value);
    }

    @Override
    public boolean put(String key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean putIfAbsent(String key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2BooleanMap<? extends String> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean updateAndGet(String key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndUpdate(String key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean accumulateAndGet(String key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndAccumulate(String key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(String key, ToBooleanFunction<? super String> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfPresent(String key, ObjBooleanToBooleanFunction<? super String> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean merge(String key, boolean value, BooleanBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjBooleanConsumer<? super String> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjBooleanPredicate<? super String> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjBooleanPredicate<? super String> filter) {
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
    public Obj2BooleanCursor<String> cursor() {
        Obj2BooleanCursor<String> cursor = delegate.cursor();
        return new Obj2BooleanCursor<>() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<String, Boolean> asMap() {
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
    public void forEachContaining(String part, ObjBooleanConsumer<? super String> action) {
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
