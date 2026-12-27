/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.ints;

import com.cleanroommc.vectra.api.function.IntIntLongConsumer;
import com.cleanroommc.vectra.api.function.IntIntToLongFunction;
import com.cleanroommc.vectra.api.table.ints.IntInt2LongTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2LongHashMap;
import com.cleanroommc.vectra.internal.Contracts;

/**
 * Each cell uses one packed long key. Single-cell operations are atomic. A mapping function runs once per call, and
 * other writes to its cell wait for it. Traversals are weakly consistent and cursors take a snapshot.
 */
public final class ConcurrentIntInt2LongHashTable implements IntInt2LongTable, Concurrent {

    private final ConcurrentLong2LongHashMap map;

    public ConcurrentIntInt2LongHashTable() {
        map = new ConcurrentLong2LongHashMap();
    }

    public ConcurrentIntInt2LongHashTable(int expectedSize) {
        map = new ConcurrentLong2LongHashMap(expectedSize);
    }

    private static long key(int row, int column) {
        return (long) row << 32 | (column & 0xFFFFFFFFL);
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public long get(int row, int column) {
        return map.get(key(row, column));
    }

    @Override
    public long getOrDefault(int row, int column, long fallback) {
        return map.getOrDefault(key(row, column), fallback);
    }

    @Override
    public boolean contains(int row, int column) {
        return map.containsKey(key(row, column));
    }

    @Override
    public long put(int row, int column, long value) {
        return map.put(key(row, column), value);
    }

    @Override
    public long remove(int row, int column) {
        return map.remove(key(row, column));
    }

    @Override
    public long addAndGet(int row, int column, long delta) {
        return map.addAndGet(key(row, column), delta);
    }

    @Override
    public long computeIfAbsent(int row, int column, IntIntToLongFunction mapping) {
        return map.computeIfAbsent(key(row, column), _ -> mapping.applyAsLong(row, column));
    }

    @Override
    public void forEach(IntIntLongConsumer action) {
        map.forEach((k, v) -> action.accept((int) (k >> 32), (int) k, v));
    }

    @Override
    public IntInt2LongTableCursor cursor() {
        var cursor = map.cursor();
        return new IntInt2LongTableCursor() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
