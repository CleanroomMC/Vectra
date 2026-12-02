/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.layouts;

import static com.cleanroommc.vectra.layouts.Mix.mix;

/**
 * Linear probing with each slot's mixed hash cached, so a probe compares hashes before calling {@code equals}.
 */
final class HashedObj2Int<K> implements ObjIntTable<K> {

    private final float load;

    private Object[] keys = new Object[16];
    private int[] hashes = new int[16];
    private int[] values = new int[16];
    private int mask = 15;
    private int maxFill;
    private int size;

    HashedObj2Int(float load) {
        this.load = load;
        maxFill = (int) (16 * load);
    }

    @Override
    public int get(K key) {
        int h = mix(key.hashCode());
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int i = h & mask;
        for (Object k; (k = keys[i]) != null; i = (i + 1) & mask) {
            if (hashes[i] == h && key.equals(k)) {
                return values[i];
            }
        }
        return 0;
    }

    @Override
    public int put(K key, int value) {
        int h = mix(key.hashCode());
        int i = h & mask;
        for (Object k; (k = keys[i]) != null; i = (i + 1) & mask) {
            if (hashes[i] == h && key.equals(k)) {
                int old = values[i];
                values[i] = value;
                return old;
            }
        }
        keys[i] = key;
        hashes[i] = h;
        values[i] = value;
        if (++size > maxFill) {
            resize();
        }
        return 0;
    }

    @Override
    public int remove(K key) {
        int h = mix(key.hashCode());
        int i = h & mask;
        for (Object k; (k = keys[i]) != null; i = (i + 1) & mask) {
            if (hashes[i] == h && key.equals(k)) {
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
                int slot = hashes[pos] & mask;
                if (last <= pos ? last >= slot || slot > pos : last >= slot && slot > pos) {
                    break;
                }
                pos = (pos + 1) & mask;
            }
            keys[last] = k;
            hashes[last] = hashes[pos];
            values[last] = values[pos];
        }
    }

    private void resize() {
        Object[] oldKeys = keys;
        int[] oldHashes = hashes;
        int[] oldValues = values;
        int capacity = oldKeys.length << 1;
        keys = new Object[capacity];
        hashes = new int[capacity];
        values = new int[capacity];
        mask = capacity - 1;
        maxFill = (int) (capacity * load);
        for (int j = 0; j < oldKeys.length; j++) {
            Object k = oldKeys[j];
            if (k != null) {
                int i = oldHashes[j] & mask;
                while (keys[i] != null) {
                    i = (i + 1) & mask;
                }
                keys[i] = k;
                hashes[i] = oldHashes[j];
                values[i] = oldValues[j];
            }
        }
    }

}
