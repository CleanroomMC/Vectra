/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.text;

import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.text.Prefix2ObjMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.text.Prefix2ObjArrayMap;

import java.util.Collections;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Stream;

public final class ImmutablePrefix2ObjMap<V> implements Prefix2ObjMap<V>, Immutable {

    private static final Prefix2ObjMap<?> EMPTY = new ImmutablePrefix2ObjMap<>(new Prefix2ObjArrayMap<>());

    private final Prefix2ObjMap<V> delegate;

    private ImmutablePrefix2ObjMap(Prefix2ObjMap<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> Prefix2ObjMap<V> of() {
        return (Prefix2ObjMap<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> Prefix2ObjMap<V> copyOf(Obj2ObjMap<? extends String, ? extends V> source) {
        if (source instanceof ImmutablePrefix2ObjMap<?> immutable) {
            return (Prefix2ObjMap<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutablePrefix2ObjMap<>(new Prefix2ObjArrayMap<>(source));
    }

    public static <V> Prefix2ObjMap<V> wrap(Prefix2ObjMap<V> target) {
        if (target instanceof ImmutablePrefix2ObjMap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutablePrefix2ObjMap<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(String key) {
        return delegate.get(key);
    }

    @Override
    public V getOrDefault(String key, V fallback) {
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public boolean containsKey(String key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(V value) {
        return delegate.containsValue(value);
    }

    @Override
    public V put(String key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V putIfAbsent(String key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Obj2ObjMap<? extends String, ? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends String, ? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(String key, Function<? super String, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfPresent(String key, BiFunction<? super String, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V compute(String key, BiFunction<? super String, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V merge(String key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(BiConsumer<? super String, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(BiPredicate<? super String, ? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(BiPredicate<? super String, ? super V> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<String> keyStream() {
        return delegate.keyStream();
    }

    @Override
    public Stream<V> valueStream() {
        return delegate.valueStream();
    }

    @Override
    public Obj2ObjCursor<String, V> cursor() {
        Obj2ObjCursor<String, V> cursor = delegate.cursor();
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
            public String key() {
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
    public Map<String, V> asMap() {
        return Collections.unmodifiableMap(delegate.asMap());
    }

    @Override
    public boolean anyStartsWith(String prefix) {
        return delegate.anyStartsWith(prefix);
    }

    @Override
    public int countStartingWith(String prefix) {
        return delegate.countStartingWith(prefix);
    }

    @Override
    public void forEachStartingWith(String prefix, BiConsumer<? super String, ? super V> action) {
        delegate.forEachStartingWith(prefix, action);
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
