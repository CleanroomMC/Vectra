/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.bimap.floats.Float2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2FloatBiMap;
import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatPredicate;
import com.cleanroommc.vectra.api.function.ObjFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.ToFloatFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.objs.Obj2FloatHashBiMap;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloat2ObjBiMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.map.objs.Obj2FloatCustomHashMap;
import com.cleanroommc.vectra.map.refs.Ref2FloatHashMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

public final class ImmutableObj2FloatBiMap<K> implements Obj2FloatBiMap<K>, Immutable {

    private static final Obj2FloatBiMap<?> EMPTY = new ImmutableObj2FloatBiMap<>(new Obj2FloatHashBiMap<>());

    private final Obj2FloatBiMap<K> delegate;

    private ImmutableObj2FloatBiMap(Obj2FloatBiMap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2FloatBiMap<K> of() {
        return (Obj2FloatBiMap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2FloatBiMap<K> copyOf(Obj2FloatMap<K> source) {
        if (source instanceof ImmutableObj2FloatBiMap || source instanceof ImmutableKeyedObj2FloatBiMap) {
            return (Obj2FloatBiMap<K>) source;
        }
        if (Contracts.keySemantics(source) == KeySemantics.Identity.class) {
            return new ImmutableKeyedObj2FloatBiMap.ByIdentity<>(new Ref2FloatHashMap<>(source));
        }
        if (Contracts.keySemantics(source) instanceof HashStrategy<?> strategy) {
            Obj2FloatCustomHashMap<K> lookup = new Obj2FloatCustomHashMap<>(source.size(),
                    (HashStrategy<? super K>) strategy);
            lookup.putAll(source);
            return new ImmutableKeyedObj2FloatBiMap.ByStrategy<>(lookup);
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableObj2FloatBiMap<>(new Obj2FloatHashBiMap<>(source));
    }

    public static <K> Obj2FloatBiMap<K> wrap(Obj2FloatBiMap<K> target) {
        if (target instanceof ImmutableObj2FloatBiMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObj2FloatBiMap<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(K key) {
        return delegate.get(key);
    }

    @Override
    public float getOrDefault(K key, float fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(K key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(K key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(float value) {
        return delegate.containsValue(value);
    }

    @Override
    public float put(K key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float putIfAbsent(K key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2FloatMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(K key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAdd(K key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float updateAndGet(K key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndUpdate(K key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float incrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndIncrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float decrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndDecrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float accumulateAndGet(K key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAccumulate(K key, float x, FloatBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(K key, ToFloatFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfPresent(K key, ObjFloatToFloatFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float merge(K key, float value, FloatBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjFloatConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjFloatPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjFloatPredicate<? super K> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<K> keyStream() {
        return delegate.keyStream();
    }

    @Override
    public DoubleStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Obj2FloatCursor<K> cursor() {
        Obj2FloatCursor<K> cursor = delegate.cursor();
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
            public K key() {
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
    public Map<K, Float> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Float2ObjBiMap<K> inverse() {
        return ImmutableFloat2ObjBiMap.wrap(delegate.inverse());
    }

    @Override
    public float forcePut(K key, float value) {
        throw new UnsupportedOperationException();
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
