/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.collection.booleans.BooleanIterator;
import com.cleanroommc.vectra.api.function.BooleanConsumer;
import com.cleanroommc.vectra.api.function.BooleanPredicate;
import com.cleanroommc.vectra.list.booleans.BooleanArrayList;

import java.util.function.Supplier;
import java.util.stream.IntStream;

/**
 * Read-only view of one multimap key's values. Each call looks the bucket up again, so the view follows the key as
 * values come and go. Writes throw {@link UnsupportedOperationException}.
 */
public final class BooleanBucketView implements BooleanCollection {

    private static final BooleanArrayList EMPTY = new BooleanArrayList(0);

    private final Supplier<? extends BooleanCollection> bucket;

    /**
     * Creates a view over the bucket {@code bucket} returns, which is {@code null} while the key has no values.
     *
     * @param bucket looks up the current bucket
     */
    public BooleanBucketView(Supplier<? extends BooleanCollection> bucket) {
        this.bucket = bucket;
    }

    @Override
    public int size() {
        return bucket().size();
    }

    @Override
    public boolean contains(boolean value) {
        return bucket().contains(value);
    }

    @Override
    public boolean add(boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public BooleanIterator iterator() {
        BooleanIterator it = bucket().iterator();
        return new BooleanIterator() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public boolean nextBoolean() {
                return it.nextBoolean();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(BooleanConsumer action) {
        bucket().forEach(action);
    }

    @Override
    public boolean forEachWhile(BooleanPredicate action) {
        return bucket().forEachWhile(action);
    }

    @Override
    public boolean removeIf(BooleanPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream intStream() {
        return bucket().intStream();
    }

    @Override
    public boolean[] toBooleanArray() {
        return bucket().toBooleanArray();
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private BooleanCollection bucket() {
        BooleanCollection bucket = this.bucket.get();
        return bucket == null ? EMPTY : bucket;
    }

}
