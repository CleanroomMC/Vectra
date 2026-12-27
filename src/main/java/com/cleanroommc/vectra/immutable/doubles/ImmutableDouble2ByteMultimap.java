/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.function.DoubleByteConsumer;
import com.cleanroommc.vectra.api.function.DoubleBytePredicate;
import com.cleanroommc.vectra.api.multimap.doubles.Double2ByteMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.bytes.ImmutableByteCollection;
import com.cleanroommc.vectra.multimap.doubles.Double2ByteListMultimap;
import com.cleanroommc.vectra.multimap.doubles.Double2ByteSetMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableDouble2ByteMultimap implements Double2ByteMultimap, Immutable {

    private static final Double2ByteMultimap EMPTY = new ImmutableDouble2ByteMultimap(new Double2ByteListMultimap());

    private final Double2ByteMultimap delegate;

    private ImmutableDouble2ByteMultimap(Double2ByteMultimap delegate) {
        this.delegate = delegate;
    }

    public static Double2ByteMultimap of() {
        return EMPTY;
    }

    public static Double2ByteMultimap copyOf(Double2ByteMultimap source) {
        if (source instanceof ImmutableDouble2ByteMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Double2ByteMultimap copy = source.hasDistinctValues()
                ? new Double2ByteSetMultimap()
                : new Double2ByteListMultimap();
        source.forEach(copy::put);
        return new ImmutableDouble2ByteMultimap(copy);
    }

    public static Double2ByteMultimap wrap(Double2ByteMultimap target) {
        if (target instanceof ImmutableDouble2ByteMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableDouble2ByteMultimap(target);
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
    public boolean containsKey(double key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(double key, byte value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(double key) {
        return delegate.count(key);
    }

    @Override
    public ByteCollection get(double key) {
        return ImmutableByteCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(double key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleBytePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleBytePredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream keyStream() {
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
