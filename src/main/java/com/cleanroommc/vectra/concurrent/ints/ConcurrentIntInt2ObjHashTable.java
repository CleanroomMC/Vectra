/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.ints;

import com.cleanroommc.vectra.api.function.IntIntFunction;
import com.cleanroommc.vectra.api.function.IntIntObjConsumer;
import com.cleanroommc.vectra.api.table.ints.IntInt2ObjTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2ObjHashMap;
import com.cleanroommc.vectra.internal.Contracts;

/**
 * Each cell uses one packed long key. Single-cell operations are atomic. A mapping function runs once per call, and
 * other writes to its cell wait for it. Traversals are weakly consistent and cursors take a snapshot.
 *
 * @param <V> the value type
 */
public final class ConcurrentIntInt2ObjHashTable<V> implements IntInt2ObjTable<V>, Concurrent {

    private final ConcurrentLong2ObjHashMap<V> map;

    public ConcurrentIntInt2ObjHashTable() {
        map = new ConcurrentLong2ObjHashMap<>();
    }

    public ConcurrentIntInt2ObjHashTable(int expectedSize) {
        map = new ConcurrentLong2ObjHashMap<>(expectedSize);
    }

    private static long key(int row, int column) {
        return (long) row << 32 | (column & 0xFFFFFFFFL);
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public V get(int row, int column) {
        return map.get(key(row, column));
    }

    @Override
    public V getOrDefault(int row, int column, V fallback) {
        return map.getOrDefault(key(row, column), fallback);
    }

    @Override
    public boolean contains(int row, int column) {
        return map.containsKey(key(row, column));
    }

    @Override
    public V put(int row, int column, V value) {
        return map.put(key(row, column), value);
    }

    @Override
    public V remove(int row, int column) {
        return map.remove(key(row, column));
    }

    @Override
    public V computeIfAbsent(int row, int column, IntIntFunction<? extends V> mapping) {
        return map.computeIfAbsent(key(row, column), _ -> mapping.apply(row, column));
    }

    @Override
    public void forEach(IntIntObjConsumer<? super V> action) {
        map.forEach((k, v) -> action.accept((int) (k >> 32), (int) k, v));
    }

    @Override
    public IntInt2ObjTableCursor<V> cursor() {
        var cursor = map.cursor();
        return new IntInt2ObjTableCursor<>() {

            @Override
            public boolean hasNext() {
                return cursor.hasNext();
            }

            @Override
            public void next() {
                cursor.next();
            }

            @Override
            public void remove() {
                cursor.remove();
            }

            @Override
            public int row() {
                return (int) (cursor.key() >> 32);
            }

            @Override
            public int column() {
                return (int) cursor.key();
            }

            @Override
            public V value() {
                return cursor.value();
            }

            @Override
            public void value(V value) {
                cursor.value(value);
            }

        };
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.equals(this, o);
    }

    @Override
    public int hashCode() {
        return Contracts.hashCode(this);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

}
