/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjCharConsumer;
import com.cleanroommc.vectra.api.function.ObjCharPredicate;
import com.cleanroommc.vectra.api.function.ObjCharToCharFunction;
import com.cleanroommc.vectra.api.function.ToCharFunction;
import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.api.map.objs.Obj2CharCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2CharMap;
import com.cleanroommc.vectra.api.map.objs.Obj2CharOrderedMap;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.map.objs.Obj2CharCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2CharLinkedMap;
import com.cleanroommc.vectra.map.refs.Ref2CharHashMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableObj2CharOrderedMap<K> implements Obj2CharOrderedMap<K>, Immutable {

    private static final Obj2CharOrderedMap<?> EMPTY = new ImmutableObj2CharOrderedMap<>(new Obj2CharLinkedMap<>());

    private final Obj2CharOrderedMap<K> delegate;

    private ImmutableObj2CharOrderedMap(Obj2CharOrderedMap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2CharOrderedMap<K> of() {
        return (Obj2CharOrderedMap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2CharOrderedMap<K> copyOf(Obj2CharMap<K> source) {
        if (source instanceof ImmutableObj2CharOrderedMap || source instanceof ImmutableKeyedObj2CharOrderedMap) {
            return (Obj2CharOrderedMap<K>) source;
        }
        if (Contracts.keySemantics(source) == KeySemantics.Identity.class) {
            if (source instanceof Concurrent) {
                Ref2CharHashMap<K> lookup = new Ref2CharHashMap<>(source.size());
                ObjList<K> order = ObjList.create(source.size());
                var cursor = source.cursor();
                while (cursor.hasNext()) {
                    cursor.next();
                    lookup.put(cursor.key(), cursor.value());
                    order.add(cursor.key());
                }
                return new ImmutableKeyedObj2CharOrderedMap.ByIdentity<>(lookup, order.toArray());
            }
            return new ImmutableKeyedObj2CharOrderedMap.ByIdentity<>(new Ref2CharHashMap<>(source),
                    source.keyStream().toArray());
        }
        if (Contracts.keySemantics(source) instanceof HashStrategy<?> strategy) {
            Obj2CharCustomHashMap<K> lookup = new Obj2CharCustomHashMap<>(source.size(),
                    (HashStrategy<? super K>) strategy);
            lookup.putAll(source);
            return new ImmutableKeyedObj2CharOrderedMap.ByStrategy<>(lookup, source.keyStream().toArray());
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableObj2CharOrderedMap<>(new Obj2CharLinkedMap<>(source));
    }

    public static <K> Obj2CharOrderedMap<K> wrap(Obj2CharOrderedMap<K> target) {
        if (target instanceof ImmutableObj2CharOrderedMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObj2CharOrderedMap<>(target);
    }

    @Override
    public Obj2CharOrderedMap<K> reversed() {
        return new ImmutableObj2CharOrderedMap<>(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(K key) {
        return delegate.get(key);
    }

    @Override
    public char getOrDefault(K key, char fallback) {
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
    public boolean containsValue(char value) {
        return delegate.containsValue(value);
    }

    @Override
    public char put(K key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char putIfAbsent(K key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2CharMap<? extends K> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(K key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAdd(K key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char updateAndGet(K key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndUpdate(K key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char incrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndIncrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char decrementAndGet(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndDecrement(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char accumulateAndGet(K key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAccumulate(K key, char x, CharBinaryOperator accumulator) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(K key, ToCharFunction<? super K> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfPresent(K key, ObjCharToCharFunction<? super K> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char merge(K key, char value, CharBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjCharConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjCharPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjCharPredicate<? super K> filter) {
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
    public Obj2CharCursor<K> cursor() {
        Obj2CharCursor<K> cursor = delegate.cursor();
        return new Obj2CharCursor<>() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<K, Character> asMap() {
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
