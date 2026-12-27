/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.function.DoubleShortConsumer;
import com.cleanroommc.vectra.api.function.DoubleShortPredicate;
import com.cleanroommc.vectra.api.multimap.doubles.Double2ShortMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.shorts.ImmutableShortCollection;
import com.cleanroommc.vectra.multimap.doubles.Double2ShortListMultimap;
import com.cleanroommc.vectra.multimap.doubles.Double2ShortSetMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableDouble2ShortMultimap implements Double2ShortMultimap, Immutable {

    private static final Double2ShortMultimap EMPTY = new ImmutableDouble2ShortMultimap(new Double2ShortListMultimap());

    private final Double2ShortMultimap delegate;

    private ImmutableDouble2ShortMultimap(Double2ShortMultimap delegate) {
        this.delegate = delegate;
    }

    public static Double2ShortMultimap of() {
        return EMPTY;
    }

    public static Double2ShortMultimap copyOf(Double2ShortMultimap source) {
        if (source instanceof ImmutableDouble2ShortMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Double2ShortMultimap copy = source.hasDistinctValues()
                ? new Double2ShortSetMultimap()
                : new Double2ShortListMultimap();
        source.forEach(copy::put);
        return new ImmutableDouble2ShortMultimap(copy);
    }

    public static Double2ShortMultimap wrap(Double2ShortMultimap target) {
        if (target instanceof ImmutableDouble2ShortMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableDouble2ShortMultimap(target);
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
    public boolean containsEntry(double key, short value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(double key) {
        return delegate.count(key);
    }

    @Override
    public ShortCollection get(double key) {
        return ImmutableShortCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(double key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleShortPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleShortPredicate filter) {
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
