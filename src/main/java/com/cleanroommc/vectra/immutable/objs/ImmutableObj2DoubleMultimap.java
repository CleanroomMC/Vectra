/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.function.ObjDoublePredicate;
import com.cleanroommc.vectra.api.multimap.objs.Obj2DoubleMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDoubleCollection;
import com.cleanroommc.vectra.multimap.objs.Obj2DoubleListMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2DoubleSetMultimap;

import java.util.function.ObjDoubleConsumer;
import java.util.stream.Stream;

public final class ImmutableObj2DoubleMultimap<K> implements Obj2DoubleMultimap<K>, Immutable {

    private static final Obj2DoubleMultimap<?> EMPTY = new ImmutableObj2DoubleMultimap<>(new Obj2DoubleListMultimap<>());

    private final Obj2DoubleMultimap<K> delegate;

    private ImmutableObj2DoubleMultimap(Obj2DoubleMultimap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2DoubleMultimap<K> of() {
        return (Obj2DoubleMultimap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2DoubleMultimap<K> copyOf(Obj2DoubleMultimap<K> source) {
        if (source instanceof ImmutableObj2DoubleMultimap<?> immutable) {
            return (Obj2DoubleMultimap<K>) immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Obj2DoubleMultimap<K> copy = source.hasDistinctValues()
                ? new Obj2DoubleSetMultimap<>()
                : new Obj2DoubleListMultimap<>();
        source.forEach(copy::put);
        return new ImmutableObj2DoubleMultimap<>(copy);
    }

    public static <K> Obj2DoubleMultimap<K> wrap(Obj2DoubleMultimap<K> target) {
        if (target instanceof ImmutableObj2DoubleMultimap<?>) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableObj2DoubleMultimap<>(target);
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
    public boolean containsEntry(K key, double value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(K key) {
        return delegate.count(key);
    }

    @Override
    public DoubleCollection get(K key) {
        return ImmutableDoubleCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(K key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(K key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjDoubleConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjDoublePredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjDoublePredicate<? super K> filter) {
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
