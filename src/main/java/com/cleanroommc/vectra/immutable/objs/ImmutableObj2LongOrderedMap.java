/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjLongPredicate;
import com.cleanroommc.vectra.api.function.ObjLongToLongFunction;
import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.api.map.objs.Obj2LongCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;
import com.cleanroommc.vectra.api.map.objs.Obj2LongOrderedMap;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.map.objs.Obj2LongCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2LongLinkedMap;
import com.cleanroommc.vectra.map.refs.Ref2LongHashMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.function.ObjLongConsumer;
import java.util.function.ToLongFunction;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public final class ImmutableObj2LongOrderedMap<K> implements Obj2LongOrderedMap<K>, Immutable {

    private static final Obj2LongOrderedMap<?> EMPTY = new ImmutableObj2LongOrderedMap<>(new Obj2LongLinkedMap<>());

    private final Obj2LongOrderedMap<K> delegate;

    private ImmutableObj2LongOrderedMap(Obj2LongOrderedMap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2LongOrderedMap<K> of() {
        return (Obj2LongOrderedMap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2LongOrderedMap<K> copyOf(Obj2LongMap<K> source) {
        if (source instanceof ImmutableObj2LongOrderedMap || source instanceof ImmutableKeyedObj2LongOrderedMap) {
            return (Obj2LongOrderedMap<K>) source;
        }
        if (Contracts.keySemantics(source) == KeySemantics.Identity.class) {
            if (source instanceof Concurrent) {
                Ref2LongHashMap<K> lookup = new Ref2LongHashMap<>(source.size());
                ObjList<K> order = ObjList.create(source.size());
                var cursor = source.cursor();
                while (cursor.hasNext()) {
                    cursor.next();
                    lookup.put(cursor.key(), cursor.value());
                    order.add(cursor.key());
                }
                return new ImmutableKeyedObj2LongOrderedMap.ByIdentity<>(lookup, order.toArray());
            }
            return new ImmutableKeyedObj2LongOrderedMap.ByIdentity<>(new Ref2LongHashMap<>(source),
                    source.keyStream().toArray());
        }
        if (Contracts.keySemantics(source) instanceof HashStrategy<?> strategy) {
            Obj2LongCustomHashMap<K> lookup = new Obj2LongCustomHashMap<>(source.size(),
                    (HashStrategy<? super K>) strategy);
            lookup.putAll(source);
            return new ImmutableKeyedObj2LongOrderedMap.ByStrategy<>(lookup, source.keyStream().toArray());
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableObj2LongOrderedMap<>(new Obj2LongLinkedMap<>(source));
    }

    public static <K> Obj2LongOrderedMap<K> wrap(Obj2LongOrderedMap<K> target) {
        if (target instanceof ImmutableObj2LongOrderedMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObj2LongOrderedMap<>(target);
    }

    @Override
    public Obj2LongOrderedMap<K> reversed() {
        return new ImmutableObj2LongOrderedMap<>(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(K key) {
        return delegate.get(key);
    }

    @Override
    public long getOrDefault(K key, long fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public OptionalLong getOptional(K key) {
        return delegate.getOptional(key);
    }

    @Override
    public boolean containsKey(K key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(long value) {
        return delegate.containsValue(value);
    }

    @Override
    public long put(K key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long putIfAbsent(K key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2LongMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(K key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAdd(K key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long updateAndGet(K key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndUpdate(K key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long incrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndIncrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long decrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndDecrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long accumulateAndGet(K key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAccumulate(K key, long x, LongBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(K key, ToLongFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfPresent(K key, ObjLongToLongFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long merge(K key, long value, LongBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjLongConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjLongPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjLongPredicate<? super K> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<K> keyStream() {
        return delegate.keyStream();
    }

    @Override
    public LongStream valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Obj2LongCursor<K> cursor() {
        Obj2LongCursor<K> cursor = delegate.cursor();
        return new Obj2LongCursor<>() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<K, Long> asMap() {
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
