/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.layouts;

import static com.cleanroommc.vectra.layouts.Mix.mix;

final class LinearObj2Int<K> implements ObjIntTable<K> {

    private Object[] keys = new Object[16];
    private int[] values = new int[16];
    private int mask = 15;
    private int maxFill = 12;
    private int size;

    @Override
    public int get(K key) {
        Object[] keys = this.keys;
        int i = mix(key.hashCode()) & mask;
        Object k = keys[i];
        if (k == null) {
            return 0;
        }
        if (k == key || k.equals(key)) {
            return values[i];
        }
        for (;;) {
            i = (i + 1) & mask;
            if ((k = keys[i]) == null) {
                return 0;
            }
            if (k == key || k.equals(key)) {
                return values[i];
            }
        }
    }

    @Override
    public int put(K key, int value) {
        int i = mix(key.hashCode()) & mask;
        for (Object k; (k = keys[i]) != null; i = (i + 1) & mask) {
            if (k == key || k.equals(key)) {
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
    public int remove(K key) {
        int i = mix(key.hashCode()) & mask;
        for (Object k; (k = keys[i]) != null; i = (i + 1) & mask) {
            if (k == key || k.equals(key)) {
                int old = values[i];
                size--;
                shift(i);
                return old;
            }
        }
        return 0;
    }

    private void shift(int pos) {
        Object[] keys = this.keys;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            Object k;
            for (;;) {
                if ((k = keys[pos]) == null) {
                    keys[last] = null;
                    return;
                }
                int slot = mix(k.hashCode()) & mask;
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
        Object[] oldKeys = keys;
        int[] oldValues = values;
        int capacity = oldKeys.length << 1;
        keys = new Object[capacity];
        values = new int[capacity];
        mask = capacity - 1;
        maxFill = capacity * 3 / 4;
        for (int j = 0; j < oldKeys.length; j++) {
            Object k = oldKeys[j];
            if (k != null) {
                int i = mix(k.hashCode()) & mask;
                while (keys[i] != null) {
                    i = (i + 1) & mask;
                }
                keys[i] = k;
                values[i] = oldValues[j];
            }
        }
    }

}
