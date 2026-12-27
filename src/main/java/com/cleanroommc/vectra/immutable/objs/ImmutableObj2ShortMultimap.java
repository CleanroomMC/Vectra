/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.function.ObjShortConsumer;
import com.cleanroommc.vectra.api.function.ObjShortPredicate;
import com.cleanroommc.vectra.api.multimap.objs.Obj2ShortMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.shorts.ImmutableShortCollection;
import com.cleanroommc.vectra.multimap.objs.Obj2ShortListMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2ShortSetMultimap;

import java.util.stream.Stream;

public final class ImmutableObj2ShortMultimap<K> implements Obj2ShortMultimap<K>, Immutable {

    private static final Obj2ShortMultimap<?> EMPTY = new ImmutableObj2ShortMultimap<>(new Obj2ShortListMultimap<>());

    private final Obj2ShortMultimap<K> delegate;

    private ImmutableObj2ShortMultimap(Obj2ShortMultimap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2ShortMultimap<K> of() {
        return (Obj2ShortMultimap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2ShortMultimap<K> copyOf(Obj2ShortMultimap<K> source) {
        if (source instanceof ImmutableObj2ShortMultimap<?> immutable) {
            return (Obj2ShortMultimap<K>) immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Obj2ShortMultimap<K> copy = source.hasDistinctValues()
                ? new Obj2ShortSetMultimap<>()
                : new Obj2ShortListMultimap<>();
        source.forEach(copy::put);
        return new ImmutableObj2ShortMultimap<>(copy);
    }

    public static <K> Obj2ShortMultimap<K> wrap(Obj2ShortMultimap<K> target) {
        if (target instanceof ImmutableObj2ShortMultimap<?>) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableObj2ShortMultimap<>(target);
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
    public boolean containsEntry(K key, short value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(K key) {
        return delegate.count(key);
    }

    @Override
    public ShortCollection get(K key) {
        return ImmutableShortCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(K key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(K key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjShortConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjShortPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjShortPredicate<? super K> filter) {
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
