/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.function.CharObjConsumer;
import com.cleanroommc.vectra.api.function.CharObjPredicate;
import com.cleanroommc.vectra.api.multimap.chars.Char2ObjMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjCollection;
import com.cleanroommc.vectra.multimap.chars.Char2ObjListMultimap;
import com.cleanroommc.vectra.multimap.chars.Char2ObjSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableChar2ObjMultimap<V> implements Char2ObjMultimap<V>, Immutable {

    private static final Char2ObjMultimap<?> EMPTY = new ImmutableChar2ObjMultimap<>(new Char2ObjListMultimap<>());

    private final Char2ObjMultimap<V> delegate;

    private ImmutableChar2ObjMultimap(Char2ObjMultimap<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> Char2ObjMultimap<V> of() {
        return (Char2ObjMultimap<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> Char2ObjMultimap<V> copyOf(Char2ObjMultimap<V> source) {
        if (source instanceof ImmutableChar2ObjMultimap<?> immutable) {
            return (Char2ObjMultimap<V>) immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Char2ObjMultimap<V> copy = source.hasDistinctValues()
                ? new Char2ObjSetMultimap<>()
                : new Char2ObjListMultimap<>();
        source.forEach(copy::put);
        return new ImmutableChar2ObjMultimap<>(copy);
    }

    public static <V> Char2ObjMultimap<V> wrap(Char2ObjMultimap<V> target) {
        if (target instanceof ImmutableChar2ObjMultimap<?>) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableChar2ObjMultimap<>(target);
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
    public boolean containsKey(char key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(char key, V value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(char key) {
        return delegate.count(key);
    }

    @Override
    public ObjCollection<V> get(char key) {
        return ImmutableObjCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(char key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharObjPredicate<? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharObjPredicate<? super V> filter) {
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
