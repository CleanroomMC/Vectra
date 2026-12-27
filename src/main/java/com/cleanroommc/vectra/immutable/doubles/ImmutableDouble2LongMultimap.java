/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.function.DoubleLongConsumer;
import com.cleanroommc.vectra.api.function.DoubleLongPredicate;
import com.cleanroommc.vectra.api.multimap.doubles.Double2LongMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.longs.ImmutableLongCollection;
import com.cleanroommc.vectra.multimap.doubles.Double2LongListMultimap;
import com.cleanroommc.vectra.multimap.doubles.Double2LongSetMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableDouble2LongMultimap implements Double2LongMultimap, Immutable {

    private static final Double2LongMultimap EMPTY = new ImmutableDouble2LongMultimap(new Double2LongListMultimap());

    private final Double2LongMultimap delegate;

    private ImmutableDouble2LongMultimap(Double2LongMultimap delegate) {
        this.delegate = delegate;
    }

    public static Double2LongMultimap of() {
        return EMPTY;
    }

    public static Double2LongMultimap copyOf(Double2LongMultimap source) {
        if (source instanceof ImmutableDouble2LongMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Double2LongMultimap copy = source.hasDistinctValues()
                ? new Double2LongSetMultimap()
                : new Double2LongListMultimap();
        source.forEach(copy::put);
        return new ImmutableDouble2LongMultimap(copy);
    }

    public static Double2LongMultimap wrap(Double2LongMultimap target) {
        if (target instanceof ImmutableDouble2LongMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableDouble2LongMultimap(target);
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
    public boolean containsEntry(double key, long value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(double key) {
        return delegate.count(key);
    }

    @Override
    public LongCollection get(double key) {
        return ImmutableLongCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(double key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleLongPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleLongPredicate filter) {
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
