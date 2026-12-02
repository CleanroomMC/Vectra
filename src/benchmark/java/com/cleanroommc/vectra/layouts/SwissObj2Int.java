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

final class SwissObj2Int<K> implements ObjIntTable<K> {

    private long[] ctrl;
    private Object[] keys;
    private int[] values;
    private int groupMask;
    private int size;
    private int growthLeft;

    SwissObj2Int() {
        allocate(8);
    }

    @Override
    public int get(K key) {
        int slot = find(key, mix(key.hashCode()));
        return slot < 0 ? 0 : values[slot];
    }

    @Override
    public int put(K key, int value) {
        int h = mix(key.hashCode());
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
    public int remove(K key) {
        int slot = find(key, mix(key.hashCode()));
        if (slot < 0) {
            return 0;
        }
        if (matchEmpty(ctrl[slot >>> 3]) != 0) {
            setCtrl(ctrl, slot, EMPTY);
            growthLeft++;
        } else {
            setCtrl(ctrl, slot, DELETED);
        }
        keys[slot] = null;
        size--;
        return values[slot];
    }

    private void allocate(int capacity) {
        ctrl = new long[capacity >>> 3];
        Arrays.fill(ctrl, EMPTY_GROUP);
        keys = new Object[capacity];
        values = new int[capacity];
        groupMask = (capacity >>> 3) - 1;
        growthLeft = capacity - (capacity >>> 3) - size;
    }

    private int find(K key, int h) {
        int g = (h >>> 7) & groupMask;
        for (int step = 1;; step++) {
            long group = ctrl[g];
            for (long m = matchByte(group, h & 0x7F); m != 0; m &= m - 1) {
                int slot = (g << 3) + (Long.numberOfTrailingZeros(m) >>> 3);
                Object k = keys[slot];
                if (k == key || k.equals(key)) {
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
        Object[] oldKeys = keys;
        int[] oldValues = values;
        int capacity = oldKeys.length;
        allocate(size >= capacity * 7 / 16 ? capacity << 1 : capacity);
        for (int i = 0; i < oldKeys.length; i++) {
            if (ctrlAt(oldCtrl, i) < 0x80) {
                int h = mix(oldKeys[i].hashCode());
                int slot = findInsert(h);
                setCtrl(ctrl, slot, h & 0x7F);
                keys[slot] = oldKeys[i];
                values[slot] = oldValues[i];
            }
        }
    }

}
