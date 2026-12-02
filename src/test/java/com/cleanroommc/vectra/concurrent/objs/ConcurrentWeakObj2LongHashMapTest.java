/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.objs;

import com.cleanroommc.vectra.Collect;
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
import java.util.concurrent.locks.LockSupport;

import static com.cleanroommc.vectra.Threads.THREADS;
import static com.cleanroommc.vectra.Threads.concurrently;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConcurrentWeakObj2LongHashMapTest {

    private static final String[] NAMES = new String[THREADS * 20_000];

    static {
        for (int i = 0; i < NAMES.length; i++) {
            NAMES[i] = String.valueOf(i);
        }
    }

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
        ConcurrentWeakObj2LongHashMap<Keys.Collider> map = new ConcurrentWeakObj2LongHashMap<>(1);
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
        ConcurrentWeakObj2LongHashMap<String> map = new ConcurrentWeakObj2LongHashMap<>();
        assertThatThrownBy(() -> map.put(null, 1)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> map.get(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void releasesRemovedKeys() {
        ConcurrentWeakObj2LongHashMap<Object> map = new ConcurrentWeakObj2LongHashMap<>();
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
    void keepsEqualKeyAfterOldKeyIsCleared() {
        ConcurrentWeakObj2LongHashMap<String> map = new ConcurrentWeakObj2LongHashMap<>();
        String old = new String("key");
        WeakReference<String> ref = new WeakReference<>(old);
        map.put(old, 1);
        map.remove(old);
        old = null;
        String kept = new String("key");
        map.put(kept, 7);
        for (int round = 0; round < 50 && ref.get() != null; round++) {
            System.gc();
        }
        assertThat(ref.get()).isNull();
        assertThat(map.size()).isEqualTo(1);
        assertThat(map.get(kept)).isEqualTo(7);
    }

    @Test
    void reinsertsAfterRemoval() {
        ConcurrentWeakObj2LongHashMap<String> map = new ConcurrentWeakObj2LongHashMap<>(1);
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
        ConcurrentWeakObj2LongHashMap<String> map = new ConcurrentWeakObj2LongHashMap<>(1);
        int keys = 5000;
        int rounds = 4;
        concurrently(id -> {
            for (int r = 0; r < rounds; r++) {
                for (int k = 0; k < keys; k++) {
                    int key = (k + id * 31) % keys;
                    if ((key & 1) == 0) {
                        map.addAndGet(NAMES[key], 1);
                    } else {
                        map.getAndUpdate(NAMES[key], v -> v + 1);
                    }
                }
            }
        });
        assertThat(map.size()).isEqualTo(keys);
        for (int k = 0; k < keys; k++) {
            assertThat(map.get(NAMES[k])).as("key %d", k).isEqualTo(THREADS * rounds);
        }
    }

    @Test
    void putIfAbsentHasOneWinner() throws InterruptedException {
        ConcurrentWeakObj2LongHashMap<String> map = new ConcurrentWeakObj2LongHashMap<>(1);
        int keys = 20_000;
        long[][] seen = new long[THREADS][keys];
        concurrently(id -> {
            for (int k = 0; k < keys; k++) {
                seen[id][k] = map.putIfAbsent(NAMES[k], id + 1);
            }
        });
        for (int k = 0; k < keys; k++) {
            long winner = map.get(NAMES[k]);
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
        ConcurrentWeakObj2LongHashMap<String> map = new ConcurrentWeakObj2LongHashMap<>(1);
        int perThread = 20_000;
        AtomicBoolean stop = new AtomicBoolean();
        Thread reader = new Thread(() -> {
            SplittableRandom random = new SplittableRandom(7);
            while (!stop.get()) {
                int k = random.nextInt(THREADS * perThread);
                long v = map.get(NAMES[k]);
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
                    map.put(NAMES[k], ~k);
                }
                for (int k = base; k < base + perThread; k += 2) {
                    if (map.remove(NAMES[k]) != ~k) {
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
            expected.put(NAMES[k], ~k);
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
        ConcurrentWeakObj2LongHashMap<Collider> map = new ConcurrentWeakObj2LongHashMap<>(64);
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
        ConcurrentWeakObj2LongHashMap<String> map = new ConcurrentWeakObj2LongHashMap<>();
        map.put("a", 2L);
        Obj2LongCursor<String> cursor = map.cursor();
        assertThatThrownBy(cursor::key).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(cursor::value).isInstanceOf(IllegalStateException.class);
        cursor.next();
        cursor.remove();
        assertThatThrownBy(cursor::key).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> cursor.value(3L)).isInstanceOf(IllegalStateException.class);
    }

    /**
     * Threads insert keys they keep alongside keys they drop at once, while another thread keeps collecting. The map
     * grows from one slot, so cleared keys get evicted while tables are copied.
     */
    @Test
    void dropsClearedKeysUnderChurn() throws InterruptedException {
        ConcurrentWeakObj2LongHashMap<Object> map = new ConcurrentWeakObj2LongHashMap<>(1);
        int perThread = 2000;
        Object[] kept = new Object[THREADS * perThread];
        AtomicBoolean stop = new AtomicBoolean();
        Thread collector = new Thread(() -> {
            while (!stop.get()) {
                System.gc();
                LockSupport.parkNanos(5_000_000);
            }
        });
        collector.start();
        concurrently(id -> {
            for (int i = 0; i < perThread; i++) {
                int n = id * perThread + i;
                Object key = new Keys.Collider(n, 1 << 30);
                kept[n] = key;
                map.put(key, n);
                for (int j = 0; j < 8; j++) {
                    map.put(new Keys.Collider(-1 - n * 8 - j, 1 << 30), n);
                }
            }
        });
        stop.set(true);
        collector.join();
        Collect.awaitSize(map::size, kept.length);
        for (int n = 0; n < kept.length; n++) {
            assertThat(map.get(kept[n])).isEqualTo((long) n);
        }
    }

}
