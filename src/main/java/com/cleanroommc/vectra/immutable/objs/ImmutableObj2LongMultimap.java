/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.function.ObjLongPredicate;
import com.cleanroommc.vectra.api.multimap.objs.Obj2LongMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.longs.ImmutableLongCollection;
import com.cleanroommc.vectra.multimap.objs.Obj2LongListMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2LongSetMultimap;

import java.util.function.ObjLongConsumer;
import java.util.stream.Stream;

public final class ImmutableObj2LongMultimap<K> implements Obj2LongMultimap<K>, Immutable {

    private static final Obj2LongMultimap<?> EMPTY = new ImmutableObj2LongMultimap<>(new Obj2LongListMultimap<>());

    private final Obj2LongMultimap<K> delegate;

    private ImmutableObj2LongMultimap(Obj2LongMultimap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2LongMultimap<K> of() {
        return (Obj2LongMultimap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2LongMultimap<K> copyOf(Obj2LongMultimap<K> source) {
        if (source instanceof ImmutableObj2LongMultimap<?> immutable) {
            return (Obj2LongMultimap<K>) immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Obj2LongMultimap<K> copy = source.hasDistinctValues()
                ? new Obj2LongSetMultimap<>()
                : new Obj2LongListMultimap<>();
        source.forEach(copy::put);
        return new ImmutableObj2LongMultimap<>(copy);
    }

    public static <K> Obj2LongMultimap<K> wrap(Obj2LongMultimap<K> target) {
        if (target instanceof ImmutableObj2LongMultimap<?>) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableObj2LongMultimap<>(target);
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
    public boolean containsEntry(K key, long value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(K key) {
        return delegate.count(key);
    }

    @Override
    public LongCollection get(K key) {
        return ImmutableLongCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(K key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(K key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjLongConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjLongPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjLongPredicate<? super K> filter) {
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
