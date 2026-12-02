/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.longs;

import com.cleanroommc.vectra.Keys;
import com.cleanroommc.vectra.api.map.longs.Long2LongCursor;
import com.cleanroommc.vectra.api.map.longs.Long2LongMap;
import com.cleanroommc.vectra.map.longs.Long2LongHashMap;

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

class ConcurrentLong2LongHashMapTest {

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

    /**
     * Value of {@code k} in the churn tests. Its halves differ, so a torn read shows up.
     */
    private static long valueOf(int k) {
        return (long) ~k << 32 | (k & 0xFFFFFFFFL);
    }

    private static long orZero(Long value) {
        return value == null ? 0 : value;
    }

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
        ConcurrentLong2LongHashMap map = new ConcurrentLong2LongHashMap(1);
        Map<Long, Long> ref = new HashMap<>();
        for (int op = 0; op < 100_000; op++) {
            long k = Keys.nextLong(random, range);
            long v = random.nextInt(4) == 0 ? random.nextLong() : Keys.nextLong(random, 1000);
            switch (random.nextInt(15)) {
                case 0, 1, 2 -> assertThat(map.put(k, v)).isEqualTo(orZero(ref.put(k, v)));
                case 3, 4 -> assertThat(map.remove(k)).isEqualTo(orZero(ref.remove(k)));
                case 5 -> {
                    assertThat(map.get(k)).isEqualTo(ref.getOrDefault(k, 0L));
                    assertThat(map.getOrDefault(k, -7)).isEqualTo(ref.getOrDefault(k, -7L));
                    assertThat(map.containsKey(k)).isEqualTo(ref.containsKey(k));
                }
                case 6 -> assertThat(map.putIfAbsent(k, v)).isEqualTo(orZero(ref.putIfAbsent(k, v)));
                case 7 -> assertThat(map.addAndGet(k, v)).isEqualTo(ref.merge(k, v, Long::sum));
                case 8 -> assertThat(map.computeIfAbsent(k, x -> x ^ v)).isEqualTo(ref.computeIfAbsent(k, x -> x ^ v));
                case 9 ->
                        assertThat(map.computeIfPresent(k, (x, y) -> x + y)).isEqualTo(orZero(ref.computeIfPresent(k,
                                Long::sum)));
                case 10 ->
                        assertThat(map.merge(k, v, (a, b) -> a * 31 + b)).isEqualTo(ref.merge(k, v, (a, b) -> a * 31
                                        + b));
                case 11 -> {
                    long old = orZero(ref.get(k));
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
                        Long2LongCursor cursor = map.cursor();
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
        assertThat(map).isEqualTo(new Long2LongHashMap(map));
        assertThat(map.keyStream().sorted().toArray()).isEqualTo(ref.keySet()
                        .stream()
                        .mapToLong(i -> i)
                        .sorted()
                        .toArray());
    }

    @Test
    void countersAreExact() throws InterruptedException {
        ConcurrentLong2LongHashMap map = new ConcurrentLong2LongHashMap(1);
        int keys = 5000;
        int rounds = 4;
        concurrently(id -> {
            for (int r = 0; r < rounds; r++) {
                for (int k = 0; k < keys; k++) {
                    long key = pos((k + id * 31) % keys);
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
            assertThat(map.get(pos(k))).as("key %d", k).isEqualTo((long) THREADS * rounds);
        }
    }

    @Test
    void putIfAbsentHasOneWinner() throws InterruptedException {
        ConcurrentLong2LongHashMap map = new ConcurrentLong2LongHashMap(1);
        int keys = 20_000;
        long[][] seen = new long[THREADS][keys];
        concurrently(id -> {
            for (int k = 0; k < keys; k++) {
                seen[id][k] = map.putIfAbsent(pos(k), id + 1);
            }
        });
        for (int k = 0; k < keys; k++) {
            long winner = map.get(pos(k));
            int winners = 0;
            for (int t = 0; t < THREADS; t++) {
                if (seen[t][k] == 0) {
                    winners++;
                    assertThat(t + 1L).isEqualTo(winner);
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
        ConcurrentLong2LongHashMap map = new ConcurrentLong2LongHashMap(1);
        int perThread = 20_000;
        AtomicBoolean stop = new AtomicBoolean();
        Thread reader = new Thread(() -> {
            SplittableRandom random = new SplittableRandom(7);
            while (!stop.get()) {
                int k = random.nextInt(THREADS * perThread);
                long v = map.get(pos(k));
                if (v != 0 && v != valueOf(k)) {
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
                    map.put(pos(k), valueOf(k));
                }
                for (int k = base; k < base + perThread; k += 2) {
                    if (map.remove(pos(k)) != valueOf(k)) {
                        throw new IllegalStateException("Lost key " + k);
                    }
                }
            }
        });
        stop.set(true);
        reader.join();
        assertThat(readerFailure.get()).isNull();
        Long2LongMap expected = new Long2LongHashMap();
        for (int k = 1; k < THREADS * perThread; k += 2) {
            expected.put(pos(k), valueOf(k));
        }
        assertThat(map.size()).isEqualTo(expected.size());
        assertThat(map).isEqualTo(expected);
    }

    /**
     * Writers swap one key between two values whose halves differ while readers check every read is one of them.
     */
    @Test
    void valuesNeverTear() throws InterruptedException {
        ConcurrentLong2LongHashMap map = new ConcurrentLong2LongHashMap();
        long a = 0x0000_0000_FFFF_FFFFL;
        long b = 0xFFFF_FFFF_0000_0000L;
        map.put(pos(1), a);
        concurrently(id -> {
            for (int i = 0; i < 200_000; i++) {
                if ((id & 1) == 0) {
                    map.put(pos(1), (i & 1) == 0 ? a : b);
                } else {
                    long v = map.get(pos(1));
                    if (v != a && v != b) {
                        throw new IllegalStateException("Torn read " + Long.toHexString(v));
                    }
                }
            }
        });
    }

    @Test
    void cursorRequiresCurrentEntry() {
        ConcurrentLong2LongHashMap map = new ConcurrentLong2LongHashMap();
        map.put(1L, 2L);
        Long2LongCursor cursor = map.cursor();
        assertThatThrownBy(cursor::key).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(cursor::value).isInstanceOf(IllegalStateException.class);
        cursor.next();
        cursor.remove();
        assertThatThrownBy(cursor::key).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> cursor.value(3L)).isInstanceOf(IllegalStateException.class);
    }

}
