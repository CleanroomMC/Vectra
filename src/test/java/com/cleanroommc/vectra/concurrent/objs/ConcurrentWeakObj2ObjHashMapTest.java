/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.objs;

import com.cleanroommc.vectra.Collect;
import com.cleanroommc.vectra.Keys;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjHashMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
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

class ConcurrentWeakObj2ObjHashMapTest {

    private static final String[] NAMES = new String[THREADS * 20_000];

    static {
        for (int i = 0; i < NAMES.length; i++) {
            NAMES[i] = String.valueOf(i);
        }
    }

    /**
     * Keys come from a pool of {@link Keys.Collider} instances, each equal to another pooled instance.
     */
    @ParameterizedTest
    @CsvSource({ "1, 8", "2, 64", "3, 1000", "4, 100000" })
    void matchesHashMap(long seed, int range) {
        SplittableRandom random = new SplittableRandom(seed);
        ConcurrentWeakObj2ObjHashMap<Keys.Collider, Integer> map = new ConcurrentWeakObj2ObjHashMap<>(1);
        Map<Keys.Collider, Integer> ref = new HashMap<>();
        Keys.Collider[] pool = new Keys.Collider[range];
        for (int i = 0; i < range; i++) {
            pool[i] = new Keys.Collider(i / 2, 1);
        }
        for (int op = 0; op < 100_000; op++) {
            Keys.Collider k = pool[random.nextInt(range)];
            int v = Keys.nextInt(random, 1000);
            switch (random.nextInt(15)) {
                case 0, 1, 2 -> assertThat(map.put(k, v)).isEqualTo(ref.put(k, v));
                case 3, 4 -> assertThat(map.remove(k)).isEqualTo(ref.remove(k));
                case 5 -> {
                    assertThat(map.get(k)).isEqualTo(ref.get(k));
                    assertThat(map.getOrDefault(k, -7)).isEqualTo(ref.getOrDefault(k, -7));
                    assertThat(map.containsKey(k)).isEqualTo(ref.containsKey(k));
                    assertThat(map.containsValue(v)).isEqualTo(ref.values().stream().anyMatch(x -> x == v));
                }
                case 6 -> assertThat(map.putIfAbsent(k, v)).isEqualTo(ref.putIfAbsent(k, v));
                case 7 ->
                        assertThat(map.compute(k, (_, y) -> y == null
                                        ? Integer.valueOf(v)
                                        : (y + v) % 3 == 0 ? null : y + v)).isEqualTo(ref.compute(k, (_, y) -> y == null
                                        ? Integer.valueOf(v)
                                        : (y + v) % 3 == 0 ? null : y + v));
                case 8 ->
                        assertThat(map.computeIfAbsent(k, x -> v % 4 == 0 ? null : x.id() ^ v)).isEqualTo(
                                ref.computeIfAbsent(k, x -> v % 4 == 0 ? null : x.id() ^ v));
                case 9 ->
                        assertThat(map.computeIfPresent(k, (x, y) -> (x.id() + y) % 3 == 0
                                        ? null
                                        : x.id() + y)).isEqualTo(ref.computeIfPresent(k, (x, y) -> (x.id() + y) % 3 == 0
                                        ? null
                                        : x.id() + y));
                case 10 ->
                        assertThat(map.merge(k, v, (a, b) -> (a + b) % 5 == 0 ? null : a * 31 + b)).isEqualTo(ref.merge(
                                k, v, (a, b) -> (a + b) % 5 == 0 ? null : a * 31 + b));
                case 11 -> {
                    if (random.nextInt(50) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(map.removeIf((a, b) -> (a.id() ^ b) % mod == 0)).isEqualTo(ref.entrySet()
                                        .removeIf(e -> (e.getKey().id() ^ e.getValue()) % mod == 0));
                    }
                }
                case 12 -> {
                    if (random.nextInt(50) == 0) {
                        Obj2ObjCursor<Keys.Collider, Integer> cursor = map.cursor();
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
        Map<Keys.Collider, Integer> seen = new HashMap<>();
        map.forEach(seen::put);
        assertThat(seen.keySet()).isEqualTo(ref.keySet());
        ref.forEach((k, v) -> assertThat(seen.get(k)).isEqualTo(v));
        assertThat(map.keyStream().count()).isEqualTo(ref.size());
        assertThat(map.valueStream().mapToInt(i -> i).sorted().toArray()).isEqualTo(ref.values()
                        .stream()
                        .mapToInt(i -> i)
                        .sorted()
                        .toArray());
    }

    @Test
    void rejectsNulls() {
        ConcurrentWeakObj2ObjHashMap<String, String> map = new ConcurrentWeakObj2ObjHashMap<>();
        assertThatThrownBy(() -> map.put(null, "a")).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> map.get(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> map.put("a", null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> map.putIfAbsent("a", null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> map.merge("a", null, (a, _) -> a)).isInstanceOf(NullPointerException.class);
        assertThat(map.computeIfAbsent("a", _ -> null)).isNull();
        assertThat(map.containsKey("a")).isFalse();
        assertThat(map.size()).isZero();
    }

    @Test
    void releasesRemovedKeys() {
        ConcurrentWeakObj2ObjHashMap<Object, Integer> map = new ConcurrentWeakObj2ObjHashMap<>();
        List<WeakReference<Object>> refs = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            Object key = new Object();
            refs.add(new WeakReference<>(key));
            switch (i % 3) {
                case 0 -> {
                    map.put(key, i);
                    map.remove(key);
                }
                case 1 -> map.computeIfAbsent(key, _ -> null);
                default -> {
                    map.put(key, i);
                    map.compute(key, (_, _) -> null);
                }
            }
        }
        assertThat(map.size()).isZero();
        for (int round = 0; round < 50 && refs.stream().anyMatch(r -> r.get() != null); round++) {
            System.gc();
        }
        assertThat(refs).allMatch(r -> r.get() == null);
    }

    @Test
    void keepsEqualKeyAfterOldKeyIsCleared() {
        ConcurrentWeakObj2ObjHashMap<String, Integer> map = new ConcurrentWeakObj2ObjHashMap<>();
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
        ConcurrentWeakObj2ObjHashMap<String, Integer> map = new ConcurrentWeakObj2ObjHashMap<>(1);
        for (int i = 0; i < 10_000; i++) {
            assertThat(map.put("key", i)).isNull();
            assertThat(map.put(new String("key"), i + 1)).isEqualTo(i);
            assertThat(map.remove("key")).isEqualTo(i + 1);
            assertThat(map.containsKey("key")).isFalse();
        }
        assertThat(map.isEmpty()).isTrue();
    }

    @Test
    void mergesAreExact() throws InterruptedException {
        ConcurrentWeakObj2ObjHashMap<String, Integer> map = new ConcurrentWeakObj2ObjHashMap<>(1);
        int keys = 5000;
        int rounds = 4;
        concurrently(id -> {
            for (int r = 0; r < rounds; r++) {
                for (int k = 0; k < keys; k++) {
                    int key = (k + id * 31) % keys;
                    if ((key & 1) == 0) {
                        map.merge(NAMES[key], 1, Integer::sum);
                    } else {
                        map.compute(NAMES[key], (_, v) -> v == null ? 1 : v + 1);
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
        ConcurrentWeakObj2ObjHashMap<String, Integer> map = new ConcurrentWeakObj2ObjHashMap<>(1);
        int keys = 20_000;
        Integer[][] seen = new Integer[THREADS][keys];
        concurrently(id -> {
            for (int k = 0; k < keys; k++) {
                seen[id][k] = map.putIfAbsent(NAMES[k], id + 1);
            }
        });
        for (int k = 0; k < keys; k++) {
            Integer winner = map.get(NAMES[k]);
            int winners = 0;
            for (int t = 0; t < THREADS; t++) {
                if (seen[t][k] == null) {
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
        ConcurrentWeakObj2ObjHashMap<String, Integer> map = new ConcurrentWeakObj2ObjHashMap<>(1);
        int perThread = 20_000;
        AtomicBoolean stop = new AtomicBoolean();
        Thread reader = new Thread(() -> {
            SplittableRandom random = new SplittableRandom(7);
            while (!stop.get()) {
                int k = random.nextInt(THREADS * perThread);
                Integer v = map.get(NAMES[k]);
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
                    map.put(NAMES[k], ~k);
                }
                for (int k = base; k < base + perThread; k += 2) {
                    Integer old = map.remove(NAMES[k]);
                    if (old == null || old != ~k) {
                        throw new IllegalStateException("Lost key " + k);
                    }
                }
            }
        });
        stop.set(true);
        reader.join();
        assertThat(readerFailure.get()).isNull();
        Obj2ObjMap<String, Integer> expected = new Obj2ObjHashMap<>();
        for (int k = 1; k < THREADS * perThread; k += 2) {
            expected.put(NAMES[k], ~k);
        }
        assertThat(map.size()).isEqualTo(expected.size());
        assertThat(map).isEqualTo(expected);
        assertThat(map.hashCode()).isEqualTo(expected.hashCode());
    }

    @Test
    void cursorRequiresCurrentEntry() {
        ConcurrentWeakObj2ObjHashMap<String, String> map = new ConcurrentWeakObj2ObjHashMap<>();
        map.put("a", "b");
        Obj2ObjCursor<String, String> cursor = map.cursor();
        assertThatThrownBy(cursor::key).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(cursor::value).isInstanceOf(IllegalStateException.class);
        cursor.next();
        cursor.remove();
        assertThatThrownBy(cursor::key).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> cursor.value("c")).isInstanceOf(IllegalStateException.class);
    }

    /**
     * Threads insert keys they keep alongside keys they drop at once, while another thread keeps collecting. The map
     * grows from one slot, so cleared keys get evicted while tables are copied.
     */
    @Test
    void dropsClearedKeysUnderChurn() throws InterruptedException {
        ConcurrentWeakObj2ObjHashMap<Object, Integer> map = new ConcurrentWeakObj2ObjHashMap<>(1);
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
            assertThat(map.get(kept[n])).isEqualTo(n);
        }
    }

}
