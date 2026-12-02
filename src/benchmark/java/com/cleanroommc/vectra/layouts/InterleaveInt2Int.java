/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.layouts;

import static com.cleanroommc.vectra.layouts.Mix.mix;

final class InterleaveInt2Int implements IntIntTable {

    private long[] table = new long[16];
    private int mask = 15;
    private int maxFill = 12;
    private int size;
    private boolean hasZero;
    private int zeroValue;

    private static int keyOf(long entry) {
        return (int) (entry >>> 32);
    }

    private static long entry(int key, int value) {
        return (long) key << 32 | (value & 0xFFFFFFFFL);
    }

    @Override
    public int get(int key) {
        if (key == 0) {
            return hasZero ? zeroValue : 0;
        }
        long[] table = this.table;
        int i = mix(key) & mask;
        for (long e; (e = table[i]) != 0; i = (i + 1) & mask) {
            if (keyOf(e) == key) {
                return (int) e;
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
        for (long e; (e = table[i]) != 0; i = (i + 1) & mask) {
            if (keyOf(e) == key) {
                table[i] = entry(key, value);
                return (int) e;
            }
        }
        table[i] = entry(key, value);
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
        for (long e; (e = table[i]) != 0; i = (i + 1) & mask) {
            if (keyOf(e) == key) {
                size--;
                shift(i);
                return (int) e;
            }
        }
        return 0;
    }

    private void shift(int pos) {
        long[] table = this.table;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            long e;
            for (;;) {
                if ((e = table[pos]) == 0) {
                    table[last] = 0;
                    return;
                }
                int slot = mix(keyOf(e)) & mask;
                if (last <= pos ? last >= slot || slot > pos : last >= slot && slot > pos) {
                    break;
                }
                pos = (pos + 1) & mask;
            }
            table[last] = e;
        }
    }

    private void resize() {
        long[] old = table;
        int capacity = old.length << 1;
        table = new long[capacity];
        mask = capacity - 1;
        maxFill = capacity * 3 / 4;
        for (long e : old) {
            if (e != 0) {
                int i = mix(keyOf(e)) & mask;
                while (table[i] != 0) {
                    i = (i + 1) & mask;
                }
                table[i] = e;
            }
        }
    }

}
