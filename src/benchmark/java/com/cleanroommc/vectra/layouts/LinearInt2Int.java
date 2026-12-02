/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.layouts;

import static com.cleanroommc.vectra.layouts.Mix.mix;

final class LinearInt2Int implements IntIntTable {

    private int[] keys = new int[16];
    private int[] values = new int[16];
    private int mask = 15;
    private int maxFill = 12;
    private int size;
    private boolean hasZero;
    private int zeroValue;

    @Override
    public int get(int key) {
        if (key == 0) {
            return hasZero ? zeroValue : 0;
        }
        int[] keys = this.keys;
        int i = mix(key) & mask;
        for (int k; (k = keys[i]) != 0; i = (i + 1) & mask) {
            if (k == key) {
                return values[i];
            }
        }
        return 0;
    }

    @Override
    public int put(int key, int value) {
        if (key == 0) {
            int old = zeroValue;
            zeroValue = value;
            hasZero = true;
            return old;
        }
        int i = mix(key) & mask;
        for (int k; (k = keys[i]) != 0; i = (i + 1) & mask) {
            if (k == key) {
                int old = values[i];
                values[i] = value;
                return old;
            }
        }
        keys[i] = key;
        values[i] = value;
        if (++size > maxFill) {
            resize();
        }
        return 0;
    }

    @Override
    public int remove(int key) {
        if (key == 0) {
            int old = zeroValue;
            hasZero = false;
            zeroValue = 0;
            return old;
        }
        int i = mix(key) & mask;
        for (int k; (k = keys[i]) != 0; i = (i + 1) & mask) {
            if (k == key) {
                int old = values[i];
                size--;
                shift(i);
                return old;
            }
        }
        return 0;
    }

    private void shift(int pos) {
        int[] keys = this.keys;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            int k;
            for (;;) {
                if ((k = keys[pos]) == 0) {
                    keys[last] = 0;
                    return;
                }
                int slot = mix(k) & mask;
                if (last <= pos ? last >= slot || slot > pos : last >= slot && slot > pos) {
                    break;
                }
                pos = (pos + 1) & mask;
            }
            keys[last] = k;
            values[last] = values[pos];
        }
    }

    private void resize() {
        int[] oldKeys = keys;
        int[] oldValues = values;
        int capacity = oldKeys.length << 1;
        keys = new int[capacity];
        values = new int[capacity];
        mask = capacity - 1;
        maxFill = capacity * 3 / 4;
        for (int j = 0; j < oldKeys.length; j++) {
            int k = oldKeys[j];
            if (k != 0) {
                int i = mix(k) & mask;
                while (keys[i] != 0) {
                    i = (i + 1) & mask;
                }
                keys[i] = k;
                values[i] = oldValues[j];
            }
        }
    }

}
