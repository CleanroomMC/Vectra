/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.function.ObjFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatPredicate;
import com.cleanroommc.vectra.api.multimap.objs.Obj2FloatMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloatCollection;
import com.cleanroommc.vectra.multimap.objs.Obj2FloatListMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2FloatSetMultimap;

import java.util.stream.Stream;

public final class ImmutableObj2FloatMultimap<K> implements Obj2FloatMultimap<K>, Immutable {

    private static final Obj2FloatMultimap<?> EMPTY = new ImmutableObj2FloatMultimap<>(new Obj2FloatListMultimap<>());

    private final Obj2FloatMultimap<K> delegate;

    private ImmutableObj2FloatMultimap(Obj2FloatMultimap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2FloatMultimap<K> of() {
        return (Obj2FloatMultimap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2FloatMultimap<K> copyOf(Obj2FloatMultimap<K> source) {
        if (source instanceof ImmutableObj2FloatMultimap<?> immutable) {
            return (Obj2FloatMultimap<K>) immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Obj2FloatMultimap<K> copy = source.hasDistinctValues()
                ? new Obj2FloatSetMultimap<>()
                : new Obj2FloatListMultimap<>();
        source.forEach(copy::put);
        return new ImmutableObj2FloatMultimap<>(copy);
    }

    public static <K> Obj2FloatMultimap<K> wrap(Obj2FloatMultimap<K> target) {
        if (target instanceof ImmutableObj2FloatMultimap<?>) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableObj2FloatMultimap<>(target);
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
    public boolean containsEntry(K key, float value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(K key) {
        return delegate.count(key);
    }

    @Override
    public FloatCollection get(K key) {
        return ImmutableFloatCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(K key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(K key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjFloatConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjFloatPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjFloatPredicate<? super K> filter) {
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
