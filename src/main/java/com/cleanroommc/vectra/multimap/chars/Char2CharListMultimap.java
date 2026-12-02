/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.multimap.chars;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.function.CharCharConsumer;
import com.cleanroommc.vectra.api.function.CharCharPredicate;
import com.cleanroommc.vectra.api.map.chars.Char2ObjCursor;
import com.cleanroommc.vectra.api.multimap.chars.Char2CharMultimap;
import com.cleanroommc.vectra.internal.CharBucketView;
import com.cleanroommc.vectra.list.chars.CharArrayList;
import com.cleanroommc.vectra.map.chars.Char2ObjHashMap;

import java.util.stream.IntStream;

/**
 * {@link Char2CharMultimap} backed by a {@link Char2ObjHashMap} of array lists, so each key keeps its values in insertion order, duplicates included. The multimap drops a key's bucket once its
 * last value goes.
 *
 * <p>Modifying the multimap while iterating it, or from inside a callback, is undefined.
 */
public final class Char2CharListMultimap implements Char2CharMultimap {

    private final Char2ObjHashMap<CharArrayList> buckets;

    private int size;

    /**
     * Creates an empty multimap.
     */
    public Char2CharListMultimap() {
        buckets = new Char2ObjHashMap<>();
    }

    /**
     * Creates an empty multimap that holds {@code expectedKeys} keys before it resizes.
     *
     * @param expectedKeys the number of keys to expect
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Char2CharListMultimap(int expectedKeys) {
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
    public boolean containsEntry(char key, char value) {
        CharArrayList bucket = buckets.get(key);
        return bucket != null && bucket.contains(value);
    }

    @Override
    public int count(char key) {
        CharArrayList bucket = buckets.get(key);
        return bucket == null ? 0 : bucket.size();
    }

    @Override
    public CharCollection get(char key) {
        return new CharBucketView(() -> buckets.get(key));
    }

    @Override
    public boolean put(char key, char value) {
        buckets.computeIfAbsent(key, k -> new CharArrayList()).add(value);
        size++;
        return true;
    }

    @Override
    public boolean remove(char key, char value) {
        CharArrayList bucket = buckets.get(key);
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
        CharArrayList bucket = buckets.remove(key);
        if (bucket == null) {
            return 0;
        }
        size -= bucket.size();
        return bucket.size();
    }

    @Override
    public void forEach(CharCharConsumer action) {
        buckets.forEach((key, bucket) -> bucket.forEach(value -> action.accept(key, value)));
    }

    @Override
    public boolean forEachWhile(CharCharPredicate action) {
        return buckets.forEachWhile((key, bucket) -> bucket.forEachWhile(value -> action.test(key, value)));
    }

    @Override
    public boolean removeIf(CharCharPredicate filter) {
        int before = size;
        for (Char2ObjCursor<CharArrayList> cursor = buckets.cursor(); cursor.hasNext();) {
            cursor.next();
            char key = cursor.key();
            CharArrayList bucket = cursor.value();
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
                || o instanceof Char2CharListMultimap other && size == other.size && buckets.equals(other.buckets);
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
