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
import com.cleanroommc.vectra.api.text.Prefix2BooleanMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.text.Prefix2BooleanArrayMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutablePrefix2BooleanMap implements Prefix2BooleanMap, Immutable {

    private static final Prefix2BooleanMap EMPTY = new ImmutablePrefix2BooleanMap(new Prefix2BooleanArrayMap());

    private final Prefix2BooleanMap delegate;

    private ImmutablePrefix2BooleanMap(Prefix2BooleanMap delegate) {
        this.delegate = delegate;
    }

    public static Prefix2BooleanMap of() {
        return EMPTY;
    }

    public static Prefix2BooleanMap copyOf(Obj2BooleanMap<? extends String> source) {
        if (source instanceof ImmutablePrefix2BooleanMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutablePrefix2BooleanMap(new Prefix2BooleanArrayMap(source));
    }

    public static Prefix2BooleanMap wrap(Prefix2BooleanMap target) {
        if (target instanceof ImmutablePrefix2BooleanMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutablePrefix2BooleanMap(target);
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
    public boolean anyStartsWith(String prefix) {
        return delegate.anyStartsWith(prefix);
    }

    @Override
    public int countStartingWith(String prefix) {
        return delegate.countStartingWith(prefix);
    }

    @Override
    public void forEachStartingWith(String prefix, ObjBooleanConsumer<? super String> action) {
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
