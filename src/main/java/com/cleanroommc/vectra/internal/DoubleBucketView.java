/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.collection.doubles.DoubleIterator;
import com.cleanroommc.vectra.list.doubles.DoubleArrayList;

import java.util.function.DoubleConsumer;
import java.util.function.DoublePredicate;
import java.util.function.Supplier;
import java.util.stream.DoubleStream;

/**
 * Read-only view of one multimap key's values. Each call looks the bucket up again, so the view follows the key as
 * values come and go. Writes throw {@link UnsupportedOperationException}.
 */
public final class DoubleBucketView implements DoubleCollection {

    private static final DoubleArrayList EMPTY = new DoubleArrayList(0);

    private final Supplier<? extends DoubleCollection> bucket;

    /**
     * Creates a view over the bucket {@code bucket} returns, which is {@code null} while the key has no values.
     *
     * @param bucket looks up the current bucket
     */
    public DoubleBucketView(Supplier<? extends DoubleCollection> bucket) {
        this.bucket = bucket;
    }

    @Override
    public int size() {
        return bucket().size();
    }

    @Override
    public boolean contains(double value) {
        return bucket().contains(value);
    }

    @Override
    public boolean add(double value) {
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
        DoubleIterator it = bucket().iterator();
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
        bucket().forEach(action);
    }

    @Override
    public boolean forEachWhile(DoublePredicate action) {
        return bucket().forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoublePredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream doubleStream() {
        return bucket().doubleStream();
    }

    @Override
    public double[] toDoubleArray() {
        return bucket().toDoubleArray();
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private DoubleCollection bucket() {
        DoubleCollection bucket = this.bucket.get();
        return bucket == null ? EMPTY : bucket;
    }

}
