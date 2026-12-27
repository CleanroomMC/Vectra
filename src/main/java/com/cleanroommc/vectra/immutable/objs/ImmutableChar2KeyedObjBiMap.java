/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.bimap.chars.Char2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2CharBiMap;
import com.cleanroommc.vectra.api.function.CharFunction;
import com.cleanroommc.vectra.api.function.CharObjConsumer;
import com.cleanroommc.vectra.api.function.CharObjFunction;
import com.cleanroommc.vectra.api.function.CharObjPredicate;
import com.cleanroommc.vectra.api.map.chars.Char2ObjCursor;
import com.cleanroommc.vectra.api.map.chars.Char2ObjMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.chars.Char2ObjMapView;

import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * The inverse of a bimap copy of an identity or custom strategy map.
 */
final class ImmutableChar2KeyedObjBiMap<V> implements Char2ObjBiMap<V>, Immutable {

    private final Char2ObjMap<V> delegate;
    private final Obj2CharBiMap<V> inverse;

    ImmutableChar2KeyedObjBiMap(Char2ObjMap<V> delegate, Obj2CharBiMap<V> inverse) {
        this.delegate = delegate;
        this.inverse = inverse;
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
        return inverse.containsKey(value);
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
        return new Char2ObjMapView<>(this);
    }

    @Override
    public Obj2CharBiMap<V> inverse() {
        return inverse;
    }

    @Override
    public V forcePut(char key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.equals(this, o);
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
