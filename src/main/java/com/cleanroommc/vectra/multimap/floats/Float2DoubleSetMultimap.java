/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.multimap.floats;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.function.FloatDoubleConsumer;
import com.cleanroommc.vectra.api.function.FloatDoublePredicate;
import com.cleanroommc.vectra.api.map.floats.Float2ObjCursor;
import com.cleanroommc.vectra.api.multimap.floats.Float2DoubleMultimap;
import com.cleanroommc.vectra.internal.DoubleBucketView;
import com.cleanroommc.vectra.map.floats.Float2ObjHashMap;
import com.cleanroommc.vectra.set.doubles.DoubleHashSet;

import java.util.stream.DoubleStream;

/**
 * {@link Float2DoubleMultimap} backed by a {@link Float2ObjHashMap} of hash sets, so each key holds each value at most once. The multimap drops a key's bucket once its
 * last value goes.
 *
 * <p>Modifying the multimap while iterating it, or from inside a callback, is undefined.
 */
public final class Float2DoubleSetMultimap implements Float2DoubleMultimap {

    private final Float2ObjHashMap<DoubleHashSet> buckets;

    private int size;

    /**
     * Creates an empty multimap.
     */
    public Float2DoubleSetMultimap() {
        buckets = new Float2ObjHashMap<>();
    }

    /**
     * Creates an empty multimap that holds {@code expectedKeys} keys before it resizes.
     *
     * @param expectedKeys the number of keys to expect
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Float2DoubleSetMultimap(int expectedKeys) {
        buckets = new Float2ObjHashMap<>(expectedKeys);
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
    public boolean containsKey(float key) {
        return buckets.containsKey(key);
    }

    @Override
    public boolean containsEntry(float key, double value) {
        DoubleHashSet bucket = buckets.get(key);
        return bucket != null && bucket.contains(value);
    }

    @Override
    public int count(float key) {
        DoubleHashSet bucket = buckets.get(key);
        return bucket == null ? 0 : bucket.size();
    }

    @Override
    public DoubleCollection get(float key) {
        return new DoubleBucketView(() -> buckets.get(key));
    }

    @Override
    public boolean put(float key, double value) {
        if (!buckets.computeIfAbsent(key, k -> new DoubleHashSet()).add(value)) {
            return false;
        }
        size++;
        return true;
    }

    @Override
    public boolean remove(float key, double value) {
        DoubleHashSet bucket = buckets.get(key);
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
    public int removeAll(float key) {
        DoubleHashSet bucket = buckets.remove(key);
        if (bucket == null) {
            return 0;
        }
        size -= bucket.size();
        return bucket.size();
    }

    @Override
    public void forEach(FloatDoubleConsumer action) {
        buckets.forEach((key, bucket) -> bucket.forEach(value -> action.accept(key, value)));
    }

    @Override
    public boolean forEachWhile(FloatDoublePredicate action) {
        return buckets.forEachWhile((key, bucket) -> bucket.forEachWhile(value -> action.test(key, value)));
    }

    @Override
    public boolean removeIf(FloatDoublePredicate filter) {
        int before = size;
        for (Float2ObjCursor<DoubleHashSet> cursor = buckets.cursor(); cursor.hasNext();) {
            cursor.next();
            float key = cursor.key();
            DoubleHashSet bucket = cursor.value();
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
                || o instanceof Float2DoubleSetMultimap other && size == other.size && buckets.equals(other.buckets);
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
