/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.layouts;

import java.util.HashMap;
import java.util.SplittableRandom;

final class LayoutSanity {

    private LayoutSanity() { }

    public static void main(String[] args) {
        for (String layout : new String[] { "swiss", "linear", "interleave", "hashed", "hashedHalf", "packed" }) {
            for (int range : new int[] { 8, 100, 5000, 1 << 20 }) {
                SplittableRandom random = new SplittableRandom(range);
                IntIntTable table = Baselines.intTable(layout.startsWith("hashed") || layout.equals("packed")
                                ? "linear"
                                : layout);
                ObjIntTable<Integer> objTable = Baselines.objTable(layout.equals("interleave") ? "swiss" : layout);
                HashMap<Integer, Integer> ref = new HashMap<>();
                for (int op = 0; op < 400_000; op++) {
                    int k = random.nextInt(range) - range / 2;
                    int v = random.nextInt();
                    int expected;
                    int actual;
                    int objActual;
                    switch (random.nextInt(3)) {
                        case 0 -> {
                            Integer old = ref.put(k, v);
                            expected = old == null ? 0 : old;
                            actual = table.put(k, v);
                            objActual = objTable.put(k, v);
                        }
                        case 1 -> {
                            Integer old = ref.remove(k);
                            expected = old == null ? 0 : old;
                            actual = table.remove(k);
                            objActual = objTable.remove(k);
                        }
                        default -> {
                            expected = ref.getOrDefault(k, 0);
                            actual = table.get(k);
                            objActual = objTable.get(k);
                        }
                    }
                    if (expected != actual || expected != objActual) {
                        throw new AssertionError(layout + " range " + range + " op " + op);
                    }
                }
            }
        }
        System.out.println("ok");
    }

}
