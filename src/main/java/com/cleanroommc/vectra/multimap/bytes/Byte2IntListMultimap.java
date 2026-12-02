/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.multimap.bytes;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.function.ByteIntConsumer;
import com.cleanroommc.vectra.api.function.ByteIntPredicate;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjCursor;
import com.cleanroommc.vectra.api.multimap.bytes.Byte2IntMultimap;
import com.cleanroommc.vectra.internal.IntBucketView;
import com.cleanroommc.vectra.list.ints.IntArrayList;
import com.cleanroommc.vectra.map.bytes.Byte2ObjHashMap;

import java.util.stream.IntStream;

/**
 * {@link Byte2IntMultimap} backed by a {@link Byte2ObjHashMap} of array lists, so each key keeps its values in insertion order, duplicates included. The multimap drops a key's bucket once its
 * last value goes.
 *
 * <p>Modifying the multimap while iterating it, or from inside a callback, is undefined.
 */
public final class Byte2IntListMultimap implements Byte2IntMultimap {

    private final Byte2ObjHashMap<IntArrayList> buckets;

    private int size;

    /**
     * Creates an empty multimap.
     */
    public Byte2IntListMultimap() {
        buckets = new Byte2ObjHashMap<>();
    }

    /**
     * Creates an empty multimap that holds {@code expectedKeys} keys before it resizes.
     *
     * @param expectedKeys the number of keys to expect
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Byte2IntListMultimap(int expectedKeys) {
        buckets = new Byte2ObjHashMap<>(expectedKeys);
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
    public boolean containsKey(byte key) {
        return buckets.containsKey(key);
    }

    @Override
    public boolean containsEntry(byte key, int value) {
        IntArrayList bucket = buckets.get(key);
        return bucket != null && bucket.contains(value);
    }

    @Override
    public int count(byte key) {
        IntArrayList bucket = buckets.get(key);
        return bucket == null ? 0 : bucket.size();
    }

    @Override
    public IntCollection get(byte key) {
        return new IntBucketView(() -> buckets.get(key));
    }

    @Override
    public boolean put(byte key, int value) {
        buckets.computeIfAbsent(key, k -> new IntArrayList()).add(value);
        size++;
        return true;
    }

    @Override
    public boolean remove(byte key, int value) {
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
    public int removeAll(byte key) {
        IntArrayList bucket = buckets.remove(key);
        if (bucket == null) {
            return 0;
        }
        size -= bucket.size();
        return bucket.size();
    }

    @Override
    public void forEach(ByteIntConsumer action) {
        buckets.forEach((key, bucket) -> bucket.forEach(value -> action.accept(key, value)));
    }

    @Override
    public boolean forEachWhile(ByteIntPredicate action) {
        return buckets.forEachWhile((key, bucket) -> bucket.forEachWhile(value -> action.test(key, value)));
    }

    @Override
    public boolean removeIf(ByteIntPredicate filter) {
        int before = size;
        for (Byte2ObjCursor<IntArrayList> cursor = buckets.cursor(); cursor.hasNext();) {
            cursor.next();
            byte key = cursor.key();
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
                || o instanceof Byte2IntListMultimap other && size == other.size && buckets.equals(other.buckets);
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
