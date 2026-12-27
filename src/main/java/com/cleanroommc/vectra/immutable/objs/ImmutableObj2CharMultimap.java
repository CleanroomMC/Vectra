/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.function.ObjCharConsumer;
import com.cleanroommc.vectra.api.function.ObjCharPredicate;
import com.cleanroommc.vectra.api.multimap.objs.Obj2CharMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.chars.ImmutableCharCollection;
import com.cleanroommc.vectra.multimap.objs.Obj2CharListMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2CharSetMultimap;

import java.util.stream.Stream;

public final class ImmutableObj2CharMultimap<K> implements Obj2CharMultimap<K>, Immutable {

    private static final Obj2CharMultimap<?> EMPTY = new ImmutableObj2CharMultimap<>(new Obj2CharListMultimap<>());

    private final Obj2CharMultimap<K> delegate;

    private ImmutableObj2CharMultimap(Obj2CharMultimap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2CharMultimap<K> of() {
        return (Obj2CharMultimap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2CharMultimap<K> copyOf(Obj2CharMultimap<K> source) {
        if (source instanceof ImmutableObj2CharMultimap<?> immutable) {
            return (Obj2CharMultimap<K>) immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Obj2CharMultimap<K> copy = source.hasDistinctValues()
                ? new Obj2CharSetMultimap<>()
                : new Obj2CharListMultimap<>();
        source.forEach(copy::put);
        return new ImmutableObj2CharMultimap<>(copy);
    }

    public static <K> Obj2CharMultimap<K> wrap(Obj2CharMultimap<K> target) {
        if (target instanceof ImmutableObj2CharMultimap<?>) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableObj2CharMultimap<>(target);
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
    public boolean containsEntry(K key, char value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(K key) {
        return delegate.count(key);
    }

    @Override
    public CharCollection get(K key) {
        return ImmutableCharCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(K key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(K key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjCharConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjCharPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjCharPredicate<? super K> filter) {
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
