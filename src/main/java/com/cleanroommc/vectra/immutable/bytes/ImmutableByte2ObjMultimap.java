/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.function.ByteObjConsumer;
import com.cleanroommc.vectra.api.function.ByteObjPredicate;
import com.cleanroommc.vectra.api.multimap.bytes.Byte2ObjMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjCollection;
import com.cleanroommc.vectra.multimap.bytes.Byte2ObjListMultimap;
import com.cleanroommc.vectra.multimap.bytes.Byte2ObjSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableByte2ObjMultimap<V> implements Byte2ObjMultimap<V>, Immutable {

    private static final Byte2ObjMultimap<?> EMPTY = new ImmutableByte2ObjMultimap<>(new Byte2ObjListMultimap<>());

    private final Byte2ObjMultimap<V> delegate;

    private ImmutableByte2ObjMultimap(Byte2ObjMultimap<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> Byte2ObjMultimap<V> of() {
        return (Byte2ObjMultimap<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> Byte2ObjMultimap<V> copyOf(Byte2ObjMultimap<V> source) {
        if (source instanceof ImmutableByte2ObjMultimap<?> immutable) {
            return (Byte2ObjMultimap<V>) immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Byte2ObjMultimap<V> copy = source.hasDistinctValues()
                ? new Byte2ObjSetMultimap<>()
                : new Byte2ObjListMultimap<>();
        source.forEach(copy::put);
        return new ImmutableByte2ObjMultimap<>(copy);
    }

    public static <V> Byte2ObjMultimap<V> wrap(Byte2ObjMultimap<V> target) {
        if (target instanceof ImmutableByte2ObjMultimap<?>) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableByte2ObjMultimap<>(target);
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
    public boolean containsKey(byte key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(byte key, V value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(byte key) {
        return delegate.count(key);
    }

    @Override
    public ObjCollection<V> get(byte key) {
        return ImmutableObjCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(byte key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteObjPredicate<? super V> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteObjPredicate<? super V> filter) {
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
