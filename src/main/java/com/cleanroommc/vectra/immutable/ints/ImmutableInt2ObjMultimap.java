/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.function.IntObjConsumer;
import com.cleanroommc.vectra.api.function.IntObjPredicate;
import com.cleanroommc.vectra.api.multimap.ints.Int2ObjMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjCollection;
import com.cleanroommc.vectra.multimap.ints.Int2ObjListMultimap;
import com.cleanroommc.vectra.multimap.ints.Int2ObjSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableInt2ObjMultimap<V> implements Int2ObjMultimap<V>, Immutable {

    private static final Int2ObjMultimap<?> EMPTY = new ImmutableInt2ObjMultimap<>(new Int2ObjListMultimap<>());

    private final Int2ObjMultimap<V> delegate;

    private ImmutableInt2ObjMultimap(Int2ObjMultimap<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> Int2ObjMultimap<V> of() {
        return (Int2ObjMultimap<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> Int2ObjMultimap<V> copyOf(Int2ObjMultimap<V> source) {
        if (source instanceof ImmutableInt2ObjMultimap<?> immutable) {
            return (Int2ObjMultimap<V>) immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Int2ObjMultimap<V> copy = source.hasDistinctValues() ? new Int2ObjSetMultimap<>() : new Int2ObjListMultimap<>();
        source.forEach(copy::put);
        return new ImmutableInt2ObjMultimap<>(copy);
    }

    public static <V> Int2ObjMultimap<V> wrap(Int2ObjMultimap<V> target) {
        if (target instanceof ImmutableInt2ObjMultimap<?>) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableInt2ObjMultimap<>(target);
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
    public boolean containsKey(int key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(int key, V value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(int key) {
        return delegate.count(key);
    }

    @Override
    public ObjCollection<V> get(int key) {
        return ImmutableObjCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(int key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntObjPredicate<? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntObjPredicate<? super V> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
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
