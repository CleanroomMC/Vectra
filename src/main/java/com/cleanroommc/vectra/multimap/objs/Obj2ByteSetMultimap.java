/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.multimap.objs;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.function.ObjByteConsumer;
import com.cleanroommc.vectra.api.function.ObjBytePredicate;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.multimap.objs.Obj2ByteMultimap;
import com.cleanroommc.vectra.internal.ByteBucketView;
import com.cleanroommc.vectra.map.objs.Obj2ObjHashMap;
import com.cleanroommc.vectra.set.bytes.ByteHashSet;

import java.util.Objects;
import java.util.stream.Stream;

/**
 * {@link Obj2ByteMultimap} backed by a {@link Obj2ObjHashMap} of hash sets, so each key holds each value at most once. The multimap drops a key's bucket once its
 * last value goes.
 *
 * <p>Modifying the multimap while iterating it, or from inside a callback, is undefined.
 *
 * @param <K> the key type
 */
public final class Obj2ByteSetMultimap<K> implements Obj2ByteMultimap<K> {

    private final Obj2ObjHashMap<K, ByteHashSet> buckets;

    private int size;

    /**
     * Creates an empty multimap.
     */
    public Obj2ByteSetMultimap() {
        buckets = new Obj2ObjHashMap<>();
    }

    /**
     * Creates an empty multimap that holds {@code expectedKeys} keys before it resizes.
     *
     * @param expectedKeys the number of keys to expect
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Obj2ByteSetMultimap(int expectedKeys) {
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
    public boolean containsEntry(K key, byte value) {
        ByteHashSet bucket = buckets.get(key);
        return bucket != null && bucket.contains(value);
    }

    @Override
    public int count(K key) {
        ByteHashSet bucket = buckets.get(key);
        return bucket == null ? 0 : bucket.size();
    }

    @Override
    public ByteCollection get(K key) {
        return new ByteBucketView(() -> buckets.get(key));
    }

    @Override
    public boolean put(K key, byte value) {
        Objects.requireNonNull(key);
        if (!buckets.computeIfAbsent(key, k -> new ByteHashSet()).add(value)) {
            return false;
        }
        size++;
        return true;
    }

    @Override
    public boolean remove(K key, byte value) {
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
    public int removeAll(K key) {
        ByteHashSet bucket = buckets.remove(key);
        if (bucket == null) {
            return 0;
        }
        size -= bucket.size();
        return bucket.size();
    }

    @Override
    public void forEach(ObjByteConsumer<? super K> action) {
        buckets.forEach((key, bucket) -> bucket.forEach(value -> action.accept(key, value)));
    }

    @Override
    public boolean forEachWhile(ObjBytePredicate<? super K> action) {
        return buckets.forEachWhile((key, bucket) -> bucket.forEachWhile(value -> action.test(key, value)));
    }

    @Override
    public boolean removeIf(ObjBytePredicate<? super K> filter) {
        int before = size;
        for (Obj2ObjCursor<K, ByteHashSet> cursor = buckets.cursor(); cursor.hasNext();) {
            cursor.next();
            K key = cursor.key();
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
                || o instanceof Obj2ByteSetMultimap<?> other && size == other.size && buckets.equals(other.buckets);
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
