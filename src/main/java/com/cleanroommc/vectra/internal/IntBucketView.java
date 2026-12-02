/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.list.ints.IntArrayList;

import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.Supplier;
import java.util.stream.IntStream;

/**
 * Read-only view of one multimap key's values. Each call looks the bucket up again, so the view follows the key as
 * values come and go. Writes throw {@link UnsupportedOperationException}.
 */
public final class IntBucketView implements IntCollection {

    private static final IntArrayList EMPTY = new IntArrayList(0);

    private final Supplier<? extends IntCollection> bucket;

    /**
     * Creates a view over the bucket {@code bucket} returns, which is {@code null} while the key has no values.
     *
     * @param bucket looks up the current bucket
     */
    public IntBucketView(Supplier<? extends IntCollection> bucket) {
        this.bucket = bucket;
    }

    @Override
    public int size() {
        return bucket().size();
    }

    @Override
    public boolean contains(int value) {
        return bucket().contains(value);
    }

    @Override
    public boolean add(int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntIterator iterator() {
        IntIterator it = bucket().iterator();
        return new IntIterator() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public int nextInt() {
                return it.nextInt();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(IntConsumer action) {
        bucket().forEach(action);
    }

    @Override
    public boolean forEachWhile(IntPredicate action) {
        return bucket().forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream intStream() {
        return bucket().intStream();
    }

    @Override
    public int[] toIntArray() {
        return bucket().toIntArray();
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private IntCollection bucket() {
        IntCollection bucket = this.bucket.get();
        return bucket == null ? EMPTY : bucket;
    }

}
