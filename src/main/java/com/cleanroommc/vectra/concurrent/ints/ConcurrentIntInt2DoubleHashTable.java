/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.ints;

import com.cleanroommc.vectra.api.function.IntIntDoubleConsumer;
import com.cleanroommc.vectra.api.function.IntIntToDoubleFunction;
import com.cleanroommc.vectra.api.table.ints.IntInt2DoubleTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2DoubleHashMap;
import com.cleanroommc.vectra.internal.Contracts;

/**
 * Each cell uses one packed long key. Single-cell operations are atomic. A mapping function runs once per call, and
 * other writes to its cell wait for it. Traversals are weakly consistent and cursors take a snapshot.
 */
public final class ConcurrentIntInt2DoubleHashTable implements IntInt2DoubleTable, Concurrent {

    private final ConcurrentLong2DoubleHashMap map;

    public ConcurrentIntInt2DoubleHashTable() {
        map = new ConcurrentLong2DoubleHashMap();
    }

    public ConcurrentIntInt2DoubleHashTable(int expectedSize) {
        map = new ConcurrentLong2DoubleHashMap(expectedSize);
    }

    private static long key(int row, int column) {
        return (long) row << 32 | (column & 0xFFFFFFFFL);
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public double get(int row, int column) {
        return map.get(key(row, column));
    }

    @Override
    public double getOrDefault(int row, int column, double fallback) {
        return map.getOrDefault(key(row, column), fallback);
    }

    @Override
    public boolean contains(int row, int column) {
        return map.containsKey(key(row, column));
    }

    @Override
    public double put(int row, int column, double value) {
        return map.put(key(row, column), value);
    }

    @Override
    public double remove(int row, int column) {
        return map.remove(key(row, column));
    }

    @Override
    public double addAndGet(int row, int column, double delta) {
        return map.addAndGet(key(row, column), delta);
    }

    @Override
    public double computeIfAbsent(int row, int column, IntIntToDoubleFunction mapping) {
        return map.computeIfAbsent(key(row, column), _ -> mapping.applyAsDouble(row, column));
    }

    @Override
    public void forEach(IntIntDoubleConsumer action) {
        map.forEach((k, v) -> action.accept((int) (k >> 32), (int) k, v));
    }

    @Override
    public IntInt2DoubleTableCursor cursor() {
        var cursor = map.cursor();
        return new IntInt2DoubleTableCursor() {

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
            public double value() {
                return cursor.value();
            }

            @Override
            public void value(double value) {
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
