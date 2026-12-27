/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.function.DoubleBooleanConsumer;
import com.cleanroommc.vectra.api.function.DoubleBooleanPredicate;
import com.cleanroommc.vectra.api.multimap.doubles.Double2BooleanMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.booleans.ImmutableBooleanCollection;
import com.cleanroommc.vectra.multimap.doubles.Double2BooleanListMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableDouble2BooleanMultimap implements Double2BooleanMultimap, Immutable {

    private static final Double2BooleanMultimap EMPTY = new ImmutableDouble2BooleanMultimap(new Double2BooleanListMultimap());

    private final Double2BooleanMultimap delegate;

    private ImmutableDouble2BooleanMultimap(Double2BooleanMultimap delegate) {
        this.delegate = delegate;
    }

    public static Double2BooleanMultimap of() {
        return EMPTY;
    }

    public static Double2BooleanMultimap copyOf(Double2BooleanMultimap source) {
        if (source instanceof ImmutableDouble2BooleanMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        Double2BooleanMultimap copy = new Double2BooleanListMultimap();
        source.forEach(copy::put);
        return new ImmutableDouble2BooleanMultimap(copy);
    }

    public static Double2BooleanMultimap wrap(Double2BooleanMultimap target) {
        if (target instanceof ImmutableDouble2BooleanMultimap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDouble2BooleanMultimap(target);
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
    public boolean containsEntry(double key, boolean value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(double key) {
        return delegate.count(key);
    }

    @Override
    public BooleanCollection get(double key) {
        return ImmutableBooleanCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(double key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleBooleanPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleBooleanPredicate filter) {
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
