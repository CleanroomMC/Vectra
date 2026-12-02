/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.layouts;

final class Mix {

    static final long LSB = 0x0101010101010101L;
    static final long MSB = 0x8080808080808080L;
    static final long EMPTY_GROUP = MSB;
    static final int EMPTY = 0x80;
    static final int DELETED = 0xFE;

    private Mix() { }

    static int mix(int x) {
        int h = x * 0x9E3779B9;
        return h ^ (h >>> 16);
    }

    static long matchByte(long group, int h2) {
        long x = group ^ (LSB * h2);
        return (x - LSB) & ~x & MSB;
    }

    static long matchEmpty(long group) {
        return group & (~group << 6) & MSB;
    }

    static long matchEmptyOrDeleted(long group) {
        return group & (~group << 7) & MSB;
    }

    static int ctrlAt(long[] ctrl, int slot) {
        return (int) (ctrl[slot >>> 3] >>> ((slot & 7) << 3)) & 0xFF;
    }

    static void setCtrl(long[] ctrl, int slot, int value) {
        int shift = (slot & 7) << 3;
        int g = slot >>> 3;
        ctrl[g] = (ctrl[g] & ~(0xFFL << shift)) | ((long) value << shift);
    }

}
