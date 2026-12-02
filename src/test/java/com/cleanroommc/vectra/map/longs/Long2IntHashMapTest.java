/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.longs;

import com.cleanroommc.vectra.Keys;
import com.cleanroommc.vectra.api.map.longs.Long2IntCursor;
import com.cleanroommc.vectra.api.map.longs.Long2IntMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.OptionalInt;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class Long2IntHashMapTest {

    private static int orZero(Integer value) {
        return value == null ? 0 : value;
    }

    /**
     * Small ranges keep the map at a steady size so inserts and removals churn through the same slots.
     */
    @ParameterizedTest
    @CsvSource({ "1, 8", "2, 64", "3, 1000", "4, 100000", "5, 2147483647" })
    void matchesHashMap(long seed, int range) {
        SplittableRandom random = new SplittableRandom(seed);
        Long2IntHashMap map = new Long2IntHashMap();
        Map<Long, Integer> ref = new HashMap<>();
        for (int op = 0; op < 100_000; op++) {
            if (op % 1000 == 999) {
                map.trimToSize();
            }
            long k = Keys.nextLong(random, range);
            int v = Keys.nextInt(random, 1000);
            switch (random.nextInt(14)) {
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
                        assertThat(map.computeIfAbsent(k, x -> (int) x ^ v)).isEqualTo(ref.computeIfAbsent(k,
                                x -> (int) (long) x ^ v));
                case 9 ->
                        assertThat(map.computeIfPresent(k, (x, y) -> (int) x + y)).isEqualTo(orZero(
                                ref.computeIfPresent(k, (x, y) -> (int) (long) x + y)));
                case 10 ->
                        assertThat(map.merge(k, v, (a, b) -> a * 31 + b)).isEqualTo(ref.merge(k, v, (a, b) -> a * 31
                                        + b));
                case 11 -> {
                    if (random.nextInt(50) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(map.removeIf((a, b) -> (a ^ b) % mod == 0)).isEqualTo(ref.entrySet()
                                        .removeIf(e -> (e.getKey() ^ e.getValue()) % mod == 0));
                    }
                }
                case 12 -> {
                    if (random.nextInt(50) == 0) {
                        Long2IntCursor cursor = map.cursor();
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
        Map<Long, Integer> visited = new HashMap<>();
        map.forEach(visited::put);
        assertThat(visited).isEqualTo(ref);
    }

    @Test
    void cursorVisitsEveryEntryWhileRemoving() {
        for (int n = 0; n < 300; n += 7) {
            Long2IntHashMap map = new Long2IntHashMap();
            for (int i = 0; i < n; i++) {
                map.put(i * 0x10001, i);
            }
            int seen = 0;
            for (Long2IntCursor cursor = map.cursor(); cursor.hasNext();) {
                cursor.next();
                cursor.remove();
                seen++;
            }
            assertThat(seen).isEqualTo(n);
            assertThat(map.isEmpty()).isTrue();
        }
    }

    /**
     * Dense small tables make clusters wrap past the end often, which backward shift moves behind the cursor.
     */
    @Test
    void cursorRemovalNeverSkipsOrRepeats() {
        SplittableRandom random = new SplittableRandom(7);
        for (int round = 0; round < 5000; round++) {
            Long2IntHashMap map = new Long2IntHashMap();
            Map<Long, Integer> ref = new HashMap<>();
            for (int i = random.nextInt(1, 48); i > 0; i--) {
                long k = Keys.nextLong(random, 96);
                map.put(k, i);
                ref.put(k, i);
            }
            Map<Long, Integer> visited = new HashMap<>();
            Map<Long, Integer> kept = new HashMap<>();
            for (Long2IntCursor cursor = map.cursor(); cursor.hasNext();) {
                cursor.next();
                assertThat(visited.put(cursor.key(), cursor.value())).isNull();
                if (random.nextBoolean()) {
                    cursor.remove();
                } else {
                    kept.put(cursor.key(), cursor.value());
                }
            }
            assertThat(visited).isEqualTo(ref);
            assertThat(map.asMap()).isEqualTo(kept);
        }
    }

    @Test
    void contracts() {
        Long2IntHashMap map = new Long2IntHashMap();
        assertThat(map.get(5)).isZero();
        assertThat(map.getOptional(5)).isEmpty();
        map.put(5, 0);
        assertThat(map.getOptional(5)).isEqualTo(OptionalInt.of(0));
        assertThat(map.incrementAndGet(5)).isEqualTo(1);
        assertThat(map.containsValue(1)).isTrue();

        Long2IntHashMap other = new Long2IntHashMap();
        other.put(5, 1);
        assertThat(map).isEqualTo(other).hasSameHashCodeAs(other);
        assertThat(map.forEachWhile((_, _) -> false)).isFalse();

        Map<Long, Integer> view = map.asMap();
        assertThat(view.get(null)).isNull();
        assertThat(view.get("5")).isNull();
        assertThat(view.get(5)).isNull();
        assertThat(view.containsKey(null)).isFalse();
        assertThat(view.remove("5")).isNull();
        assertThat(view.get(6)).isNull();
        assertThat(view.put(6L, 0)).isNull();
        assertThat(view.put(6L, 2)).isEqualTo(0);
        assertThatThrownBy(() -> view.put(null, 1)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> view.put(1L, null)).isInstanceOf(NullPointerException.class);
        Iterator<Map.Entry<Long, Integer>> it = view.entrySet().iterator();
        Map.Entry<Long, Integer> entry = it.next();
        assertThatThrownBy(() -> entry.setValue(9)).isInstanceOf(UnsupportedOperationException.class);
        it.remove();
        assertThatThrownBy(it::remove).isInstanceOf(IllegalStateException.class);
        assertThat(map.size()).isEqualTo(1);
    }

    @Test
    void copies() {
        Long2IntHashMap map = new Long2IntHashMap(Long2IntMap.of(0, 0, 1, 2));
        Long2IntHashMap copy = new Long2IntHashMap(map);
        assertThat(copy).isEqualTo(map);
        copy.putAll(map);
        assertThat(copy.size()).isEqualTo(2);
        map.put(0, 1);
        assertThat(copy).isNotEqualTo(map);
        assertThat(copy.asMap().remove(5L)).isNull();
        assertThat(copy.asMap().remove(0L)).isEqualTo(0);
    }

    @Test
    void numeric() {
        Long2IntHashMap map = new Long2IntHashMap();
        assertThat(map.getAndIncrement(1)).isZero();
        assertThat(map.incrementAndGet(1)).isEqualTo(2);
        assertThat(map.getAndAdd(1, 3)).isEqualTo(2);
        assertThat(map.decrementAndGet(2)).isEqualTo(-1);
        assertThat(map.updateAndGet(1, v -> v * 10)).isEqualTo(50);
        assertThat(map.getAndAccumulate(3, 7, Integer::sum)).isZero();
        assertThat(map).isEqualTo(Long2IntMap.of(1, 50, 2, -1, 3, 7));
    }

    @Test
    void unmodifiable() {
        Long2IntMap map = Long2IntMap.of(0, 1, 2, 3);
        assertThat(map).isEqualTo(new Long2IntHashMap(map)).hasSameHashCodeAs(new Long2IntHashMap(map));
        assertThat(map.get(2)).isEqualTo(3);
        assertThat(Long2IntMap.copyOf(map)).isSameAs(map);
        assertThat(Long2IntMap.of()).isSameAs(Long2IntMap.copyOf(new Long2IntHashMap()));
        assertThatThrownBy(() -> Long2IntMap.of(1, 1, 1, 2)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> map.put(5, 5)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> map.incrementAndGet(0)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> map.asMap().put(0L, 0)).isInstanceOf(UnsupportedOperationException.class);
        Long2IntCursor cursor = map.cursor();
        cursor.next();
        assertThatThrownBy(cursor::remove).isInstanceOf(UnsupportedOperationException.class);
    }

}
