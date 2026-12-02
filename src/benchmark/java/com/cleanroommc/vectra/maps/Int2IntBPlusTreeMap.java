/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.api.function.IntIntConsumer;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;

import java.util.Arrays;

final class Int2IntBPlusTreeMap {

    private static final int LEAF = Integer.getInteger("leaf", 32);
    private static final int BRANCH = Integer.getInteger("branch", 32);

    private final BPlusTree<int[], int[]> tree = new BPlusTree<>(int[]::new, int[]::new, LEAF, BRANCH);

    int get(int key) {
        var page = leaf(key);
        int i = Arrays.binarySearch(page.keys, 0, page.count, key);
        return i < 0 ? 0 : page.values[i];
    }

    int floorKey(int key, int fallback) {
        var page = leaf(key);
        int i = Arrays.binarySearch(page.keys, 0, page.count, key);
        if (i < 0) {
            i = ~i - 1;
            if (i < 0) {
                page = page.previous;
                if (page == null) {
                    return fallback;
                }
                i = page.count - 1;
            }
        }
        return page.keys[i];
    }

    int put(int key, int value) {
        var page = leaf(key);
        int i = Arrays.binarySearch(page.keys, 0, page.count, key);
        if (i >= 0) {
            int old = page.values[i];
            page.values[i] = value;
            return old;
        }
        i = ~i;
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        page.values[i] = value;
        tree.inserted(page, i);
        return 0;
    }

    int remove(int key) {
        var page = leaf(key);
        int i = Arrays.binarySearch(page.keys, 0, page.count, key);
        if (i < 0) {
            return 0;
        }
        int old = page.values[i];
        tree.removeAt(page, i);
        return old;
    }

    void forEach(IntIntConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    private Page<int[], int[]> leaf(int key) {
        var page = tree.root;
        while (page.children != null) {
            int i = Arrays.binarySearch(page.keys, 0, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

}
