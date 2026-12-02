/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

/**
 * Helpers for linear-probing tables with backward shift deletion. A table of capacity {@code n} keeps its keys in an
 * array of {@code n + 1}. Slot {@code n} holds the zero key, so {@code 0} can mark empty slots.
 */
public final class Linear {

    public static final int MIN_CAPACITY = 8;
    public static final int MAX_CAPACITY = 1 << 30;
    public static final int DEFAULT_CAPACITY = 32;
    public static final int LOW_LOAD_DEFAULT_CAPACITY = 64;

    /**
     * Largest concurrent table with object keys that grows at a quarter full. Short probes keep reads cheap, and churn
     * in a denser small table has every thread probing and writing the few cache lines the others use. Larger tables
     * no longer fit the cache, so they fill to three quarters.
     */
    public static final int SPARSE_CAPACITY = 1 << 18;

    private Linear() { }

    /**
     * Returns the capacity needed to hold {@code expected} entries at a 3/4 load factor.
     *
     * @param expected the number of entries to hold
     */
    public static int capacityFor(int expected) {
        if (expected < 0) {
            throw new IllegalArgumentException("Negative expected size: " + expected);
        }
        long needed = Math.max(MIN_CAPACITY, (long) expected + (expected + 2) / 3);
        if (needed > MAX_CAPACITY) {
            throw new IllegalArgumentException("Expected size too large: " + expected);
        }
        return Integer.highestOneBit((int) needed - 1) << 1;
    }

    /**
     * Smaller tables trade up to twice the slots for shorter miss probes.
     *
     * @param capacity the number of slots in the table
     */
    public static int lowLoadMaxFill(int capacity) {
        return capacity <= 1 << 17 ? (capacity >>> 3) * 3 : maxFill(capacity);
    }

    public static int lowLoadCapacityFor(int expected) {
        int capacity = capacityFor(expected);
        return expected > lowLoadMaxFill(capacity) ? capacity << 1 : capacity;
    }

    /**
     * {@link #lowLoadMaxFill} for single-threaded weak tables, which stop at half its capacity. One step further, a
     * reference array passes 1 MiB, which G1 treats as humongous on a 4 GiB heap, and fills take about twice as long.
     *
     * @param capacity the number of slots in the table
     */
    public static int weakMaxFill(int capacity) {
        return capacity <= 1 << 16 ? lowLoadMaxFill(capacity) : maxFill(capacity);
    }

    public static int weakCapacityFor(int expected) {
        int capacity = capacityFor(expected);
        return expected > weakMaxFill(capacity) ? capacity << 1 : capacity;
    }

    /**
     * Returns the capacity a full low-load or weak table grows to. Small tables grow fourfold to skip every other
     * rehash.
     *
     * @param capacity the number of slots in the table
     */
    public static int lowLoadGrowCapacity(int capacity) {
        return capacity >= LOW_LOAD_DEFAULT_CAPACITY && capacity <= 1 << 15 ? capacity << 2 : capacity << 1;
    }

    /**
     * Returns the capacity of a table that never grows, sized to at most half full. A miss then probes about 2.5 slots,
     * where a table near the 3/4 load probes about 8.5. Past 2<sup>29</sup> entries the largest table takes them at up
     * to a 3/4 load.
     *
     * @param size the number of entries the table holds
     */
    public static int frozenCapacityFor(int size) {
        if (size > maxFill(MAX_CAPACITY)) {
            throw new IllegalArgumentException("Too many entries: " + size);
        }
        if (size > MAX_CAPACITY >> 1) {
            return MAX_CAPACITY;
        }
        return Math.max(MIN_CAPACITY, Integer.highestOneBit(Math.max(1, size) * 2 - 1) << 1);
    }

    public static int maxFill(int capacity) {
        return capacity - (capacity >>> 2);
    }

    /**
     * Returns the fill limit of a concurrent table with object keys, which is a quarter up to
     * {@link #SPARSE_CAPACITY} slots and {@link #maxFill} above.
     *
     * @param capacity the table capacity
     */
    public static int sparseMaxFill(int capacity) {
        return capacity <= SPARSE_CAPACITY ? capacity >>> 2 : maxFill(capacity);
    }

    /**
     * Returns the capacity a concurrent table with object keys needs to hold {@code expected} entries.
     *
     * @param expected the number of entries to hold
     */
    public static int sparseCapacityFor(int expected) {
        int capacity = capacityFor(expected);
        while (sparseMaxFill(capacity) < expected) {
            capacity <<= 1;
        }
        return capacity;
    }

    /**
     * Returns {@code true} if an entry at {@code pos} whose home slot is {@code home} may move back to the freed
     * {@code last} slot without falling before its home.
     *
     * @param last the freed slot
     * @param pos the slot of the entry to move
     * @param home the home slot of that entry
     */
    public static boolean canShift(int last, int pos, int home) {
        return last <= pos ? last >= home || home > pos : last >= home && home > pos;
    }

}
