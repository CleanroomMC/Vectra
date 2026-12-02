/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.layouts;

import static com.cleanroommc.vectra.layouts.Mix.mix;

/**
 * Linear probing with each slot's mixed hash and value packed in one {@code long}, so a hit reads the hash and the
 * value from the same cache line.
 */
final class PackedObj2Int<K> implements ObjIntTable<K> {

    private Object[] keys = new Object[16];
    private long[] slots = new long[16];
    private int mask = 15;
    private int maxFill = 12;
    private int size;

    private static long pack(int hash, int value) {
        return (long) hash << 32 | (value & 0xFFFFFFFFL);
    }

    @Override
    public int get(K key) {
        int h = mix(key.hashCode());
        Object[] keys = this.keys;
        long[] slots = this.slots;
        int i = h & mask;
        for (Object k; (k = keys[i]) != null; i = (i + 1) & mask) {
            long s = slots[i];
            if ((int) (s >>> 32) == h && key.equals(k)) {
                return (int) s;
            }
        }
        return 0;
    }

    @Override
    public int put(K key, int value) {
        int h = mix(key.hashCode());
        int i = h & mask;
        for (Object k; (k = keys[i]) != null; i = (i + 1) & mask) {
            long s = slots[i];
            if ((int) (s >>> 32) == h && key.equals(k)) {
                slots[i] = pack(h, value);
                return (int) s;
            }
        }
        keys[i] = key;
        slots[i] = pack(h, value);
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
            long s = slots[i];
            if ((int) (s >>> 32) == h && key.equals(k)) {
                size--;
                shift(i);
                return (int) s;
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
                int slot = (int) (slots[pos] >>> 32) & mask;
                if (last <= pos ? last >= slot || slot > pos : last >= slot && slot > pos) {
                    break;
                }
                pos = (pos + 1) & mask;
            }
            keys[last] = k;
            slots[last] = slots[pos];
        }
    }

    private void resize() {
        Object[] oldKeys = keys;
        long[] oldSlots = slots;
        int capacity = oldKeys.length << 1;
        keys = new Object[capacity];
        slots = new long[capacity];
        mask = capacity - 1;
        maxFill = capacity * 3 / 4;
        for (int j = 0; j < oldKeys.length; j++) {
            Object k = oldKeys[j];
            if (k != null) {
                int i = (int) (oldSlots[j] >>> 32) & mask;
                while (keys[i] != null) {
                    i = (i + 1) & mask;
                }
                keys[i] = k;
                slots[i] = oldSlots[j];
            }
        }
    }

}
