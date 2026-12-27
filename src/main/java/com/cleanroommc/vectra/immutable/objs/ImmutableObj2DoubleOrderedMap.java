/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjDoublePredicate;
import com.cleanroommc.vectra.api.function.ObjDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleMap;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleOrderedMap;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.map.objs.Obj2DoubleCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2DoubleLinkedMap;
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

public final class ImmutableObj2DoubleOrderedMap<K> implements Obj2DoubleOrderedMap<K>, Immutable {

    private static final Obj2DoubleOrderedMap<?> EMPTY = new ImmutableObj2DoubleOrderedMap<>(new Obj2DoubleLinkedMap<>());

    private final Obj2DoubleOrderedMap<K> delegate;

    private ImmutableObj2DoubleOrderedMap(Obj2DoubleOrderedMap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2DoubleOrderedMap<K> of() {
        return (Obj2DoubleOrderedMap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2DoubleOrderedMap<K> copyOf(Obj2DoubleMap<K> source) {
        if (source instanceof ImmutableObj2DoubleOrderedMap || source instanceof ImmutableKeyedObj2DoubleOrderedMap) {
            return (Obj2DoubleOrderedMap<K>) source;
        }
        if (Contracts.keySemantics(source) == KeySemantics.Identity.class) {
            if (source instanceof Concurrent) {
                Ref2DoubleHashMap<K> lookup = new Ref2DoubleHashMap<>(source.size());
                ObjList<K> order = ObjList.create(source.size());
                var cursor = source.cursor();
                while (cursor.hasNext()) {
                    cursor.next();
                    lookup.put(cursor.key(), cursor.value());
                    order.add(cursor.key());
                }
                return new ImmutableKeyedObj2DoubleOrderedMap.ByIdentity<>(lookup, order.toArray());
            }
            return new ImmutableKeyedObj2DoubleOrderedMap.ByIdentity<>(new Ref2DoubleHashMap<>(source),
                    source.keyStream().toArray());
        }
        if (Contracts.keySemantics(source) instanceof HashStrategy<?> strategy) {
            Obj2DoubleCustomHashMap<K> lookup = new Obj2DoubleCustomHashMap<>(source.size(),
                    (HashStrategy<? super K>) strategy);
            lookup.putAll(source);
            return new ImmutableKeyedObj2DoubleOrderedMap.ByStrategy<>(lookup, source.keyStream().toArray());
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableObj2DoubleOrderedMap<>(new Obj2DoubleLinkedMap<>(source));
    }

    public static <K> Obj2DoubleOrderedMap<K> wrap(Obj2DoubleOrderedMap<K> target) {
        if (target instanceof ImmutableObj2DoubleOrderedMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObj2DoubleOrderedMap<>(target);
    }

    @Override
    public Obj2DoubleOrderedMap<K> reversed() {
        return new ImmutableObj2DoubleOrderedMap<>(delegate.reversed());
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
