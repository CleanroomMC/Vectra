/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import com.cleanroommc.vectra.set.objs.ObjHashSet;

import java.util.Arrays;
import java.util.function.Predicate;

/**
 * Prefix search over keys kept in one sorted array. Keys that share a prefix sit next to each other, so a query is one
 * binary search followed by a linear walk. The array holds references to the owner's keys and nothing else.
 */
public final class PrefixIndex extends KeyIndex {

    private String[] keys = new String[0];
    private int size;

    public PrefixIndex(Predicate<String> live) {
        super(live);
    }

    public PrefixIndex(ObjHashSet<String> owner) {
        super(owner);
    }

    @Override
    int bakedSize() {
        return size;
    }

    @Override
    boolean isBaked(String key) {
        return Arrays.binarySearch(keys, 0, size, key) >= 0;
    }

    @Override
    boolean matches(String key, String query) {
        return key.startsWith(query);
    }

    @Override
    void rebuild(String[] keys, int size) {

        // The live baked keys come first and are already sorted, so the sort merges two runs.
        Arrays.sort(keys, 0, size);
        this.keys = keys;
        this.size = size;
    }

    @Override
    boolean forEachBaked(String prefix, Predicate<? super String> action) {
        String[] keys = this.keys;
        int lo = 0;
        int hi = size;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (keys[mid].compareTo(prefix) < 0) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        for (int i = lo; i < size && keys[i].startsWith(prefix); i++) {
            String key = keys[i];
            if (alive(key) && !action.test(key)) {
                return false;
            }
        }
        return true;
    }

}
