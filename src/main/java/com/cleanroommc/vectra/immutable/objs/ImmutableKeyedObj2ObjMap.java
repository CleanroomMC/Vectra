/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.trait.CustomKeyed;
import com.cleanroommc.vectra.api.trait.IdentityKeyed;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.view.objs.Obj2ObjMapView;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Read-only copy that keeps the source's kind of map behind it, so keys compare and iterate as they did in the
 * source.
 */
class ImmutableKeyedObj2ObjMap<K, V> implements Obj2ObjMap<K, V>, Immutable, KeySemantics {

    final Obj2ObjMap<K, V> delegate;

    ImmutableKeyedObj2ObjMap(Obj2ObjMap<K, V> delegate) {
        this.delegate = delegate;
    }

    @Override
    public Object keySemantics() {
        return Contracts.keySemantics(delegate);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(K key) {
        return delegate.get(key);
    }

    @Override
    public V getOrDefault(K key, V fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public boolean containsKey(K key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(V value) {
        return delegate.containsValue(value);
    }

    @Override
    public V put(K key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V putIfAbsent(K key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2ObjMap<? extends K, ? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(K key, Function<? super K, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(BiConsumer<? super K, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(BiPredicate<? super K, ? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(BiPredicate<? super K, ? super V> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<K> keyStream() {
        return delegate.keyStream();
    }

    @Override
    public Stream<V> valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Obj2ObjCursor<K, V> cursor() {
        Obj2ObjCursor<K, V> cursor = delegate.cursor();
        return new Obj2ObjCursor<>() {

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
    public Map<K, V> asMap() {
        return new Obj2ObjMapView<>(this);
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

    static final class ByIdentity<K, V> extends ImmutableKeyedObj2ObjMap<K, V> implements IdentityKeyed {

        ByIdentity(Obj2ObjMap<K, V> delegate) {
            super(delegate);
        }

    }

    static final class ByStrategy<K, V> extends ImmutableKeyedObj2ObjMap<K, V> implements CustomKeyed<K> {

        ByStrategy(Obj2ObjMap<K, V> delegate) {
            super(delegate);
        }

        @Override
        @SuppressWarnings("unchecked")
        public HashStrategy<? super K> strategy() {
            return ((CustomKeyed<K>) delegate).strategy();
        }

    }

}
