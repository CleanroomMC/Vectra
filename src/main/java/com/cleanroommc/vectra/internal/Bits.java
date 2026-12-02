/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

/**
 * Packed {@code boolean} arrays, 64 per {@code long} word. Bit {@code i} lives in word {@code i >>> 6}.
 */
public final class Bits {

    private Bits() { }

    public static int words(int bits) {
        return (bits + 63) >>> 6;
    }

    public static boolean get(long[] words, int i) {
        return (words[i >>> 6] & (1L << i)) != 0;
    }

    /**
     * Writes bit {@code i} and returns {@code value}, so a write can stand where an assignment expression stood.
     *
     * @param words the packed array
     * @param i the bit index
     * @param value the bit to write
     */
    public static boolean set(long[] words, int i, boolean value) {
        if (value) {
            words[i >>> 6] |= 1L << i;
        } else {
            words[i >>> 6] &= ~(1L << i);
        }
        return value;
    }

    /**
     * Inverts bit {@code i} and returns its new value. It does not branch on the old value, which is slow to predict.
     *
     * @param words the packed array
     * @param i the bit index
     */
    public static boolean flip(long[] words, int i) {
        return ((words[i >>> 6] ^= 1L << i) & (1L << i)) != 0;
    }

    /**
     * Returns the first set bit at or after {@code from}, or {@code words.length * 64} if there is none.
     *
     * @param words the packed array
     * @param from the first bit index to check
     */
    public static int next(long[] words, int from) {
        int w = from >>> 6;
        if (w >= words.length) {
            return words.length << 6;
        }
        long bits = words[w] & (-1L << from);
        while (bits == 0) {
            if (++w == words.length) {
                return w << 6;
            }
            bits = words[w];
        }
        return (w << 6) | Long.numberOfTrailingZeros(bits);
    }

    /**
     * Packs the number of set bits before each word of a 256-bit set, one byte per word, for
     * {@link #rank(long[], int, int)}.
     *
     * @param words the four words of the set
     */
    public static int ranks(long[] words) {
        int r1 = Long.bitCount(words[0]);
        int r2 = r1 + Long.bitCount(words[1]);
        int r3 = r2 + Long.bitCount(words[2]);
        return r1 << 8 | r2 << 16 | r3 << 24;
    }

    /**
     * Returns the number of set bits below {@code i} in a 256-bit set.
     *
     * @param words the four words of the set
     * @param ranks the packed counts from {@link #ranks(long[])}
     * @param i the bit index to count up to, exclusive
     */
    public static int rank(long[] words, int ranks, int i) {
        int w = i >>> 6;
        return (ranks >>> (w << 3) & 0xFF) + Long.bitCount(words[w] & ((1L << i) - 1));
    }

    /**
     * Copies {@code length} bits like {@link System#arraycopy}, overlapping ranges included.
     *
     * @param src the packed array to copy from
     * @param from the first bit to copy
     * @param dst the packed array to copy into
     * @param to the first bit to write
     * @param length the number of bits to copy
     */
    public static void copy(long[] src, int from, long[] dst, int to, int length) {
        if (length == 0 || src == dst && from == to) {
            return;
        }
        int first = to >>> 6;
        int last = (to + length - 1) >>> 6;
        boolean backward = src == dst && from < to;
        int step = backward ? -1 : 1;
        int end = backward ? first : last;
        for (int w = backward ? last : first;; w += step) {
            int low = w == first ? to & 63 : 0;
            int high = w == last ? ((to + length - 1) & 63) + 1 : 64;
            int start = (w << 6) + low - to + from;
            int index = start >>> 6;
            long bits = src[index] >>> start;
            if ((start & 63) + high - low > 64) {
                bits |= src[index + 1] << -start;
            }
            long mask = (-1L << low) & (-1L >>> (64 - high));
            dst[w] = (dst[w] & ~mask) | ((bits << low) & mask);
            if (w == end) {
                return;
            }
        }
    }

}
