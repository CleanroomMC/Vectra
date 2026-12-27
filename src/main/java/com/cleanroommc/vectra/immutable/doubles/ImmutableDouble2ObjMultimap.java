/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.function.DoubleObjConsumer;
import com.cleanroommc.vectra.api.function.DoubleObjPredicate;
import com.cleanroommc.vectra.api.multimap.doubles.Double2ObjMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjCollection;
import com.cleanroommc.vectra.multimap.doubles.Double2ObjListMultimap;
import com.cleanroommc.vectra.multimap.doubles.Double2ObjSetMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableDouble2ObjMultimap<V> implements Double2ObjMultimap<V>, Immutable {

    private static final Double2ObjMultimap<?> EMPTY = new ImmutableDouble2ObjMultimap<>(new Double2ObjListMultimap<>());

    private final Double2ObjMultimap<V> delegate;

    private ImmutableDouble2ObjMultimap(Double2ObjMultimap<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> Double2ObjMultimap<V> of() {
        return (Double2ObjMultimap<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> Double2ObjMultimap<V> copyOf(Double2ObjMultimap<V> source) {
        if (source instanceof ImmutableDouble2ObjMultimap<?> immutable) {
            return (Double2ObjMultimap<V>) immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Double2ObjMultimap<V> copy = source.hasDistinctValues()
                ? new Double2ObjSetMultimap<>()
                : new Double2ObjListMultimap<>();
        source.forEach(copy::put);
        return new ImmutableDouble2ObjMultimap<>(copy);
    }

    public static <V> Double2ObjMultimap<V> wrap(Double2ObjMultimap<V> target) {
        if (target instanceof ImmutableDouble2ObjMultimap<?>) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableDouble2ObjMultimap<>(target);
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
    public boolean containsKey(double key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(double key, V value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(double key) {
        return delegate.count(key);
    }

    @Override
    public ObjCollection<V> get(double key) {
        return ImmutableObjCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(double key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleObjPredicate<? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleObjPredicate<? super V> filter) {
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
