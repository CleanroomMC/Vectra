/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.multimap.objs.Obj2ObjMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.multimap.objs.Obj2ObjListMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2ObjSetMultimap;

import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.stream.Stream;

public final class ImmutableObj2ObjMultimap<K, V> implements Obj2ObjMultimap<K, V>, Immutable {

    private static final Obj2ObjMultimap<?, ?> EMPTY = new ImmutableObj2ObjMultimap<>(new Obj2ObjListMultimap<>());

    private final Obj2ObjMultimap<K, V> delegate;

    private ImmutableObj2ObjMultimap(Obj2ObjMultimap<K, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K, V> Obj2ObjMultimap<K, V> of() {
        return (Obj2ObjMultimap<K, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K, V> Obj2ObjMultimap<K, V> copyOf(Obj2ObjMultimap<K, V> source) {
        if (source instanceof ImmutableObj2ObjMultimap<?, ?> immutable) {
            return (Obj2ObjMultimap<K, V>) immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Obj2ObjMultimap<K, V> copy = source.hasDistinctValues()
                ? new Obj2ObjSetMultimap<>()
                : new Obj2ObjListMultimap<>();
        source.forEach(copy::put);
        return new ImmutableObj2ObjMultimap<>(copy);
    }

    public static <K, V> Obj2ObjMultimap<K, V> wrap(Obj2ObjMultimap<K, V> target) {
        if (target instanceof ImmutableObj2ObjMultimap<?, ?>) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableObj2ObjMultimap<>(target);
    }

    @Override
    public boolean hasDistinctValues() {
        return delegate.hasDistinctValues();
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int keyCount() {
        return delegate.keyCount();
    }

    @Override
    public boolean containsKey(K key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(K key, V value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(K key) {
        return delegate.count(key);
    }

    @Override
    public ObjCollection<V> get(K key) {
        return ImmutableObjCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(K key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(K key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(K key) {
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
    public void clear() {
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
