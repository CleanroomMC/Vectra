/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.ints;

import com.cleanroommc.vectra.api.function.IntIntIntConsumer;
import com.cleanroommc.vectra.api.table.ints.IntInt2IntTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2IntHashMap;
import com.cleanroommc.vectra.internal.Contracts;

import java.util.function.IntBinaryOperator;

/**
 * Each cell uses one packed long key. Single-cell operations are atomic. A mapping function runs once per call, and
 * other writes to its cell wait for it. Traversals are weakly consistent and cursors take a snapshot.
 */
public final class ConcurrentIntInt2IntHashTable implements IntInt2IntTable, Concurrent {

    private final ConcurrentLong2IntHashMap map;

    public ConcurrentIntInt2IntHashTable() {
        map = new ConcurrentLong2IntHashMap();
    }

    public ConcurrentIntInt2IntHashTable(int expectedSize) {
        map = new ConcurrentLong2IntHashMap(expectedSize);
    }

    private static long key(int row, int column) {
        return (long) row << 32 | (column & 0xFFFFFFFFL);
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public int get(int row, int column) {
        return map.get(key(row, column));
    }

    @Override
    public int getOrDefault(int row, int column, int fallback) {
        return map.getOrDefault(key(row, column), fallback);
    }

    @Override
    public boolean contains(int row, int column) {
        return map.containsKey(key(row, column));
    }

    @Override
    public int put(int row, int column, int value) {
        return map.put(key(row, column), value);
    }

    @Override
    public int remove(int row, int column) {
        return map.remove(key(row, column));
    }

    @Override
    public int addAndGet(int row, int column, int delta) {
        return map.addAndGet(key(row, column), delta);
    }

    @Override
    public int computeIfAbsent(int row, int column, IntBinaryOperator mapping) {
        return map.computeIfAbsent(key(row, column), _ -> mapping.applyAsInt(row, column));
    }

    @Override
    public void forEach(IntIntIntConsumer action) {
        map.forEach((k, v) -> action.accept((int) (k >> 32), (int) k, v));
    }

    @Override
    public IntInt2IntTableCursor cursor() {
        var cursor = map.cursor();
        return new IntInt2IntTableCursor() {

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
            public int value() {
                return cursor.value();
            }

            @Override
            public void value(int value) {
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
