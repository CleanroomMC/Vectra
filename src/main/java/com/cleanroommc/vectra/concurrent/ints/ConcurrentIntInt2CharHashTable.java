/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.ints;

import com.cleanroommc.vectra.api.function.IntIntCharConsumer;
import com.cleanroommc.vectra.api.function.IntIntToCharFunction;
import com.cleanroommc.vectra.api.table.ints.IntInt2CharTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2CharHashMap;
import com.cleanroommc.vectra.internal.Contracts;

/**
 * Each cell uses one packed long key. Single-cell operations are atomic. A mapping function runs once per call, and
 * other writes to its cell wait for it. Traversals are weakly consistent and cursors take a snapshot.
 */
public final class ConcurrentIntInt2CharHashTable implements IntInt2CharTable, Concurrent {

    private final ConcurrentLong2CharHashMap map;

    public ConcurrentIntInt2CharHashTable() {
        map = new ConcurrentLong2CharHashMap();
    }

    public ConcurrentIntInt2CharHashTable(int expectedSize) {
        map = new ConcurrentLong2CharHashMap(expectedSize);
    }

    private static long key(int row, int column) {
        return (long) row << 32 | (column & 0xFFFFFFFFL);
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public char get(int row, int column) {
        return map.get(key(row, column));
    }

    @Override
    public char getOrDefault(int row, int column, char fallback) {
        return map.getOrDefault(key(row, column), fallback);
    }

    @Override
    public boolean contains(int row, int column) {
        return map.containsKey(key(row, column));
    }

    @Override
    public char put(int row, int column, char value) {
        return map.put(key(row, column), value);
    }

    @Override
    public char remove(int row, int column) {
        return map.remove(key(row, column));
    }

    @Override
    public char addAndGet(int row, int column, char delta) {
        return map.addAndGet(key(row, column), delta);
    }

    @Override
    public char computeIfAbsent(int row, int column, IntIntToCharFunction mapping) {
        return map.computeIfAbsent(key(row, column), _ -> mapping.applyAsChar(row, column));
    }

    @Override
    public void forEach(IntIntCharConsumer action) {
        map.forEach((k, v) -> action.accept((int) (k >> 32), (int) k, v));
    }

    @Override
    public IntInt2CharTableCursor cursor() {
        var cursor = map.cursor();
        return new IntInt2CharTableCursor() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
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
