/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.map.ints.Int2IntCursor;
import com.cleanroommc.vectra.api.map.ints.Int2IntOrderedMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.map.ints.Int2IntLinkedMap;
import com.cleanroommc.vectra.map.longs.Long2ObjLinkedMap;
import com.cleanroommc.vectra.map.objs.Obj2LongLinkedMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjLinkedMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LinkedMapsTest {

    private static int orZero(Integer value) {
        return value == null ? 0 : value;
    }

    private static Map<Integer, Integer> ordered(Int2IntOrderedMap map) {
        Map<Integer, Integer> out = new LinkedHashMap<>();
        map.forEach(out::put);
        return out;
    }

    private static <K, V> void moveToLast(LinkedHashMap<K, V> ref, K key) {
        V value = ref.remove(key);
        if (value != null) {
            ref.put(key, value);
        }
    }

    private static <K, V> void moveToFirst(LinkedHashMap<K, V> ref, K key) {
        if (ref.containsKey(key)) {
            ref.putFirst(key, ref.get(key));
        }
    }

    @ParameterizedTest
    @CsvSource({ "1, 16", "2, 64", "3, 5000", "4, 2147483647" })
    void int2IntMatchesLinkedHashMap(long seed, int range) {
        SplittableRandom random = new SplittableRandom(seed);
        Int2IntLinkedMap map = new Int2IntLinkedMap(random.nextBoolean() ? 0 : 4);
        LinkedHashMap<Integer, Integer> ref = new LinkedHashMap<>();
        for (int op = 0; op < 60_000; op++) {
            if (op % 1000 == 999) {
                map.trimToSize();
            }
            int k = Keys.nextInt(random, range);
            int v = random.nextInt(1000);
            switch (random.nextInt(15)) {
                case 0, 1, 2 -> assertThat(map.put(k, v)).isEqualTo(orZero(ref.put(k, v)));
                case 3, 4 -> assertThat(map.remove(k)).isEqualTo(orZero(ref.remove(k)));
                case 5 -> assertThat(map.get(k)).isEqualTo(ref.getOrDefault(k, 0));
                case 6 -> assertThat(map.addAndGet(k, v)).isEqualTo(ref.merge(k, v, Integer::sum));
                case 7 -> {
                    assertThat(map.moveToLast(k)).isEqualTo(ref.containsKey(k));
                    moveToLast(ref, k);
                }
                case 8 -> {
                    assertThat(map.moveToFirst(k)).isEqualTo(ref.containsKey(k));
                    moveToFirst(ref, k);
                }
                case 9 -> {
                    if (random.nextInt(40) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(map.removeIf((a, b) -> (a ^ b) % mod == 0)).isEqualTo(ref.entrySet()
                                        .removeIf(e -> (e.getKey() ^ e.getValue()) % mod == 0));
                    }
                }
                case 10 -> {
                    if (random.nextInt(40) == 0) {
                        boolean descending = random.nextBoolean();
                        Int2IntCursor cursor = descending ? map.reversed().cursor() : map.cursor();
                        Iterator<Map.Entry<Integer, Integer>> it = (descending ? ref.reversed() : ref)
                                .entrySet()
                                .iterator();
                        while (cursor.hasNext()) {
                            cursor.next();
                            Map.Entry<Integer, Integer> e = it.next();
                            assertThat(cursor.key()).isEqualTo(e.getKey());
                            assertThat(cursor.value()).isEqualTo(e.getValue());
                            if (random.nextBoolean()) {
                                cursor.remove();
                                it.remove();
                            } else {
                                cursor.value(cursor.value() + 1);
                                e.setValue(e.getValue() + 1);
                            }
                        }
                        assertThat(it.hasNext()).isFalse();
                    }
                }
                case 11 -> assertThat(map.computeIfAbsent(k, x -> x * 3)).isEqualTo(ref.computeIfAbsent(k, x -> x * 3));
                default -> {
                    if (random.nextInt(3000) == 0) {
                        map.clear();
                        ref.clear();
                    }
                }
            }
            assertThat(map.size()).isEqualTo(ref.size());
            if (!ref.isEmpty()) {
                assertThat(map.firstKey()).isEqualTo(ref.firstEntry().getKey());
                assertThat(map.lastKey()).isEqualTo(ref.lastEntry().getKey());
            }
        }
        assertThat(ordered(map)).containsExactlyEntriesOf(ref);
        assertThat(ordered(map.reversed())).containsExactlyEntriesOf(ref.reversed());
        assertThat(map.keyStream().boxed().toList()).isEqualTo(List.copyOf(ref.keySet()));
        assertThat(map.reversed().valueStream().boxed().toList()).isEqualTo(List.copyOf(ref.reversed().values()));
        assertThat(map.asMap()).isEqualTo(ref);
        assertThat(map.toString()).isEqualTo(ref.toString());
        assertThat(map.reversed().reversed()).isSameAs(map);
    }

    @Test
    void objKeysKeepOrderThroughRehash() {
        SplittableRandom random = new SplittableRandom(9);
        Obj2ObjLinkedMap<Keys.Collider, String> map = new Obj2ObjLinkedMap<>(0);
        LinkedHashMap<Keys.Collider, String> ref = new LinkedHashMap<>();
        for (int op = 0; op < 40_000; op++) {
            Keys.Collider k = new Keys.Collider(random.nextInt(400), 7);
            String v = Integer.toString(random.nextInt(50));
            switch (random.nextInt(7)) {
                case 0, 1 -> assertThat(map.put(k, v)).isEqualTo(ref.put(k, v));
                case 2 -> assertThat(map.remove(k)).isEqualTo(ref.remove(k));
                case 3 ->
                        assertThat(map.merge(k, v, (a, b) -> a.length() > 4 ? null : a + b)).isEqualTo(ref.merge(k, v, (
                                        a, b) -> a.length() > 4 ? null : a + b));
                case 4 -> {
                    map.moveToLast(k);
                    moveToLast(ref, k);
                }
                case 5 -> {
                    if (random.nextInt(50) == 0) {
                        Obj2ObjCursor<Keys.Collider, String> cursor = map.cursor();
                        Iterator<Map.Entry<Keys.Collider, String>> it = ref.entrySet().iterator();
                        while (cursor.hasNext()) {
                            cursor.next();
                            assertThat(cursor.key()).isEqualTo(it.next().getKey());
                            if (random.nextInt(3) == 0) {
                                cursor.remove();
                                it.remove();
                            }
                        }
                    }
                }
                default -> assertThat(map.get(k)).isEqualTo(ref.get(k));
            }
            assertThat(map.size()).isEqualTo(ref.size());
        }
        List<Keys.Collider> keys = new ArrayList<>();
        map.forEach((k, v) -> keys.add(k));
        assertThat(keys).isEqualTo(List.copyOf(ref.keySet()));
        assertThat(map.valueStream().toList()).isEqualTo(List.copyOf(ref.values()));
    }

    @Test
    void longAndObjLongPairs() {
        Long2ObjLinkedMap<String> longs = new Long2ObjLinkedMap<>();
        Obj2LongLinkedMap<String> objs = new Obj2LongLinkedMap<>();
        for (long i = 0; i < 1000; i++) {
            longs.put(i * 0x100000001L, Long.toString(i));
            objs.put(Long.toString(i), i);
        }
        longs.put(0, "zero");
        assertThat(longs.firstKey()).isZero();
        assertThat(longs.get(0)).isEqualTo("zero");
        longs.moveToLast(0);
        assertThat(longs.lastKey()).isZero();
        assertThat(longs.remove(0)).isEqualTo("zero");
        assertThat(longs.lastKey()).isEqualTo(999 * 0x100000001L);
        objs.moveToFirst("500");
        assertThat(objs.firstKey()).isEqualTo("500");
        assertThat(objs.reversed().lastKey()).isEqualTo("500");
        assertThat(objs.keyStream().limit(3).toList()).containsExactly("500", "0", "1");
    }

    @Test
    void contracts() {
        Int2IntLinkedMap map = new Int2IntLinkedMap();
        assertThatThrownBy(map::firstKey).isInstanceOf(NoSuchElementException.class);
        assertThatThrownBy(() -> map.reversed().lastKey()).isInstanceOf(NoSuchElementException.class);
        assertThat(map.moveToFirst(1)).isFalse();
        map.put(1, 1);
        map.put(2, 2);
        map.put(1, 3);
        assertThat(map.toString()).isEqualTo("{1=3, 2=2}");
        assertThat(map.reversed().toString()).isEqualTo("{2=2, 1=3}");
        assertThat(map.reversed()).isEqualTo(map);
        assertThat(new Int2IntLinkedMap(map)).isEqualTo(map);
        map.remove(1);
        map.remove(2);
        map.put(5, 5);
        assertThat(map.firstKey()).isEqualTo(5);
        assertThat(map.lastKey()).isEqualTo(5);
    }

}
