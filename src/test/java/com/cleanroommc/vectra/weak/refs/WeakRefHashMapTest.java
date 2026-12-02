/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.weak.refs;

import com.cleanroommc.vectra.Collect;
import com.cleanroommc.vectra.Keys.Collider;
import com.cleanroommc.vectra.api.map.objs.Obj2IntCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2LongCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WeakRefHashMapTest {

    private static int orZero(Integer value) {
        return value == null ? 0 : value;
    }

    private static long orZeroL(Long value) {
        return value == null ? 0 : value;
    }

    /**
     * Keys come in pairs that are equal but distinct, so an identity map must keep both.
     */
    private static Collider[] pairs(int count) {
        Collider[] pool = new Collider[count * 2];
        for (int i = 0; i < pool.length; i++) {
            pool[i] = new Collider(i >> 1, 1 << 30);
        }
        return pool;
    }

    /**
     * {@link IdentityHashMap#equals} compares values by identity too, so entries are checked one by one.
     */
    private static void assertSameEntries(Map<?, ?> expected, int size, Map<Object, Object> visited) {
        assertThat(size).isEqualTo(expected.size());
        assertThat(visited).hasSize(expected.size());
        expected.forEach((k, v) -> assertThat(visited.get(k)).isEqualTo(v));
    }

    @ParameterizedTest
    @CsvSource({ "1, 4", "2, 32", "3, 500", "4, 20000" })
    void ref2IntMatchesIdentityHashMap(long seed, int count) {
        SplittableRandom random = new SplittableRandom(seed);
        Collider[] pool = pairs(count);
        WeakRef2IntHashMap<Collider> map = new WeakRef2IntHashMap<>();
        Map<Collider, Integer> ref = new IdentityHashMap<>();
        for (int op = 0; op < 100_000; op++) {
            if (op % 1000 == 999) {
                map.trimToSize();
            }
            Collider k = pool[random.nextInt(pool.length)];
            int v = random.nextInt(1000);
            switch (random.nextInt(13)) {
                case 0, 1, 2 -> assertThat(map.put(k, v)).isEqualTo(orZero(ref.put(k, v)));
                case 3, 4 -> assertThat(map.remove(k)).isEqualTo(orZero(ref.remove(k)));
                case 5 -> {
                    assertThat(map.get(k)).isEqualTo(ref.getOrDefault(k, 0));
                    assertThat(map.getOrDefault(k, -7)).isEqualTo(ref.getOrDefault(k, -7));
                    assertThat(map.containsKey(k)).isEqualTo(ref.containsKey(k));
                }
                case 6 -> assertThat(map.putIfAbsent(k, v)).isEqualTo(orZero(ref.putIfAbsent(k, v)));
                case 7 -> assertThat(map.addAndGet(k, v)).isEqualTo(ref.merge(k, v, Integer::sum));
                case 8 ->
                        assertThat(map.computeIfAbsent(k, x -> x.id() ^ v)).isEqualTo(ref.computeIfAbsent(k,
                                x -> x.id() ^ v));
                case 9 ->
                        assertThat(map.computeIfPresent(k, (x, y) -> x.id() + y)).isEqualTo(orZero(ref.computeIfPresent(
                                k, (x, y) -> x.id() + y)));
                case 10 -> {
                    if (random.nextInt(50) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(map.removeIf((a, b) -> (a.id() ^ b) % mod == 0)).isEqualTo(ref.entrySet()
                                        .removeIf(e -> (e.getKey().id() ^ e.getValue()) % mod == 0));
                    }
                }
                case 11 -> {
                    if (random.nextInt(50) == 0) {
                        int expected = map.size();
                        int seen = 0;
                        for (Obj2IntCursor<Collider> cursor = map.cursor(); cursor.hasNext(); seen++) {
                            cursor.next();
                            assertThat(ref.get(cursor.key())).isEqualTo(cursor.value());
                            if ((cursor.key().id() & 1) == 0) {
                                ref.remove(cursor.key());
                                cursor.remove();
                            } else {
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
        Map<Object, Object> visited = new IdentityHashMap<>();
        map.forEach(visited::put);
        assertSameEntries(ref, map.size(), visited);
        assertThat(map.keyStream().count()).isEqualTo(ref.size());
        assertThat(map.valueStream().sum()).isEqualTo(ref.values().stream().mapToInt(i -> i).sum());
    }

    @ParameterizedTest
    @CsvSource({ "1, 4", "2, 32", "3, 500", "4, 20000" })
    void ref2LongMatchesIdentityHashMap(long seed, int count) {
        SplittableRandom random = new SplittableRandom(seed);
        Collider[] pool = pairs(count);
        WeakRef2LongHashMap<Collider> map = new WeakRef2LongHashMap<>();
        Map<Collider, Long> ref = new IdentityHashMap<>();
        for (int op = 0; op < 100_000; op++) {
            if (op % 1000 == 999) {
                map.trimToSize();
            }
            Collider k = pool[random.nextInt(pool.length)];
            long v = random.nextLong(1L << 40);
            switch (random.nextInt(13)) {
                case 0, 1, 2 -> assertThat(map.put(k, v)).isEqualTo(orZeroL(ref.put(k, v)));
                case 3, 4 -> assertThat(map.remove(k)).isEqualTo(orZeroL(ref.remove(k)));
                case 5 -> {
                    assertThat(map.get(k)).isEqualTo(ref.getOrDefault(k, 0L));
                    assertThat(map.getOrDefault(k, -7L)).isEqualTo(ref.getOrDefault(k, -7L));
                    assertThat(map.containsKey(k)).isEqualTo(ref.containsKey(k));
                }
                case 6 -> assertThat(map.putIfAbsent(k, v)).isEqualTo(orZeroL(ref.putIfAbsent(k, v)));
                case 7 -> assertThat(map.addAndGet(k, v)).isEqualTo(ref.merge(k, v, Long::sum));
                case 8 ->
                        assertThat(map.computeIfAbsent(k, x -> x.id() ^ v)).isEqualTo(ref.computeIfAbsent(k,
                                x -> x.id() ^ v));
                case 9 ->
                        assertThat(map.computeIfPresent(k, (x, y) -> x.id() + y)).isEqualTo(orZeroL(
                                ref.computeIfPresent(k, (x, y) -> x.id() + y)));
                case 10 -> {
                    if (random.nextInt(50) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(map.removeIf((a, b) -> (a.id() ^ b) % mod == 0)).isEqualTo(ref.entrySet()
                                        .removeIf(e -> (e.getKey().id() ^ e.getValue()) % mod == 0));
                    }
                }
                case 11 -> {
                    if (random.nextInt(50) == 0) {
                        int expected = map.size();
                        int seen = 0;
                        for (Obj2LongCursor<Collider> cursor = map.cursor(); cursor.hasNext(); seen++) {
                            cursor.next();
                            assertThat(ref.get(cursor.key())).isEqualTo(cursor.value());
                            if ((cursor.key().id() & 1) == 0) {
                                ref.remove(cursor.key());
                                cursor.remove();
                            } else {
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
        Map<Object, Object> visited = new IdentityHashMap<>();
        map.forEach(visited::put);
        assertSameEntries(ref, map.size(), visited);
        assertThat(map.keyStream().count()).isEqualTo(ref.size());
        assertThat(map.valueStream().sum()).isEqualTo(ref.values().stream().mapToLong(i -> i).sum());
    }

    @ParameterizedTest
    @CsvSource({ "1, 4", "2, 32", "3, 500", "4, 20000" })
    void ref2ObjMatchesIdentityHashMap(long seed, int count) {
        SplittableRandom random = new SplittableRandom(seed);
        Collider[] pool = pairs(count);
        WeakRef2ObjHashMap<Collider, String> map = new WeakRef2ObjHashMap<>();
        Map<Object, String> ref = new IdentityHashMap<>();
        for (int op = 0; op < 100_000; op++) {
            if (op % 1000 == 999) {
                map.trimToSize();
            }
            Collider k = pool[random.nextInt(pool.length)];
            String v = Integer.toString(random.nextInt(100));
            boolean drop = random.nextInt(4) == 0;
            switch (random.nextInt(12)) {
                case 0, 1, 2 -> assertThat(map.put(k, v)).isEqualTo(ref.put(k, v));
                case 3, 4 -> assertThat(map.remove(k)).isEqualTo(ref.remove(k));
                case 5 -> {
                    assertThat(map.get(k)).isEqualTo(ref.get(k));
                    assertThat(map.containsKey(k)).isEqualTo(ref.containsKey(k));
                }
                case 6 -> assertThat(map.putIfAbsent(k, v)).isEqualTo(ref.putIfAbsent(k, v));
                case 7 ->
                        assertThat(map.computeIfAbsent(k, _ -> drop ? null : v)).isEqualTo(ref.computeIfAbsent(k,
                                _ -> drop ? null : v));
                case 8 ->
                        assertThat(map.computeIfPresent(k, (x, y) -> drop ? null : y + x.id())).isEqualTo(
                                ref.computeIfPresent(k, (x, y) -> drop ? null : y + ((Collider) x).id()));
                case 9 ->
                        assertThat(map.compute(k, (_, y) -> drop ? null : y + v)).isEqualTo(ref.compute(k, (_,
                                        y) -> drop ? null : y + v));
                case 10 ->
                        assertThat(map.merge(k, v, (a, b) -> drop ? null : a + b)).isEqualTo(ref.merge(k, v, (a,
                                        b) -> drop ? null : a + b));
                default -> {
                    if (random.nextInt(50) == 0) {
                        for (Obj2ObjCursor<Collider, String> cursor = map.cursor(); cursor.hasNext();) {
                            cursor.next();
                            assertThat(ref.get(cursor.key())).isEqualTo(cursor.value());
                            if ((cursor.key().id() & 1) == 0) {
                                ref.remove(cursor.key());
                                cursor.remove();
                            }
                        }
                    }
                }
            }
            assertThat(map.size()).isEqualTo(ref.size());
        }
        Map<Object, Object> visited = new IdentityHashMap<>();
        map.forEach(visited::put);
        assertSameEntries(ref, map.size(), visited);
    }

    @Test
    void equalKeysStayDistinct() {
        WeakRef2IntHashMap<String> map = new WeakRef2IntHashMap<>();
        String a = new String("block");
        String b = new String("block");
        map.put(a, 1);
        map.put(b, 2);
        assertThat(map.size()).isEqualTo(2);
        assertThat(map.get(a)).isEqualTo(1);
        assertThat(map.get(b)).isEqualTo(2);
        assertThat(map.containsKey(new String("block"))).isFalse();
    }

    @Test
    void rejectsNullKeys() {
        WeakRef2IntHashMap<Object> ints = new WeakRef2IntHashMap<>();
        WeakRef2LongHashMap<Object> longs = new WeakRef2LongHashMap<>();
        WeakRef2ObjHashMap<Object, String> objs = new WeakRef2ObjHashMap<>(0);
        assertThatThrownBy(() -> ints.get(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> ints.put(null, 1)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> longs.get(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> longs.put(null, 1)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> objs.get(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> objs.put(null, "x")).isInstanceOf(NullPointerException.class);
    }

    @Test
    void dropsClearedKeys() throws InterruptedException {
        WeakRef2IntHashMap<Object> ints = new WeakRef2IntHashMap<>();
        WeakRef2LongHashMap<Object> longs = new WeakRef2LongHashMap<>();
        WeakRef2ObjHashMap<Object, String> objs = new WeakRef2ObjHashMap<>();
        Object[] kept = new Object[100];
        for (int i = 0; i < 1000; i++) {
            Object k = new Object();
            ints.put(k, i);
            longs.put(k, i);
            objs.put(k, Integer.toString(i));
            if (i % 10 == 0) {
                kept[i / 10] = k;
            }
        }
        Collect.awaitSize(ints::size, kept.length);
        Collect.awaitSize(longs::size, kept.length);
        Collect.awaitSize(objs::size, kept.length);
        for (int i = 0; i < kept.length; i++) {
            assertThat(ints.get(kept[i])).isEqualTo(i * 10);
            assertThat(longs.get(kept[i])).isEqualTo(i * 10L);
            assertThat(objs.get(kept[i])).isEqualTo(Integer.toString(i * 10));
        }
    }

}
