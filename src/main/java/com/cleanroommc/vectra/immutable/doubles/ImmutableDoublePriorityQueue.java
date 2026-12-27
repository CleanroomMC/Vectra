/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.collection.doubles.DoubleIterator;
import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.queue.doubles.DoublePriorityQueue;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.queue.doubles.DoubleHeapPriorityQueue;

import java.util.function.DoubleConsumer;
import java.util.function.DoublePredicate;
import java.util.stream.DoubleStream;

public final class ImmutableDoublePriorityQueue implements DoublePriorityQueue, Immutable {

    private final DoublePriorityQueue delegate;

    private ImmutableDoublePriorityQueue(DoublePriorityQueue delegate) {
        this.delegate = delegate;
    }

    public static DoublePriorityQueue of() {
        return new ImmutableDoublePriorityQueue(new DoubleHeapPriorityQueue());
    }

    public static DoublePriorityQueue copyOf(DoubleCollection source) {
        if (source instanceof ImmutableDoublePriorityQueue immutable) {
            return immutable;
        }
        DoubleHeapPriorityQueue copy = new DoubleHeapPriorityQueue(source instanceof DoublePriorityQueue ordered
                        ? ordered.comparator()
                        : null);
        copy.addAll(source);
        return new ImmutableDoublePriorityQueue(copy);
    }

    public static DoublePriorityQueue wrap(DoublePriorityQueue target) {
        if (target instanceof ImmutableDoublePriorityQueue) {
            return target;
        }
        return new ImmutableDoublePriorityQueue(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean contains(double value) {
        return delegate.contains(value);
    }

    @Override
    public boolean add(double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(double... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(DoubleCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleIterator iterator() {
        DoubleIterator it = delegate.iterator();
        return new DoubleIterator() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public double nextDouble() {
                return it.nextDouble();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(DoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoublePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoublePredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(DoubleCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(double... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(DoubleCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(double... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream doubleStream() {
        return delegate.doubleStream();
    }

    @Override
    public double[] toDoubleArray() {
        return delegate.toDoubleArray();
    }

    @Override
    public double firstDouble() {
        return delegate.firstDouble();
    }

    @Override
    public double removeFirstDouble() {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleComparator comparator() {
        return delegate.comparator();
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
