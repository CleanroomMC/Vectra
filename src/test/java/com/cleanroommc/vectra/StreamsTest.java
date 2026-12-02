/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.list.ints.IntList;
import com.cleanroommc.vectra.api.list.longs.LongList;
import com.cleanroommc.vectra.api.set.ints.IntSet;
import com.cleanroommc.vectra.api.set.longs.LongSet;
import com.cleanroommc.vectra.list.ints.IntArrayList;
import com.cleanroommc.vectra.list.longs.LongArrayList;
import com.cleanroommc.vectra.map.ints.Int2IntHashMap;
import com.cleanroommc.vectra.map.ints.Int2LongHashMap;
import com.cleanroommc.vectra.map.ints.Int2ObjHashMap;
import com.cleanroommc.vectra.map.longs.Long2IntHashMap;
import com.cleanroommc.vectra.map.longs.Long2LongHashMap;
import com.cleanroommc.vectra.map.longs.Long2ObjHashMap;
import com.cleanroommc.vectra.map.objs.Obj2IntHashMap;
import com.cleanroommc.vectra.map.objs.Obj2LongHashMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjHashMap;
import com.cleanroommc.vectra.set.ints.IntHashSet;
import com.cleanroommc.vectra.set.longs.LongHashSet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Spliterator;
import java.util.SplittableRandom;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class StreamsTest {

    private static void sameInts(IntStream stream, IntStream expected) {
        assertThat(stream.sorted().toArray()).containsExactly(expected.sorted().toArray());
    }

    private static void sameLongs(LongStream stream, LongStream expected) {
        assertThat(stream.sorted().toArray()).containsExactly(expected.sorted().toArray());
    }

    private static <T extends Comparable<T>> void sameObjs(Stream<T> stream, List<T> expected) {
        assertThat(stream.sorted().toList()).containsExactlyElementsOf(expected.stream().sorted().toList());
    }

    /**
     * Sizes cover the unallocated table, tables with and without the zero key, and tables large enough to split.
     */
    @ParameterizedTest
    @ValueSource(ints = { 0, 1, 7, 100, 5000 })
    void collectionsStreamEveryElement(int n) {
        SplittableRandom random = new SplittableRandom(n);
        IntHashSet ints = new IntHashSet();
        LongHashSet longs = new LongHashSet();
        IntArrayList intList = new IntArrayList();
        LongArrayList longList = new LongArrayList();
        for (int i = 0; i < n; i++) {
            ints.add(Keys.nextInt(random, Integer.MAX_VALUE));
            longs.add(Keys.nextLong(random, Long.MAX_VALUE));
            intList.add(Keys.nextInt(random, 100));
            longList.add(Keys.nextLong(random, 100));
        }
        sameInts(ints.intStream(), IntStream.of(ints.toIntArray()));
        sameLongs(longs.longStream(), LongStream.of(longs.toLongArray()));
        assertThat(ints.intStream().parallel().sum()).isEqualTo(IntStream.of(ints.toIntArray()).sum());
        assertThat(longs.longStream().parallel().sum()).isEqualTo(LongStream.of(longs.toLongArray()).sum());
        assertThat(intList.intStream().toArray()).containsExactly(intList.toIntArray());
        assertThat(longList.longStream().parallel().toArray()).containsExactly(longList.toLongArray());
        sameInts(IntSet.copyOf(ints).intStream(), IntStream.of(ints.toIntArray()));
        sameLongs(LongSet.copyOf(longs).longStream(), LongStream.of(longs.toLongArray()));
        assertThat(IntList.copyOf(intList).intStream().toArray()).containsExactly(intList.toIntArray());
        assertThat(LongList.copyOf(longList).longStream().toArray()).containsExactly(longList.toLongArray());
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, 1, 7, 100, 5000 })
    void mapsStreamEveryEntry(int n) {
        SplittableRandom random = new SplittableRandom(n);
        Int2IntHashMap int2Int = new Int2IntHashMap();
        Int2LongHashMap int2Long = new Int2LongHashMap();
        Int2ObjHashMap<String> int2Obj = new Int2ObjHashMap<>();
        Long2IntHashMap long2Int = new Long2IntHashMap();
        Long2LongHashMap long2Long = new Long2LongHashMap();
        Long2ObjHashMap<String> long2Obj = new Long2ObjHashMap<>();
        Obj2IntHashMap<String> obj2Int = new Obj2IntHashMap<>();
        Obj2LongHashMap<String> obj2Long = new Obj2LongHashMap<>();
        Obj2ObjHashMap<String, String> obj2Obj = new Obj2ObjHashMap<>();
        for (int i = 0; i < n; i++) {
            int k = Keys.nextInt(random, Integer.MAX_VALUE);
            long lk = Keys.nextLong(random, Long.MAX_VALUE);
            int v = random.nextInt();
            long lv = random.nextLong();
            int2Int.put(k, v);
            int2Long.put(k, lv);
            int2Obj.put(k, "v" + v);
            long2Int.put(lk, v);
            long2Long.put(lk, lv);
            long2Obj.put(lk, "v" + v);
            obj2Int.put("k" + k, v);
            obj2Long.put("k" + k, lv);
            obj2Obj.put("k" + k, "v" + v);
        }

        IntArrayList intKeys = new IntArrayList();
        IntArrayList intValues = new IntArrayList();
        int2Int.forEach((k, v) -> {
            intKeys.add(k);
            intValues.add(v);
        });
        sameInts(int2Int.keyStream(), intKeys.intStream());
        sameInts(int2Int.valueStream(), intValues.intStream());
        assertThat(int2Int.keyStream().parallel().count()).isEqualTo(int2Int.size());

        LongArrayList longValues = new LongArrayList();
        int2Long.forEach((_, v) -> longValues.add(v));
        sameInts(int2Long.keyStream(), intKeys.intStream());
        sameLongs(int2Long.valueStream(), longValues.longStream());

        List<String> objValues = new ArrayList<>();
        int2Obj.forEach((_, v) -> objValues.add(v));
        sameInts(int2Obj.keyStream(), intKeys.intStream());
        sameObjs(int2Obj.valueStream(), objValues);

        LongArrayList longKeys = new LongArrayList();
        IntArrayList long2IntValues = new IntArrayList();
        long2Int.forEach((k, v) -> {
            longKeys.add(k);
            long2IntValues.add(v);
        });
        sameLongs(long2Int.keyStream(), longKeys.longStream());
        sameInts(long2Int.valueStream(), long2IntValues.intStream());
        assertThat(long2Int.keyStream().parallel().sum()).isEqualTo(longKeys.longStream().sum());

        LongArrayList long2LongValues = new LongArrayList();
        long2Long.forEach((_, v) -> long2LongValues.add(v));
        sameLongs(long2Long.keyStream(), longKeys.longStream());
        sameLongs(long2Long.valueStream(), long2LongValues.longStream());

        List<String> long2ObjValues = new ArrayList<>();
        long2Obj.forEach((_, v) -> long2ObjValues.add(v));
        sameLongs(long2Obj.keyStream(), longKeys.longStream());
        sameObjs(long2Obj.valueStream(), long2ObjValues);

        List<String> objKeys = new ArrayList<>();
        IntArrayList obj2IntValues = new IntArrayList();
        obj2Int.forEach((k, v) -> {
            objKeys.add(k);
            obj2IntValues.add(v);
        });
        sameObjs(obj2Int.keyStream(), objKeys);
        sameInts(obj2Int.valueStream(), obj2IntValues.intStream());
        assertThat(obj2Int.keyStream().parallel().count()).isEqualTo(obj2Int.size());

        LongArrayList obj2LongValues = new LongArrayList();
        obj2Long.forEach((_, v) -> obj2LongValues.add(v));
        sameObjs(obj2Long.keyStream(), objKeys);
        sameLongs(obj2Long.valueStream(), obj2LongValues.longStream());

        List<String> obj2ObjValues = new ArrayList<>();
        obj2Obj.forEach((_, v) -> obj2ObjValues.add(v));
        sameObjs(obj2Obj.keyStream(), objKeys);
        sameObjs(obj2Obj.valueStream(), obj2ObjValues);
    }

    @Test
    void characteristics() {
        IntHashSet set = new IntHashSet();
        for (int i = 0; i < 1000; i++) {
            set.add(i);
        }
        Spliterator.OfInt spliterator = set.intStream().spliterator();
        assertThat(spliterator.hasCharacteristics(Spliterator.SIZED | Spliterator.DISTINCT
                        | Spliterator.NONNULL)).isTrue();
        assertThat(spliterator.getExactSizeIfKnown()).isEqualTo(1000);
        Spliterator.OfInt prefix = spliterator.trySplit();
        assertThat(prefix).isNotNull();
        assertThat(spliterator.hasCharacteristics(Spliterator.SIZED)).isFalse();
        assertThat(prefix.hasCharacteristics(Spliterator.SIZED)).isFalse();
        IntHashSet seen = new IntHashSet();
        prefix.forEachRemaining((int v) -> assertThat(seen.add(v)).isTrue());
        assertThat(spliterator.tryAdvance((int v) -> assertThat(seen.add(v)).isTrue())).isTrue();
        spliterator.forEachRemaining((int v) -> assertThat(seen.add(v)).isTrue());
        assertThat(spliterator.tryAdvance((int v) -> { })).isFalse();
        assertThat(seen).isEqualTo(set);

        Spliterator.OfInt list = IntList.of(3, 1, 2).intStream().spliterator();
        assertThat(list.hasCharacteristics(Spliterator.ORDERED | Spliterator.SIZED | Spliterator.SUBSIZED)).isTrue();
        assertThat(new Int2IntHashMap().valueStream().spliterator().hasCharacteristics(Spliterator.DISTINCT)).isFalse();
    }

}
