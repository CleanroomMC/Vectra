/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.function.LongObjConsumer;
import com.cleanroommc.vectra.api.function.LongObjPredicate;
import com.cleanroommc.vectra.api.multimap.longs.Long2ObjMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjCollection;
import com.cleanroommc.vectra.multimap.longs.Long2ObjListMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2ObjSetMultimap;

import java.util.stream.LongStream;

public final class ImmutableLong2ObjMultimap<V> implements Long2ObjMultimap<V>, Immutable {

    private static final Long2ObjMultimap<?> EMPTY = new ImmutableLong2ObjMultimap<>(new Long2ObjListMultimap<>());

    private final Long2ObjMultimap<V> delegate;

    private ImmutableLong2ObjMultimap(Long2ObjMultimap<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> Long2ObjMultimap<V> of() {
        return (Long2ObjMultimap<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> Long2ObjMultimap<V> copyOf(Long2ObjMultimap<V> source) {
        if (source instanceof ImmutableLong2ObjMultimap<?> immutable) {
            return (Long2ObjMultimap<V>) immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Long2ObjMultimap<V> copy = source.hasDistinctValues()
                ? new Long2ObjSetMultimap<>()
                : new Long2ObjListMultimap<>();
        source.forEach(copy::put);
        return new ImmutableLong2ObjMultimap<>(copy);
    }

    public static <V> Long2ObjMultimap<V> wrap(Long2ObjMultimap<V> target) {
        if (target instanceof ImmutableLong2ObjMultimap<?>) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableLong2ObjMultimap<>(target);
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
    public boolean containsKey(long key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(long key, V value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(long key) {
        return delegate.count(key);
    }

    @Override
    public ObjCollection<V> get(long key) {
        return ImmutableObjCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(long key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongObjPredicate<? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongObjPredicate<? super V> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public LongStream keyStream() {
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
