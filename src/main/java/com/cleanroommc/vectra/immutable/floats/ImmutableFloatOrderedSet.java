/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.collection.floats.FloatIterator;
import com.cleanroommc.vectra.api.function.FloatConsumer;
import com.cleanroommc.vectra.api.function.FloatPredicate;
import com.cleanroommc.vectra.api.set.floats.FloatOrderedSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.set.floats.FloatLinkedSet;

import java.util.Collections;
import java.util.Set;
import java.util.stream.DoubleStream;

public final class ImmutableFloatOrderedSet implements FloatOrderedSet, Immutable {

    private static final FloatOrderedSet EMPTY = new ImmutableFloatOrderedSet(new FloatLinkedSet());

    private final FloatOrderedSet delegate;

    private ImmutableFloatOrderedSet(FloatOrderedSet delegate) {
        this.delegate = delegate;
    }

    public static FloatOrderedSet of() {
        return EMPTY;
    }

    public static FloatOrderedSet copyOf(FloatCollection source) {
        if (source instanceof ImmutableFloatOrderedSet immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableFloatOrderedSet(new FloatLinkedSet(source));
    }

    public static FloatOrderedSet wrap(FloatOrderedSet target) {
        if (target instanceof ImmutableFloatOrderedSet) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatOrderedSet(target);
    }

    @Override
    public FloatOrderedSet reversed() {
        return new ImmutableFloatOrderedSet(delegate.reversed());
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
