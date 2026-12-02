/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import java.util.SplittableRandom;

/**
 * Distinct keys of each element type. Benchmarks that cover {@code int}, {@code long} and object variants address
 * keys by index into one of these, so every variant pays the same pool load.
 */
public final class Pools {

    private Pools() { }

    /**
     * Returns {@code count} distinct random {@code int}s.
     *
     * @param random the source of randomness
     * @param count the number of values
     * @return the values
     */
    public static int[] ints(SplittableRandom random, int count) {
        return random.ints().distinct().limit(count).toArray();
    }

    /**
     * Returns {@code count} distinct random {@code long}s.
     *
     * @param random the source of randomness
     * @param count the number of values
     * @return the values
     */
    public static long[] longs(SplittableRandom random, int count) {
        return random.longs().distinct().limit(count).toArray();
    }

    /**
     * Returns one resource location style name per value, so distinct values give distinct names.
     *
     * @param values the values to name
     * @return the names
     */
    public static String[] names(long[] values) {
        String[] names = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            names[i] = "minecraft:" + Long.toHexString(values[i]);
        }
        return names;
    }

}
