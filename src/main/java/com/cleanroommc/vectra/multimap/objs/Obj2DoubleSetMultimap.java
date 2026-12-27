/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.multimap.objs;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.function.ObjDoublePredicate;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.multimap.objs.Obj2DoubleMultimap;
import com.cleanroommc.vectra.internal.DoubleBucketView;
import com.cleanroommc.vectra.map.objs.Obj2ObjHashMap;
import com.cleanroommc.vectra.set.doubles.DoubleHashSet;

import java.util.Objects;
import java.util.function.ObjDoubleConsumer;
import java.util.stream.Stream;

/**
 * {@link Obj2DoubleMultimap} backed by a {@link Obj2ObjHashMap} of hash sets, so each key holds each value at most once. The multimap drops a key's bucket once its
 * last value goes.
 *
 * <p>Modifying the multimap while iterating it, or from inside a callback, is undefined.
 *
 * @param <K> the key type
 */
public final class Obj2DoubleSetMultimap<K> implements Obj2DoubleMultimap<K> {

    private final Obj2ObjHashMap<K, DoubleHashSet> buckets;

    private int size;

    /**
     * Creates an empty multimap.
     */
    public Obj2DoubleSetMultimap() {
        buckets = new Obj2ObjHashMap<>();
    }

    /**
     * Creates an empty multimap that holds {@code expectedKeys} keys before it resizes.
     *
     * @param expectedKeys the number of keys to expect
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Obj2DoubleSetMultimap(int expectedKeys) {
        buckets = new Obj2ObjHashMap<>(expectedKeys);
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
    public boolean containsKey(K key) {
        return buckets.containsKey(key);
    }

    @Override
    public boolean containsEntry(K key, double value) {
        DoubleHashSet bucket = buckets.get(key);
        return bucket != null && bucket.contains(value);
    }

    @Override
    public int count(K key) {
        DoubleHashSet bucket = buckets.get(key);
        return bucket == null ? 0 : bucket.size();
    }

    @Override
    public DoubleCollection get(K key) {
        return new DoubleBucketView(() -> buckets.get(key));
    }

    @Override
    public boolean put(K key, double value) {
        Objects.requireNonNull(key);
        if (!buckets.computeIfAbsent(key, k -> new DoubleHashSet()).add(value)) {
            return false;
        }
        size++;
        return true;
    }

    @Override
    public boolean remove(K key, double value) {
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
    public int removeAll(K key) {
        DoubleHashSet bucket = buckets.remove(key);
        if (bucket == null) {
            return 0;
        }
        size -= bucket.size();
        return bucket.size();
    }

    @Override
    public void forEach(ObjDoubleConsumer<? super K> action) {
        buckets.forEach((key, bucket) -> bucket.forEach(value -> action.accept(key, value)));
    }

    @Override
    public boolean forEachWhile(ObjDoublePredicate<? super K> action) {
        return buckets.forEachWhile((key, bucket) -> bucket.forEachWhile(value -> action.test(key, value)));
    }

    @Override
    public boolean removeIf(ObjDoublePredicate<? super K> filter) {
        int before = size;
        for (Obj2ObjCursor<K, DoubleHashSet> cursor = buckets.cursor(); cursor.hasNext();) {
            cursor.next();
            K key = cursor.key();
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
    public Stream<K> keyStream() {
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
                || o instanceof Obj2DoubleSetMultimap<?> other && size == other.size && buckets.equals(other.buckets);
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
