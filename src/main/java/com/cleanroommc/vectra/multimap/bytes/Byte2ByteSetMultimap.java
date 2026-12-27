/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.multimap.bytes;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.function.ByteByteConsumer;
import com.cleanroommc.vectra.api.function.ByteBytePredicate;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjCursor;
import com.cleanroommc.vectra.api.multimap.bytes.Byte2ByteMultimap;
import com.cleanroommc.vectra.internal.ByteBucketView;
import com.cleanroommc.vectra.map.bytes.Byte2ObjHashMap;
import com.cleanroommc.vectra.set.bytes.ByteHashSet;

import java.util.stream.IntStream;

/**
 * {@link Byte2ByteMultimap} backed by a {@link Byte2ObjHashMap} of hash sets, so each key holds each value at most once. The multimap drops a key's bucket once its
 * last value goes.
 *
 * <p>Modifying the multimap while iterating it, or from inside a callback, is undefined.
 */
public final class Byte2ByteSetMultimap implements Byte2ByteMultimap {

    private final Byte2ObjHashMap<ByteHashSet> buckets;

    private int size;

    /**
     * Creates an empty multimap.
     */
    public Byte2ByteSetMultimap() {
        buckets = new Byte2ObjHashMap<>();
    }

    /**
     * Creates an empty multimap that holds {@code expectedKeys} keys before it resizes.
     *
     * @param expectedKeys the number of keys to expect
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Byte2ByteSetMultimap(int expectedKeys) {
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
    public boolean containsEntry(byte key, byte value) {
        ByteHashSet bucket = buckets.get(key);
        return bucket != null && bucket.contains(value);
    }

    @Override
    public int count(byte key) {
        ByteHashSet bucket = buckets.get(key);
        return bucket == null ? 0 : bucket.size();
    }

    @Override
    public ByteCollection get(byte key) {
        return new ByteBucketView(() -> buckets.get(key));
    }

    @Override
    public boolean put(byte key, byte value) {
        if (!buckets.computeIfAbsent(key, k -> new ByteHashSet()).add(value)) {
            return false;
        }
        size++;
        return true;
    }

    @Override
    public boolean remove(byte key, byte value) {
        ByteHashSet bucket = buckets.get(key);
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
        ByteHashSet bucket = buckets.remove(key);
        if (bucket == null) {
            return 0;
        }
        size -= bucket.size();
        return bucket.size();
    }

    @Override
    public void forEach(ByteByteConsumer action) {
        buckets.forEach((key, bucket) -> bucket.forEach(value -> action.accept(key, value)));
    }

    @Override
    public boolean forEachWhile(ByteBytePredicate action) {
        return buckets.forEachWhile((key, bucket) -> bucket.forEachWhile(value -> action.test(key, value)));
    }

    @Override
    public boolean removeIf(ByteBytePredicate filter) {
        int before = size;
        for (Byte2ObjCursor<ByteHashSet> cursor = buckets.cursor(); cursor.hasNext();) {
            cursor.next();
            byte key = cursor.key();
            ByteHashSet bucket = cursor.value();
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
                || o instanceof Byte2ByteSetMultimap other && size == other.size && buckets.equals(other.buckets);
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
