/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.multimap.chars;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.function.CharFloatConsumer;
import com.cleanroommc.vectra.api.function.CharFloatPredicate;
import com.cleanroommc.vectra.api.map.chars.Char2ObjCursor;
import com.cleanroommc.vectra.api.multimap.chars.Char2FloatMultimap;
import com.cleanroommc.vectra.internal.FloatBucketView;
import com.cleanroommc.vectra.list.floats.FloatArrayList;
import com.cleanroommc.vectra.map.chars.Char2ObjHashMap;

import java.util.stream.IntStream;

/**
 * {@link Char2FloatMultimap} backed by a {@link Char2ObjHashMap} of array lists, so each key keeps its values in insertion order, duplicates included. The multimap drops a key's bucket once its
 * last value goes.
 *
 * <p>Modifying the multimap while iterating it, or from inside a callback, is undefined.
 */
public final class Char2FloatListMultimap implements Char2FloatMultimap {

    private final Char2ObjHashMap<FloatArrayList> buckets;

    private int size;

    /**
     * Creates an empty multimap.
     */
    public Char2FloatListMultimap() {
        buckets = new Char2ObjHashMap<>();
    }

    /**
     * Creates an empty multimap that holds {@code expectedKeys} keys before it resizes.
     *
     * @param expectedKeys the number of keys to expect
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Char2FloatListMultimap(int expectedKeys) {
        buckets = new Char2ObjHashMap<>(expectedKeys);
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
    public boolean containsKey(char key) {
        return buckets.containsKey(key);
    }

    @Override
    public boolean containsEntry(char key, float value) {
        FloatArrayList bucket = buckets.get(key);
        return bucket != null && bucket.contains(value);
    }

    @Override
    public int count(char key) {
        FloatArrayList bucket = buckets.get(key);
        return bucket == null ? 0 : bucket.size();
    }

    @Override
    public FloatCollection get(char key) {
        return new FloatBucketView(() -> buckets.get(key));
    }

    @Override
    public boolean put(char key, float value) {
        buckets.computeIfAbsent(key, k -> new FloatArrayList()).add(value);
        size++;
        return true;
    }

    @Override
    public boolean remove(char key, float value) {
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
    public int removeAll(char key) {
        FloatArrayList bucket = buckets.remove(key);
        if (bucket == null) {
            return 0;
        }
        size -= bucket.size();
        return bucket.size();
    }

    @Override
    public void forEach(CharFloatConsumer action) {
        buckets.forEach((key, bucket) -> bucket.forEach(value -> action.accept(key, value)));
    }

    @Override
    public boolean forEachWhile(CharFloatPredicate action) {
        return buckets.forEachWhile((key, bucket) -> bucket.forEachWhile(value -> action.test(key, value)));
    }

    @Override
    public boolean removeIf(CharFloatPredicate filter) {
        int before = size;
        for (Char2ObjCursor<FloatArrayList> cursor = buckets.cursor(); cursor.hasNext();) {
            cursor.next();
            char key = cursor.key();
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
                || o instanceof Char2FloatListMultimap other && size == other.size && buckets.equals(other.buckets);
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
