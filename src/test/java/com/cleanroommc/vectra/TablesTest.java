/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.table.ints.IntInt2IntTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2IntTableCursor;
import com.cleanroommc.vectra.api.table.ints.IntInt2LongTable;
import com.cleanroommc.vectra.api.table.ints.IntInt2ObjTable;
import com.cleanroommc.vectra.api.table.ints.IntLong2LongTableCursor;
import com.cleanroommc.vectra.api.table.longs.LongObj2ObjTableCursor;
import com.cleanroommc.vectra.api.table.objs.ObjInt2IntTableCursor;
import com.cleanroommc.vectra.api.table.objs.ObjObj2ObjTableCursor;
import com.cleanroommc.vectra.table.ints.IntInt2IntHashTable;
import com.cleanroommc.vectra.table.ints.IntInt2ObjHashTable;
import com.cleanroommc.vectra.table.ints.IntLong2LongHashTable;
import com.cleanroommc.vectra.table.longs.LongLong2LongHashTable;
import com.cleanroommc.vectra.table.longs.LongObj2ObjHashTable;
import com.cleanroommc.vectra.table.objs.ObjInt2IntHashTable;
import com.cleanroommc.vectra.table.objs.ObjObj2IntHashTable;
import com.cleanroommc.vectra.table.objs.ObjObj2ObjHashTable;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TablesTest {

    private static int orZero(Integer value) {
        return value == null ? 0 : value;
    }

    private static int hashOf(LongObj2ObjHashTable<String, String> table) {
        int[] h = { 0 };
        table.forEach((r, c, v) -> h[0] += (31 * Long.hashCode(r) + c.hashCode()) ^ v.hashCode());
        return h[0];
    }

    @ParameterizedTest
    @CsvSource({ "0, -10", "-2147483648, 2147483632", "2147483640, 2147483640" })
    void frozenCells(int row, int column) {
        var ints = IntInt2IntTable.create();
        var longs = IntInt2LongTable.create();
        var objects = IntInt2ObjTable.<String>create();
        for (int i = 0; i < 16; i++) {
            ints.put(row + i, column, i);
            longs.put(row + i, column, (long) i << 40);
            objects.put(row + i, column, Integer.toString(i));
        }
        ints.put(row, column + 1, -1);
        longs.put(row, column + 1, -1);
        objects.put(row, column + 1, "x");

        var a = IntInt2IntTable.copyOf(ints);
        var b = IntInt2LongTable.builder().putAll(longs).build();
        var c = IntInt2ObjTable.copyOf(objects);
        assertThat(a).isEqualTo(ints).hasSameHashCodeAs(ints);
        assertThat(b).isEqualTo(longs).hasSameHashCodeAs(longs);
        assertThat(c).isEqualTo(objects).hasSameHashCodeAs(objects);
        ints.clear();
        assertThat(a.getOrDefault(row, column, 42)).isZero();
        assertThat(b.getOrDefault(row, column, 42)).isZero();
        assertThat(c.get(row, column)).isEqualTo("0");
        assertThat(a.contains(row - 1, column)).isFalse();
        assertThat(a.getOrDefault(row + 1, column + 1, 42)).isEqualTo(42);
        assertThat(b.getOrDefault(row + 1, column + 1, 42)).isEqualTo(42);
        assertThat(c.getOrDefault(row + 1, column + 1, "missing")).isEqualTo("missing");
        var cursor = a.cursor();
        assertThatThrownBy(cursor::row).isInstanceOf(IllegalStateException.class);
        cursor.next();
        assertThatThrownBy(cursor::remove).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> cursor.value(42)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void concurrentCells() throws InterruptedException {
        var ints = IntInt2IntTable.concurrent();
        var longs = IntInt2LongTable.concurrent(1);
        var objects = IntInt2ObjTable.<String>concurrent(0);
        Threads.concurrently(id -> {
            for (int i = 0; i < 512; i++) {
                ints.addAndGet(0, 0, 1);
                longs.addAndGet(Integer.MIN_VALUE, -1, 1L << 32);
                ints.put(id, -i - 1, i);
                objects.computeIfAbsent(id, -i, (r, c) -> r + "/" + c);
            }
        });
        assertThat(ints.get(0, 0)).isEqualTo(512 * Threads.THREADS);
        assertThat(longs.get(Integer.MIN_VALUE, -1)).isEqualTo((512L * Threads.THREADS) << 32);
        assertThat(objects.size()).isEqualTo(512 * Threads.THREADS);
        assertThat(objects.computeIfAbsent(-1, 1, (_, _) -> null)).isNull();
        assertThat(objects.contains(-1, 1)).isFalse();
        assertThat(IntInt2IntTable.copyOf(ints)).isEqualTo(ints);
        assertThat(IntInt2LongTable.copyOf(longs)).isEqualTo(longs);
        var cursor = objects.cursor();
        while (cursor.hasNext()) {
            cursor.next();
            assertThat(cursor.value()).isEqualTo(cursor.row() + "/" + cursor.column());
            cursor.value("updated");
            assertThat(objects.get(cursor.row(), cursor.column())).isEqualTo("updated");
            cursor.remove();
        }
        assertThat(objects.isEmpty()).isTrue();
    }

    @ParameterizedTest
    @CsvSource({ "1, 8", "2, 100", "3, 2147483647" })
    void intIntMatchesHashMap(long seed, int range) {
        SplittableRandom random = new SplittableRandom(seed);
        IntInt2IntHashTable table = new IntInt2IntHashTable(random.nextBoolean() ? 0 : 4);
        Map<List<Integer>, Integer> ref = new HashMap<>();
        for (int op = 0; op < 60_000; op++) {
            int r = Keys.nextInt(random, range);
            int c = Keys.nextInt(random, range);
            List<Integer> key = List.of(r, c);
            int v = random.nextInt(1000);
            switch (random.nextInt(8)) {
                case 0, 1 -> assertThat(table.put(r, c, v)).isEqualTo(orZero(ref.put(key, v)));
                case 2, 3 -> assertThat(table.remove(r, c)).isEqualTo(orZero(ref.remove(key)));
                case 4 -> assertThat(table.addAndGet(r, c, v)).isEqualTo(ref.merge(key, v, Integer::sum));
                case 5 ->
                        assertThat(table.computeIfAbsent(r, c, Integer::sum)).isEqualTo(ref.computeIfAbsent(key,
                                x -> x.get(0) + x.get(1)));
                case 6 -> {
                    assertThat(table.contains(r, c)).isEqualTo(ref.containsKey(key));
                    assertThat(table.getOrDefault(r, c, -1)).isEqualTo(ref.getOrDefault(key, -1));
                }
                default -> {
                    if (random.nextInt(60) == 0) {
                        int mod = random.nextInt(2, 5);
                        for (IntInt2IntTableCursor cursor = table.cursor(); cursor.hasNext();) {
                            cursor.next();
                            List<Integer> k = List.of(cursor.row(), cursor.column());
                            assertThat(cursor.value()).isEqualTo(ref.get(k));
                            if (cursor.value() % mod == 0) {
                                cursor.remove();
                                ref.remove(k);
                            } else {
                                cursor.value(cursor.value() + 1);
                                ref.merge(k, 1, Integer::sum);
                            }
                        }
                    }
                }
            }
            assertThat(table.size()).isEqualTo(ref.size());
        }
        Map<List<Integer>, Integer> seen = new HashMap<>();
        table.forEach((r, c, v) -> seen.put(List.of(r, c), v));
        assertThat(seen).isEqualTo(ref);
        IntInt2IntHashTable copy = new IntInt2IntHashTable();
        table.forEach(copy::put);
        assertThat(copy).isEqualTo(table).hasSameHashCodeAs(table);
        copy.addAndGet(0, 0, 1);
        assertThat(copy).isNotEqualTo(table);
    }

    @Test
    void objKeysCollide() {
        SplittableRandom random = new SplittableRandom(4);
        ObjObj2ObjHashTable<Keys.Collider, String, String> table = new ObjObj2ObjHashTable<>(0);
        Map<List<Object>, String> ref = new HashMap<>();
        for (int op = 0; op < 40_000; op++) {
            Keys.Collider r = new Keys.Collider(random.nextInt(60), 3);
            String c = Integer.toString(random.nextInt(20));
            List<Object> key = List.of(r, c);
            String v = Integer.toString(random.nextInt(100));
            switch (random.nextInt(5)) {
                case 0, 1 -> assertThat(table.put(r, c, v)).isEqualTo(ref.put(key, v));
                case 2 -> assertThat(table.remove(r, c)).isEqualTo(ref.remove(key));
                case 3 ->
                        assertThat(table.computeIfAbsent(r, c, (a, b) -> b.length() > 1 ? null : b)).isEqualTo(
                                ref.computeIfAbsent(key, x -> c.length() > 1 ? null : c));
                default -> {
                    if (random.nextInt(100) == 0) {
                        for (ObjObj2ObjTableCursor<Keys.Collider, String, String> cursor = table.cursor();
                                cursor.hasNext();) {
                            cursor.next();
                            List<Object> k = List.of(cursor.row(), cursor.column());
                            assertThat(cursor.value()).isEqualTo(ref.get(k));
                            if (random.nextBoolean()) {
                                cursor.remove();
                                ref.remove(k);
                            }
                        }
                    }
                }
            }
            assertThat(table.size()).isEqualTo(ref.size());
        }
        Map<List<Object>, String> seen = new HashMap<>();
        table.forEach((r, c, v) -> seen.put(List.of(r, c), v));
        assertThat(seen).isEqualTo(ref);
        assertThatThrownBy(() -> table.put(new Keys.Collider(1, 3), "a",
                null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void otherPairs() {
        LongLong2LongHashTable longs = new LongLong2LongHashTable();
        for (long i = 0; i < 2000; i++) {
            longs.put(i << 32, -i, i);
        }
        longs.put(0, 0, 7);
        assertThat(longs.get(0, 0)).isEqualTo(7);
        assertThat(longs.get(1999L << 32, -1999)).isEqualTo(1999);
        assertThat(longs.contains(1, -1)).isFalse();
        assertThat(longs.size()).isEqualTo(2000);
        longs.clear();
        assertThat(longs.isEmpty()).isTrue();

        IntInt2ObjHashTable<String> grid = new IntInt2ObjHashTable<>();
        grid.put(1, 2, "a");
        grid.put(2, 1, "b");
        assertThat(grid.get(1, 2)).isEqualTo("a");
        assertThat(grid.get(1, 1)).isNull();
        assertThat(grid.toString()).contains("(1, 2)=a", "(2, 1)=b");

        ObjObj2IntHashTable<String, String> counts = new ObjObj2IntHashTable<>();
        counts.addAndGet("a", "b", 2);
        counts.addAndGet("a", "b", 3);
        assertThat(counts.get("a", "b")).isEqualTo(5);
        assertThat(counts.hashCode()).isEqualTo((31 * "a".hashCode() + "b".hashCode()) ^ 5);
    }

    @ParameterizedTest
    @CsvSource({ "5, 8", "6, 2147483647" })
    void intLongMatchesHashMap(long seed, int range) {
        SplittableRandom random = new SplittableRandom(seed);
        IntLong2LongHashTable table = new IntLong2LongHashTable(0);
        Map<List<Object>, Long> ref = new HashMap<>();
        for (int op = 0; op < 40_000; op++) {
            int r = Keys.nextInt(random, range);
            long c = (long) Keys.nextInt(random, range) << 20;
            List<Object> key = List.of(r, c);
            long v = random.nextLong(1000);
            switch (random.nextInt(6)) {
                case 0, 1 ->
                        assertThat(table.put(r, c, v))
                                .isEqualTo(ref.getOrDefault(key, 0L))
                                .satisfies(x -> ref.put(key, v));
                case 2 ->
                        assertThat(table.remove(r, c))
                                .isEqualTo(ref.getOrDefault(key, 0L))
                                .satisfies(x -> ref.remove(key));
                case 3 -> assertThat(table.addAndGet(r, c, v)).isEqualTo(ref.merge(key, v, Long::sum));
                case 4 ->
                        assertThat(table.computeIfAbsent(r, c, (a, b) -> a + b)).isEqualTo(ref.computeIfAbsent(key,
                                x -> r + c));
                default -> {
                    if (random.nextInt(60) == 0) {
                        for (IntLong2LongTableCursor cursor = table.cursor(); cursor.hasNext();) {
                            cursor.next();
                            List<Object> k = List.of(cursor.row(), cursor.column());
                            assertThat(cursor.value()).isEqualTo(ref.get(k));
                            if (random.nextBoolean()) {
                                cursor.remove();
                                ref.remove(k);
                            }
                        }
                    }
                }
            }
            assertThat(table.size()).isEqualTo(ref.size());
        }
        IntLong2LongHashTable copy = new IntLong2LongHashTable();
        table.forEach(copy::put);
        assertThat(copy).isEqualTo(table).hasSameHashCodeAs(table);
    }

    @Test
    void objRowsCollide() {
        SplittableRandom random = new SplittableRandom(7);
        ObjInt2IntHashTable<Keys.Collider> table = new ObjInt2IntHashTable<>();
        Map<List<Object>, Integer> ref = new HashMap<>();
        for (int op = 0; op < 40_000; op++) {
            Keys.Collider r = new Keys.Collider(random.nextInt(60), 3);
            int c = random.nextInt(20);
            List<Object> key = List.of(r, c);
            int v = random.nextInt(100);
            switch (random.nextInt(5)) {
                case 0, 1 -> assertThat(table.put(r, c, v)).isEqualTo(orZero(ref.put(key, v)));
                case 2 -> assertThat(table.remove(r, c)).isEqualTo(orZero(ref.remove(key)));
                case 3 -> assertThat(table.addAndGet(r, c, v)).isEqualTo(ref.merge(key, v, Integer::sum));
                default -> {
                    if (random.nextInt(100) == 0) {
                        for (ObjInt2IntTableCursor<Keys.Collider> cursor = table.cursor(); cursor.hasNext();) {
                            cursor.next();
                            List<Object> k = List.of(cursor.row(), cursor.column());
                            assertThat(cursor.value()).isEqualTo(ref.get(k));
                            if (random.nextBoolean()) {
                                cursor.remove();
                                ref.remove(k);
                            }
                        }
                    }
                }
            }
            assertThat(table.size()).isEqualTo(ref.size());
        }
        Map<List<Object>, Integer> seen = new HashMap<>();
        table.forEach((r, c, v) -> seen.put(List.of(r, c), v));
        assertThat(seen).isEqualTo(ref);
    }

    @Test
    void objColumnsAndValues() {
        LongObj2ObjHashTable<String, String> table = new LongObj2ObjHashTable<>();
        for (long i = 0; i < 500; i++) {
            table.put(i << 40, Long.toString(i % 7), "v" + i);
        }
        assertThat(table.size()).isEqualTo(500);
        assertThat(table.get(3L << 40, "3")).isEqualTo("v3");
        assertThat(table.get(3L << 40, "4")).isNull();
        assertThat(table.computeIfAbsent(1, "x", (r, c) -> null)).isNull();
        assertThat(table.contains(1, "x")).isFalse();
        for (LongObj2ObjTableCursor<String, String> cursor = table.cursor(); cursor.hasNext();) {
            cursor.next();
            if ((cursor.row() >>> 40) % 2 == 0) {
                cursor.remove();
            }
        }
        assertThat(table.size()).isEqualTo(250);
        assertThat(table.hashCode()).isEqualTo(hashOf(table));
        assertThatThrownBy(() -> table.put(1, "a", null)).isInstanceOf(NullPointerException.class);
    }

}
