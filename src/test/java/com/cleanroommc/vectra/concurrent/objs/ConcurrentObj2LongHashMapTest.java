/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.objs;

import com.cleanroommc.vectra.Keys;
import com.cleanroommc.vectra.api.map.objs.Obj2LongCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;
import com.cleanroommc.vectra.map.objs.Obj2LongHashMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static com.cleanroommc.vectra.Threads.THREADS;
import static com.cleanroommc.vectra.Threads.concurrently;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConcurrentObj2LongHashMapTest {

    private static long orZero(Long value) {
        return value == null ? 0 : value;
    }

    /**
     * Keys are fresh {@link Keys.Collider} instances, so lookups go through {@code equals} and every key shares a hash
     * with a quarter of the others.
     */
    @ParameterizedTest
    @CsvSource({ "1, 8", "2, 64", "3, 1000", "4, 100000" })
    void matchesHashMap(long seed, int range) {
        SplittableRandom random = new SplittableRandom(seed);
        ConcurrentObj2LongHashMap<Keys.Collider> map = new ConcurrentObj2LongHashMap<>(1);
        Map<Keys.Collider, Long> ref = new HashMap<>();
        int buckets = Math.max(1, range / 4);
        for (int op = 0; op < 100_000; op++) {
            Keys.Collider k = new Keys.Collider(Keys.nextInt(random, range), buckets);
            long v = Keys.nextLong(random, 1L << 40);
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
                case 8 ->
                        assertThat(map.computeIfAbsent(k, x -> x.id() ^ v)).isEqualTo(ref.computeIfAbsent(k,
                                x -> x.id() ^ v));
                case 9 ->
                        assertThat(map.computeIfPresent(k, (x, y) -> x.id() + y)).isEqualTo(orZero(ref.computeIfPresent(
                                k, (x, y) -> x.id() + y)));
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
                        assertThat(map.removeIf((a, b) -> (a.id() ^ b) % mod == 0)).isEqualTo(ref.entrySet()
                                        .removeIf(e -> (e.getKey().id() ^ e.getValue()) % mod == 0));
                    }
                }
                case 13 -> {
                    if (random.nextInt(50) == 0) {
                        Obj2LongCursor<Keys.Collider> cursor = map.cursor();
                        int expected = map.size();
                        int seen = 0;
                        while (cursor.hasNext()) {
                            cursor.next();
                            seen++;
                            assertThat(ref.get(cursor.key())).isEqualTo(cursor.value());
                            if ((cursor.key().id() & 1) == 0) {
                                ref.remove(cursor.key());
                                cursor.remove();
                            } else if ((cursor.key().id() & 2) == 0) {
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
        assertThat(map).isEqualTo(new Obj2LongHashMap<>(map));
        assertThat(map.keyStream().toList()).containsExactlyInAnyOrderElementsOf(ref.keySet());
    }

    @Test
    void rejectsNullKeys() {
        ConcurrentObj2LongHashMap<String> map = new ConcurrentObj2LongHashMap<>();
        assertThatThrownBy(() -> map.put(null, 1)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> map.get(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void releasesRemovedKeysWithoutResize() {
        ConcurrentObj2LongHashMap<Object> map = new ConcurrentObj2LongHashMap<>(512);
        List<WeakReference<Object>> refs = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            Object key = new Object();
            refs.add(new WeakReference<>(key));
            map.put(key, i);
            map.remove(key);
        }
        assertThat(map.size()).isZero();
        for (int round = 0; round < 50 && refs.stream().anyMatch(r -> r.get() != null); round++) {
            System.gc();
        }
        assertThat(refs).allMatch(r -> r.get() == null);
    }

    @Test
    void reinsertsAfterRemoval() {
        ConcurrentObj2LongHashMap<String> map = new ConcurrentObj2LongHashMap<>(1);
        for (int i = 0; i < 10_000; i++) {
            assertThat(map.put("key", i)).isEqualTo(0);
            assertThat(map.put(new String("key"), i + 1)).isEqualTo(i);
            assertThat(map.remove("key")).isEqualTo(i + 1);
            assertThat(map.containsKey("key")).isFalse();
        }
        assertThat(map.isEmpty()).isTrue();
    }

    @Test
    void countersAreExact() throws InterruptedException {
        ConcurrentObj2LongHashMap<String> map = new ConcurrentObj2LongHashMap<>(1);
        int keys = 5000;
        int rounds = 4;
        concurrently(id -> {
            for (int r = 0; r < rounds; r++) {
                for (int k = 0; k < keys; k++) {
                    int key = (k + id * 31) % keys;
                    if ((key & 1) == 0) {
                        map.addAndGet(String.valueOf(key), 1);
                    } else {
                        map.getAndUpdate(String.valueOf(key), v -> v + 1);
                    }
                }
            }
        });
        assertThat(map.size()).isEqualTo(keys);
        for (int k = 0; k < keys; k++) {
            assertThat(map.get(String.valueOf(k))).as("key %d", k).isEqualTo(THREADS * rounds);
        }
    }

    @Test
    void putIfAbsentHasOneWinner() throws InterruptedException {
        ConcurrentObj2LongHashMap<String> map = new ConcurrentObj2LongHashMap<>(1);
        int keys = 20_000;
        long[][] seen = new long[THREADS][keys];
        concurrently(id -> {
            for (int k = 0; k < keys; k++) {
                seen[id][k] = map.putIfAbsent(String.valueOf(k), id + 1);
            }
        });
        for (int k = 0; k < keys; k++) {
            long winner = map.get(String.valueOf(k));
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
        ConcurrentObj2LongHashMap<String> map = new ConcurrentObj2LongHashMap<>(1);
        int perThread = 20_000;
        AtomicBoolean stop = new AtomicBoolean();
        Thread reader = new Thread(() -> {
            SplittableRandom random = new SplittableRandom(7);
            while (!stop.get()) {
                int k = random.nextInt(THREADS * perThread);
                long v = map.get(String.valueOf(k));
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
                    map.put(String.valueOf(k), ~k);
                }
                for (int k = base; k < base + perThread; k += 2) {
                    if (map.remove(String.valueOf(k)) != ~k) {
                        throw new IllegalStateException("Lost key " + k);
                    }
                }
            }
        });
        stop.set(true);
        reader.join();
        assertThat(readerFailure.get()).isNull();
        Obj2LongMap<String> expected = new Obj2LongHashMap<>();
        for (int k = 1; k < THREADS * perThread; k += 2) {
            expected.put(String.valueOf(k), ~k);
        }
        assertThat(map.size()).isEqualTo(expected.size());
        assertThat(map).isEqualTo(expected);
    }

    /**
     * Threads put and remove a few keys that share one probe chain, so inserts keep taking over retired slots and
     * racing each other. A key that landed in two slots shows up twice, or survives its removal.
     */
    @Test
    void sharedChurnOfCollidingKeys() throws InterruptedException {
        record Collider(int id) {

            @Override
            public boolean equals(Object o) {
                return o instanceof Collider c && c.id == id;
            }

            @Override
            public int hashCode() {
                return 0;
            }

        }
        ConcurrentObj2LongHashMap<Collider> map = new ConcurrentObj2LongHashMap<>(64);
        Collider[] keys = new Collider[8];
        Arrays.setAll(keys, Collider::new);
        concurrently(id -> {
            SplittableRandom random = new SplittableRandom(id);
            for (int i = 0; i < 200_000; i++) {
                Collider key = keys[random.nextInt(keys.length)];
                if (random.nextBoolean()) {
                    map.putIfAbsent(key, key.id() + 1);
                } else {
                    map.remove(key);
                }
            }
        });
        List<Collider> seen = new ArrayList<>();
        map.forEach((k, v) -> {
            assertThat(v).isEqualTo(k.id() + 1);
            seen.add(k);
        });
        assertThat(seen).doesNotHaveDuplicates().hasSize(map.size());
        for (Collider key : keys) {
            map.remove(key);
            assertThat(map.containsKey(key)).isFalse();
        }
    }

    @Test
    void cursorRequiresCurrentEntry() {
        ConcurrentObj2LongHashMap<String> map = new ConcurrentObj2LongHashMap<>();
        map.put("a", 2L);
        Obj2LongCursor<String> cursor = map.cursor();
        assertThatThrownBy(cursor::key).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(cursor::value).isInstanceOf(IllegalStateException.class);
        cursor.next();
        cursor.remove();
        assertThatThrownBy(cursor::key).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> cursor.value(3L)).isInstanceOf(IllegalStateException.class);
    }

}
