/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjBooleanPredicate;
import com.cleanroommc.vectra.api.function.ObjBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.ToBooleanFunction;
import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanMap;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanOrderedMap;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.map.objs.Obj2BooleanCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2BooleanLinkedMap;
import com.cleanroommc.vectra.map.refs.Ref2BooleanHashMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableObj2BooleanOrderedMap<K> implements Obj2BooleanOrderedMap<K>, Immutable {

    private static final Obj2BooleanOrderedMap<?> EMPTY = new ImmutableObj2BooleanOrderedMap<>(new Obj2BooleanLinkedMap<>());

    private final Obj2BooleanOrderedMap<K> delegate;

    private ImmutableObj2BooleanOrderedMap(Obj2BooleanOrderedMap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2BooleanOrderedMap<K> of() {
        return (Obj2BooleanOrderedMap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2BooleanOrderedMap<K> copyOf(Obj2BooleanMap<K> source) {
        if (source instanceof ImmutableObj2BooleanOrderedMap || source instanceof ImmutableKeyedObj2BooleanOrderedMap) {
            return (Obj2BooleanOrderedMap<K>) source;
        }
        if (Contracts.keySemantics(source) == KeySemantics.Identity.class) {
            if (source instanceof Concurrent) {
                Ref2BooleanHashMap<K> lookup = new Ref2BooleanHashMap<>(source.size());
                ObjList<K> order = ObjList.create(source.size());
                var cursor = source.cursor();
                while (cursor.hasNext()) {
                    cursor.next();
                    lookup.put(cursor.key(), cursor.value());
                    order.add(cursor.key());
                }
                return new ImmutableKeyedObj2BooleanOrderedMap.ByIdentity<>(lookup, order.toArray());
            }
            return new ImmutableKeyedObj2BooleanOrderedMap.ByIdentity<>(new Ref2BooleanHashMap<>(source),
                    source.keyStream().toArray());
        }
        if (Contracts.keySemantics(source) instanceof HashStrategy<?> strategy) {
            Obj2BooleanCustomHashMap<K> lookup = new Obj2BooleanCustomHashMap<>(source.size(),
                    (HashStrategy<? super K>) strategy);
            lookup.putAll(source);
            return new ImmutableKeyedObj2BooleanOrderedMap.ByStrategy<>(lookup, source.keyStream().toArray());
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableObj2BooleanOrderedMap<>(new Obj2BooleanLinkedMap<>(source));
    }

    public static <K> Obj2BooleanOrderedMap<K> wrap(Obj2BooleanOrderedMap<K> target) {
        if (target instanceof ImmutableObj2BooleanOrderedMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObj2BooleanOrderedMap<>(target);
    }

    @Override
    public Obj2BooleanOrderedMap<K> reversed() {
        return new ImmutableObj2BooleanOrderedMap<>(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(K key) {
        return delegate.get(key);
    }

    @Override
    public boolean getOrDefault(K key, boolean fallback) {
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
    public boolean containsValue(boolean value) {
        return delegate.containsValue(value);
    }

    @Override
    public boolean put(K key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean putIfAbsent(K key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2BooleanMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean updateAndGet(K key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndUpdate(K key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean accumulateAndGet(K key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndAccumulate(K key, boolean x, BooleanBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(K key, ToBooleanFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfPresent(K key, ObjBooleanToBooleanFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean merge(K key, boolean value, BooleanBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjBooleanConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjBooleanPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjBooleanPredicate<? super K> filter) {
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
    public Obj2BooleanCursor<K> cursor() {
        Obj2BooleanCursor<K> cursor = delegate.cursor();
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
            public K key() {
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
    public Map<K, Boolean> asMap() {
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
