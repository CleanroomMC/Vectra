/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.ints;

import com.cleanroommc.vectra.api.function.IntIntShortConsumer;
import com.cleanroommc.vectra.api.function.IntIntToShortFunction;
import com.cleanroommc.vectra.api.table.ints.IntInt2ShortTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2ShortHashMap;
import com.cleanroommc.vectra.internal.Contracts;

/**
 * Each cell uses one packed long key. Single-cell operations are atomic. A mapping function runs once per call, and
 * other writes to its cell wait for it. Traversals are weakly consistent and cursors take a snapshot.
 */
public final class ConcurrentIntInt2ShortHashTable implements IntInt2ShortTable, Concurrent {

    private final ConcurrentLong2ShortHashMap map;

    public ConcurrentIntInt2ShortHashTable() {
        map = new ConcurrentLong2ShortHashMap();
    }

    public ConcurrentIntInt2ShortHashTable(int expectedSize) {
        map = new ConcurrentLong2ShortHashMap(expectedSize);
    }

    private static long key(int row, int column) {
        return (long) row << 32 | (column & 0xFFFFFFFFL);
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public short get(int row, int column) {
        return map.get(key(row, column));
    }

    @Override
    public short getOrDefault(int row, int column, short fallback) {
        return map.getOrDefault(key(row, column), fallback);
    }

    @Override
    public boolean contains(int row, int column) {
        return map.containsKey(key(row, column));
    }

    @Override
    public short put(int row, int column, short value) {
        return map.put(key(row, column), value);
    }

    @Override
    public short remove(int row, int column) {
        return map.remove(key(row, column));
    }

    @Override
    public short addAndGet(int row, int column, short delta) {
        return map.addAndGet(key(row, column), delta);
    }

    @Override
    public short computeIfAbsent(int row, int column, IntIntToShortFunction mapping) {
        return map.computeIfAbsent(key(row, column), _ -> mapping.applyAsShort(row, column));
    }

    @Override
    public void forEach(IntIntShortConsumer action) {
        map.forEach((k, v) -> action.accept((int) (k >> 32), (int) k, v));
    }

    @Override
    public IntInt2ShortTableCursor cursor() {
        var cursor = map.cursor();
        return new IntInt2ShortTableCursor() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
