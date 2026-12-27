/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.ints;

import com.cleanroommc.vectra.api.function.IntIntFloatConsumer;
import com.cleanroommc.vectra.api.function.IntIntToFloatFunction;
import com.cleanroommc.vectra.api.table.ints.IntInt2FloatTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2FloatHashMap;
import com.cleanroommc.vectra.internal.Contracts;

/**
 * Each cell uses one packed long key. Single-cell operations are atomic. A mapping function runs once per call, and
 * other writes to its cell wait for it. Traversals are weakly consistent and cursors take a snapshot.
 */
public final class ConcurrentIntInt2FloatHashTable implements IntInt2FloatTable, Concurrent {

    private final ConcurrentLong2FloatHashMap map;

    public ConcurrentIntInt2FloatHashTable() {
        map = new ConcurrentLong2FloatHashMap();
    }

    public ConcurrentIntInt2FloatHashTable(int expectedSize) {
        map = new ConcurrentLong2FloatHashMap(expectedSize);
    }

    private static long key(int row, int column) {
        return (long) row << 32 | (column & 0xFFFFFFFFL);
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public float get(int row, int column) {
        return map.get(key(row, column));
    }

    @Override
    public float getOrDefault(int row, int column, float fallback) {
        return map.getOrDefault(key(row, column), fallback);
    }

    @Override
    public boolean contains(int row, int column) {
        return map.containsKey(key(row, column));
    }

    @Override
    public float put(int row, int column, float value) {
        return map.put(key(row, column), value);
    }

    @Override
    public float remove(int row, int column) {
        return map.remove(key(row, column));
    }

    @Override
    public float addAndGet(int row, int column, float delta) {
        return map.addAndGet(key(row, column), delta);
    }

    @Override
    public float computeIfAbsent(int row, int column, IntIntToFloatFunction mapping) {
        return map.computeIfAbsent(key(row, column), _ -> mapping.applyAsFloat(row, column));
    }

    @Override
    public void forEach(IntIntFloatConsumer action) {
        map.forEach((k, v) -> action.accept((int) (k >> 32), (int) k, v));
    }

    @Override
    public IntInt2FloatTableCursor cursor() {
        var cursor = map.cursor();
        return new IntInt2FloatTableCursor() {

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
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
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
