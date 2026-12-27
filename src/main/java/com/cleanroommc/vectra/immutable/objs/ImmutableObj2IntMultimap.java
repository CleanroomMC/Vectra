/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.function.ObjIntPredicate;
import com.cleanroommc.vectra.api.multimap.objs.Obj2IntMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.ints.ImmutableIntCollection;
import com.cleanroommc.vectra.multimap.objs.Obj2IntListMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2IntSetMultimap;

import java.util.function.ObjIntConsumer;
import java.util.stream.Stream;

public final class ImmutableObj2IntMultimap<K> implements Obj2IntMultimap<K>, Immutable {

    private static final Obj2IntMultimap<?> EMPTY = new ImmutableObj2IntMultimap<>(new Obj2IntListMultimap<>());

    private final Obj2IntMultimap<K> delegate;

    private ImmutableObj2IntMultimap(Obj2IntMultimap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2IntMultimap<K> of() {
        return (Obj2IntMultimap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2IntMultimap<K> copyOf(Obj2IntMultimap<K> source) {
        if (source instanceof ImmutableObj2IntMultimap<?> immutable) {
            return (Obj2IntMultimap<K>) immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Obj2IntMultimap<K> copy = source.hasDistinctValues() ? new Obj2IntSetMultimap<>() : new Obj2IntListMultimap<>();
        source.forEach(copy::put);
        return new ImmutableObj2IntMultimap<>(copy);
    }

    public static <K> Obj2IntMultimap<K> wrap(Obj2IntMultimap<K> target) {
        if (target instanceof ImmutableObj2IntMultimap<?>) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableObj2IntMultimap<>(target);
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
    public boolean containsEntry(K key, int value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(K key) {
        return delegate.count(key);
    }

    @Override
    public IntCollection get(K key) {
        return ImmutableIntCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(K key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(K key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjIntConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjIntPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjIntPredicate<? super K> filter) {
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
