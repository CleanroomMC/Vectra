/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjShortConsumer;
import com.cleanroommc.vectra.api.function.ObjShortPredicate;
import com.cleanroommc.vectra.api.function.ObjShortToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.function.ToShortFunction;
import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.api.map.objs.Obj2ShortCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ShortMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ShortOrderedMap;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.map.objs.Obj2ShortCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2ShortLinkedMap;
import com.cleanroommc.vectra.map.refs.Ref2ShortHashMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableObj2ShortOrderedMap<K> implements Obj2ShortOrderedMap<K>, Immutable {

    private static final Obj2ShortOrderedMap<?> EMPTY = new ImmutableObj2ShortOrderedMap<>(new Obj2ShortLinkedMap<>());

    private final Obj2ShortOrderedMap<K> delegate;

    private ImmutableObj2ShortOrderedMap(Obj2ShortOrderedMap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2ShortOrderedMap<K> of() {
        return (Obj2ShortOrderedMap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2ShortOrderedMap<K> copyOf(Obj2ShortMap<K> source) {
        if (source instanceof ImmutableObj2ShortOrderedMap || source instanceof ImmutableKeyedObj2ShortOrderedMap) {
            return (Obj2ShortOrderedMap<K>) source;
        }
        if (Contracts.keySemantics(source) == KeySemantics.Identity.class) {
            if (source instanceof Concurrent) {
                Ref2ShortHashMap<K> lookup = new Ref2ShortHashMap<>(source.size());
                ObjList<K> order = ObjList.create(source.size());
                var cursor = source.cursor();
                while (cursor.hasNext()) {
                    cursor.next();
                    lookup.put(cursor.key(), cursor.value());
                    order.add(cursor.key());
                }
                return new ImmutableKeyedObj2ShortOrderedMap.ByIdentity<>(lookup, order.toArray());
            }
            return new ImmutableKeyedObj2ShortOrderedMap.ByIdentity<>(new Ref2ShortHashMap<>(source),
                    source.keyStream().toArray());
        }
        if (Contracts.keySemantics(source) instanceof HashStrategy<?> strategy) {
            Obj2ShortCustomHashMap<K> lookup = new Obj2ShortCustomHashMap<>(source.size(),
                    (HashStrategy<? super K>) strategy);
            lookup.putAll(source);
            return new ImmutableKeyedObj2ShortOrderedMap.ByStrategy<>(lookup, source.keyStream().toArray());
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableObj2ShortOrderedMap<>(new Obj2ShortLinkedMap<>(source));
    }

    public static <K> Obj2ShortOrderedMap<K> wrap(Obj2ShortOrderedMap<K> target) {
        if (target instanceof ImmutableObj2ShortOrderedMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObj2ShortOrderedMap<>(target);
    }

    @Override
    public Obj2ShortOrderedMap<K> reversed() {
        return new ImmutableObj2ShortOrderedMap<>(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(K key) {
        return delegate.get(key);
    }

    @Override
    public short getOrDefault(K key, short fallback) {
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
    public boolean containsValue(short value) {
        return delegate.containsValue(value);
    }

    @Override
    public short put(K key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short putIfAbsent(K key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2ShortMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(K key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAdd(K key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short updateAndGet(K key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndUpdate(K key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short incrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndIncrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short decrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndDecrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short accumulateAndGet(K key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAccumulate(K key, short x, ShortBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(K key, ToShortFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfPresent(K key, ObjShortToShortFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short merge(K key, short value, ShortBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjShortConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjShortPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjShortPredicate<? super K> filter) {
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
    public Obj2ShortCursor<K> cursor() {
        Obj2ShortCursor<K> cursor = delegate.cursor();
        return new Obj2ShortCursor<>() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<K, Short> asMap() {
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
