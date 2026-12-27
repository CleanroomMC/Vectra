/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatPredicate;
import com.cleanroommc.vectra.api.function.ObjFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.ToFloatFunction;
import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatMap;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatOrderedMap;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.map.objs.Obj2FloatCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2FloatLinkedMap;
import com.cleanroommc.vectra.map.refs.Ref2FloatHashMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

public final class ImmutableObj2FloatOrderedMap<K> implements Obj2FloatOrderedMap<K>, Immutable {

    private static final Obj2FloatOrderedMap<?> EMPTY = new ImmutableObj2FloatOrderedMap<>(new Obj2FloatLinkedMap<>());

    private final Obj2FloatOrderedMap<K> delegate;

    private ImmutableObj2FloatOrderedMap(Obj2FloatOrderedMap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2FloatOrderedMap<K> of() {
        return (Obj2FloatOrderedMap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2FloatOrderedMap<K> copyOf(Obj2FloatMap<K> source) {
        if (source instanceof ImmutableObj2FloatOrderedMap || source instanceof ImmutableKeyedObj2FloatOrderedMap) {
            return (Obj2FloatOrderedMap<K>) source;
        }
        if (Contracts.keySemantics(source) == KeySemantics.Identity.class) {
            if (source instanceof Concurrent) {
                Ref2FloatHashMap<K> lookup = new Ref2FloatHashMap<>(source.size());
                ObjList<K> order = ObjList.create(source.size());
                var cursor = source.cursor();
                while (cursor.hasNext()) {
                    cursor.next();
                    lookup.put(cursor.key(), cursor.value());
                    order.add(cursor.key());
                }
                return new ImmutableKeyedObj2FloatOrderedMap.ByIdentity<>(lookup, order.toArray());
            }
            return new ImmutableKeyedObj2FloatOrderedMap.ByIdentity<>(new Ref2FloatHashMap<>(source),
                    source.keyStream().toArray());
        }
        if (Contracts.keySemantics(source) instanceof HashStrategy<?> strategy) {
            Obj2FloatCustomHashMap<K> lookup = new Obj2FloatCustomHashMap<>(source.size(),
                    (HashStrategy<? super K>) strategy);
            lookup.putAll(source);
            return new ImmutableKeyedObj2FloatOrderedMap.ByStrategy<>(lookup, source.keyStream().toArray());
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableObj2FloatOrderedMap<>(new Obj2FloatLinkedMap<>(source));
    }

    public static <K> Obj2FloatOrderedMap<K> wrap(Obj2FloatOrderedMap<K> target) {
        if (target instanceof ImmutableObj2FloatOrderedMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObj2FloatOrderedMap<>(target);
    }

    @Override
    public Obj2FloatOrderedMap<K> reversed() {
        return new ImmutableObj2FloatOrderedMap<>(delegate.reversed());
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
