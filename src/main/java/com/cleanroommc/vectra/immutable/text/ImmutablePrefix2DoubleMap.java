/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.text;

import com.cleanroommc.vectra.api.function.ObjDoublePredicate;
import com.cleanroommc.vectra.api.function.ObjDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleMap;
import com.cleanroommc.vectra.api.text.Prefix2DoubleMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.text.Prefix2DoubleArrayMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ToDoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

public final class ImmutablePrefix2DoubleMap implements Prefix2DoubleMap, Immutable {

    private static final Prefix2DoubleMap EMPTY = new ImmutablePrefix2DoubleMap(new Prefix2DoubleArrayMap());

    private final Prefix2DoubleMap delegate;

    private ImmutablePrefix2DoubleMap(Prefix2DoubleMap delegate) {
        this.delegate = delegate;
    }

    public static Prefix2DoubleMap of() {
        return EMPTY;
    }

    public static Prefix2DoubleMap copyOf(Obj2DoubleMap<? extends String> source) {
        if (source instanceof ImmutablePrefix2DoubleMap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutablePrefix2DoubleMap(new Prefix2DoubleArrayMap(source));
    }

    public static Prefix2DoubleMap wrap(Prefix2DoubleMap target) {
        if (target instanceof ImmutablePrefix2DoubleMap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutablePrefix2DoubleMap(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(String key) {
        return delegate.get(key);
    }

    @Override
    public double getOrDefault(String key, double fallback) {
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
    public boolean containsValue(double value) {
        return delegate.containsValue(value);
    }

    @Override
    public double put(String key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double putIfAbsent(String key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2DoubleMap<? extends String> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(String key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAdd(String key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double updateAndGet(String key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndUpdate(String key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double incrementAndGet(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndIncrement(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double decrementAndGet(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndDecrement(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double accumulateAndGet(String key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAccumulate(String key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(String key, ToDoubleFunction<? super String> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfPresent(String key, ObjDoubleToDoubleFunction<? super String> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double merge(String key, double value, DoubleBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjDoubleConsumer<? super String> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjDoublePredicate<? super String> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjDoublePredicate<? super String> filter) {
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
    public Obj2DoubleCursor<String> cursor() {
        Obj2DoubleCursor<String> cursor = delegate.cursor();
        return new Obj2DoubleCursor<>() {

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
    public Map<String, Double> asMap() {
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
    public void forEachStartingWith(String prefix, ObjDoubleConsumer<? super String> action) {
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
