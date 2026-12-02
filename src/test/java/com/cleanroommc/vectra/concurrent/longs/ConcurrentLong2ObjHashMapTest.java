/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.longs;

import com.cleanroommc.vectra.Keys;
import com.cleanroommc.vectra.api.map.longs.Long2ObjCursor;
import com.cleanroommc.vectra.api.map.longs.Long2ObjMap;
import com.cleanroommc.vectra.map.longs.Long2ObjHashMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashMap;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static com.cleanroommc.vectra.Threads.THREADS;
import static com.cleanroommc.vectra.Threads.concurrently;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConcurrentLong2ObjHashMapTest {

    /**
     * Spreads an index over packed block coordinates, so keys differ mostly in their high bits. Index 0 stays key 0.
     */
    private static long pos(int i) {
        return (long) (i & 0xFFF) << 38 | (long) (i >>> 12 & 0x3FFF) << 12 | i >>> 26;
    }

    @ParameterizedTest
    @CsvSource({ "1, 8", "2, 64", "3, 1000", "4, 100000", "5, 2147483647" })
    void matchesHashMap(long seed, int range) {
        SplittableRandom random = new SplittableRandom(seed);
        ConcurrentLong2ObjHashMap<Integer> map = new ConcurrentLong2ObjHashMap<>(1);
        Map<Long, Integer> ref = new HashMap<>();
        for (int op = 0; op < 100_000; op++) {
            long k = Keys.nextLong(random, range);
            int v = Keys.nextInt(random, 1000);
            switch (random.nextInt(15)) {
                case 0, 1, 2 -> assertThat(map.put(k, v)).isEqualTo(ref.put(k, v));
                case 3, 4 -> assertThat(map.remove(k)).isEqualTo(ref.remove(k));
                case 5 -> {
                    assertThat(map.get(k)).isEqualTo(ref.get(k));
                    assertThat(map.getOrDefault(k, -7)).isEqualTo(ref.getOrDefault(k, -7));
                    assertThat(map.containsKey(k)).isEqualTo(ref.containsKey(k));
                    assertThat(map.containsValue(v)).isEqualTo(ref.containsValue(v));
                }
                case 6 -> assertThat(map.putIfAbsent(k, v)).isEqualTo(ref.putIfAbsent(k, v));
                case 7 ->
                        assertThat(map.compute(k, (_, y) -> y == null
                                        ? Integer.valueOf(v)
                                        : (y + v) % 3 == 0 ? null : y + v)).isEqualTo(ref.compute(k, (_, y) -> y == null
                                        ? Integer.valueOf(v)
                                        : (y + v) % 3 == 0 ? null : y + v));
                case 8 ->
                        assertThat(map.computeIfAbsent(k, x -> (int) (x ^ v))).isEqualTo(ref.computeIfAbsent(k,
                                x -> (int) (x ^ v)));
                case 9 ->
                        assertThat(map.computeIfPresent(k, (x, y) -> (x + y) % 3 == 0
                                        ? null
                                        : (int) (x + y))).isEqualTo(ref.computeIfPresent(k, (x, y) -> (x + y) % 3 == 0
                                        ? null
                                        : (int) (x + y)));
                case 10 ->
                        assertThat(map.merge(k, v, (a, b) -> (a + b) % 5 == 0 ? null : a * 31 + b)).isEqualTo(ref.merge(
                                k, v, (a, b) -> (a + b) % 5 == 0 ? null : a * 31 + b));
                case 11 -> {
                    if (random.nextInt(50) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(map.removeIf((a, b) -> (a ^ b) % mod == 0)).isEqualTo(ref.entrySet()
                                        .removeIf(e -> (e.getKey() ^ e.getValue()) % mod == 0));
                    }
                }
                case 12 -> {
                    if (random.nextInt(50) == 0) {
                        Long2ObjCursor<Integer> cursor = map.cursor();
                        int expected = map.size();
                        int seen = 0;
                        while (cursor.hasNext()) {
                            cursor.next();
                            seen++;
                            assertThat(ref.get(cursor.key())).isEqualTo(cursor.value());
                            if ((cursor.key() & 1) == 0) {
                                ref.remove(cursor.key());
                                cursor.remove();
                            } else if ((cursor.key() & 2) == 0) {
                                ref.put(cursor.key(), cursor.value() + 1);
                                cursor.value(cursor.value() + 1);
                            }
                        }
                        assertThat(seen).isEqualTo(expected);
                    }
                }
                default -> {
                    if (random.nextInt(2000) == 0) {
                        map.clear();
                        ref.clear();
                    }
                }
            }
            assertThat(map.size()).isEqualTo(ref.size());
        }
        assertThat(map.asMap()).isEqualTo(ref);
        assertThat(map.hashCode()).isEqualTo(ref.hashCode());
        assertThat(map).isEqualTo(new Long2ObjHashMap<>(map));
        assertThat(map.keyStream().sorted().toArray()).isEqualTo(ref.keySet()
                        .stream()
                        .mapToLong(i -> i)
                        .sorted()
                        .toArray());
        assertThat(map.valueStream().mapToInt(i -> i).sorted().toArray()).isEqualTo(ref.values()
                        .stream()
                        .mapToInt(i -> i)
                        .sorted()
                        .toArray());
    }

    @Test
    void rejectsNullValues() {
        ConcurrentLong2ObjHashMap<String> map = new ConcurrentLong2ObjHashMap<>();
        assertThatThrownBy(() -> map.put(1, null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> map.putIfAbsent(0, null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> map.merge(1, null, (a, _) -> a)).isInstanceOf(NullPointerException.class);
        assertThat(map.computeIfAbsent(1, _ -> null)).isNull();
        assertThat(map.containsKey(1)).isFalse();
        assertThat(map.size()).isZero();
    }

    @Test
    void mergesAreExact() throws InterruptedException {
        ConcurrentLong2ObjHashMap<Integer> map = new ConcurrentLong2ObjHashMap<>(1);
        int keys = 5000;
        int rounds = 4;
        concurrently(id -> {
            for (int r = 0; r < rounds; r++) {
                for (int k = 0; k < keys; k++) {
                    long key = pos((k + id * 31) % keys);
                    if ((key & 1) == 0) {
                        map.merge(key, 1, Integer::sum);
                    } else {
                        map.compute(key, (_, v) -> v == null ? 1 : v + 1);
                    }
                }
            }
        });
        assertThat(map.size()).isEqualTo(keys);
        for (int k = 0; k < keys; k++) {
            assertThat(map.get(pos(k))).as("key %d", k).isEqualTo(THREADS * rounds);
        }
    }

    @Test
    void putIfAbsentHasOneWinner() throws InterruptedException {
        ConcurrentLong2ObjHashMap<Integer> map = new ConcurrentLong2ObjHashMap<>(1);
        int keys = 20_000;
        Integer[][] seen = new Integer[THREADS][keys];
        concurrently(id -> {
            for (int k = 0; k < keys; k++) {
                seen[id][k] = map.putIfAbsent(pos(k), id);
            }
        });
        for (int k = 0; k < keys; k++) {
            Integer winner = map.get(pos(k));
            int winners = 0;
            for (int t = 0; t < THREADS; t++) {
                if (seen[t][k] == null) {
                    winners++;
                    assertThat(t).isEqualTo(winner);
                } else {
                    assertThat(seen[t][k]).isEqualTo(winner);
                }
            }
            assertThat(winners).isEqualTo(1);
        }
    }

    /**
     * Each thread owns a key range and churns it while the table grows and copies. Readers check that a key only ever
     * maps to its own value.
     */
    @Test
    void disjointChurnDuringGrowth() throws InterruptedException {
        ConcurrentLong2ObjHashMap<Integer> map = new ConcurrentLong2ObjHashMap<>(1);
        int perThread = 20_000;
        AtomicBoolean stop = new AtomicBoolean();
        Thread reader = new Thread(() -> {
            SplittableRandom random = new SplittableRandom(7);
            while (!stop.get()) {
                int k = random.nextInt(THREADS * perThread);
                Integer v = map.get(pos(k));
                if (v != null && v != ~k) {
                    throw new IllegalStateException("Key " + k + " maps to " + v);
                }
            }
        });
        AtomicReference<Throwable> readerFailure = new AtomicReference<>();
        reader.setUncaughtExceptionHandler((_, e) -> readerFailure.set(e));
        reader.start();
        concurrently(id -> {
            int base = id * perThread;
            for (int round = 0; round < 3; round++) {
                for (int k = base; k < base + perThread; k++) {
                    map.put(pos(k), ~k);
                }
                for (int k = base; k < base + perThread; k += 2) {
                    Integer removed = map.remove(pos(k));
                    if (removed == null || removed != ~k) {
                        throw new IllegalStateException("Lost key " + k);
                    }
                }
            }
        });
        stop.set(true);
        reader.join();
        assertThat(readerFailure.get()).isNull();
        Long2ObjMap<Integer> expected = new Long2ObjHashMap<>();
        for (int k = 1; k < THREADS * perThread; k += 2) {
            expected.put(pos(k), ~k);
        }
        assertThat(map.size()).isEqualTo(expected.size());
        assertThat(map).isEqualTo(expected);
    }

    @Test
    void cursorRequiresCurrentEntry() {
        ConcurrentLong2ObjHashMap<String> map = new ConcurrentLong2ObjHashMap<>();
        map.put(1L, "b");
        Long2ObjCursor<String> cursor = map.cursor();
        assertThatThrownBy(cursor::key).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(cursor::value).isInstanceOf(IllegalStateException.class);
        cursor.next();
        cursor.remove();
        assertThatThrownBy(cursor::key).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> cursor.value("c")).isInstanceOf(IllegalStateException.class);
    }

}
