/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.weak.objs;

import com.cleanroommc.vectra.Collect;
import com.cleanroommc.vectra.Keys;
import com.cleanroommc.vectra.Keys.Collider;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashMap;
import java.util.Map;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WeakObj2ObjHashMapTest {

    @ParameterizedTest
    @CsvSource({ "1, 8, 1", "2, 64, 3", "3, 1000, 1000", "4, 100000, 7", "5, 2147483647, 2147483647" })
    void matchesHashMap(long seed, int range, int buckets) {
        SplittableRandom random = new SplittableRandom(seed);
        WeakObj2ObjHashMap<Collider, String> map = new WeakObj2ObjHashMap<>();
        Map<Collider, String> ref = new HashMap<>();
        int ops = buckets < 8 && range > 64 ? 20_000 : 100_000;
        for (int op = 0; op < ops; op++) {
            if (op % 1000 == 999) {
                map.trimToSize();
            }
            Collider k = new Collider(Keys.nextInt(random, range), buckets);
            String v = Integer.toString(random.nextInt(100));
            boolean drop = random.nextInt(4) == 0;
            switch (random.nextInt(13)) {
                case 0, 1, 2 -> assertThat(map.put(k, v)).isEqualTo(ref.put(k, v));
                case 3, 4 -> assertThat(map.remove(k)).isEqualTo(ref.remove(k));
                case 5 -> {
                    assertThat(map.get(k)).isEqualTo(ref.get(k));
                    assertThat(map.getOrDefault(k, "x")).isEqualTo(ref.getOrDefault(k, "x"));
                    assertThat(map.containsKey(k)).isEqualTo(ref.containsKey(k));
                }
                case 6 -> assertThat(map.putIfAbsent(k, v)).isEqualTo(ref.putIfAbsent(k, v));
                case 7 ->
                        assertThat(map.computeIfAbsent(k, _ -> drop ? null : v)).isEqualTo(ref.computeIfAbsent(k,
                                _ -> drop ? null : v));
                case 8 ->
                        assertThat(map.computeIfPresent(k, (x, y) -> drop ? null : y + x.id())).isEqualTo(
                                ref.computeIfPresent(k, (x, y) -> drop ? null : y + x.id()));
                case 9 ->
                        assertThat(map.compute(k, (_, y) -> drop ? null : y + v)).isEqualTo(ref.compute(k, (_,
                                        y) -> drop ? null : y + v));
                case 10 ->
                        assertThat(map.merge(k, v, (a, b) -> drop ? null : a + b)).isEqualTo(ref.merge(k, v, (a,
                                        b) -> drop ? null : a + b));
                case 11 -> {
                    if (random.nextInt(50) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(map.removeIf((a, b) -> (a.id() ^ b.length()) % mod == 0)).isEqualTo(ref.entrySet()
                                        .removeIf(e -> (e.getKey().id() ^ e.getValue().length()) % mod == 0));
                    }
                }
                default -> {
                    if (random.nextInt(50) == 0) {
                        int expected = map.size();
                        int seen = 0;
                        for (Obj2ObjCursor<Collider, String> cursor = map.cursor(); cursor.hasNext(); seen++) {
                            cursor.next();
                            assertThat(ref.get(cursor.key())).isEqualTo(cursor.value());
                            if ((cursor.key().id() & 1) == 0) {
                                ref.remove(cursor.key());
                                cursor.remove();
                            } else {
                                ref.put(cursor.key(), "c");
                                cursor.value("c");
                            }
                        }
                        assertThat(seen).isEqualTo(expected);
                    }
                }
            }
            assertThat(map.size()).isEqualTo(ref.size());
        }
        assertThat(map.asMap()).isEqualTo(ref);
        assertThat(map.hashCode()).isEqualTo(ref.hashCode());
    }

    @Test
    void contracts() {
        WeakObj2ObjHashMap<String, String> map = new WeakObj2ObjHashMap<>();
        assertThatThrownBy(() -> map.put(null, "a")).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> map.put("a", null)).isInstanceOf(NullPointerException.class);
        map.put("a", "b");
        WeakObj2ObjHashMap<String, String> other = new WeakObj2ObjHashMap<>(4);
        other.put("a", "b");
        assertThat(map).isEqualTo(other).hasSameHashCodeAs(other);
        Map<String, String> view = map.asMap();
        assertThat(view.get(null)).isNull();
        assertThat(view.get(1)).isNull();
        assertThat(view.remove(null)).isNull();
        assertThat(view.containsValue(null)).isFalse();
        assertThatThrownBy(() -> view.put(null, "c")).isInstanceOf(NullPointerException.class);
        assertThat(view.entrySet().iterator().next()).isEqualTo(Map.entry("a", "b"));
    }

    @Test
    void dropsClearedKeys() throws InterruptedException {
        WeakObj2ObjHashMap<Collider, String> map = new WeakObj2ObjHashMap<>();
        Collider[] kept = new Collider[100];
        for (int i = 0; i < 1000; i++) {
            Collider k = new Collider(i, 7);
            map.put(k, Integer.toString(i));
            if (i % 10 == 0) {
                kept[i / 10] = k;
            }
        }
        Collect.awaitSize(map::size, kept.length);
        for (Collider k : kept) {
            assertThat(map.get(k)).isEqualTo(Integer.toString(k.id()));
        }
        assertThat(map.keyStream().count()).isEqualTo(kept.length);
        int seen = 0;
        for (Obj2ObjCursor<Collider, String> cursor = map.cursor(); cursor.hasNext(); seen++) {
            cursor.next();
        }
        assertThat(seen).isEqualTo(kept.length);
    }

}
