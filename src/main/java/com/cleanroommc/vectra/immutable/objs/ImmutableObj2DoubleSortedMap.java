/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjDoublePredicate;
import com.cleanroommc.vectra.api.function.ObjDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleMap;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleSortedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.objs.Obj2DoubleTreeMap;

import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ToDoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

public final class ImmutableObj2DoubleSortedMap<K> implements Obj2DoubleSortedMap<K>, Immutable {

    private final Obj2DoubleSortedMap<K> delegate;

    private ImmutableObj2DoubleSortedMap(Obj2DoubleSortedMap<K> delegate) {
        this.delegate = delegate;
    }

    public static <K> Obj2DoubleSortedMap<K> of() {
        return new ImmutableObj2DoubleSortedMap<>(new Obj2DoubleTreeMap<>());
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2DoubleSortedMap<K> copyOf(Obj2DoubleMap<K> source) {
        if (source instanceof ImmutableObj2DoubleSortedMap<?> immutable) {
            return (Obj2DoubleSortedMap<K>) immutable;
        }
        Obj2DoubleTreeMap<K> copy = new Obj2DoubleTreeMap<>(source instanceof Obj2DoubleSortedMap<K> ordered
                        ? ordered.comparator()
                        : null);
        copy.putAll(source);
        return new ImmutableObj2DoubleSortedMap<>(copy);
    }

    public static <K> Obj2DoubleSortedMap<K> wrap(Obj2DoubleSortedMap<K> target) {
        if (target instanceof ImmutableObj2DoubleSortedMap<?>) {
            return target;
        }
        return new ImmutableObj2DoubleSortedMap<>(target);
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
    public K firstKey() {
        return delegate.firstKey();
    }

    @Override
    public K lastKey() {
        return delegate.lastKey();
    }

    @Override
    public K floorKey(K key) {
        return delegate.floorKey(key);
    }

    @Override
    public K ceilingKey(K key) {
        return delegate.ceilingKey(key);
    }

    @Override
    public K lowerKey(K key) {
        return delegate.lowerKey(key);
    }

    @Override
    public K higherKey(K key) {
        return delegate.higherKey(key);
    }

    @Override
    public Comparator<? super K> comparator() {
        return delegate.comparator();
    }

    @Override
    public Obj2DoubleSortedMap<K> reversed() {
        return new ImmutableObj2DoubleSortedMap<>(delegate.reversed());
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
