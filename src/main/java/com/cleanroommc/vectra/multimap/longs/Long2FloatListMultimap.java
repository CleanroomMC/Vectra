/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.multimap.longs;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.function.LongFloatConsumer;
import com.cleanroommc.vectra.api.function.LongFloatPredicate;
import com.cleanroommc.vectra.api.map.longs.Long2ObjCursor;
import com.cleanroommc.vectra.api.multimap.longs.Long2FloatMultimap;
import com.cleanroommc.vectra.internal.FloatBucketView;
import com.cleanroommc.vectra.list.floats.FloatArrayList;
import com.cleanroommc.vectra.map.longs.Long2ObjHashMap;

import java.util.stream.LongStream;

/**
 * {@link Long2FloatMultimap} backed by a {@link Long2ObjHashMap} of array lists, so each key keeps its values in insertion order, duplicates included. The multimap drops a key's bucket once its
 * last value goes.
 *
 * <p>Modifying the multimap while iterating it, or from inside a callback, is undefined.
 */
public final class Long2FloatListMultimap implements Long2FloatMultimap {

    private final Long2ObjHashMap<FloatArrayList> buckets;

    private int size;

    /**
     * Creates an empty multimap.
     */
    public Long2FloatListMultimap() {
        buckets = new Long2ObjHashMap<>();
    }

    /**
     * Creates an empty multimap that holds {@code expectedKeys} keys before it resizes.
     *
     * @param expectedKeys the number of keys to expect
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Long2FloatListMultimap(int expectedKeys) {
        buckets = new Long2ObjHashMap<>(expectedKeys);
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
    public boolean containsKey(long key) {
        return buckets.containsKey(key);
    }

    @Override
    public boolean containsEntry(long key, float value) {
        FloatArrayList bucket = buckets.get(key);
        return bucket != null && bucket.contains(value);
    }

    @Override
    public int count(long key) {
        FloatArrayList bucket = buckets.get(key);
        return bucket == null ? 0 : bucket.size();
    }

    @Override
    public FloatCollection get(long key) {
        return new FloatBucketView(() -> buckets.get(key));
    }

    @Override
    public boolean put(long key, float value) {
        buckets.computeIfAbsent(key, k -> new FloatArrayList()).add(value);
        size++;
        return true;
    }

    @Override
    public boolean remove(long key, float value) {
        FloatArrayList bucket = buckets.get(key);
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
    public int removeAll(long key) {
        FloatArrayList bucket = buckets.remove(key);
        if (bucket == null) {
            return 0;
        }
        size -= bucket.size();
        return bucket.size();
    }

    @Override
    public void forEach(LongFloatConsumer action) {
        buckets.forEach((key, bucket) -> bucket.forEach(value -> action.accept(key, value)));
    }

    @Override
    public boolean forEachWhile(LongFloatPredicate action) {
        return buckets.forEachWhile((key, bucket) -> bucket.forEachWhile(value -> action.test(key, value)));
    }

    @Override
    public boolean removeIf(LongFloatPredicate filter) {
        int before = size;
        for (Long2ObjCursor<FloatArrayList> cursor = buckets.cursor(); cursor.hasNext();) {
            cursor.next();
            long key = cursor.key();
            FloatArrayList bucket = cursor.value();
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
    public LongStream keyStream() {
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
                || o instanceof Long2FloatListMultimap other && size == other.size && buckets.equals(other.buckets);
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
