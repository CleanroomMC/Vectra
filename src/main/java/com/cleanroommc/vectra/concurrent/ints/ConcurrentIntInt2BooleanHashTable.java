/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.ints;

import com.cleanroommc.vectra.api.function.IntIntBooleanConsumer;
import com.cleanroommc.vectra.api.function.IntIntToBooleanFunction;
import com.cleanroommc.vectra.api.table.ints.IntInt2BooleanTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2BooleanHashMap;
import com.cleanroommc.vectra.internal.Contracts;

/**
 * Each cell uses one packed long key. Single-cell operations are atomic. A mapping function runs once per call, and
 * other writes to its cell wait for it. Traversals are weakly consistent and cursors take a snapshot.
 */
public final class ConcurrentIntInt2BooleanHashTable implements IntInt2BooleanTable, Concurrent {

    private final ConcurrentLong2BooleanHashMap map;

    public ConcurrentIntInt2BooleanHashTable() {
        map = new ConcurrentLong2BooleanHashMap();
    }

    public ConcurrentIntInt2BooleanHashTable(int expectedSize) {
        map = new ConcurrentLong2BooleanHashMap(expectedSize);
    }

    private static long key(int row, int column) {
        return (long) row << 32 | (column & 0xFFFFFFFFL);
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean get(int row, int column) {
        return map.get(key(row, column));
    }

    @Override
    public boolean getOrDefault(int row, int column, boolean fallback) {
        return map.getOrDefault(key(row, column), fallback);
    }

    @Override
    public boolean contains(int row, int column) {
        return map.containsKey(key(row, column));
    }

    @Override
    public boolean put(int row, int column, boolean value) {
        return map.put(key(row, column), value);
    }

    @Override
    public boolean flip(int row, int column) {
        return map.flip(key(row, column));
    }

    @Override
    public boolean remove(int row, int column) {
        return map.remove(key(row, column));
    }

    @Override
    public boolean computeIfAbsent(int row, int column, IntIntToBooleanFunction mapping) {
        return map.computeIfAbsent(key(row, column), _ -> mapping.applyAsBoolean(row, column));
    }

    @Override
    public void forEach(IntIntBooleanConsumer action) {
        map.forEach((k, v) -> action.accept((int) (k >> 32), (int) k, v));
    }

    @Override
    public IntInt2BooleanTableCursor cursor() {
        var cursor = map.cursor();
        return new IntInt2BooleanTableCursor() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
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
