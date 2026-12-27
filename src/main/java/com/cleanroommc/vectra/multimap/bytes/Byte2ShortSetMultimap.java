/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.multimap.bytes;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.function.ByteShortConsumer;
import com.cleanroommc.vectra.api.function.ByteShortPredicate;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjCursor;
import com.cleanroommc.vectra.api.multimap.bytes.Byte2ShortMultimap;
import com.cleanroommc.vectra.internal.ShortBucketView;
import com.cleanroommc.vectra.map.bytes.Byte2ObjHashMap;
import com.cleanroommc.vectra.set.shorts.ShortHashSet;

import java.util.stream.IntStream;

/**
 * {@link Byte2ShortMultimap} backed by a {@link Byte2ObjHashMap} of hash sets, so each key holds each value at most once. The multimap drops a key's bucket once its
 * last value goes.
 *
 * <p>Modifying the multimap while iterating it, or from inside a callback, is undefined.
 */
public final class Byte2ShortSetMultimap implements Byte2ShortMultimap {

    private final Byte2ObjHashMap<ShortHashSet> buckets;

    private int size;

    /**
     * Creates an empty multimap.
     */
    public Byte2ShortSetMultimap() {
        buckets = new Byte2ObjHashMap<>();
    }

    /**
     * Creates an empty multimap that holds {@code expectedKeys} keys before it resizes.
     *
     * @param expectedKeys the number of keys to expect
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Byte2ShortSetMultimap(int expectedKeys) {
        buckets = new Byte2ObjHashMap<>(expectedKeys);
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
    public boolean containsKey(byte key) {
        return buckets.containsKey(key);
    }

    @Override
    public boolean containsEntry(byte key, short value) {
        ShortHashSet bucket = buckets.get(key);
        return bucket != null && bucket.contains(value);
    }

    @Override
    public int count(byte key) {
        ShortHashSet bucket = buckets.get(key);
        return bucket == null ? 0 : bucket.size();
    }

    @Override
    public ShortCollection get(byte key) {
        return new ShortBucketView(() -> buckets.get(key));
    }

    @Override
    public boolean put(byte key, short value) {
        if (!buckets.computeIfAbsent(key, k -> new ShortHashSet()).add(value)) {
            return false;
        }
        size++;
        return true;
    }

    @Override
    public boolean remove(byte key, short value) {
        ShortHashSet bucket = buckets.get(key);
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
        ShortHashSet bucket = buckets.remove(key);
        if (bucket == null) {
            return 0;
        }
        size -= bucket.size();
        return bucket.size();
    }

    @Override
    public void forEach(ByteShortConsumer action) {
        buckets.forEach((key, bucket) -> bucket.forEach(value -> action.accept(key, value)));
    }

    @Override
    public boolean forEachWhile(ByteShortPredicate action) {
        return buckets.forEachWhile((key, bucket) -> bucket.forEachWhile(value -> action.test(key, value)));
    }

    @Override
    public boolean removeIf(ByteShortPredicate filter) {
        int before = size;
        for (Byte2ObjCursor<ShortHashSet> cursor = buckets.cursor(); cursor.hasNext();) {
            cursor.next();
            byte key = cursor.key();
            ShortHashSet bucket = cursor.value();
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
                || o instanceof Byte2ShortSetMultimap other && size == other.size && buckets.equals(other.buckets);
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
