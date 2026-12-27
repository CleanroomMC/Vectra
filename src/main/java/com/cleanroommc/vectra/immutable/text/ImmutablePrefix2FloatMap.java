/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.text;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatPredicate;
import com.cleanroommc.vectra.api.function.ObjFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.ToFloatFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatMap;
import com.cleanroommc.vectra.api.text.Prefix2FloatMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.text.Prefix2FloatArrayMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

public final class ImmutablePrefix2FloatMap implements Prefix2FloatMap, Immutable {

    private static final Prefix2FloatMap EMPTY = new ImmutablePrefix2FloatMap(new Prefix2FloatArrayMap());

    private final Prefix2FloatMap delegate;

    private ImmutablePrefix2FloatMap(Prefix2FloatMap delegate) {
        this.delegate = delegate;
    }

    public static Prefix2FloatMap of() {
        return EMPTY;
    }

    public static Prefix2FloatMap copyOf(Obj2FloatMap<? extends String> source) {
        if (source instanceof ImmutablePrefix2FloatMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutablePrefix2FloatMap(new Prefix2FloatArrayMap(source));
    }

    public static Prefix2FloatMap wrap(Prefix2FloatMap target) {
        if (target instanceof ImmutablePrefix2FloatMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutablePrefix2FloatMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(String key) {
        return delegate.get(key);
    }

    @Override
    public float getOrDefault(String key, float fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(String key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(String key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(float value) {
        return delegate.containsValue(value);
    }

    @Override
    public float put(String key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float putIfAbsent(String key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2FloatMap<? extends String> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(String key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAdd(String key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float updateAndGet(String key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndUpdate(String key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float incrementAndGet(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndIncrement(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float decrementAndGet(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndDecrement(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float accumulateAndGet(String key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAccumulate(String key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(String key, ToFloatFunction<? super String> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfPresent(String key, ObjFloatToFloatFunction<? super String> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float merge(String key, float value, FloatBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjFloatConsumer<? super String> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjFloatPredicate<? super String> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjFloatPredicate<? super String> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<String> keyStream() {
        return delegate.keyStream();
    }

    @Override
    public DoubleStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Obj2FloatCursor<String> cursor() {
        Obj2FloatCursor<String> cursor = delegate.cursor();
        return new Obj2FloatCursor<>() {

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
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<String, Float> asMap() {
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
    public void forEachStartingWith(String prefix, ObjFloatConsumer<? super String> action) {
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
