/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.multimap.doubles;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.function.DoubleObjConsumer;
import com.cleanroommc.vectra.api.function.DoubleObjPredicate;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjCursor;
import com.cleanroommc.vectra.api.multimap.doubles.Double2ObjMultimap;
import com.cleanroommc.vectra.internal.ObjBucketView;
import com.cleanroommc.vectra.list.objs.ObjArrayList;
import com.cleanroommc.vectra.map.doubles.Double2ObjHashMap;

import java.util.Objects;
import java.util.stream.DoubleStream;

/**
 * {@link Double2ObjMultimap} backed by a {@link Double2ObjHashMap} of array lists, so each key keeps its values in insertion order, duplicates included. The multimap drops a key's bucket once its
 * last value goes.
 *
 * <p>Modifying the multimap while iterating it, or from inside a callback, is undefined.
 *
 * @param <V> the value type
 */
public final class Double2ObjListMultimap<V> implements Double2ObjMultimap<V> {

    private final Double2ObjHashMap<ObjArrayList<V>> buckets;

    private int size;

    /**
     * Creates an empty multimap.
     */
    public Double2ObjListMultimap() {
        buckets = new Double2ObjHashMap<>();
    }

    /**
     * Creates an empty multimap that holds {@code expectedKeys} keys before it resizes.
     *
     * @param expectedKeys the number of keys to expect
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Double2ObjListMultimap(int expectedKeys) {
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
    public boolean containsEntry(double key, V value) {
        ObjArrayList<V> bucket = buckets.get(key);
        return bucket != null && bucket.contains(value);
    }

    @Override
    public int count(double key) {
        ObjArrayList<V> bucket = buckets.get(key);
        return bucket == null ? 0 : bucket.size();
    }

    @Override
    public ObjCollection<V> get(double key) {
        return new ObjBucketView<>(() -> buckets.get(key));
    }

    @Override
    public boolean put(double key, V value) {
        Objects.requireNonNull(value);
        buckets.computeIfAbsent(key, k -> new ObjArrayList<>()).add(value);
        size++;
        return true;
    }

    @Override
    public boolean remove(double key, V value) {
        ObjArrayList<V> bucket = buckets.get(key);
        if (bucket == null || !bucket.remove(value)) {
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
        ObjArrayList<V> bucket = buckets.remove(key);
        if (bucket == null) {
            return 0;
        }
        size -= bucket.size();
        return bucket.size();
    }

    @Override
    public void forEach(DoubleObjConsumer<? super V> action) {
        buckets.forEach((key, bucket) -> bucket.forEach(value -> action.accept(key, value)));
    }

    @Override
    public boolean forEachWhile(DoubleObjPredicate<? super V> action) {
        return buckets.forEachWhile((key, bucket) -> bucket.forEachWhile(value -> action.test(key, value)));
    }

    @Override
    public boolean removeIf(DoubleObjPredicate<? super V> filter) {
        int before = size;
        for (Double2ObjCursor<ObjArrayList<V>> cursor = buckets.cursor(); cursor.hasNext();) {
            cursor.next();
            double key = cursor.key();
            ObjArrayList<V> bucket = cursor.value();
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
                || o instanceof Double2ObjListMultimap<?> other && size == other.size && buckets.equals(other.buckets);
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
