/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.map.ints.Int2IntTreeMap;
import com.cleanroommc.vectra.map.objs.Obj2IntTreeMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.SplittableRandom;
import java.util.TreeMap;

final class BPlusTreeSanity {

    private BPlusTreeSanity() { }

    public static void main(String[] args) {
        var ints = new Int2IntTreeMap();
        var objs = new Obj2IntTreeMap<Integer>();
        var ref = new TreeMap<Integer, Integer>();
        for (int seed = 0; seed < 3; seed++) {
            var random = new SplittableRandom(seed);
            for (int i = 0; i < 200_000; i++) {
                int key = i < 50_000
                        ? (seed == 0 ? i : seed == 1 ? -i : random.nextInt())
                        : random.nextInt(-50_000, 50_000);
                if (i < 50_000 || random.nextBoolean()) {
                    int value = random.nextInt();
                    Integer old = ref.put(key, value);
                    int expected = old == null ? 0 : old;
                    if (ints.put(key, value) != expected || objs.put(key, value) != expected) {
                        throw new AssertionError("put " + key);
                    }
                } else {
                    Integer old = ref.remove(key);
                    int expected = old == null ? 0 : old;
                    if (ints.remove(key) != expected || objs.remove(key) != expected) {
                        throw new AssertionError("remove " + key);
                    }
                }
                int probe = random.nextInt(-60_000, 60_000);
                Integer floor = ref.floorKey(probe);
                int expected = ref.getOrDefault(key, 0);
                if (ints.get(key) != expected
                        || objs.get(key) != expected
                        || ints.floorKey(probe, -1) != (floor == null ? -1 : floor)
                        || !Objects.equals(objs.floorKey(probe), floor)) {
                    throw new AssertionError("lookup " + key + " / " + probe);
                }
                if ((i & 8191) == 0) {
                    checkOrder(ints, objs, ref);
                }
            }
            while (!ref.isEmpty()) {
                var entry = random.nextBoolean() ? ref.pollFirstEntry() : ref.pollLastEntry();
                if (ints.remove(entry.getKey()) != entry.getValue()
                        || objs.remove(entry.getKey()) != entry.getValue()) {
                    throw new AssertionError("drain " + entry);
                }
            }
            checkOrder(ints, objs, ref);
            if (ints.size() != 0 || objs.size() != 0 || objs.floorKey(0) != null || ints.floorKey(0, -1) != -1) {
                throw new AssertionError("empty root");
            }
        }
    }

    private static void checkOrder(Int2IntTreeMap ints, Obj2IntTreeMap<Integer> objs, TreeMap<Integer, Integer> ref) {
        List<Integer> entries = new ArrayList<>();
        ints.forEach((k, v) -> {
            entries.add(k);
            entries.add(v);
        });
        List<Integer> expected = new ArrayList<>();
        ref.forEach((k, v) -> {
            expected.add(k);
            expected.add(v);
        });
        if (!entries.equals(expected)) {
            throw new AssertionError("int traversal");
        }
        entries.clear();
        objs.forEach((k, v) -> {
            entries.add(k);
            entries.add(v);
        });
        if (!entries.equals(expected)) {
            throw new AssertionError("object traversal");
        }
    }

}
