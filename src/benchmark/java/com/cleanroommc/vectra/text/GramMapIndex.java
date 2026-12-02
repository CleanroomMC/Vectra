/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.text;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

import java.util.Arrays;
import java.util.function.Consumer;

/**
 * HEI's search approach, as a baseline. A hash map takes every 1, 2 and 3-character gram, packed into a {@code long},
 * to the sorted ids of the keys that hold it. A query of up to 3 characters is one lookup. A longer query intersects
 * the lists of all its trigrams, shortest first, then checks each candidate with {@link String#contains}.
 */
final class GramMapIndex {

    private final String[] keys;
    private final Long2ObjectOpenHashMap<int[]> grams;

    GramMapIndex(String[] keys) {
        this.keys = keys;
        Long2ObjectOpenHashMap<IntArrayList> lists = new Long2ObjectOpenHashMap<>();
        Long2IntOpenHashMap lastId = new Long2IntOpenHashMap();
        lastId.defaultReturnValue(-1);
        for (int id = 0; id < keys.length; id++) {
            String key = keys[id];
            for (int length = 1; length <= 3; length++) {
                for (int i = 0; i + length <= key.length(); i++) {
                    long gram = gram(key, i, length);
                    if (lastId.put(gram, id) != id) {
                        lists.computeIfAbsent(gram, g -> new IntArrayList()).add(id);
                    }
                }
            }
        }
        grams = new Long2ObjectOpenHashMap<>(lists.size());
        lists.long2ObjectEntrySet().fastForEach(e -> grams.put(e.getLongKey(), e.getValue().toIntArray()));
    }

    private static int merge(int[] a, int count, int[] b, int[] out) {
        int i = 0;
        int j = 0;
        int n = 0;
        while (i < count && j < b.length) {
            if (a[i] < b[j]) {
                i++;
            } else if (a[i] > b[j]) {
                j++;
            } else {
                out[n++] = a[i];
                i++;
                j++;
            }
        }
        return n;
    }

    private static long gram(String s, int from, int length) {
        long gram = length;
        for (int i = 0; i < length; i++) {
            gram = gram << 16 | s.charAt(from + i);
        }
        return gram;
    }

    void forEach(String part, Consumer<String> action) {
        int length = part.length();
        if (length <= 3) {
            int[] ids = grams.get(gram(part, 0, length));
            if (ids != null) {
                for (int id : ids) {
                    action.accept(keys[id]);
                }
            }
            return;
        }
        int[][] lists = new int[length - 2][];
        for (int i = 0; i < lists.length; i++) {
            int[] ids = grams.get(gram(part, i, 3));
            if (ids == null) {
                return;
            }
            lists[i] = ids;
        }
        Arrays.sort(lists, (a, b) -> Integer.compare(a.length, b.length));
        int[] candidates = lists[0];
        int count = candidates.length;
        for (int i = 1; i < lists.length && count > 0; i++) {
            if (lists[i] == lists[i - 1]) {
                continue;
            }
            int[] next = new int[count];
            count = merge(candidates, count, lists[i], next);
            candidates = next;
        }
        for (int i = 0; i < count; i++) {
            String key = keys[candidates[i]];
            if (key.contains(part)) {
                action.accept(key);
            }
        }
    }

}
