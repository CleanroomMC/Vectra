/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.bimap.longs.Long2ObjBiMap;
import com.cleanroommc.vectra.api.list.ints.IntList;
import com.cleanroommc.vectra.api.list.longs.LongList;
import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.api.map.ints.Int2IntMap;
import com.cleanroommc.vectra.api.map.ints.Int2LongMap;
import com.cleanroommc.vectra.api.map.ints.Int2LongOrderedMap;
import com.cleanroommc.vectra.api.map.ints.Int2ObjMap;
import com.cleanroommc.vectra.api.map.longs.Long2IntMap;
import com.cleanroommc.vectra.api.map.longs.Long2LongMap;
import com.cleanroommc.vectra.api.map.longs.Long2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.api.map.objs.Obj2IntSortedMap;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.multimap.ints.Int2ObjMultimap;
import com.cleanroommc.vectra.api.multimap.objs.Obj2LongMultimap;
import com.cleanroommc.vectra.api.queue.longs.LongPriorityQueue;
import com.cleanroommc.vectra.api.set.ints.IntSet;
import com.cleanroommc.vectra.api.set.longs.LongSet;
import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.api.set.objs.ObjSortedSet;
import com.cleanroommc.vectra.api.table.ints.IntInt2LongTable;
import com.cleanroommc.vectra.api.table.ints.IntObj2LongTable;
import com.cleanroommc.vectra.api.table.objs.ObjLong2ObjTable;
import com.cleanroommc.vectra.api.table.objs.ObjObj2IntTable;
import com.cleanroommc.vectra.list.ints.IntArrayList;

