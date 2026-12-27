/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.bimap.chars.Char2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2CharBiMap;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjCharConsumer;
import com.cleanroommc.vectra.api.function.ObjCharPredicate;
import com.cleanroommc.vectra.api.function.ObjCharToCharFunction;
import com.cleanroommc.vectra.api.function.ToCharFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2CharCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2CharMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.bimap.objs.Obj2CharHashBiMap;
import com.cleanroommc.vectra.immutable.chars.ImmutableChar2ObjBiMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.map.objs.Obj2CharCustomHashMap;
import com.cleanroommc.vectra.map.refs.Ref2CharHashMap;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableObj2CharBiMap<K> implements Obj2CharBiMap<K>, Immutable {

    private static final Obj2CharBiMap<?> EMPTY = new ImmutableObj2CharBiMap<>(new Obj2CharHashBiMap<>());

    private final Obj2CharBiMap<K> delegate;

    private ImmutableObj2CharBiMap(Obj2CharBiMap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2CharBiMap<K> of() {
        return (Obj2CharBiMap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2CharBiMap<K> copyOf(Obj2CharMap<K> source) {
        if (source instanceof ImmutableObj2CharBiMap || source instanceof ImmutableKeyedObj2CharBiMap) {
            return (Obj2CharBiMap<K>) source;
        }
        if (Contracts.keySemantics(source) == KeySemantics.Identity.class) {
            return new ImmutableKeyedObj2CharBiMap.ByIdentity<>(new Ref2CharHashMap<>(source));
        }
        if (Contracts.keySemantics(source) instanceof HashStrategy<?> strategy) {
            Obj2CharCustomHashMap<K> lookup = new Obj2CharCustomHashMap<>(source.size(),
                    (HashStrategy<? super K>) strategy);
            lookup.putAll(source);
            return new ImmutableKeyedObj2CharBiMap.ByStrategy<>(lookup);
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableObj2CharBiMap<>(new Obj2CharHashBiMap<>(source));
    }

    public static <K> Obj2CharBiMap<K> wrap(Obj2CharBiMap<K> target) {
        if (target instanceof ImmutableObj2CharBiMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObj2CharBiMap<>(target);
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
    public Char2ObjBiMap<K> inverse() {
        return ImmutableChar2ObjBiMap.wrap(delegate.inverse());
    }

    @Override
    public char forcePut(K key, char value) {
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
