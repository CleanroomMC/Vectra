/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.function.DoubleCharConsumer;
import com.cleanroommc.vectra.api.function.DoubleCharPredicate;
import com.cleanroommc.vectra.api.multimap.doubles.Double2CharMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.chars.ImmutableCharCollection;
import com.cleanroommc.vectra.multimap.doubles.Double2CharListMultimap;
import com.cleanroommc.vectra.multimap.doubles.Double2CharSetMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableDouble2CharMultimap implements Double2CharMultimap, Immutable {

    private static final Double2CharMultimap EMPTY = new ImmutableDouble2CharMultimap(new Double2CharListMultimap());

    private final Double2CharMultimap delegate;

    private ImmutableDouble2CharMultimap(Double2CharMultimap delegate) {
        this.delegate = delegate;
    }

    public static Double2CharMultimap of() {
        return EMPTY;
    }

    public static Double2CharMultimap copyOf(Double2CharMultimap source) {
        if (source instanceof ImmutableDouble2CharMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Double2CharMultimap copy = source.hasDistinctValues()
                ? new Double2CharSetMultimap()
                : new Double2CharListMultimap();
        source.forEach(copy::put);
        return new ImmutableDouble2CharMultimap(copy);
    }

    public static Double2CharMultimap wrap(Double2CharMultimap target) {
        if (target instanceof ImmutableDouble2CharMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableDouble2CharMultimap(target);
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
    public boolean containsEntry(double key, char value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(double key) {
        return delegate.count(key);
    }

    @Override
    public CharCollection get(double key) {
        return ImmutableCharCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(double key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleCharPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleCharPredicate filter) {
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
