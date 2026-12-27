/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.function.ObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjBooleanPredicate;
import com.cleanroommc.vectra.api.multimap.objs.Obj2BooleanMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.booleans.ImmutableBooleanCollection;
import com.cleanroommc.vectra.multimap.objs.Obj2BooleanListMultimap;

import java.util.stream.Stream;

public final class ImmutableObj2BooleanMultimap<K> implements Obj2BooleanMultimap<K>, Immutable {

    private static final Obj2BooleanMultimap<?> EMPTY = new ImmutableObj2BooleanMultimap<>(new Obj2BooleanListMultimap<>());

    private final Obj2BooleanMultimap<K> delegate;

    private ImmutableObj2BooleanMultimap(Obj2BooleanMultimap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2BooleanMultimap<K> of() {
        return (Obj2BooleanMultimap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2BooleanMultimap<K> copyOf(Obj2BooleanMultimap<K> source) {
        if (source instanceof ImmutableObj2BooleanMultimap<?> immutable) {
            return (Obj2BooleanMultimap<K>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        Obj2BooleanMultimap<K> copy = new Obj2BooleanListMultimap<>();
        source.forEach(copy::put);
        return new ImmutableObj2BooleanMultimap<>(copy);
    }

    public static <K> Obj2BooleanMultimap<K> wrap(Obj2BooleanMultimap<K> target) {
        if (target instanceof ImmutableObj2BooleanMultimap<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObj2BooleanMultimap<>(target);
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
    public boolean containsEntry(K key, boolean value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(K key) {
        return delegate.count(key);
    }

    @Override
    public BooleanCollection get(K key) {
        return ImmutableBooleanCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(K key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(K key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjBooleanConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjBooleanPredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjBooleanPredicate<? super K> filter) {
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
