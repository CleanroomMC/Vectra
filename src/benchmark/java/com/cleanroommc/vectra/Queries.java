/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import java.util.SplittableRandom;

public final class Queries {

    private Queries() { }

    public static int lookup(SplittableRandom random, int size, int length, int hitRate) {
        return random.nextInt(100) < hitRate ? random.nextInt(size) : random.nextInt(size, length);
    }

    /**
     * Returns a power of two of at least 2<sup>16</sup> queries and at least one per entry, so large maps run out of
     * cache instead of reusing a small hot set.
     *
     * @param size the number of entries in the map
     * @return the number of queries to draw
     */
    public static int length(int size) {
        return 1 << Math.max(16, 32 - Integer.numberOfLeadingZeros(size - 1));
    }

}
