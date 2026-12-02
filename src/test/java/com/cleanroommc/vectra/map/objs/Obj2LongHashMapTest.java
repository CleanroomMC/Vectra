/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.objs;

import com.cleanroommc.vectra.Keys;
import com.cleanroommc.vectra.Keys.Collider;
import com.cleanroommc.vectra.api.map.objs.Obj2LongCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashMap;
import java.util.Map;
import java.util.OptionalLong;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class Obj2LongHashMapTest {

    private static long orZero(Long value) {
        return value == null ? 0 : value;
    }

    /**
     * Collider keys force long probe chains, a single bucket makes every key collide.
     */
    @ParameterizedTest
    @CsvSource({ "1, 8, 1", "2, 64, 3", "3, 1000, 1000", "4, 100000, 7", "5, 2147483647, 2147483647" })
    void matchesHashMap(long seed, int range, int buckets) {
        SplittableRandom random = new SplittableRandom(seed);
        Obj2LongHashMap<Collider> map = new Obj2LongHashMap<>();
        Map<Collider, Long> ref = new HashMap<>();
        int ops = buckets < 8 && range > 64 ? 20_000 : 100_000;
        for (int op = 0; op < ops; op++) {
            if (op % 1000 == 999) {
                map.trimToSize();
            }
            Collider k = new Collider(Keys.nextInt(random, range), buckets);
            long v = Keys.nextLong(random, 1000);
            switch (random.nextInt(14)) {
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
                    if (random.nextInt(50) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(map.removeIf((a, b) -> (a.id() ^ b) % mod == 0)).isEqualTo(ref.entrySet()
                                        .removeIf(e -> (e.getKey().id() ^ e.getValue()) % mod == 0));
                    }
                }
                case 12 -> {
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
        assertThat(map.asMap()).isEqualTo(ref);
        assertThat(map.hashCode()).isEqualTo(ref.hashCode());
    }

    @Test
    void contracts() {
        Obj2LongHashMap<String> map = new Obj2LongHashMap<>();
        assertThatThrownBy(() -> map.put(null, 1)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> map.get(null)).isInstanceOf(NullPointerException.class);
        assertThat(map.getOptional("a")).isEmpty();
        assertThat(map.incrementAndGet("a")).isEqualTo(1);
        assertThat(map.getOptional("a")).isEqualTo(OptionalLong.of(1));
        Obj2LongHashMap<String> other = new Obj2LongHashMap<>(4);
        other.put(new String("a"), 1);
        assertThat(map).isEqualTo(other).hasSameHashCodeAs(other);
        Map<String, Long> view = map.asMap();
        assertThat(view.get(null)).isNull();
        assertThat(view.get(1)).isNull();
        assertThat(view.containsKey(null)).isFalse();
        assertThat(view.remove(null)).isNull();
        assertThat(view.put("b", 0L)).isNull();
        assertThat(view.get("b")).isEqualTo(0);
        assertThatThrownBy(() -> view.put(null, 1L)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void unmodifiable() {
        Obj2LongMap<String> map = Obj2LongMap.of("a", 1, "b", 0);
        assertThat(map.getOptional("b")).hasValue(0);
        assertThat(map).isEqualTo(new Obj2LongHashMap<>(map));
        assertThatThrownBy(() -> map.getAndIncrement("a")).isInstanceOf(UnsupportedOperationException.class);
    }

}
