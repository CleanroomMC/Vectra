/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.multimap.doubles;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.function.DoubleLongConsumer;
import com.cleanroommc.vectra.api.function.DoubleLongPredicate;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjCursor;
import com.cleanroommc.vectra.api.multimap.doubles.Double2LongMultimap;
import com.cleanroommc.vectra.internal.LongBucketView;
import com.cleanroommc.vectra.map.doubles.Double2ObjHashMap;
import com.cleanroommc.vectra.set.longs.LongHashSet;

import java.util.stream.DoubleStream;

/**
 * {@link Double2LongMultimap} backed by a {@link Double2ObjHashMap} of hash sets, so each key holds each value at most once. The multimap drops a key's bucket once its
 * last value goes.
 *
 * <p>Modifying the multimap while iterating it, or from inside a callback, is undefined.
 */
public final class Double2LongSetMultimap implements Double2LongMultimap {

    private final Double2ObjHashMap<LongHashSet> buckets;

    private int size;

    /**
     * Creates an empty multimap.
     */
    public Double2LongSetMultimap() {
        buckets = new Double2ObjHashMap<>();
    }

    /**
     * Creates an empty multimap that holds {@code expectedKeys} keys before it resizes.
     *
     * @param expectedKeys the number of keys to expect
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Double2LongSetMultimap(int expectedKeys) {
        buckets = new Double2ObjHashMap<>(expectedKeys);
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
    public boolean containsKey(double key) {
        return buckets.containsKey(key);
    }

    @Override
    public boolean containsEntry(double key, long value) {
        LongHashSet bucket = buckets.get(key);
        return bucket != null && bucket.contains(value);
    }

    @Override
    public int count(double key) {
        LongHashSet bucket = buckets.get(key);
        return bucket == null ? 0 : bucket.size();
    }

    @Override
    public LongCollection get(double key) {
        return new LongBucketView(() -> buckets.get(key));
    }

    @Override
    public boolean put(double key, long value) {
        if (!buckets.computeIfAbsent(key, k -> new LongHashSet()).add(value)) {
            return false;
        }
        size++;
        return true;
    }

    @Override
    public boolean remove(double key, long value) {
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
    public int removeAll(double key) {
        LongHashSet bucket = buckets.remove(key);
        if (bucket == null) {
            return 0;
        }
        size -= bucket.size();
        return bucket.size();
    }

    @Override
    public void forEach(DoubleLongConsumer action) {
        buckets.forEach((key, bucket) -> bucket.forEach(value -> action.accept(key, value)));
    }

    @Override
    public boolean forEachWhile(DoubleLongPredicate action) {
        return buckets.forEachWhile((key, bucket) -> bucket.forEachWhile(value -> action.test(key, value)));
    }

    @Override
    public boolean removeIf(DoubleLongPredicate filter) {
        int before = size;
        for (Double2ObjCursor<LongHashSet> cursor = buckets.cursor(); cursor.hasNext();) {
            cursor.next();
            double key = cursor.key();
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
    public DoubleStream keyStream() {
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
                || o instanceof Double2LongSetMultimap other && size == other.size && buckets.equals(other.buckets);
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
