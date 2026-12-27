/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.bimap.ints.Int2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2IntBiMap;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjIntPredicate;
import com.cleanroommc.vectra.api.function.ObjIntToIntFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2IntCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.objs.Obj2IntHashBiMap;
import com.cleanroommc.vectra.immutable.ints.ImmutableInt2ObjBiMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.map.objs.Obj2IntCustomHashMap;
import com.cleanroommc.vectra.map.refs.Ref2IntHashMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableObj2IntBiMap<K> implements Obj2IntBiMap<K>, Immutable {

    private static final Obj2IntBiMap<?> EMPTY = new ImmutableObj2IntBiMap<>(new Obj2IntHashBiMap<>());

    private final Obj2IntBiMap<K> delegate;

    private ImmutableObj2IntBiMap(Obj2IntBiMap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2IntBiMap<K> of() {
        return (Obj2IntBiMap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2IntBiMap<K> copyOf(Obj2IntMap<K> source) {
        if (source instanceof ImmutableObj2IntBiMap || source instanceof ImmutableKeyedObj2IntBiMap) {
            return (Obj2IntBiMap<K>) source;
        }
        if (Contracts.keySemantics(source) == KeySemantics.Identity.class) {
            return new ImmutableKeyedObj2IntBiMap.ByIdentity<>(new Ref2IntHashMap<>(source));
        }
        if (Contracts.keySemantics(source) instanceof HashStrategy<?> strategy) {
            Obj2IntCustomHashMap<K> lookup = new Obj2IntCustomHashMap<>(source.size(),
                    (HashStrategy<? super K>) strategy);
            lookup.putAll(source);
            return new ImmutableKeyedObj2IntBiMap.ByStrategy<>(lookup);
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableObj2IntBiMap<>(new Obj2IntHashBiMap<>(source));
    }

    public static <K> Obj2IntBiMap<K> wrap(Obj2IntBiMap<K> target) {
        if (target instanceof ImmutableObj2IntBiMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObj2IntBiMap<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(K key) {
        return delegate.get(key);
    }

    @Override
    public int getOrDefault(K key, int fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(K key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(K key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(int value) {
        return delegate.containsValue(value);
    }

    @Override
    public int put(K key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int putIfAbsent(K key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2IntMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(K key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAdd(K key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int updateAndGet(K key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndUpdate(K key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int incrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndIncrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int decrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndDecrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int accumulateAndGet(K key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAccumulate(K key, int x, IntBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(K key, ToIntFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfPresent(K key, ObjIntToIntFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int merge(K key, int value, IntBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjIntConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjIntPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjIntPredicate<? super K> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<K> keyStream() {
        return delegate.keyStream();
    }

    @Override
    public IntStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Obj2IntCursor<K> cursor() {
        Obj2IntCursor<K> cursor = delegate.cursor();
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
            public K key() {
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
    public Map<K, Integer> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public Int2ObjBiMap<K> inverse() {
        return ImmutableInt2ObjBiMap.wrap(delegate.inverse());
    }

    @Override
    public int forcePut(K key, int value) {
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
