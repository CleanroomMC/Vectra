/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.layouts;

import java.util.Arrays;

import static com.cleanroommc.vectra.layouts.Mix.DELETED;
import static com.cleanroommc.vectra.layouts.Mix.EMPTY;
import static com.cleanroommc.vectra.layouts.Mix.EMPTY_GROUP;
import static com.cleanroommc.vectra.layouts.Mix.ctrlAt;
import static com.cleanroommc.vectra.layouts.Mix.matchByte;
import static com.cleanroommc.vectra.layouts.Mix.matchEmpty;
import static com.cleanroommc.vectra.layouts.Mix.matchEmptyOrDeleted;
import static com.cleanroommc.vectra.layouts.Mix.mix;
import static com.cleanroommc.vectra.layouts.Mix.setCtrl;

final class SwissInt2Int implements IntIntTable {

    private long[] ctrl;
    private int[] keys;
    private int[] values;
    private int groupMask;
    private int size;
    private int growthLeft;

    SwissInt2Int() {
        allocate(8);
    }

    @Override
    public int get(int key) {
        int slot = find(key, mix(key));
        return slot < 0 ? 0 : values[slot];
    }

    @Override
    public int put(int key, int value) {
        int h = mix(key);
        int slot = find(key, h);
        if (slot >= 0) {
            int old = values[slot];
            values[slot] = value;
            return old;
        }
        slot = findInsert(h);
        if (growthLeft == 0 && ctrlAt(ctrl, slot) == EMPTY) {
            rehash();
            slot = findInsert(h);
        }
        if (ctrlAt(ctrl, slot) == EMPTY) {
            growthLeft--;
        }
        setCtrl(ctrl, slot, h & 0x7F);
        keys[slot] = key;
        values[slot] = value;
        size++;
        return 0;
    }

    @Override
    public int remove(int key) {
        int slot = find(key, mix(key));
        if (slot < 0) {
            return 0;
        }
        if (matchEmpty(ctrl[slot >>> 3]) != 0) {
            setCtrl(ctrl, slot, EMPTY);
            growthLeft++;
        } else {
            setCtrl(ctrl, slot, DELETED);
        }
        size--;
        return values[slot];
    }

    private void allocate(int capacity) {
        ctrl = new long[capacity >>> 3];
        Arrays.fill(ctrl, EMPTY_GROUP);
        keys = new int[capacity];
        values = new int[capacity];
        groupMask = (capacity >>> 3) - 1;
        growthLeft = capacity - (capacity >>> 3) - size;
    }

    private int find(int key, int h) {
        int g = (h >>> 7) & groupMask;
        for (int step = 1;; step++) {
            long group = ctrl[g];
            for (long m = matchByte(group, h & 0x7F); m != 0; m &= m - 1) {
                int slot = (g << 3) + (Long.numberOfTrailingZeros(m) >>> 3);
                if (keys[slot] == key) {
                    return slot;
                }
            }
            if (matchEmpty(group) != 0) {
                return -1;
            }
            g = (g + step) & groupMask;
        }
    }

    private int findInsert(int h) {
        int g = (h >>> 7) & groupMask;
        for (int step = 1;; step++) {
            long m = matchEmptyOrDeleted(ctrl[g]);
            if (m != 0) {
                return (g << 3) + (Long.numberOfTrailingZeros(m) >>> 3);
            }
            g = (g + step) & groupMask;
        }
    }

    private void rehash() {
        long[] oldCtrl = ctrl;
        int[] oldKeys = keys;
        int[] oldValues = values;
        int capacity = oldKeys.length;
        allocate(size >= capacity * 7 / 16 ? capacity << 1 : capacity);
        for (int i = 0; i < oldKeys.length; i++) {
            if (ctrlAt(oldCtrl, i) < 0x80) {
                int h = mix(oldKeys[i]);
                int slot = findInsert(h);
                setCtrl(ctrl, slot, h & 0x7F);
                keys[slot] = oldKeys[i];
                values[slot] = oldValues[i];
            }
        }
    }

}
