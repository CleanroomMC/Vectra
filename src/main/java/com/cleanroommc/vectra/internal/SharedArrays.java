/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

/**
 * Read-only arrays shared by every collection. Nothing may ever write to them.
 *
 * <p>The length 1 and 2 arrays are capacity 1 tables for hash collections that have not allocated yet. Lookups probe
 * them like any other table, so they need no allocation check. Object-keyed tables use length 1, where the one empty
 * slot ends every probe. Primitive-keyed tables use length 2, where slot 0 is the empty probe slot and slot 1 is the
 * zero-key slot.
 */
public final class SharedArrays {

    public static final int[] INTS_0 = {};
    public static final int[] INTS_1 = new int[1];
    public static final int[] INTS_2 = new int[2];
    public static final long[] LONGS_0 = {};
    public static final long[] LONGS_1 = new long[1];
    public static final long[] LONGS_2 = new long[2];
    public static final byte[] BYTES_0 = {};
    public static final byte[] BYTES_1 = new byte[1];
    public static final byte[] BYTES_2 = new byte[2];
    public static final short[] SHORTS_0 = {};
    public static final short[] SHORTS_1 = new short[1];
    public static final short[] SHORTS_2 = new short[2];
    public static final char[] CHARS_0 = {};
    public static final char[] CHARS_1 = new char[1];
    public static final char[] CHARS_2 = new char[2];
    public static final float[] FLOATS_0 = {};
    public static final float[] FLOATS_1 = new float[1];
    public static final float[] FLOATS_2 = new float[2];
    public static final double[] DOUBLES_0 = {};
    public static final double[] DOUBLES_1 = new double[1];
    public static final double[] DOUBLES_2 = new double[2];
    public static final boolean[] BOOLEANS_0 = {};
    public static final Object[] OBJS_0 = {};
    public static final Object[] OBJS_1 = new Object[1];
    public static final Object[] OBJS_2 = new Object[2];

    /**
     * Unallocated value tables of direct byte-keyed collections, read as all absent.
     */
    public static final byte[] BYTES_256 = new byte[256];
    public static final short[] SHORTS_256 = new short[256];
    public static final char[] CHARS_256 = new char[256];
    public static final int[] INTS_256 = new int[256];
    public static final long[] LONGS_256 = new long[256];
    public static final float[] FLOATS_256 = new float[256];
    public static final double[] DOUBLES_256 = new double[256];
    public static final Object[] OBJS_256 = new Object[256];
    public static final long[] LONGS_4 = new long[4];

    /**
     * Every {@code byte} at its unsigned index, the key column of direct byte-keyed tables.
     */
    public static final byte[] BYTE_KEYS = new byte[256];

    static {
        for (int i = 0; i < BYTE_KEYS.length; i++) {
            BYTE_KEYS[i] = (byte) i;
        }
    }

    private SharedArrays() { }

}
