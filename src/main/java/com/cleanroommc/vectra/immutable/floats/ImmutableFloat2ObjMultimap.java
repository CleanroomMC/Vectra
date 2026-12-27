/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.function.FloatObjConsumer;
import com.cleanroommc.vectra.api.function.FloatObjPredicate;
import com.cleanroommc.vectra.api.multimap.floats.Float2ObjMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjCollection;
import com.cleanroommc.vectra.multimap.floats.Float2ObjListMultimap;
import com.cleanroommc.vectra.multimap.floats.Float2ObjSetMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableFloat2ObjMultimap<V> implements Float2ObjMultimap<V>, Immutable {

    private static final Float2ObjMultimap<?> EMPTY = new ImmutableFloat2ObjMultimap<>(new Float2ObjListMultimap<>());

    private final Float2ObjMultimap<V> delegate;

    private ImmutableFloat2ObjMultimap(Float2ObjMultimap<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> Float2ObjMultimap<V> of() {
        return (Float2ObjMultimap<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> Float2ObjMultimap<V> copyOf(Float2ObjMultimap<V> source) {
        if (source instanceof ImmutableFloat2ObjMultimap<?> immutable) {
            return (Float2ObjMultimap<V>) immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Float2ObjMultimap<V> copy = source.hasDistinctValues()
                ? new Float2ObjSetMultimap<>()
                : new Float2ObjListMultimap<>();
        source.forEach(copy::put);
        return new ImmutableFloat2ObjMultimap<>(copy);
    }

    public static <V> Float2ObjMultimap<V> wrap(Float2ObjMultimap<V> target) {
        if (target instanceof ImmutableFloat2ObjMultimap<?>) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableFloat2ObjMultimap<>(target);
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
    public boolean containsKey(float key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(float key, V value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(float key) {
        return delegate.count(key);
    }

    @Override
    public ObjCollection<V> get(float key) {
        return ImmutableObjCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(float key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatObjPredicate<? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatObjPredicate<? super V> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream keyStream() {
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
