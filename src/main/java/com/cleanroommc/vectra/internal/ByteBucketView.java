/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.collection.bytes.ByteIterator;
import com.cleanroommc.vectra.api.function.ByteConsumer;
import com.cleanroommc.vectra.api.function.BytePredicate;
import com.cleanroommc.vectra.list.bytes.ByteArrayList;

import java.util.function.Supplier;
import java.util.stream.IntStream;

/**
 * Read-only view of one multimap key's values. Each call looks the bucket up again, so the view follows the key as
 * values come and go. Writes throw {@link UnsupportedOperationException}.
 */
public final class ByteBucketView implements ByteCollection {

    private static final ByteArrayList EMPTY = new ByteArrayList(0);

    private final Supplier<? extends ByteCollection> bucket;

    /**
     * Creates a view over the bucket {@code bucket} returns, which is {@code null} while the key has no values.
     *
     * @param bucket looks up the current bucket
     */
    public ByteBucketView(Supplier<? extends ByteCollection> bucket) {
        this.bucket = bucket;
    }

    @Override
    public int size() {
        return bucket().size();
    }

    @Override
    public boolean contains(byte value) {
        return bucket().contains(value);
    }

    @Override
    public boolean add(byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ByteIterator iterator() {
        ByteIterator it = bucket().iterator();
        return new ByteIterator() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public byte nextByte() {
                return it.nextByte();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(ByteConsumer action) {
        bucket().forEach(action);
    }

    @Override
    public boolean forEachWhile(BytePredicate action) {
        return bucket().forEachWhile(action);
    }

    @Override
    public boolean removeIf(BytePredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream intStream() {
        return bucket().intStream();
    }

    @Override
    public byte[] toByteArray() {
        return bucket().toByteArray();
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private ByteCollection bucket() {
        ByteCollection bucket = this.bucket.get();
        return bucket == null ? EMPTY : bucket;
    }

}