import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VectraCollectorsTest {

    private static final List<String> WORDS = List.of("a", "bb", "ccc", "dd");

    @Test
    void lists() {
        assertThat(WORDS.stream().collect(VectraCollectors.toIntList(String::length))).isEqualTo(IntList.of(1, 2, 3,
                2));
        assertThat(WORDS.parallelStream().collect(VectraCollectors.toLongList(s -> s.length() * 10L))).isEqualTo(
                LongList.of(10, 20, 30, 20));
        IntArrayList collected = IntStream.range(0, 1000)
                .parallel()
                .collect(IntArrayList::new, IntArrayList::add, IntArrayList::addAll);
        assertThat(collected.intStream().toArray()).containsExactly(IntStream.range(0, 1000).toArray());
    }

    @Test
    void sets() {
        assertThat(WORDS.stream().collect(VectraCollectors.toIntSet(String::length))).isEqualTo(IntSet.of(1, 2, 3));
        assertThat(WORDS.parallelStream().collect(VectraCollectors.toLongSet(String::length))).isEqualTo(LongSet.of(1,
                2, 3));
    }

    @Test
    void maps() {
        assertThat(WORDS.stream().collect(VectraCollectors.toInt2ObjMap(s -> s.charAt(0), s -> s))).isEqualTo(
                Int2ObjMap.of('a', "a", 'b', "bb", 'c', "ccc", 'd', "dd"));
        assertThat(WORDS.parallelStream()
                        .collect(VectraCollectors.toLong2ObjMap(s -> s.charAt(0) * 1L << 40, s -> s))).isEqualTo(
                Long2ObjMap.of('a' * 1L << 40, "a", 'b' * 1L << 40, "bb", 'c' * 1L << 40, "ccc", 'd' * 1L << 40, "dd"));
        assertThat(WORDS.stream().collect(VectraCollectors.toObj2IntMap(s -> s, String::length))).isEqualTo(
                Obj2IntMap.of("a", 1, "bb", 2, "ccc", 3, "dd", 2));
        assertThat(WORDS.parallelStream().collect(VectraCollectors.toObj2LongMap(s -> s, s -> -s.length()))).isEqualTo(
                Obj2LongMap.of("a", -1, "bb", -2, "ccc", -3, "dd", -2));
        assertThat(WORDS.stream().collect(VectraCollectors.toInt2IntMap(s -> s.charAt(0), String::length))).isEqualTo(
                Int2IntMap.of('a', 1, 'b', 2, 'c', 3, 'd', 2));
        assertThat(WORDS.parallelStream()
                        .collect(VectraCollectors.toInt2LongMap(s -> s.charAt(0),
                                s -> s.length() * 1L << 40))).isEqualTo(Int2LongMap.of('a', 1L << 40, 'b', 2L << 40,
                'c', 3L << 40, 'd', 2L << 40));
        assertThat(WORDS.stream()
                        .collect(VectraCollectors.toLong2IntMap(s -> s.charAt(0) * 1L << 40,
                                String::length))).isEqualTo(Long2IntMap.of('a' * 1L << 40, 1, 'b' * 1L << 40, 2,
                'c' * 1L << 40, 3, 'd' * 1L << 40, 2));
        assertThat(WORDS.parallelStream()
                        .collect(VectraCollectors.toLong2LongMap(s -> s.charAt(0) * 1L << 40,
                                s -> -s.length()))).isEqualTo(Long2LongMap.of('a' * 1L << 40, -1, 'b' * 1L << 40, -2,
                'c' * 1L << 40, -3, 'd' * 1L << 40, -2));
    }

    @Test
    void duplicateKeysThrow() {
        assertThatThrownBy(() -> WORDS.stream().collect(VectraCollectors.toInt2ObjMap(String::length, s -> s)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Duplicate key 2 (attempted merging values bb and dd)");
        assertThatThrownBy(() -> Stream.of(1, 1)
                .collect(VectraCollectors.toLong2ObjMap(i -> i, i -> i))).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> Stream.of("a", "a")
                .collect(VectraCollectors.toObj2IntMap(s -> s, _ -> 0))).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> Stream.of("a", "a")
                .collect(VectraCollectors.toObj2LongMap(s -> s, _ -> 0))).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> WORDS.stream().collect(VectraCollectors.toInt2IntMap(String::length, _ -> 7)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Duplicate key 2 (attempted merging values 7 and 7)");
        assertThatThrownBy(() -> Stream.of(1, 1)
                .collect(VectraCollectors.toInt2LongMap(i -> i, _ -> 0))).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> Stream.of(1, 1)
                .collect(VectraCollectors.toLong2IntMap(i -> i, _ -> 0))).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> Stream.of(1, 1)
                .collect(VectraCollectors.toLong2LongMap(i -> i, _ -> 0))).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void immutables() {
        IntList ints = WORDS.parallelStream().collect(VectraCollectors.toImmutableIntList(String::length));
        assertThat(ints).isEqualTo(IntList.of(1, 2, 3, 2));
        assertThatThrownBy(() -> ints.add(0)).isInstanceOf(UnsupportedOperationException.class);
        LongList longs = WORDS.stream().collect(VectraCollectors.toImmutableLongList(String::length));
        assertThat(longs).isEqualTo(LongList.of(1, 2, 3, 2));
        assertThatThrownBy(() -> longs.add(0)).isInstanceOf(UnsupportedOperationException.class);
        IntSet intSet = WORDS.parallelStream().collect(VectraCollectors.toImmutableIntSet(String::length));
        assertThat(intSet).isEqualTo(IntSet.of(1, 2, 3));
        assertThatThrownBy(() -> intSet.add(4)).isInstanceOf(UnsupportedOperationException.class);
        LongSet longSet = WORDS.stream().collect(VectraCollectors.toImmutableLongSet(String::length));
        assertThat(longSet).isEqualTo(LongSet.of(1, 2, 3));
        assertThatThrownBy(() -> longSet.add(4)).isInstanceOf(UnsupportedOperationException.class);
        Int2ObjMap<String> int2Obj = WORDS.parallelStream()
                .collect(VectraCollectors.toImmutableInt2ObjMap(s -> s.charAt(0), s -> s));
        assertThat(int2Obj).isEqualTo(Int2ObjMap.of('a', "a", 'b', "bb", 'c', "ccc", 'd', "dd"));
        assertThatThrownBy(() -> int2Obj.put(0, "")).isInstanceOf(UnsupportedOperationException.class);
        Long2ObjMap<String> long2Obj = WORDS.stream()
                .collect(VectraCollectors.toImmutableLong2ObjMap(s -> s.charAt(0), s -> s));
        assertThat(long2Obj).isEqualTo(Long2ObjMap.of('a', "a", 'b', "bb", 'c', "ccc", 'd', "dd"));
        assertThatThrownBy(() -> long2Obj.put(0, "")).isInstanceOf(UnsupportedOperationException.class);
        Obj2IntMap<String> obj2Int = WORDS.parallelStream()
                .collect(VectraCollectors.toImmutableObj2IntMap(s -> s, String::length));
        assertThat(obj2Int).isEqualTo(Obj2IntMap.of("a", 1, "bb", 2, "ccc", 3, "dd", 2));
        assertThatThrownBy(() -> obj2Int.put("e", 0)).isInstanceOf(UnsupportedOperationException.class);
        Obj2LongMap<String> obj2Long = WORDS.stream()
                .collect(VectraCollectors.toImmutableObj2LongMap(s -> s, String::length));
        assertThat(obj2Long).isEqualTo(Obj2LongMap.of("a", 1, "bb", 2, "ccc", 3, "dd", 2));
        assertThatThrownBy(() -> obj2Long.put("e", 0)).isInstanceOf(UnsupportedOperationException.class);
        Int2IntMap int2Int = WORDS.parallelStream()
                .collect(VectraCollectors.toImmutableInt2IntMap(s -> s.charAt(0), String::length));
        assertThat(int2Int).isEqualTo(Int2IntMap.of('a', 1, 'b', 2, 'c', 3, 'd', 2));
        assertThatThrownBy(() -> int2Int.put(0, 0)).isInstanceOf(UnsupportedOperationException.class);
        Int2LongMap int2Long = WORDS.stream()
                .collect(VectraCollectors.toImmutableInt2LongMap(s -> s.charAt(0), String::length));
        assertThat(int2Long).isEqualTo(Int2LongMap.of('a', 1, 'b', 2, 'c', 3, 'd', 2));
        assertThatThrownBy(() -> int2Long.put(0, 0)).isInstanceOf(UnsupportedOperationException.class);
        Long2IntMap long2Int = WORDS.parallelStream()
                .collect(VectraCollectors.toImmutableLong2IntMap(s -> s.charAt(0), String::length));
        assertThat(long2Int).isEqualTo(Long2IntMap.of('a', 1, 'b', 2, 'c', 3, 'd', 2));
        assertThatThrownBy(() -> long2Int.put(0, 0)).isInstanceOf(UnsupportedOperationException.class);
        Long2LongMap long2Long = WORDS.stream()
                .collect(VectraCollectors.toImmutableLong2LongMap(s -> s.charAt(0), String::length));
        assertThat(long2Long).isEqualTo(Long2LongMap.of('a', 1, 'b', 2, 'c', 3, 'd', 2));
        assertThatThrownBy(() -> long2Long.put(0, 0)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> Stream.of(1, 1)
                .collect(VectraCollectors.toImmutableLong2LongMap(i -> i,
                        _ -> 0))).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> Stream.of("a", "a")
                .collect(VectraCollectors.toImmutableObj2IntMap(s -> s,
                        _ -> 0))).isInstanceOf(IllegalStateException.class);
        assertThat(Stream.<String>empty()
                        .collect(VectraCollectors.toImmutableIntSet(String::length))).isSameAs(IntSet.of());
    }

    @Test
    void newElementCollectors() {
        List<Integer> shuffled = IntStream.range(0, 10_000).map(i -> (i * 7919) % 10_000).boxed().toList();
        assertThat(shuffled.parallelStream().collect(VectraCollectors.toIntBitSet(i -> i)).size()).isEqualTo(10_000);
        assertThat(shuffled.parallelStream()
                        .collect(VectraCollectors.toIntOrderedSet(i -> i % 100))
                        .intStream()
                        .toArray()).containsExactly(shuffled.stream().mapToInt(i -> i % 100).distinct().toArray());
        assertThat(shuffled.parallelStream()
                        .collect(VectraCollectors.toLongSortedSet(i -> -i))
                        .firstLong()).isEqualTo(-9999);
        assertThat(shuffled.parallelStream()
                        .collect(VectraCollectors.toIntSequence(i -> i))
                        .intStream()
                        .toArray()).containsExactly(shuffled.stream().mapToInt(i -> i).toArray());
        LongPriorityQueue queue = shuffled.parallelStream().collect(VectraCollectors.toLongPriorityQueue(i -> i));
        assertThat(queue.removeFirstLong()).isZero();
        assertThat(queue.removeFirstLong()).isEqualTo(1);
    }

    @Test
    void newMapCollectors() {
        List<Integer> shuffled = IntStream.range(0, 10_000).map(i -> (i * 7919) % 10_000).boxed().toList();
        Int2LongOrderedMap ordered = shuffled.parallelStream()
                .collect(VectraCollectors.toInt2LongOrderedMap(i -> i, i -> i * 2L));
        assertThat(ordered.keyStream().toArray()).containsExactly(shuffled.stream().mapToInt(i -> i).toArray());
        Obj2IntSortedMap<String> sorted = WORDS.parallelStream()
                .collect(VectraCollectors.toObj2IntSortedMap(s -> s, String::length));
        assertThat(sorted.keyStream().toList()).containsExactly("a", "bb", "ccc", "dd");
        Long2ObjBiMap<String> bimap = WORDS.parallelStream()
                .collect(VectraCollectors.toLong2ObjBiMap(String::hashCode, s -> s));
        assertThat(bimap.inverse().get("ccc")).isEqualTo("ccc".hashCode());
        assertThatThrownBy(() -> Stream.of(1, 2)
                .collect(VectraCollectors.toInt2IntBiMap(i -> i, _ -> 0))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Stream.of(1, 1)
                .collect(VectraCollectors.toInt2IntSortedMap(i -> i,
                        i -> i))).isInstanceOf(IllegalStateException.class);
        Int2ObjMultimap<String> byLength = WORDS.parallelStream()
                .collect(VectraCollectors.toInt2ObjListMultimap(String::length, s -> s));
        assertThat(byLength.get(2).stream().toList()).containsExactly("bb", "dd");
        Obj2LongMultimap<String> distinct = Stream.of("a", "a", "b")
                .parallel()
                .collect(VectraCollectors.toObj2LongSetMultimap(s -> s, _ -> 1));
        assertThat(distinct.size()).isEqualTo(2);
        Obj2IntMap<TimeUnit> units = Stream.of(TimeUnit.values())
                .parallel()
                .collect(VectraCollectors.toEnum2IntMap(TimeUnit.class, u -> u, Enum::ordinal));
        assertThat(units.get(TimeUnit.DAYS)).isEqualTo(TimeUnit.DAYS.ordinal());
    }

    @Test
    void tableCollectors() {
        IntInt2LongTable grid = IntStream.range(0, 10_000)
                .boxed()
                .parallel()
                .collect(VectraCollectors.toIntInt2LongTable(i -> i / 100, i -> i % 100, i -> i * 3L));
        assertThat(grid.size()).isEqualTo(10_000);
        assertThat(grid.get(42, 17)).isEqualTo(4217 * 3L);
        ObjObj2IntTable<String, Integer> lengths = WORDS.stream()
                .collect(VectraCollectors.toObjObj2IntTable(s -> s, String::length, String::length));
        assertThat(lengths.get("ccc", 3)).isEqualTo(3);
        assertThatThrownBy(() -> Stream.of(1, 1).collect(VectraCollectors.toLongLong2ObjTable(i -> i, i -> i, i -> i)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Duplicate key (1, 1) (attempted merging values 1 and 1)");
    }

    @Test
    void objCollectors() {
        assertThat(WORDS.stream().collect(VectraCollectors.toObjList())).isEqualTo(ObjList.of("a", "bb", "ccc", "dd"));
        assertThat(WORDS.parallelStream().collect(VectraCollectors.toObjSet()).size()).isEqualTo(4);
        assertThat(Stream.of("b", "a", "b").collect(VectraCollectors.toObjOrderedSet()).first()).isEqualTo("b");
        ObjSortedSet<String> sorted = WORDS.parallelStream()
                .collect(VectraCollectors.toObjSortedSet(Comparator.comparingInt(String::length).reversed()));
        assertThat(sorted.first()).isEqualTo("ccc");
        assertThat(WORDS.stream().collect(VectraCollectors.toObjSequence()).last()).isEqualTo("dd");
        assertThat(WORDS.stream().collect(VectraCollectors.toObjPriorityQueue()).first()).isEqualTo("a");
        ObjList<String> list = WORDS.stream().collect(VectraCollectors.toImmutableObjList());
        assertThatThrownBy(() -> list.add("x")).isInstanceOf(UnsupportedOperationException.class);
        ObjSet<String> set = WORDS.stream().collect(VectraCollectors.toImmutableObjSet());
        assertThat(set.contains("bb")).isTrue();
        assertThatThrownBy(() -> set.add("x")).isInstanceOf(UnsupportedOperationException.class);

        Obj2ObjMap<String, Integer> map = WORDS.stream().collect(VectraCollectors.toObj2ObjMap(s -> s, String::length));
        assertThat(map.get("ccc")).isEqualTo(3);
        assertThatThrownBy(() -> Stream.of("a", "a")
                .collect(VectraCollectors.toObj2ObjMap(s -> s, s -> 1))).isInstanceOf(IllegalStateException.class);
        Obj2ObjMap<String, Integer> frozen = WORDS.stream()
                .collect(VectraCollectors.toImmutableObj2ObjMap(s -> s, String::length));
        assertThatThrownBy(() -> frozen.put("x", 1)).isInstanceOf(UnsupportedOperationException.class);
        assertThat(WORDS.stream()
                        .collect(VectraCollectors.toObj2ObjSortedMap(s -> s, String::length))
                        .firstKey()).isEqualTo("a");
        assertThat(WORDS.stream()
                        .collect(VectraCollectors.toObj2ObjOrderedMap(s -> s, String::length))
                        .lastKey()).isEqualTo("dd");
        assertThat(WORDS.stream()
                        .collect(VectraCollectors.toObj2ObjBiMap(s -> s, s -> s + "!"))
                        .inverse()
                        .get("bb!")).isEqualTo("bb");
        assertThat(WORDS.stream()
                        .collect(VectraCollectors.toObj2ObjListMultimap(String::length, s -> s))
                        .count(2)).isEqualTo(2);
        assertThat(Stream.of("a", "a")
                        .collect(VectraCollectors.toObj2ObjSetMultimap(s -> 1, s -> s))
                        .size()).isEqualTo(1);
        assertThat(Stream.of(TimeUnit.SECONDS)
                        .collect(VectraCollectors.toEnum2ObjMap(TimeUnit.class, u -> u, TimeUnit::name))
                        .get(TimeUnit.SECONDS)).isEqualTo("SECONDS");
    }

    @Test
    void mixedTableCollectors() {
        IntObj2LongTable<String> table = WORDS.stream()
                .collect(VectraCollectors.toIntObj2LongTable(String::length, s -> s, s -> s.length() * 2L));
        assertThat(table.get(3, "ccc")).isEqualTo(6);
        ObjLong2ObjTable<String, String> objs = WORDS.parallelStream()
                .collect(VectraCollectors.toObjLong2ObjTable(s -> s, String::length, s -> s + s));
        assertThat(objs.get("dd", 2)).isEqualTo("dddd");
        assertThatThrownBy(() -> Stream.of("a", "a")
                .collect(VectraCollectors.toLongInt2IntTable(s -> 1, s -> 2,
                        s -> 3))).isInstanceOf(IllegalStateException.class);
    }

}
