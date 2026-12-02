/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.longs;

import com.cleanroommc.vectra.Keys;
import com.cleanroommc.vectra.api.map.longs.Long2ObjCursor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashMap;
import java.util.Map;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class Long2ObjHashMapTest {

    @ParameterizedTest
    @CsvSource({ "1, 8", "2, 64", "3, 1000", "4, 100000", "5, 2147483647" })
    void matchesHashMap(long seed, int range) {
        SplittableRandom random = new SplittableRandom(seed);
        Long2ObjHashMap<String> map = new Long2ObjHashMap<>();
        Map<Long, String> ref = new HashMap<>();
        for (int op = 0; op < 100_000; op++) {
            if (op % 1000 == 999) {
                map.trimToSize();
            }
            long k = Keys.nextLong(random, range);
            String v = Long.toString(random.nextInt(100));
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
                        assertThat(map.computeIfPresent(k, (x, y) -> drop ? null : y + x)).isEqualTo(
                                ref.computeIfPresent(k, (x, y) -> drop ? null : y + x));
                case 9 ->
                        assertThat(map.compute(k, (_, y) -> drop ? null : y + v)).isEqualTo(ref.compute(k, (_,
                                        y) -> drop ? null : y + v));
                case 10 ->
                        assertThat(map.merge(k, v, (a, b) -> drop ? null : a + b)).isEqualTo(ref.merge(k, v, (a,
                                        b) -> drop ? null : a + b));
                case 11 -> {
                    if (random.nextInt(50) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(map.removeIf((a, b) -> (a ^ b.length()) % mod == 0)).isEqualTo(ref.entrySet()
                                        .removeIf(e -> (e.getKey() ^ e.getValue().length()) % mod == 0));
                    }
                }
                default -> {
                    if (random.nextInt(50) == 0) {
                        int expected = map.size();
                        int seen = 0;
                        for (Long2ObjCursor<String> cursor = map.cursor(); cursor.hasNext(); seen++) {
                            cursor.next();
                            assertThat(ref.get(cursor.key())).isEqualTo(cursor.value());
                            if ((cursor.key() & 1) == 0) {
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
        Long2ObjHashMap<String> map = new Long2ObjHashMap<>();
        assertThatThrownBy(() -> map.put(1, null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> map.merge(1, null, (a, _) -> a)).isInstanceOf(NullPointerException.class);
        map.put(1, "a");
        assertThat(map.containsValue("a")).isTrue();
        Long2ObjHashMap<String> other = new Long2ObjHashMap<>(4);
        other.put(1, "a");
        assertThat(map).isEqualTo(other).hasSameHashCodeAs(other);
        assertThat(map).hasToString("{1=a}");
        Map<Long, String> view = map.asMap();
        assertThat(view.get("1")).isNull();
        assertThat(view.get(null)).isNull();
        assertThat(view.containsValue(null)).isFalse();
        assertThatThrownBy(() -> view.put(null, "b")).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> view.put(2L, null)).isInstanceOf(NullPointerException.class);
    }

}
