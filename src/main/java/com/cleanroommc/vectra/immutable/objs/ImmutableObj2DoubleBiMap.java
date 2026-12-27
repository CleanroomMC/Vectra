/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.bimap.doubles.Double2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2DoubleBiMap;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjDoublePredicate;
import com.cleanroommc.vectra.api.function.ObjDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.objs.Obj2DoubleHashBiMap;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDouble2ObjBiMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.map.objs.Obj2DoubleCustomHashMap;
import com.cleanroommc.vectra.map.refs.Ref2DoubleHashMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ToDoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

public final class ImmutableObj2DoubleBiMap<K> implements Obj2DoubleBiMap<K>, Immutable {

    private static final Obj2DoubleBiMap<?> EMPTY = new ImmutableObj2DoubleBiMap<>(new Obj2DoubleHashBiMap<>());

    private final Obj2DoubleBiMap<K> delegate;

    private ImmutableObj2DoubleBiMap(Obj2DoubleBiMap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2DoubleBiMap<K> of() {
        return (Obj2DoubleBiMap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2DoubleBiMap<K> copyOf(Obj2DoubleMap<K> source) {
        if (source instanceof ImmutableObj2DoubleBiMap || source instanceof ImmutableKeyedObj2DoubleBiMap) {
            return (Obj2DoubleBiMap<K>) source;
        }
        if (Contracts.keySemantics(source) == KeySemantics.Identity.class) {
            return new ImmutableKeyedObj2DoubleBiMap.ByIdentity<>(new Ref2DoubleHashMap<>(source));
        }
        if (Contracts.keySemantics(source) instanceof HashStrategy<?> strategy) {
            Obj2DoubleCustomHashMap<K> lookup = new Obj2DoubleCustomHashMap<>(source.size(),
                    (HashStrategy<? super K>) strategy);
            lookup.putAll(source);
            return new ImmutableKeyedObj2DoubleBiMap.ByStrategy<>(lookup);
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableObj2DoubleBiMap<>(new Obj2DoubleHashBiMap<>(source));
    }

    public static <K> Obj2DoubleBiMap<K> wrap(Obj2DoubleBiMap<K> target) {
        if (target instanceof ImmutableObj2DoubleBiMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObj2DoubleBiMap<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(K key) {
        return delegate.get(key);
    }

    @Override
    public double getOrDefault(K key, double fallback) {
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
    public boolean containsValue(double value) {
        return delegate.containsValue(value);
    }

    @Override
    public double put(K key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double putIfAbsent(K key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2DoubleMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(K key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAdd(K key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double updateAndGet(K key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndUpdate(K key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double incrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndIncrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double decrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndDecrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double accumulateAndGet(K key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAccumulate(K key, double x, DoubleBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(K key, ToDoubleFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfPresent(K key, ObjDoubleToDoubleFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double merge(K key, double value, DoubleBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjDoubleConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjDoublePredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjDoublePredicate<? super K> filter) {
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
    public Obj2DoubleCursor<K> cursor() {
        Obj2DoubleCursor<K> cursor = delegate.cursor();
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
            public K key() {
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
    public Map<K, Double> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Double2ObjBiMap<K> inverse() {
        return ImmutableDouble2ObjBiMap.wrap(delegate.inverse());
    }

    @Override
    public double forcePut(K key, double value) {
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
