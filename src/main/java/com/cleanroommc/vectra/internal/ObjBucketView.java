/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.list.objs.ObjArrayList;

import java.util.Iterator;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Read-only view of one multimap key's values. Each call looks the bucket up again, so the view follows the key as
 * values come and go. Writes throw {@link UnsupportedOperationException}.
 *
 * @param <E> the element type
 */
@SuppressWarnings("unchecked")
public final class ObjBucketView<E> implements ObjCollection<E> {

    private static final ObjArrayList<Object> EMPTY = new ObjArrayList<>(0);

    private final Supplier<? extends ObjCollection<E>> bucket;

    /**
     * Creates a view over the bucket {@code bucket} returns, which is {@code null} while the key has no values.
     *
     * @param bucket looks up the current bucket
     */
    public ObjBucketView(Supplier<? extends ObjCollection<E>> bucket) {
        this.bucket = bucket;
    }

    @Override
    public int size() {
        return bucket().size();
    }

    @Override
    public boolean contains(E value) {
        return bucket().contains(value);
    }

    @Override
    public boolean add(E value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(E value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterator<E> iterator() {
        Iterator<E> it = bucket().iterator();
        return new Iterator<E>() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public E next() {
                return it.next();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        bucket().forEach(action);
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        return bucket().forEachWhile(action);
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<E> stream() {
        return bucket().stream();
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private ObjCollection<E> bucket() {
        ObjCollection<E> bucket = this.bucket.get();
        return bucket == null ? (ObjCollection<E>) EMPTY : bucket;
    }

}
