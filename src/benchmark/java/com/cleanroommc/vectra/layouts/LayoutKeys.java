/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.layouts;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.SplittableRandom;

final class LayoutKeys {

    private LayoutKeys() { }

    static int[] randomInts(SplittableRandom random, int count) {
        Set<Integer> seen = new HashSet<>();
        int[] keys = new int[count];
        for (int i = 0; i < count;) {
            int k = random.nextInt();
            if (seen.add(k)) {
                keys[i++] = k;
            }
        }
        return keys;
    }

    /**
     * Chunk-coordinate style keys, a square of x and z packed as 16 bits each, in shuffled order.
     */
    static int[] packedInts(SplittableRandom random, int count) {
        int side = (int) Math.ceil(Math.sqrt(count));
        int[] keys = new int[side * side];
        int i = 0;
        for (int x = -side / 2; x < side - side / 2; x++) {
            for (int z = -side / 2; z < side - side / 2; z++) {
                keys[i++] = x << 16 | (z & 0xFFFF);
            }
        }
        for (int j = keys.length - 1; j > 0; j--) {
            int r = random.nextInt(j + 1);
            int t = keys[j];
            keys[j] = keys[r];
            keys[r] = t;
        }
        return Arrays.copyOf(keys, count);
    }

}
