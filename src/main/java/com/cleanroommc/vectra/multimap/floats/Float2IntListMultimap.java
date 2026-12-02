/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.multimap.floats;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.function.FloatIntConsumer;
import com.cleanroommc.vectra.api.function.FloatIntPredicate;
import com.cleanroommc.vectra.api.map.floats.Float2ObjCursor;
import com.cleanroommc.vectra.api.multimap.floats.Float2IntMultimap;
import com.cleanroommc.vectra.internal.IntBucketView;
import com.cleanroommc.vectra.list.ints.IntArrayList;
import com.cleanroommc.vectra.map.floats.Float2ObjHashMap;

import java.util.stream.DoubleStream;

/**
 * {@link Float2IntMultimap} backed by a {@link Float2ObjHashMap} of array lists, so each key keeps its values in insertion order, duplicates included. The multimap drops a key's bucket once its
 * last value goes.
 *
 * <p>Modifying the multimap while iterating it, or from inside a callback, is undefined.
 */
public final class Float2IntListMultimap implements Float2IntMultimap {

    private final Float2ObjHashMap<IntArrayList> buckets;

    private int size;

    /**
     * Creates an empty multimap.
     */
    public Float2IntListMultimap() {
        buckets = new Float2ObjHashMap<>();
    }

    /**
     * Creates an empty multimap that holds {@code expectedKeys} keys before it resizes.
     *
     * @param expectedKeys the number of keys to expect
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Float2IntListMultimap(int expectedKeys) {
        buckets = new Float2ObjHashMap<>(expectedKeys);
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
    public boolean containsEntry(float key, int value) {
        IntArrayList bucket = buckets.get(key);
        return bucket != null && bucket.contains(value);
    }

    @Override
    public int count(float key) {
        IntArrayList bucket = buckets.get(key);
        return bucket == null ? 0 : bucket.size();
    }

    @Override
    public IntCollection get(float key) {
        return new IntBucketView(() -> buckets.get(key));
    }

    @Override
    public boolean put(float key, int value) {
        buckets.computeIfAbsent(key, k -> new IntArrayList()).add(value);
        size++;
        return true;
    }

    @Override
    public boolean remove(float key, int value) {
        IntArrayList bucket = buckets.get(key);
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
        IntArrayList bucket = buckets.remove(key);
        if (bucket == null) {
            return 0;
        }
        size -= bucket.size();
        return bucket.size();
    }

    @Override
    public void forEach(FloatIntConsumer action) {
        buckets.forEach((key, bucket) -> bucket.forEach(value -> action.accept(key, value)));
    }

    @Override
    public boolean forEachWhile(FloatIntPredicate action) {
        return buckets.forEachWhile((key, bucket) -> bucket.forEachWhile(value -> action.test(key, value)));
    }

    @Override
    public boolean removeIf(FloatIntPredicate filter) {
        int before = size;
        for (Float2ObjCursor<IntArrayList> cursor = buckets.cursor(); cursor.hasNext();) {
            cursor.next();
            float key = cursor.key();
            IntArrayList bucket = cursor.value();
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
                || o instanceof Float2IntListMultimap other && size == other.size && buckets.equals(other.buckets);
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
