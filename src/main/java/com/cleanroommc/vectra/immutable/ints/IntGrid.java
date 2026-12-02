/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import java.util.BitSet;
import java.util.IntSummaryStatistics;

final class IntGrid {

    final int size;
    final int area;
    private final BitSet present;
    private final int rowBase;
    private final int columnBase;
    private final int height;
    private final int width;

    private IntGrid(int size, int rowBase, int columnBase, int height, int width) {
        this.size = size;
        this.rowBase = rowBase;
        this.columnBase = columnBase;
        this.height = height;
        this.width = width;
        area = height * width;
        present = size == area ? null : new BitSet(area);
    }

    static IntGrid create(int size, IntSummaryStatistics rows, IntSummaryStatistics columns) {
        long height = (long) rows.getMax() - rows.getMin() + 1;
        long width = (long) columns.getMax() - columns.getMin() + 1;

        // Each axis can span 2^32 positions, so multiplying the spans can overflow even a long.
        if (height > Math.min(4L * size, Integer.MAX_VALUE - 8) / width) {
            return null;
        }
        return new IntGrid(size, rows.getMin(), columns.getMin(), (int) height, (int) width);
    }

    int index(int row, int column) {
        int r = row - rowBase;
        int c = column - columnBase;
        return Integer.compareUnsigned(r, height) < 0 && Integer.compareUnsigned(c, width) < 0 ? r * width + c : -1;
    }

    void mark(int i) {
        if (present != null) {
            present.set(i);
        }
    }

    boolean contains(int i) {
        return i >= 0 && (present == null || present.get(i));
    }

    int next(int from) {
        if (present != null) {
            return present.nextSetBit(from);
        }
        return from < area ? from : -1;
    }

    int row(int i) {
        return rowBase + i / width;
    }

    int column(int i) {
        return columnBase + i % width;
    }

}
