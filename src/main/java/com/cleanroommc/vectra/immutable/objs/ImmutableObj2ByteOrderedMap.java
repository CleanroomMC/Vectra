/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjByteConsumer;
import com.cleanroommc.vectra.api.function.ObjBytePredicate;
import com.cleanroommc.vectra.api.function.ObjByteToByteFunction;
import com.cleanroommc.vectra.api.function.ToByteFunction;
import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.api.map.objs.Obj2ByteCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ByteMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ByteOrderedMap;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.map.objs.Obj2ByteCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2ByteLinkedMap;
import com.cleanroommc.vectra.map.refs.Ref2ByteHashMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableObj2ByteOrderedMap<K> implements Obj2ByteOrderedMap<K>, Immutable {

    private static final Obj2ByteOrderedMap<?> EMPTY = new ImmutableObj2ByteOrderedMap<>(new Obj2ByteLinkedMap<>());

    private final Obj2ByteOrderedMap<K> delegate;

    private ImmutableObj2ByteOrderedMap(Obj2ByteOrderedMap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2ByteOrderedMap<K> of() {
        return (Obj2ByteOrderedMap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2ByteOrderedMap<K> copyOf(Obj2ByteMap<K> source) {
        if (source instanceof ImmutableObj2ByteOrderedMap || source instanceof ImmutableKeyedObj2ByteOrderedMap) {
            return (Obj2ByteOrderedMap<K>) source;
        }
        if (Contracts.keySemantics(source) == KeySemantics.Identity.class) {
            if (source instanceof Concurrent) {
                Ref2ByteHashMap<K> lookup = new Ref2ByteHashMap<>(source.size());
                ObjList<K> order = ObjList.create(source.size());
                var cursor = source.cursor();
                while (cursor.hasNext()) {
                    cursor.next();
                    lookup.put(cursor.key(), cursor.value());
                    order.add(cursor.key());
                }
                return new ImmutableKeyedObj2ByteOrderedMap.ByIdentity<>(lookup, order.toArray());
            }
            return new ImmutableKeyedObj2ByteOrderedMap.ByIdentity<>(new Ref2ByteHashMap<>(source),
                    source.keyStream().toArray());
        }
        if (Contracts.keySemantics(source) instanceof HashStrategy<?> strategy) {
            Obj2ByteCustomHashMap<K> lookup = new Obj2ByteCustomHashMap<>(source.size(),
                    (HashStrategy<? super K>) strategy);
            lookup.putAll(source);
            return new ImmutableKeyedObj2ByteOrderedMap.ByStrategy<>(lookup, source.keyStream().toArray());
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableObj2ByteOrderedMap<>(new Obj2ByteLinkedMap<>(source));
    }

    public static <K> Obj2ByteOrderedMap<K> wrap(Obj2ByteOrderedMap<K> target) {
        if (target instanceof ImmutableObj2ByteOrderedMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObj2ByteOrderedMap<>(target);
    }

    @Override
    public Obj2ByteOrderedMap<K> reversed() {
        return new ImmutableObj2ByteOrderedMap<>(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(K key) {
        return delegate.get(key);
    }

    @Override
    public byte getOrDefault(K key, byte fallback) {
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
    public boolean containsValue(byte value) {
        return delegate.containsValue(value);
    }

    @Override
    public byte put(K key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte putIfAbsent(K key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2ByteMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(K key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAdd(K key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte updateAndGet(K key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndUpdate(K key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte incrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndIncrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte decrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndDecrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte accumulateAndGet(K key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAccumulate(K key, byte x, ByteBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(K key, ToByteFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfPresent(K key, ObjByteToByteFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte merge(K key, byte value, ByteBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjByteConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjBytePredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjBytePredicate<? super K> filter) {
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
    public Obj2ByteCursor<K> cursor() {
        Obj2ByteCursor<K> cursor = delegate.cursor();
        return new Obj2ByteCursor<>() {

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
            public byte value() {
                return cursor.value();
            }

            @Override
            public void value(byte value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<K, Byte> asMap() {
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
