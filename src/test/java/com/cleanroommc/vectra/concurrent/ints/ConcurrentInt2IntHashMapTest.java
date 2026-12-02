/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.ints;

import com.cleanroommc.vectra.Keys;
import com.cleanroommc.vectra.api.map.ints.Int2IntCursor;
import com.cleanroommc.vectra.api.map.ints.Int2IntMap;
import com.cleanroommc.vectra.map.ints.Int2IntHashMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.IntConsumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConcurrentInt2IntHashMapTest {

    private static final int THREADS = Math.max(4, Runtime.getRuntime().availableProcessors());

    /**
     * Runs {@code body} on {@link #THREADS} threads released together, rethrowing the first failure.
     */
    static void concurrently(IntConsumer body) throws InterruptedException {
        CyclicBarrier start = new CyclicBarrier(THREADS);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < THREADS; t++) {
            int id = t;
            Thread thread = new Thread(() -> {
                try {
                    start.await();
                    body.accept(id);
                } catch (Throwable e) {
                    failure.compareAndSet(null, e);
                }
            });
            threads.add(thread);
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        if (failure.get() != null) {
            throw new AssertionError(failure.get());
        }
    }

    private static int orZero(Integer value) {
        return value == null ? 0 : value;
    }

    @ParameterizedTest
    @CsvSource({ "1, 8", "2, 64", "3, 1000", "4, 100000", "5, 2147483647" })
    void matchesHashMap(long seed, int range) {
        SplittableRandom random = new SplittableRandom(seed);
        ConcurrentInt2IntHashMap map = new ConcurrentInt2IntHashMap(1);
        Map<Integer, Integer> ref = new HashMap<>();
        for (int op = 0; op < 100_000; op++) {
            int k = Keys.nextInt(random, range);
            int v = Keys.nextInt(random, 1000);
            switch (random.nextInt(15)) {
                case 0, 1, 2 -> assertThat(map.put(k, v)).isEqualTo(orZero(ref.put(k, v)));
                case 3, 4 -> assertThat(map.remove(k)).isEqualTo(orZero(ref.remove(k)));
                case 5 -> {
                    assertThat(map.get(k)).isEqualTo(ref.getOrDefault(k, 0));
                    assertThat(map.getOrDefault(k, -7)).isEqualTo(ref.getOrDefault(k, -7));
                    assertThat(map.containsKey(k)).isEqualTo(ref.containsKey(k));
                }
                case 6 -> assertThat(map.putIfAbsent(k, v)).isEqualTo(orZero(ref.putIfAbsent(k, v)));
                case 7 -> assertThat(map.addAndGet(k, v)).isEqualTo(ref.merge(k, v, Integer::sum));
                case 8 -> assertThat(map.computeIfAbsent(k, x -> x ^ v)).isEqualTo(ref.computeIfAbsent(k, x -> x ^ v));
                case 9 ->
                        assertThat(map.computeIfPresent(k, (x, y) -> x + y)).isEqualTo(orZero(ref.computeIfPresent(k,
                                Integer::sum)));
                case 10 ->
                        assertThat(map.merge(k, v, (a, b) -> a * 31 + b)).isEqualTo(ref.merge(k, v, (a, b) -> a * 31
                                        + b));
                case 11 -> {
                    int old = orZero(ref.get(k));
                    ref.put(k, old - v);
                    assertThat(map.getAndAdd(k, -v)).isEqualTo(old);
                }
                case 12 -> {
                    if (random.nextInt(50) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(map.removeIf((a, b) -> (a ^ b) % mod == 0)).isEqualTo(ref.entrySet()
                                        .removeIf(e -> (e.getKey() ^ e.getValue()) % mod == 0));
                    }
                }
                case 13 -> {
                    if (random.nextInt(50) == 0) {
                        Int2IntCursor cursor = map.cursor();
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
        assertThat(map).isEqualTo(new Int2IntHashMap(map));
        assertThat(map.keyStream().sorted().toArray()).isEqualTo(ref.keySet()
                        .stream()
                        .mapToInt(i -> i)
                        .sorted()
                        .toArray());
    }

    @Test
    void countersAreExact() throws InterruptedException {
        ConcurrentInt2IntHashMap map = new ConcurrentInt2IntHashMap(1);
        int keys = 5000;
        int rounds = 4;
        concurrently(id -> {
            for (int r = 0; r < rounds; r++) {
                for (int k = 0; k < keys; k++) {
                    int key = (k + id * 31) % keys;
                    if ((key & 1) == 0) {
                        map.addAndGet(key, 1);
                    } else {
                        map.getAndUpdate(key, v -> v + 1);
                    }
                }
            }
        });
        assertThat(map.size()).isEqualTo(keys);
        for (int k = 0; k < keys; k++) {
            assertThat(map.get(k)).as("key %d", k).isEqualTo(THREADS * rounds);
        }
    }

    @Test
    void putIfAbsentHasOneWinner() throws InterruptedException {
        ConcurrentInt2IntHashMap map = new ConcurrentInt2IntHashMap(1);
        int keys = 20_000;
        int[][] seen = new int[THREADS][keys];
        concurrently(id -> {
            for (int k = 0; k < keys; k++) {
                seen[id][k] = map.putIfAbsent(k, id + 1);
            }
        });
        for (int k = 0; k < keys; k++) {
            int winner = map.get(k);
            int winners = 0;
            for (int t = 0; t < THREADS; t++) {
                if (seen[t][k] == 0) {
                    winners++;
                    assertThat(t + 1).isEqualTo(winner);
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
        ConcurrentInt2IntHashMap map = new ConcurrentInt2IntHashMap(1);
        int perThread = 20_000;
        AtomicBoolean stop = new AtomicBoolean();
        Thread reader = new Thread(() -> {
            SplittableRandom random = new SplittableRandom(7);
            while (!stop.get()) {
                int k = random.nextInt(THREADS * perThread);
                int v = map.get(k);
                if (v != 0 && v != ~k) {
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
                    map.put(k, ~k);
                }
                for (int k = base; k < base + perThread; k += 2) {
                    if (map.remove(k) != ~k) {
                        throw new IllegalStateException("Lost key " + k);
                    }
                }
            }
        });
        stop.set(true);
        reader.join();
        assertThat(readerFailure.get()).isNull();
        Int2IntMap expected = new Int2IntHashMap();
        for (int k = 1; k < THREADS * perThread; k += 2) {
            expected.put(k, ~k);
        }
        assertThat(map.size()).isEqualTo(expected.size());
        assertThat(map).isEqualTo(expected);
    }

    @Test
    void cursorRequiresCurrentEntry() {
        ConcurrentInt2IntHashMap map = new ConcurrentInt2IntHashMap();
        map.put(1, 2);
        Int2IntCursor cursor = map.cursor();
        assertThatThrownBy(cursor::key).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(cursor::value).isInstanceOf(IllegalStateException.class);
        cursor.next();
        cursor.remove();
        assertThatThrownBy(cursor::key).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> cursor.value(3)).isInstanceOf(IllegalStateException.class);
    }

}
