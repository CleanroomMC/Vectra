/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharFunction;
import com.cleanroommc.vectra.api.function.CharObjConsumer;
import com.cleanroommc.vectra.api.function.CharObjFunction;
import com.cleanroommc.vectra.api.function.CharObjPredicate;
import com.cleanroommc.vectra.api.map.chars.Char2ObjCursor;
import com.cleanroommc.vectra.api.map.chars.Char2ObjMap;
import com.cleanroommc.vectra.api.map.chars.Char2ObjOrderedMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.map.chars.Char2ObjLinkedMap;

import java.util.Collections;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class ImmutableChar2ObjOrderedMap<V> implements Char2ObjOrderedMap<V>, Immutable {

    private static final Char2ObjOrderedMap<?> EMPTY = new ImmutableChar2ObjOrderedMap<>(new Char2ObjLinkedMap<>());

    private final Char2ObjOrderedMap<V> delegate;

    private ImmutableChar2ObjOrderedMap(Char2ObjOrderedMap<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> Char2ObjOrderedMap<V> of() {
        return (Char2ObjOrderedMap<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> Char2ObjOrderedMap<V> copyOf(Char2ObjMap<V> source) {
        if (source instanceof ImmutableChar2ObjOrderedMap<?> immutable) {
            return (Char2ObjOrderedMap<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableChar2ObjOrderedMap<>(new Char2ObjLinkedMap<>(source));
    }

    public static <V> Char2ObjOrderedMap<V> wrap(Char2ObjOrderedMap<V> target) {
        if (target instanceof ImmutableChar2ObjOrderedMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableChar2ObjOrderedMap<>(target);
    }

    @Override
    public Char2ObjOrderedMap<V> reversed() {
        return new ImmutableChar2ObjOrderedMap<>(delegate.reversed());
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(char key) {
        return delegate.get(key);
    }

    @Override
    public V getOrDefault(char key, V fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public boolean containsKey(char key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(V value) {
        return delegate.containsValue(value);
    }

    @Override
    public V put(char key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V putIfAbsent(char key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Char2ObjMap<? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(char key, CharFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfPresent(char key, CharObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V compute(char key, CharObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V merge(char key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharObjPredicate<? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharObjPredicate<? super V> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public Stream<V> valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Char2ObjCursor<V> cursor() {
        Char2ObjCursor<V> cursor = delegate.cursor();
        return new Char2ObjCursor<>() {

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
            public char key() {
                return cursor.key();
            }

            @Override
            public V value() {
                return cursor.value();
            }

            @Override
            public void value(V value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Character, V> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public char firstKey() {
        return delegate.firstKey();
    }

    @Override
    public char lastKey() {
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
