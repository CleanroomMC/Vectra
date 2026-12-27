/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.ints;

import com.cleanroommc.vectra.api.function.IntIntByteConsumer;
import com.cleanroommc.vectra.api.function.IntIntToByteFunction;
import com.cleanroommc.vectra.api.table.ints.IntInt2ByteTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2ByteHashMap;
import com.cleanroommc.vectra.internal.Contracts;

/**
 * Each cell uses one packed long key. Single-cell operations are atomic. A mapping function runs once per call, and
 * other writes to its cell wait for it. Traversals are weakly consistent and cursors take a snapshot.
 */
public final class ConcurrentIntInt2ByteHashTable implements IntInt2ByteTable, Concurrent {

    private final ConcurrentLong2ByteHashMap map;

    public ConcurrentIntInt2ByteHashTable() {
        map = new ConcurrentLong2ByteHashMap();
    }

    public ConcurrentIntInt2ByteHashTable(int expectedSize) {
        map = new ConcurrentLong2ByteHashMap(expectedSize);
    }

    private static long key(int row, int column) {
        return (long) row << 32 | (column & 0xFFFFFFFFL);
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public byte get(int row, int column) {
        return map.get(key(row, column));
    }

    @Override
    public byte getOrDefault(int row, int column, byte fallback) {
        return map.getOrDefault(key(row, column), fallback);
    }

    @Override
    public boolean contains(int row, int column) {
        return map.containsKey(key(row, column));
    }

    @Override
    public byte put(int row, int column, byte value) {
        return map.put(key(row, column), value);
    }

    @Override
    public byte remove(int row, int column) {
        return map.remove(key(row, column));
    }

    @Override
    public byte addAndGet(int row, int column, byte delta) {
        return map.addAndGet(key(row, column), delta);
    }

    @Override
    public byte computeIfAbsent(int row, int column, IntIntToByteFunction mapping) {
        return map.computeIfAbsent(key(row, column), _ -> mapping.applyAsByte(row, column));
    }

    @Override
    public void forEach(IntIntByteConsumer action) {
        map.forEach((k, v) -> action.accept((int) (k >> 32), (int) k, v));
    }

    @Override
    public IntInt2ByteTableCursor cursor() {
        var cursor = map.cursor();
        return new IntInt2ByteTableCursor() {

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
            public byte value() {
                return cursor.value();
            }

            @Override
            public void value(byte value) {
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
