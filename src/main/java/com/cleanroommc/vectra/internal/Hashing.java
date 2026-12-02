/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

public final class Hashing {

    private Hashing() { }

    /**
     * Spreads {@code x} so its low and high bits both depend on every input bit.
     *
     * @param x the value to spread
     */
    public static int mix(int x) {
        int h = x * 0x9E3779B9;
        return h ^ (h >>> 16);
    }

    /**
     * Spreads {@code x} into an {@code int} whose low and high bits both depend on every input bit.
     *
     * @param x the value to spread
     */
    public static int mix(long x) {
        long h = x * 0x9E3779B97F4A7C15L;
        h ^= h >>> 32;
        return (int) (h ^ (h >>> 16));
    }

    /**
     * {@link #mix(int)} over the bits of {@code x}. Every NaN hashes alike and {@code -0.0f} differs from
     * {@code 0.0f}, as {@link Float#equals} does.
     *
     * @param x the value to spread
     */
    public static int mix(float x) {
        return mix(Float.floatToIntBits(x));
    }

    /**
     * {@link #mix(long)} over the bits of {@code x}. Every NaN hashes alike and {@code -0.0} differs from
     * {@code 0.0}, as {@link Double#equals} does.
     *
     * @param x the value to spread
     */
    public static int mix(double x) {
        return mix(Double.doubleToLongBits(x));
    }

    /**
     * {@link #mix(int)} over {@code 1} for {@code true} and {@code 0} for {@code false}.
     *
     * @param x the value to spread
     */
    public static int mix(boolean x) {
        return mix(x ? 1 : 0);
    }

    /**
     * {@link #mix(int)} with the high bit set. Object maps cache this per slot and use 0 to mark an empty slot. The
     * high bit never reaches a table index.
     *
     * @param x the value to spread
     */
    public static int tag(int x) {
        return mix(x) | Integer.MIN_VALUE;
    }

    public static int tag(int rowHash, int columnHash) {

        // A small multiplier makes adjacent rows of consecutive column IDs overlap.
        return tag(0x85EBCA6B * rowHash + columnHash);
    }

}
