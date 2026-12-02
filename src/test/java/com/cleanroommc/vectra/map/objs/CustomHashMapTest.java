/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.objs;

import com.cleanroommc.vectra.Keys;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.map.objs.Obj2IntCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2LongCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Array keys only work through a strategy, since arrays compare by identity. The strategy also forces collisions.
 */
class CustomHashMapTest {

    private static HashStrategy<int[]> contents(int buckets) {
        return new HashStrategy<>() {

            @Override
            public int hashCode(int[] key) {
                return Math.floorMod(Arrays.hashCode(key), buckets);
            }

            @Override
            public boolean equals(int[] a, int[] b) {
                return Arrays.equals(a, b);
            }

        };
    }

    private static int orZero(Integer value) {
        return value == null ? 0 : value;
    }

    private static long orZeroLong(Long value) {
        return value == null ? 0 : value;
    }

    @ParameterizedTest
    @CsvSource({ "1, 8, 1", "2, 64, 3", "3, 1000, 1000", "4, 2147483647, 2147483647" })
    void obj2IntMatchesHashMap(long seed, int range, int buckets) {
        SplittableRandom random = new SplittableRandom(seed);
        Obj2IntCustomHashMap<int[]> map = new Obj2IntCustomHashMap<>(contents(buckets));
        Map<Integer, Integer> ref = new HashMap<>();
        for (int op = 0; op < 50_000; op++) {
            if (op % 1000 == 999) {
                map.trimToSize();
            }
            int id = Keys.nextInt(random, range);
            int[] k = { id };
            int v = Keys.nextInt(random, 1000);
            switch (random.nextInt(6)) {
                case 0, 1 -> assertThat(map.put(k, v)).isEqualTo(orZero(ref.put(id, v)));
                case 2 -> assertThat(map.remove(k)).isEqualTo(orZero(ref.remove(id)));
                case 3 -> assertThat(map.addAndGet(k, v)).isEqualTo(ref.merge(id, v, Integer::sum));
                case 4 -> {
                    assertThat(map.getOrDefault(k, -7)).isEqualTo(ref.getOrDefault(id, -7));
                    assertThat(map.containsKey(k)).isEqualTo(ref.containsKey(id));
                }
                default -> {
                    if (random.nextInt(50) == 0) {
                        for (Obj2IntCursor<int[]> cursor = map.cursor(); cursor.hasNext();) {
                            cursor.next();
                            assertThat(ref.get(cursor.key()[0])).isEqualTo(cursor.value());
                            if ((cursor.key()[0] & 1) == 0) {
                                ref.remove(cursor.key()[0]);
                                cursor.remove();
                            }
                        }
                    }
                }
            }
            assertThat(map.size()).isEqualTo(ref.size());
        }
        Map<Integer, Integer> visited = new HashMap<>();
        map.forEach((k, v) -> visited.put(k[0], v));
        assertThat(visited).isEqualTo(ref);
    }

    @ParameterizedTest
    @CsvSource({ "1, 8, 1", "2, 64, 3", "3, 1000, 1000", "4, 2147483647, 2147483647" })
    void obj2LongMatchesHashMap(long seed, int range, int buckets) {
        SplittableRandom random = new SplittableRandom(seed);
        Obj2LongCustomHashMap<int[]> map = new Obj2LongCustomHashMap<>(contents(buckets));
        Map<Integer, Long> ref = new HashMap<>();
        for (int op = 0; op < 50_000; op++) {
            if (op % 1000 == 999) {
                map.trimToSize();
            }
            int id = Keys.nextInt(random, range);
            int[] k = { id };
            long v = Keys.nextLong(random, 1000);
            switch (random.nextInt(6)) {
                case 0, 1 -> assertThat(map.put(k, v)).isEqualTo(orZeroLong(ref.put(id, v)));
                case 2 -> assertThat(map.remove(k)).isEqualTo(orZeroLong(ref.remove(id)));
                case 3 -> assertThat(map.addAndGet(k, v)).isEqualTo(ref.merge(id, v, Long::sum));
                case 4 -> {
                    assertThat(map.getOrDefault(k, -7)).isEqualTo(ref.getOrDefault(id, -7L));
                    assertThat(map.containsKey(k)).isEqualTo(ref.containsKey(id));
                }
                default -> {
                    if (random.nextInt(50) == 0) {
                        for (Obj2LongCursor<int[]> cursor = map.cursor(); cursor.hasNext();) {
                            cursor.next();
                            assertThat(ref.get(cursor.key()[0])).isEqualTo(cursor.value());
                            if ((cursor.key()[0] & 1) == 0) {
                                ref.remove(cursor.key()[0]);
                                cursor.remove();
                            }
                        }
                    }
                }
            }
            assertThat(map.size()).isEqualTo(ref.size());
        }
        Map<Integer, Long> visited = new HashMap<>();
        map.forEach((k, v) -> visited.put(k[0], v));
        assertThat(visited).isEqualTo(ref);
    }

    @ParameterizedTest
    @CsvSource({ "1, 8, 1", "2, 64, 3", "3, 1000, 1000", "4, 2147483647, 2147483647" })
    void obj2ObjMatchesHashMap(long seed, int range, int buckets) {
        SplittableRandom random = new SplittableRandom(seed);
        Obj2ObjCustomHashMap<int[], String> map = new Obj2ObjCustomHashMap<>(contents(buckets));
        Map<Integer, String> ref = new HashMap<>();
        for (int op = 0; op < 50_000; op++) {
            if (op % 1000 == 999) {
                map.trimToSize();
            }
            int id = Keys.nextInt(random, range);
            int[] k = { id };
            String v = Integer.toString(random.nextInt(100));
            boolean drop = random.nextInt(4) == 0;
            switch (random.nextInt(6)) {
                case 0, 1 -> assertThat(map.put(k, v)).isEqualTo(ref.put(id, v));
                case 2 -> assertThat(map.remove(k)).isEqualTo(ref.remove(id));
                case 3 ->
                        assertThat(map.merge(k, v, (a, b) -> drop ? null : a + b)).isEqualTo(ref.merge(id, v, (a,
                                        b) -> drop ? null : a + b));
                case 4 -> assertThat(map.get(k)).isEqualTo(ref.get(id));
                default -> {
                    if (random.nextInt(50) == 0) {
                        for (Obj2ObjCursor<int[], String> cursor = map.cursor(); cursor.hasNext();) {
                            cursor.next();
                            assertThat(ref.get(cursor.key()[0])).isEqualTo(cursor.value());
                            if ((cursor.key()[0] & 1) == 0) {
                                ref.remove(cursor.key()[0]);
                                cursor.remove();
                            }
                        }
                    }
                }
            }
            assertThat(map.size()).isEqualTo(ref.size());
        }
        Map<Integer, String> visited = new HashMap<>();
        map.forEach((k, v) -> visited.put(k[0], v));
        assertThat(visited).isEqualTo(ref);
    }

    @Test
    void contracts() {
        assertThatThrownBy(() -> new Obj2IntCustomHashMap<>(null)).isInstanceOf(NullPointerException.class);
        Obj2IntCustomHashMap<int[]> map = new Obj2IntCustomHashMap<>(4, contents(16));
        assertThatThrownBy(() -> map.put(null, 1)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> map.get(null)).isInstanceOf(NullPointerException.class);
        map.put(new int[] { 1, 2 }, 3);
        assertThat(map.get(new int[] { 1, 2 })).isEqualTo(3);
        assertThat(map.asMap().get(null)).isNull();
    }

}
