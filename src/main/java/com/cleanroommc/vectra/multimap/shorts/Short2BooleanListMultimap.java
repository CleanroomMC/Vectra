/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.multimap.shorts;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.function.ShortBooleanConsumer;
import com.cleanroommc.vectra.api.function.ShortBooleanPredicate;
import com.cleanroommc.vectra.api.map.shorts.Short2ObjCursor;
import com.cleanroommc.vectra.api.multimap.shorts.Short2BooleanMultimap;
import com.cleanroommc.vectra.internal.BooleanBucketView;
import com.cleanroommc.vectra.list.booleans.BooleanArrayList;
import com.cleanroommc.vectra.map.shorts.Short2ObjHashMap;

import java.util.stream.IntStream;

/**
 * {@link Short2BooleanMultimap} backed by a {@link Short2ObjHashMap} of array lists, so each key keeps its values in insertion order, duplicates included. The multimap drops a key's bucket once its
 * last value goes.
 *
 * <p>Modifying the multimap while iterating it, or from inside a callback, is undefined.
 */
public final class Short2BooleanListMultimap implements Short2BooleanMultimap {

    private final Short2ObjHashMap<BooleanArrayList> buckets;

    private int size;

    /**
     * Creates an empty multimap.
     */
    public Short2BooleanListMultimap() {
        buckets = new Short2ObjHashMap<>();
    }

    /**
     * Creates an empty multimap that holds {@code expectedKeys} keys before it resizes.
     *
     * @param expectedKeys the number of keys to expect
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Short2BooleanListMultimap(int expectedKeys) {
        buckets = new Short2ObjHashMap<>(expectedKeys);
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
    public boolean containsKey(short key) {
        return buckets.containsKey(key);
    }

    @Override
    public boolean containsEntry(short key, boolean value) {
        BooleanArrayList bucket = buckets.get(key);
        return bucket != null && bucket.contains(value);
    }

    @Override
    public int count(short key) {
        BooleanArrayList bucket = buckets.get(key);
        return bucket == null ? 0 : bucket.size();
    }

    @Override
    public BooleanCollection get(short key) {
        return new BooleanBucketView(() -> buckets.get(key));
    }

    @Override
    public boolean put(short key, boolean value) {
        buckets.computeIfAbsent(key, k -> new BooleanArrayList()).add(value);
        size++;
        return true;
    }

    @Override
    public boolean remove(short key, boolean value) {
        BooleanArrayList bucket = buckets.get(key);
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
    public int removeAll(short key) {
        BooleanArrayList bucket = buckets.remove(key);
        if (bucket == null) {
            return 0;
        }
        size -= bucket.size();
        return bucket.size();
    }

    @Override
    public void forEach(ShortBooleanConsumer action) {
        buckets.forEach((key, bucket) -> bucket.forEach(value -> action.accept(key, value)));
    }

    @Override
    public boolean forEachWhile(ShortBooleanPredicate action) {
        return buckets.forEachWhile((key, bucket) -> bucket.forEachWhile(value -> action.test(key, value)));
    }

    @Override
    public boolean removeIf(ShortBooleanPredicate filter) {
        int before = size;
        for (Short2ObjCursor<BooleanArrayList> cursor = buckets.cursor(); cursor.hasNext();) {
            cursor.next();
            short key = cursor.key();
            BooleanArrayList bucket = cursor.value();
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
                || o instanceof Short2BooleanListMultimap other && size == other.size && buckets.equals(other.buckets);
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
