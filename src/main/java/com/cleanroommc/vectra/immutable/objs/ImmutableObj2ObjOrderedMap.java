/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjOrderedMap;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.map.objs.Obj2ObjCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjLinkedMap;
import com.cleanroommc.vectra.map.refs.Ref2ObjHashMap;

import java.util.Collections;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Stream;

public final class ImmutableObj2ObjOrderedMap<K, V> implements Obj2ObjOrderedMap<K, V>, Immutable {

    private static final Obj2ObjOrderedMap<?, ?> EMPTY = new ImmutableObj2ObjOrderedMap<>(new Obj2ObjLinkedMap<>());

    private final Obj2ObjOrderedMap<K, V> delegate;

    private ImmutableObj2ObjOrderedMap(Obj2ObjOrderedMap<K, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K, V> Obj2ObjOrderedMap<K, V> of() {
        return (Obj2ObjOrderedMap<K, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K, V> Obj2ObjOrderedMap<K, V> copyOf(Obj2ObjMap<K, V> source) {
        if (source instanceof ImmutableObj2ObjOrderedMap || source instanceof ImmutableKeyedObj2ObjOrderedMap) {
            return (Obj2ObjOrderedMap<K, V>) source;
        }
        if (Contracts.keySemantics(source) == KeySemantics.Identity.class) {
            if (source instanceof Concurrent) {
                Ref2ObjHashMap<K, V> lookup = new Ref2ObjHashMap<>(source.size());
                ObjList<K> order = ObjList.create(source.size());
                var cursor = source.cursor();
                while (cursor.hasNext()) {
                    cursor.next();
                    lookup.put(cursor.key(), cursor.value());
                    order.add(cursor.key());
                }
                return new ImmutableKeyedObj2ObjOrderedMap.ByIdentity<>(lookup, order.toArray());
            }
            return new ImmutableKeyedObj2ObjOrderedMap.ByIdentity<>(new Ref2ObjHashMap<>(source),
                    source.keyStream().toArray());
        }
        if (Contracts.keySemantics(source) instanceof HashStrategy<?> strategy) {
            Obj2ObjCustomHashMap<K, V> lookup = new Obj2ObjCustomHashMap<>(source.size(),
                    (HashStrategy<? super K>) strategy);
            lookup.putAll(source);
            return new ImmutableKeyedObj2ObjOrderedMap.ByStrategy<>(lookup, source.keyStream().toArray());
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableObj2ObjOrderedMap<>(new Obj2ObjLinkedMap<>(source));
    }

    public static <K, V> Obj2ObjOrderedMap<K, V> wrap(Obj2ObjOrderedMap<K, V> target) {
        if (target instanceof ImmutableObj2ObjOrderedMap<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObj2ObjOrderedMap<>(target);
    }

    @Override
    public Obj2ObjOrderedMap<K, V> reversed() {
        return new ImmutableObj2ObjOrderedMap<>(delegate.reversed());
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
