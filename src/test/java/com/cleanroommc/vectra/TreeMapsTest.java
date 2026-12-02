/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.map.ints.Int2IntCursor;
import com.cleanroommc.vectra.api.map.ints.Int2IntSortedMap;
import com.cleanroommc.vectra.api.map.longs.Long2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2LongSortedMap;
import com.cleanroommc.vectra.map.ints.Int2IntTreeMap;
import com.cleanroommc.vectra.map.longs.Long2ObjTreeMap;
import com.cleanroommc.vectra.map.objs.Obj2IntTreeMap;
import com.cleanroommc.vectra.map.objs.Obj2LongTreeMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NoSuchElementException;
import java.util.SplittableRandom;
import java.util.TreeMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TreeMapsTest {

    private static int orZero(Integer value) {
        return value == null ? 0 : value;
    }

    private static int orFallback(Integer value, int fallback) {
        return value == null ? fallback : value;
    }

    private static Map<Integer, Integer> ordered(Int2IntSortedMap map) {
        Map<Integer, Integer> out = new LinkedHashMap<>();
        map.forEach(out::put);
        return out;
    }

    private static long orZeroLong(Long value) {
        return value == null ? 0 : value;
    }

    @Test
    void cursorRemovalAcrossLeafMerges() {
        var ints = new Int2IntTreeMap((a, b) -> Integer.compare(b, a));
        var objs = new Obj2IntTreeMap<Integer>(Comparator.reverseOrder());
        for (int i = 0; i < 8192; i++) {
            ints.put(i, -i);
            objs.put(i, -i);
        }
        var a = ints.reversed().cursor();
        var b = objs.reversed().cursor();
        for (int i = 0; i < 8192; i++) {
            a.next();
            b.next();
            assertThat(a.key()).isEqualTo(i);
            assertThat(b.key()).isEqualTo(i);
            if (i % 4 != 0) {
                a.remove();
                b.remove();
            } else {
                a.value(i);
                b.value(i);
            }
        }
        assertThat(a.hasNext()).isFalse();
        assertThat(b.hasNext()).isFalse();
        assertThat(objs.keyStream().toList()).isEqualTo(ints.keyStream().boxed().toList());
        assertThat(objs.reversed().valueStream().toArray()).containsExactly(ints.reversed().valueStream().toArray());
        assertThat(ints.firstKey()).isEqualTo(8188);
        assertThat(objs.lastKey()).isZero();
        assertThat(ints.higherKey(4096, -1)).isEqualTo(4092);
        assertThat(objs.lowerKey(4096)).isEqualTo(4100);
        assertThat(objs.ceilingKey(4097)).isEqualTo(4096);
        ints.removeIf((_, _) -> true);
        objs.removeIf((_, _) -> true);
        assertThat(ints.size()).isZero();
        assertThat(objs.size()).isZero();
    }

    @Test
    void comparatorTiesKeepTheStoredObjectAcrossSplits() {
        record Key(int id) { }

        var map = new Obj2IntTreeMap<>(Comparator.comparingInt(Key::id));
        var keys = new ArrayList<Key>();
        for (int i = 0; i < 4096; i++) {
            Key key = new Key(i * 2);
            keys.add(key);
            map.put(key, i);
        }
        for (int i = 1; i < keys.size() - 1; i++) {
            Key probe = new Key(i * 2);
            assertThat(map.put(probe, -i)).isEqualTo(i);
            assertThat(map.get(probe)).isEqualTo(-i);
            assertThat(map.floorKey(probe)).isSameAs(keys.get(i));
            assertThat(map.ceilingKey(probe)).isSameAs(keys.get(i));
            assertThat(map.lowerKey(probe)).isSameAs(keys.get(i - 1));
            assertThat(map.higherKey(probe)).isSameAs(keys.get(i + 1));
        }
        assertThat(map.size()).isEqualTo(keys.size());
        map.clear();
        assertThat(map.floorKey(keys.getFirst())).isNull();
        assertThat(map.addAndGet(keys.getFirst(), 7)).isEqualTo(7);
        assertThat(map.lastKey()).isSameAs(keys.getFirst());
    }

    @ParameterizedTest
    @CsvSource({ "1, 16, false", "2, 300, false", "3, 100000, false", "4, 300, true" })
    void int2IntMatchesTreeMap(long seed, int range, boolean reversedOrder) {
        SplittableRandom random = new SplittableRandom(seed);
        Int2IntTreeMap map = reversedOrder ? new Int2IntTreeMap((a, b) -> Integer.compare(b, a)) : new Int2IntTreeMap();
        TreeMap<Integer, Integer> ref = new TreeMap<>(reversedOrder ? Comparator.reverseOrder() : null);
        for (int op = 0; op < 60_000; op++) {
            int k = Keys.nextInt(random, range);
            int v = random.nextInt(1000);
            switch (random.nextInt(16)) {
                case 0, 1, 2 -> assertThat(map.put(k, v)).isEqualTo(orZero(ref.put(k, v)));
                case 3, 4 -> assertThat(map.remove(k)).isEqualTo(orZero(ref.remove(k)));
                case 5 -> {
                    assertThat(map.get(k)).isEqualTo(ref.getOrDefault(k, 0));
                    assertThat(map.containsKey(k)).isEqualTo(ref.containsKey(k));
                }
                case 6 -> assertThat(map.addAndGet(k, v)).isEqualTo(ref.merge(k, v, Integer::sum));
                case 7 -> assertThat(map.computeIfAbsent(k, x -> x ^ v)).isEqualTo(ref.computeIfAbsent(k, x -> x ^ v));
                case 8 ->
                        assertThat(map.merge(k, v, (a, b) -> a * 31 + b)).isEqualTo(ref.merge(k, v, (a, b) -> a * 31
                                        + b));
                case 9 -> {
                    assertThat(map.floorKey(k, -7)).isEqualTo(orFallback(ref.floorKey(k), -7));
                    assertThat(map.ceilingKey(k, -7)).isEqualTo(orFallback(ref.ceilingKey(k), -7));
                    assertThat(map.lowerKey(k, -7)).isEqualTo(orFallback(ref.lowerKey(k), -7));
                    assertThat(map.higherKey(k, -7)).isEqualTo(orFallback(ref.higherKey(k), -7));
                    Int2IntSortedMap rev = map.reversed();
                    NavigableMap<Integer, Integer> refRev = ref.descendingMap();
                    assertThat(rev.floorKey(k, -7)).isEqualTo(orFallback(refRev.floorKey(k), -7));
                    assertThat(rev.higherKey(k, -7)).isEqualTo(orFallback(refRev.higherKey(k), -7));
                }
                case 10 -> {
                    if (random.nextInt(50) == 0) {
                        int mod = random.nextInt(2, 6);
                        assertThat(map.removeIf((a, b) -> (a ^ b) % mod == 0)).isEqualTo(ref.entrySet()
                                        .removeIf(e -> (e.getKey() ^ e.getValue()) % mod == 0));
                    }
                }
                case 11 -> {
                    if (random.nextInt(50) == 0) {
                        boolean descending = random.nextBoolean();
                        Int2IntCursor cursor = descending ? map.reversed().cursor() : map.cursor();
                        Iterator<Map.Entry<Integer, Integer>> it = (descending ? ref.descendingMap() : ref)
                                .entrySet()
                                .iterator();
                        while (cursor.hasNext()) {
                            cursor.next();
                            Map.Entry<Integer, Integer> e = it.next();
                            assertThat(cursor.key()).isEqualTo(e.getKey());
                            assertThat(cursor.value()).isEqualTo(e.getValue());
                            if ((cursor.key() & 1) == 0) {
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
                case 12 ->
                        assertThat(map.computeIfPresent(k, (a, b) -> a + b)).isEqualTo(orZero(ref.computeIfPresent(k,
                                Integer::sum)));
                default -> {
                    if (random.nextInt(3000) == 0) {
                        map.clear();
                        ref.clear();
                    }
                }
            }
            assertThat(map.size()).isEqualTo(ref.size());
            if (!ref.isEmpty()) {
                assertThat(map.firstKey()).isEqualTo(ref.firstKey());
                assertThat(map.lastKey()).isEqualTo(ref.lastKey());
            }
        }
        assertThat(ordered(map)).containsExactlyEntriesOf(ref);
        assertThat(ordered(map.reversed())).containsExactlyEntriesOf(ref.descendingMap());
        assertThat(map.keyStream().boxed().toList()).isEqualTo(List.copyOf(ref.keySet()));
        assertThat(map.reversed().valueStream().boxed().toList()).isEqualTo(List.copyOf(ref.descendingMap().values()));
        assertThat(map.asMap()).isEqualTo(ref);
        assertThat(map.hashCode()).isEqualTo(ref.hashCode());
        assertThat(map.reversed()).isEqualTo(map);
        assertThat(map.reversed().reversed()).isSameAs(map);
        assertThat(map.toString()).isEqualTo(ref.toString());
    }

    @Test
    void obj2LongWithComparator() {
        SplittableRandom random = new SplittableRandom(5);
        Comparator<String> byLength = Comparator.comparingInt(String::length).thenComparing(Comparator.reverseOrder());
        Obj2LongTreeMap<String> map = new Obj2LongTreeMap<>(byLength);
        TreeMap<String, Long> ref = new TreeMap<>(byLength);
        for (int op = 0; op < 40_000; op++) {
            String k = Integer.toString(random.nextInt(2000), 7);
            long v = random.nextLong(1_000_000);
            switch (random.nextInt(6)) {
                case 0, 1 -> {
                    Long old = ref.put(k, v);
                    assertThat(map.put(k, v)).isEqualTo(old == null ? 0 : old);
                }
                case 2 -> {
                    Long old = ref.remove(k);
                    assertThat(map.remove(k)).isEqualTo(old == null ? 0 : old);
                }
                case 3 ->
                        assertThat(map.getAndAdd(k, v)).isEqualTo(orZeroLong(ref.put(k, ref.getOrDefault(k, 0L) + v)));
                case 4 -> {
                    assertThat(map.floorKey(k)).isEqualTo(ref.floorKey(k));
                    assertThat(map.higherKey(k)).isEqualTo(ref.higherKey(k));
                    Obj2LongSortedMap<String> rev = map.reversed();
                    assertThat(rev.ceilingKey(k)).isEqualTo(ref.descendingMap().ceilingKey(k));
                    assertThat(rev.lowerKey(k)).isEqualTo(ref.descendingMap().lowerKey(k));
                }
                default -> {
                    if (!ref.isEmpty()) {
                        assertThat(map.firstKey()).isEqualTo(ref.firstKey());
                        assertThat(map.reversed().firstKey()).isEqualTo(ref.lastKey());
                    }
                }
            }
            assertThat(map.size()).isEqualTo(ref.size());
        }
        assertThat(map.keyStream().toList()).isEqualTo(List.copyOf(ref.keySet()));
        assertThat(map.comparator()).isSameAs(byLength);
        List<String> descending = new ArrayList<>();
        map.reversed().forEach((k, v) -> descending.add(k));
        assertThat(descending).isEqualTo(List.copyOf(ref.descendingKeySet()));
        assertThat(map.reversed().comparator().compare("a", "bb")).isPositive();
    }

    @Test
    void long2ObjComputeRemovesOnNull() {
        SplittableRandom random = new SplittableRandom(6);
        Long2ObjTreeMap<String> map = new Long2ObjTreeMap<>();
        TreeMap<Long, String> ref = new TreeMap<>();
        for (int op = 0; op < 40_000; op++) {
            long k = Keys.nextLong(random, 500);
            String v = Integer.toString(random.nextInt(100));
            switch (random.nextInt(6)) {
                case 0, 1 -> assertThat(map.put(k, v)).isEqualTo(ref.put(k, v));
                case 2 ->
                        assertThat(map.compute(k, (a, b) -> b == null || b.length() > 1 ? null : b + v)).isEqualTo(
                                ref.compute(k, (a, b) -> b == null || b.length() > 1 ? null : b + v));
                case 3 ->
                        assertThat(map.merge(k, v, (a, b) -> a.length() > 3 ? null : a + b)).isEqualTo(ref.merge(k, v, (
                                        a, b) -> a.length() > 3 ? null : a + b));
                case 4 -> assertThat(map.remove(k)).isEqualTo(ref.remove(k));
                default ->
                        assertThat(map.lowerKey(k, Long.MIN_VALUE)).isEqualTo(ref.lowerKey(k) == null
                                        ? Long.MIN_VALUE
                                        : ref.lowerKey(k));
            }
            assertThat(map.size()).isEqualTo(ref.size());
        }
        Iterator<Map.Entry<Long, String>> it = ref.entrySet().iterator();
        for (Long2ObjCursor<String> cursor = map.cursor(); cursor.hasNext();) {
            cursor.next();
            Map.Entry<Long, String> e = it.next();
            assertThat(cursor.key()).isEqualTo(e.getKey());
            assertThat(cursor.value()).isEqualTo(e.getValue());
            cursor.remove();
        }
        assertThat(map.isEmpty()).isTrue();
    }

    @Test
    void stressBalancedOnSortedInput() {
        Int2IntTreeMap map = new Int2IntTreeMap();
        for (int i = 0; i < 1_000_000; i++) {
            map.put(i, i);
        }
        for (int i = 0; i < 1_000_000; i += 2) {
            map.remove(i);
        }
        assertThat(map.size()).isEqualTo(500_000);
        assertThat(map.firstKey()).isEqualTo(1);
        assertThat(map.floorKey(10, -1)).isEqualTo(9);
    }

    @Test
    void contracts() {
        Int2IntTreeMap map = new Int2IntTreeMap();
        assertThatThrownBy(map::firstKey).isInstanceOf(NoSuchElementException.class);
        assertThatThrownBy(() -> map.reversed().lastKey()).isInstanceOf(NoSuchElementException.class);
        assertThat(map.floorKey(3, 42)).isEqualTo(42);
        Int2IntCursor cursor = map.cursor();
        assertThatThrownBy(cursor::next).isInstanceOf(NoSuchElementException.class);
        map.put(1, 2);
        cursor = map.cursor();
        assertThatThrownBy(cursor::remove).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new Obj2LongTreeMap<String>().put(null, 1)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Long2ObjTreeMap<String>().put(1, null)).isInstanceOf(NullPointerException.class);
        assertThat(new Int2IntTreeMap(map)).isEqualTo(map);
    }

}
