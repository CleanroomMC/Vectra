/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.collection.chars.CharIterator;
import com.cleanroommc.vectra.api.function.CharConsumer;
import com.cleanroommc.vectra.api.function.CharPredicate;
import com.cleanroommc.vectra.list.chars.CharArrayList;

import java.util.function.Supplier;
import java.util.stream.IntStream;

/**
 * Read-only view of one multimap key's values. Each call looks the bucket up again, so the view follows the key as
 * values come and go. Writes throw {@link UnsupportedOperationException}.
 */
public final class CharBucketView implements CharCollection {

    private static final CharArrayList EMPTY = new CharArrayList(0);

    private final Supplier<? extends CharCollection> bucket;

    /**
     * Creates a view over the bucket {@code bucket} returns, which is {@code null} while the key has no values.
     *
     * @param bucket looks up the current bucket
     */
    public CharBucketView(Supplier<? extends CharCollection> bucket) {
        this.bucket = bucket;
    }

    @Override
    public int size() {
        return bucket().size();
    }

    @Override
    public boolean contains(char value) {
        return bucket().contains(value);
    }

    @Override
    public boolean add(char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public CharIterator iterator() {
        CharIterator it = bucket().iterator();
        return new CharIterator() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public char nextChar() {
                return it.nextChar();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(CharConsumer action) {
        bucket().forEach(action);
    }

    @Override
    public boolean forEachWhile(CharPredicate action) {
        return bucket().forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream intStream() {
        return bucket().intStream();
    }

    @Override
    public char[] toCharArray() {
        return bucket().toCharArray();
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private CharCollection bucket() {
        CharCollection bucket = this.bucket.get();
        return bucket == null ? EMPTY : bucket;
    }

}
