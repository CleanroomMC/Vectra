/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.collection.shorts.ShortIterator;
import com.cleanroommc.vectra.api.function.ShortConsumer;
import com.cleanroommc.vectra.api.function.ShortPredicate;
import com.cleanroommc.vectra.list.shorts.ShortArrayList;

import java.util.function.Supplier;
import java.util.stream.IntStream;

/**
 * Read-only view of one multimap key's values. Each call looks the bucket up again, so the view follows the key as
 * values come and go. Writes throw {@link UnsupportedOperationException}.
 */
public final class ShortBucketView implements ShortCollection {

    private static final ShortArrayList EMPTY = new ShortArrayList(0);

    private final Supplier<? extends ShortCollection> bucket;

    /**
     * Creates a view over the bucket {@code bucket} returns, which is {@code null} while the key has no values.
     *
     * @param bucket looks up the current bucket
     */
    public ShortBucketView(Supplier<? extends ShortCollection> bucket) {
        this.bucket = bucket;
    }

    @Override
    public int size() {
        return bucket().size();
    }

    @Override
    public boolean contains(short value) {
        return bucket().contains(value);
    }

    @Override
    public boolean add(short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ShortIterator iterator() {
        ShortIterator it = bucket().iterator();
        return new ShortIterator() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public short nextShort() {
                return it.nextShort();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(ShortConsumer action) {
        bucket().forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortPredicate action) {
        return bucket().forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream intStream() {
        return bucket().intStream();
    }

    @Override
    public short[] toShortArray() {
        return bucket().toShortArray();
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private ShortCollection bucket() {
        ShortCollection bucket = this.bucket.get();
        return bucket == null ? EMPTY : bucket;
    }

}
