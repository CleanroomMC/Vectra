/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.multimap.doubles;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.function.DoubleShortConsumer;
import com.cleanroommc.vectra.api.function.DoubleShortPredicate;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjCursor;
import com.cleanroommc.vectra.api.multimap.doubles.Double2ShortMultimap;
import com.cleanroommc.vectra.internal.ShortBucketView;
import com.cleanroommc.vectra.list.shorts.ShortArrayList;
import com.cleanroommc.vectra.map.doubles.Double2ObjHashMap;

import java.util.stream.DoubleStream;

/**
 * {@link Double2ShortMultimap} backed by a {@link Double2ObjHashMap} of array lists, so each key keeps its values in insertion order, duplicates included. The multimap drops a key's bucket once its
 * last value goes.
 *
 * <p>Modifying the multimap while iterating it, or from inside a callback, is undefined.
 */
public final class Double2ShortListMultimap implements Double2ShortMultimap {

    private final Double2ObjHashMap<ShortArrayList> buckets;

    private int size;

    /**
     * Creates an empty multimap.
     */
    public Double2ShortListMultimap() {
        buckets = new Double2ObjHashMap<>();
    }

    /**
     * Creates an empty multimap that holds {@code expectedKeys} keys before it resizes.
     *
     * @param expectedKeys the number of keys to expect
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Double2ShortListMultimap(int expectedKeys) {
        buckets = new Double2ObjHashMap<>(expectedKeys);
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
    public boolean containsEntry(double key, short value) {
        ShortArrayList bucket = buckets.get(key);
        return bucket != null && bucket.contains(value);
    }

    @Override
    public int count(double key) {
        ShortArrayList bucket = buckets.get(key);
        return bucket == null ? 0 : bucket.size();
    }

    @Override
    public ShortCollection get(double key) {
        return new ShortBucketView(() -> buckets.get(key));
    }

    @Override
    public boolean put(double key, short value) {
        buckets.computeIfAbsent(key, k -> new ShortArrayList()).add(value);
        size++;
        return true;
    }

    @Override
    public boolean remove(double key, short value) {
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
    public int removeAll(double key) {
        ShortArrayList bucket = buckets.remove(key);
        if (bucket == null) {
            return 0;
        }
        size -= bucket.size();
        return bucket.size();
    }

    @Override
    public void forEach(DoubleShortConsumer action) {
        buckets.forEach((key, bucket) -> bucket.forEach(value -> action.accept(key, value)));
    }

    @Override
    public boolean forEachWhile(DoubleShortPredicate action) {
        return buckets.forEachWhile((key, bucket) -> bucket.forEachWhile(value -> action.test(key, value)));
    }

    @Override
    public boolean removeIf(DoubleShortPredicate filter) {
        int before = size;
        for (Double2ObjCursor<ShortArrayList> cursor = buckets.cursor(); cursor.hasNext();) {
            cursor.next();
            double key = cursor.key();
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
                || o instanceof Double2ShortListMultimap other && size == other.size && buckets.equals(other.buckets);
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
