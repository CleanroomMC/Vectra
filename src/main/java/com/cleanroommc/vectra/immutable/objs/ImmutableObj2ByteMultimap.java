/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.function.ObjByteConsumer;
import com.cleanroommc.vectra.api.function.ObjBytePredicate;
import com.cleanroommc.vectra.api.multimap.objs.Obj2ByteMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.bytes.ImmutableByteCollection;
import com.cleanroommc.vectra.multimap.objs.Obj2ByteListMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2ByteSetMultimap;

import java.util.stream.Stream;

public final class ImmutableObj2ByteMultimap<K> implements Obj2ByteMultimap<K>, Immutable {

    private static final Obj2ByteMultimap<?> EMPTY = new ImmutableObj2ByteMultimap<>(new Obj2ByteListMultimap<>());

    private final Obj2ByteMultimap<K> delegate;

    private ImmutableObj2ByteMultimap(Obj2ByteMultimap<K> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2ByteMultimap<K> of() {
        return (Obj2ByteMultimap<K>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <K> Obj2ByteMultimap<K> copyOf(Obj2ByteMultimap<K> source) {
        if (source instanceof ImmutableObj2ByteMultimap<?> immutable) {
            return (Obj2ByteMultimap<K>) immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Obj2ByteMultimap<K> copy = source.hasDistinctValues()
                ? new Obj2ByteSetMultimap<>()
                : new Obj2ByteListMultimap<>();
        source.forEach(copy::put);
        return new ImmutableObj2ByteMultimap<>(copy);
    }

    public static <K> Obj2ByteMultimap<K> wrap(Obj2ByteMultimap<K> target) {
        if (target instanceof ImmutableObj2ByteMultimap<?>) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableObj2ByteMultimap<>(target);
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
    public boolean containsEntry(K key, byte value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(K key) {
        return delegate.count(key);
    }

    @Override
    public ByteCollection get(K key) {
        return ImmutableByteCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(K key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(K key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjByteConsumer<? super K> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjBytePredicate<? super K> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjBytePredicate<? super K> filter) {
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
