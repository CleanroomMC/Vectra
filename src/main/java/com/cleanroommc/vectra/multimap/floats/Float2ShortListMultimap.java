/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.multimap.floats;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.function.FloatShortConsumer;
import com.cleanroommc.vectra.api.function.FloatShortPredicate;
import com.cleanroommc.vectra.api.map.floats.Float2ObjCursor;
import com.cleanroommc.vectra.api.multimap.floats.Float2ShortMultimap;
import com.cleanroommc.vectra.internal.ShortBucketView;
import com.cleanroommc.vectra.list.shorts.ShortArrayList;
import com.cleanroommc.vectra.map.floats.Float2ObjHashMap;

import java.util.stream.DoubleStream;

/**
 * {@link Float2ShortMultimap} backed by a {@link Float2ObjHashMap} of array lists, so each key keeps its values in insertion order, duplicates included. The multimap drops a key's bucket once its
 * last value goes.
 *
 * <p>Modifying the multimap while iterating it, or from inside a callback, is undefined.
 */
public final class Float2ShortListMultimap implements Float2ShortMultimap {

    private final Float2ObjHashMap<ShortArrayList> buckets;

    private int size;

    /**
     * Creates an empty multimap.
     */
    public Float2ShortListMultimap() {
        buckets = new Float2ObjHashMap<>();
    }

    /**
     * Creates an empty multimap that holds {@code expectedKeys} keys before it resizes.
     *
     * @param expectedKeys the number of keys to expect
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Float2ShortListMultimap(int expectedKeys) {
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
    public boolean containsEntry(float key, short value) {
        ShortArrayList bucket = buckets.get(key);
        return bucket != null && bucket.contains(value);
    }

    @Override
    public int count(float key) {
        ShortArrayList bucket = buckets.get(key);
        return bucket == null ? 0 : bucket.size();
    }

    @Override
    public ShortCollection get(float key) {
        return new ShortBucketView(() -> buckets.get(key));
    }

    @Override
    public boolean put(float key, short value) {
        buckets.computeIfAbsent(key, k -> new ShortArrayList()).add(value);
        size++;
        return true;
    }

    @Override
    public boolean remove(float key, short value) {
        ShortArrayList bucket = buckets.get(key);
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
        ShortArrayList bucket = buckets.remove(key);
        if (bucket == null) {
            return 0;
        }
        size -= bucket.size();
        return bucket.size();
    }

    @Override
    public void forEach(FloatShortConsumer action) {
        buckets.forEach((key, bucket) -> bucket.forEach(value -> action.accept(key, value)));
    }

    @Override
    public boolean forEachWhile(FloatShortPredicate action) {
        return buckets.forEachWhile((key, bucket) -> bucket.forEachWhile(value -> action.test(key, value)));
    }

    @Override
    public boolean removeIf(FloatShortPredicate filter) {
        int before = size;
        for (Float2ObjCursor<ShortArrayList> cursor = buckets.cursor(); cursor.hasNext();) {
            cursor.next();
            float key = cursor.key();
            ShortArrayList bucket = cursor.value();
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
                || o instanceof Float2ShortListMultimap other && size == other.size && buckets.equals(other.buckets);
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
