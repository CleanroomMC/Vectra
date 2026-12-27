/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.multimap.ints;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.function.IntLongConsumer;
import com.cleanroommc.vectra.api.function.IntLongPredicate;
import com.cleanroommc.vectra.api.map.ints.Int2ObjCursor;
import com.cleanroommc.vectra.api.multimap.ints.Int2LongMultimap;
import com.cleanroommc.vectra.internal.LongBucketView;
import com.cleanroommc.vectra.map.ints.Int2ObjHashMap;
import com.cleanroommc.vectra.set.longs.LongHashSet;

import java.util.stream.IntStream;

/**
 * {@link Int2LongMultimap} backed by a {@link Int2ObjHashMap} of hash sets, so each key holds each value at most once. The multimap drops a key's bucket once its
 * last value goes.
 *
 * <p>Modifying the multimap while iterating it, or from inside a callback, is undefined.
 */
public final class Int2LongSetMultimap implements Int2LongMultimap {

    private final Int2ObjHashMap<LongHashSet> buckets;

    private int size;

    /**
     * Creates an empty multimap.
     */
    public Int2LongSetMultimap() {
        buckets = new Int2ObjHashMap<>();
    }

    /**
     * Creates an empty multimap that holds {@code expectedKeys} keys before it resizes.
     *
     * @param expectedKeys the number of keys to expect
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Int2LongSetMultimap(int expectedKeys) {
        buckets = new Int2ObjHashMap<>(expectedKeys);
    }

    @Override
    public boolean hasDistinctValues() {
        return true;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public int keyCount() {
        return buckets.size();
    }

    @Override
    public boolean containsKey(int key) {
        return buckets.containsKey(key);
    }

    @Override
    public boolean containsEntry(int key, long value) {
        LongHashSet bucket = buckets.get(key);
        return bucket != null && bucket.contains(value);
    }

    @Override
    public int count(int key) {
        LongHashSet bucket = buckets.get(key);
        return bucket == null ? 0 : bucket.size();
    }

    @Override
    public LongCollection get(int key) {
        return new LongBucketView(() -> buckets.get(key));
    }

    @Override
    public boolean put(int key, long value) {
        if (!buckets.computeIfAbsent(key, k -> new LongHashSet()).add(value)) {
            return false;
        }
        size++;
        return true;
    }

    @Override
    public boolean remove(int key, long value) {
        LongHashSet bucket = buckets.get(key);
        if (bucket == null || !bucket.removeValue(value)) {
            return false;
        }
        size--;
        if (bucket.isEmpty()) {
            buckets.remove(key);
        }
        return true;
    }

    @Override
    public int removeAll(int key) {
        LongHashSet bucket = buckets.remove(key);
        if (bucket == null) {
            return 0;
        }
        size -= bucket.size();
        return bucket.size();
    }

    @Override
    public void forEach(IntLongConsumer action) {
        buckets.forEach((key, bucket) -> bucket.forEach(value -> action.accept(key, value)));
    }

    @Override
    public boolean forEachWhile(IntLongPredicate action) {
        return buckets.forEachWhile((key, bucket) -> bucket.forEachWhile(value -> action.test(key, value)));
    }

    @Override
    public boolean removeIf(IntLongPredicate filter) {
        int before = size;
        for (Int2ObjCursor<LongHashSet> cursor = buckets.cursor(); cursor.hasNext();) {
            cursor.next();
            int key = cursor.key();
            LongHashSet bucket = cursor.value();
            int count = bucket.size();
            if (bucket.removeIf(value -> filter.test(key, value))) {
                size -= count - bucket.size();
                if (bucket.isEmpty()) {
                    cursor.remove();
                }
            }
        }
        return size != before;
    }

    @Override
    public IntStream keyStream() {
        return buckets.keyStream();
    }

    @Override
    public void clear() {
        buckets.clear();
        size = 0;
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof Int2LongSetMultimap other && size == other.size && buckets.equals(other.buckets);
    }

    @Override
    public int hashCode() {
        return buckets.hashCode();
    }

    @Override
    public String toString() {
        return buckets.toString();
    }

}
