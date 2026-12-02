/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import java.util.SplittableRandom;

/**
 * Key generators biased toward edge values.
 */
public final class Keys {

    private static final int[] EDGES = { 0, 1, -1, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE + 1 };
    private static final long[] LONG_EDGES = {
            0, 1, -1, Long.MIN_VALUE, Long.MAX_VALUE, Long.MIN_VALUE + 1, Integer.MIN_VALUE, 1L << 32
    };

    private Keys() { }

    /**
     * Draws from {@code [-range / 2, range / 2)} with a 1 in 8 chance of an edge value.
     *
     * @param random the source of randomness
     * @param range the width of the plain range
     */
    public static int nextInt(SplittableRandom random, int range) {
        return random.nextInt(8) == 0 ? EDGES[random.nextInt(EDGES.length)] : random.nextInt(range) - range / 2;
    }

    /**
     * Draws from {@code [-range / 2, range / 2)} with a 1 in 8 chance of an edge value and a 1 in 8 chance of a draw
     * shifted into the high 32 bits, where packed coordinates keep most of their entropy.
     *
     * @param random the source of randomness
     * @param range the width of the plain range
     */
    public static long nextLong(SplittableRandom random, long range) {
        return switch (random.nextInt(8)) {
            case 0 -> LONG_EDGES[random.nextInt(LONG_EDGES.length)];
            case 1 -> (random.nextLong(range) - range / 2) << 32;
            default -> random.nextLong(range) - range / 2;
        };
    }

    /**
     * Key whose hash collides for every {@code id} with the same {@code id % buckets}.
     */
    public record Collider(int id, int buckets) {

        @Override
        public boolean equals(Object o) {
            return o instanceof Collider other && id == other.id && buckets == other.buckets;
        }

        @Override
        public int hashCode() {
            return Math.floorMod(id, buckets);
        }

    }

}
