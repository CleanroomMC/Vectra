/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.collection.floats.FloatIterator;
import com.cleanroommc.vectra.api.function.FloatComparator;
import com.cleanroommc.vectra.api.function.FloatConsumer;
import com.cleanroommc.vectra.api.function.FloatPredicate;
import com.cleanroommc.vectra.api.set.floats.FloatSortedSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.set.floats.FloatTreeSet;

import java.util.Collections;
import java.util.Set;
import java.util.stream.DoubleStream;

public final class ImmutableFloatSortedSet implements FloatSortedSet, Immutable {

    private final FloatSortedSet delegate;

    private ImmutableFloatSortedSet(FloatSortedSet delegate) {
        this.delegate = delegate;
    }

    public static FloatSortedSet of() {
        return new ImmutableFloatSortedSet(new FloatTreeSet());
    }

    public static FloatSortedSet copyOf(FloatCollection source) {
        if (source instanceof ImmutableFloatSortedSet immutable) {
            return immutable;
        }
        FloatTreeSet copy = new FloatTreeSet(source instanceof FloatSortedSet ordered ? ordered.comparator() : null);
        copy.addAll(source);
        return new ImmutableFloatSortedSet(copy);
    }

    public static FloatSortedSet wrap(FloatSortedSet target) {
        if (target instanceof ImmutableFloatSortedSet) {
            return target;
        }
        return new ImmutableFloatSortedSet(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean contains(float value) {
        return delegate.contains(value);
    }

    @Override
    public boolean add(float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(float... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(FloatCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public FloatIterator iterator() {
        FloatIterator it = delegate.iterator();
        return new FloatIterator() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public float nextFloat() {
                return it.nextFloat();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(FloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(FloatCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(float... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(FloatCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(float... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream doubleStream() {
        return delegate.doubleStream();
    }

    @Override
    public float[] toFloatArray() {
        return delegate.toFloatArray();
    }

    @Override
    public Set<Float> asSet() {
        return Collections.unmodifiableSet(delegate.asSet());
    }

    @Override
    public float firstFloat() {
        return delegate.firstFloat();
    }

    @Override
    public float lastFloat() {
        return delegate.lastFloat();
    }

    @Override
    public float removeFirstFloat() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float removeLastFloat() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float floor(float value, float fallback) {
        return delegate.floor(value, fallback);
    }

    @Override
    public float ceiling(float value, float fallback) {
        return delegate.ceiling(value, fallback);
    }

    @Override
    public float lower(float value, float fallback) {
        return delegate.lower(value, fallback);
    }

    @Override
    public float higher(float value, float fallback) {
        return delegate.higher(value, fallback);
    }

    @Override
    public FloatComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public FloatSortedSet reversed() {
        return new ImmutableFloatSortedSet(delegate.reversed());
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
