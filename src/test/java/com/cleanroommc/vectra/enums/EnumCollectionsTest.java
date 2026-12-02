/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.enums;

import com.cleanroommc.vectra.api.map.objs.Obj2IntCursor;
import com.cleanroommc.vectra.map.objs.Obj2IntHashMap;
import com.cleanroommc.vectra.set.objs.ObjHashSet;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnumCollectionsTest {

    @Test
    void enum2IntMatchesEnumMap() {
        SplittableRandom random = new SplittableRandom(1);
        Big[] all = Big.values();
        Enum2IntMap<Big> map = new Enum2IntMap<>(Big.class);
        EnumMap<Big, Integer> ref = new EnumMap<>(Big.class);
        for (int op = 0; op < 20_000; op++) {
            Big k = all[random.nextInt(all.length)];
            int v = random.nextInt(100);
            switch (random.nextInt(6)) {
                case 0, 1 -> {
                    Integer old = ref.put(k, v);
                    assertThat(map.put(k, v)).isEqualTo(old == null ? 0 : old);
                }
                case 2 -> {
                    Integer old = ref.remove(k);
                    assertThat(map.remove(k)).isEqualTo(old == null ? 0 : old);
                }
                case 3 -> assertThat(map.addAndGet(k, v)).isEqualTo(ref.merge(k, v, Integer::sum));
                case 4 -> {
                    assertThat(map.containsKey(k)).isEqualTo(ref.containsKey(k));
                    assertThat(map.getOrDefault(k, -1)).isEqualTo(ref.getOrDefault(k, -1));
                    assertThat(map.get(k)).isEqualTo(ref.getOrDefault(k, 0));
                }
                default -> {
                    if (random.nextInt(50) == 0) {
                        Obj2IntCursor<Big> cursor = map.cursor();
                        while (cursor.hasNext()) {
                            cursor.next();
                            if (cursor.value() % 3 == 0) {
                                ref.remove(cursor.key());
                                cursor.remove();
                            }
                        }
                    }
                }
            }
            assertThat(map.size()).isEqualTo(ref.size());
        }
        List<Big> keys = new ArrayList<>();
        map.forEach((k, v) -> keys.add(k));
        assertThat(keys).isEqualTo(List.copyOf(ref.keySet()));
        assertThat(map.keyStream().toList()).isEqualTo(keys);
        assertThat(map.valueStream().boxed().toList()).isEqualTo(List.copyOf(ref.values()));
        assertThat(map.asMap()).isEqualTo(ref);
        assertThat(map).isEqualTo(new Obj2IntHashMap<>(map));
        assertThat(new Enum2IntMap<>(map)).isEqualTo(map);
    }

    @Test
    void enum2ObjAndLong() {
        Enum2ObjMap<TimeUnit, String> objs = new Enum2ObjMap<>(TimeUnit.class);
        Enum2LongMap<TimeUnit> longs = new Enum2LongMap<>(TimeUnit.class);
        for (TimeUnit unit : TimeUnit.values()) {
            objs.put(unit, unit.name().toLowerCase());
            longs.put(unit, unit.toNanos(1));
        }
        assertThat(objs.remove(TimeUnit.HOURS)).isEqualTo("hours");
        assertThat(objs.compute(TimeUnit.DAYS, (k, v) -> null)).isNull();
        assertThat(objs.size()).isEqualTo(5);
        assertThat(objs.computeIfAbsent(TimeUnit.HOURS, k -> "h")).isEqualTo("h");
        assertThat(longs.get(TimeUnit.SECONDS)).isEqualTo(1_000_000_000L);
        assertThat(longs.keyStream().toList()).containsExactly(TimeUnit.values());
        assertThat(objs.asMap()).containsEntry(TimeUnit.HOURS, "h").doesNotContainKey(TimeUnit.DAYS);
        assertThatThrownBy(() -> objs.put(TimeUnit.SECONDS, null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void foreignKeys() {
        Enum2IntMap map = new Enum2IntMap<>(TimeUnit.class);
        assertThat(map.containsKey(Big.A0)).isFalse();
        assertThat(map.get(Big.A0)).isEqualTo(0);
        assertThatThrownBy(() -> map.put(Big.A0, 1)).isInstanceOf(ClassCastException.class);
        EnumBitSet set = new EnumBitSet<>(TimeUnit.class);
        assertThat(set.contains(Big.A0)).isFalse();
        assertThatThrownBy(() -> set.add(Big.A0)).isInstanceOf(ClassCastException.class);
    }

    @Test
    void bitSetMatchesEnumSet() {
        SplittableRandom random = new SplittableRandom(2);
        Big[] all = Big.values();
        EnumBitSet<Big> set = new EnumBitSet<>(Big.class);
        EnumSet<Big> ref = EnumSet.noneOf(Big.class);
        for (int op = 0; op < 20_000; op++) {
            Big e = all[random.nextInt(all.length)];
            switch (random.nextInt(4)) {
                case 0, 1 -> assertThat(set.add(e)).isEqualTo(ref.add(e));
                case 2 -> assertThat(set.remove(e)).isEqualTo(ref.remove(e));
                default -> {
                    if (random.nextInt(100) == 0) {
                        int mod = random.nextInt(2, 5);
                        assertThat(set.removeIf(x -> x.ordinal() % mod == 0)).isEqualTo(ref.removeIf(x -> x.ordinal()
                                        % mod
                                == 0));
                    }
                }
            }
            assertThat(set.size()).isEqualTo(ref.size());
        }
        assertThat(set.stream().toList()).isEqualTo(List.copyOf(ref));
        assertThat(set.asSet()).isEqualTo(ref);
        assertThat(set).isEqualTo(new ObjHashSet<>(set)).hasSameHashCodeAs(new ObjHashSet<>(set));
        EnumBitSet<Big> full = EnumBitSet.allOf(Big.class);
        assertThat(full.size()).isEqualTo(all.length);
        assertThat(full.stream().toList()).containsExactly(all);
        assertThat(full.containsAll(set)).isTrue();
        assertThat(set.containsAll(full)).isEqualTo(set.size() == all.length);
        assertThat(new EnumBitSet<>(set)).isEqualTo(set);
    }

    @Test
    void smallUniverses() {
        SplittableRandom random = new SplittableRandom(3);
        TimeUnit[] all = TimeUnit.values();
        EnumBitSet<TimeUnit> set = new EnumBitSet<>(TimeUnit.class);
        EnumSet<TimeUnit> refSet = EnumSet.noneOf(TimeUnit.class);
        Enum2LongMap<TimeUnit> map = new Enum2LongMap<>(TimeUnit.class);
        EnumMap<TimeUnit, Long> refMap = new EnumMap<>(TimeUnit.class);
        for (int op = 0; op < 5_000; op++) {
            TimeUnit k = all[random.nextInt(all.length)];
            switch (random.nextInt(5)) {
                case 0 -> assertThat(set.add(k)).isEqualTo(refSet.add(k));
                case 1 -> assertThat(set.remove(k)).isEqualTo(refSet.remove(k));
                case 2 -> assertThat(map.addAndGet(k, 1)).isEqualTo(refMap.merge(k, 1L, Long::sum));
                case 3 -> {
                    Long old = refMap.remove(k);
                    assertThat(map.remove(k)).isEqualTo(old == null ? 0 : old);
                }
                default -> {
                    assertThat(set.contains(k)).isEqualTo(refSet.contains(k));
                    assertThat(map.get(k)).isEqualTo(refMap.getOrDefault(k, 0L));
                    assertThat(map.containsKey(k)).isEqualTo(refMap.containsKey(k));
                }
            }
            assertThat(set.size()).isEqualTo(refSet.size());
            assertThat(map.size()).isEqualTo(refMap.size());
        }
        assertThat(set.stream().toList()).isEqualTo(List.copyOf(refSet));
        assertThat(map.asMap()).isEqualTo(refMap);
        assertThat(EnumBitSet.allOf(TimeUnit.class).stream().toList()).containsExactly(all);
        map.clear();
        assertThat(map.get(TimeUnit.SECONDS)).isZero();
    }

    /**
     * More than 64 constants, so the bit sets span two words. Two constants have bodies.
     */
    enum Big {

        A0,
        A1,
        A2,
        A3,
        A4,
        A5,
        A6,
        A7,
        A8,
        A9,
        B0,
        B1,
        B2,
        B3,
        B4,
        B5,
        B6,
        B7,
        B8,
        B9,
        C0,
        C1,
        C2,
        C3,
        C4,
        C5,
        C6,
        C7,
        C8,
        C9,
        D0,
        D1,
        D2,
        D3,
        D4,
        D5,
        D6,
        D7,
        D8,
        D9,
        E0,
        E1,
        E2,
        E3,
        E4,
        E5,
        E6,
        E7,
        E8,
        E9,
        F0,
        F1,
        F2,
        F3,
        F4,
        F5,
        F6,
        F7,
        F8,
        F9,
        G0,
        G1,
        G2,
        G3,
        G4,
        G5,
        G6,
        G7,
        G8,
        G9 {

            @Override
            public String toString() {
                return "g9";
            }

        },
        H0 {

            @Override
            public String toString() {
                return "h0";
            }

        }

    }

}
