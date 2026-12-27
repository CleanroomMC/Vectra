/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.function.ShortObjConsumer;
import com.cleanroommc.vectra.api.function.ShortObjPredicate;
import com.cleanroommc.vectra.api.multimap.shorts.Short2ObjMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjCollection;
import com.cleanroommc.vectra.multimap.shorts.Short2ObjListMultimap;
import com.cleanroommc.vectra.multimap.shorts.Short2ObjSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableShort2ObjMultimap<V> implements Short2ObjMultimap<V>, Immutable {

    private static final Short2ObjMultimap<?> EMPTY = new ImmutableShort2ObjMultimap<>(new Short2ObjListMultimap<>());

    private final Short2ObjMultimap<V> delegate;

    private ImmutableShort2ObjMultimap(Short2ObjMultimap<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> Short2ObjMultimap<V> of() {
        return (Short2ObjMultimap<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> Short2ObjMultimap<V> copyOf(Short2ObjMultimap<V> source) {
        if (source instanceof ImmutableShort2ObjMultimap<?> immutable) {
            return (Short2ObjMultimap<V>) immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Short2ObjMultimap<V> copy = source.hasDistinctValues()
                ? new Short2ObjSetMultimap<>()
                : new Short2ObjListMultimap<>();
        source.forEach(copy::put);
        return new ImmutableShort2ObjMultimap<>(copy);
    }

    public static <V> Short2ObjMultimap<V> wrap(Short2ObjMultimap<V> target) {
        if (target instanceof ImmutableShort2ObjMultimap<?>) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableShort2ObjMultimap<>(target);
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
    public boolean containsKey(short key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(short key, V value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(short key) {
        return delegate.count(key);
    }

    @Override
    public ObjCollection<V> get(short key) {
        return ImmutableObjCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(short key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortObjPredicate<? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortObjPredicate<? super V> filter) {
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
