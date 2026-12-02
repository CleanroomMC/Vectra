/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.bimap.ints.Int2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2IntBiMap;
import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.map.bytes.Byte2BooleanMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntMap;
import com.cleanroommc.vectra.api.map.ints.Int2IntCursor;
import com.cleanroommc.vectra.api.map.ints.Int2IntMap;
import com.cleanroommc.vectra.api.map.ints.Int2IntOrderedMap;
import com.cleanroommc.vectra.api.map.longs.Long2LongSortedMap;
import com.cleanroommc.vectra.api.map.longs.Long2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjSortedMap;
import com.cleanroommc.vectra.api.multimap.ints.Int2IntMultimap;
import com.cleanroommc.vectra.api.multimap.objs.Obj2ObjMultimap;
import com.cleanroommc.vectra.api.queue.ints.IntPriorityQueue;
import com.cleanroommc.vectra.api.queue.longs.LongSequence;
import com.cleanroommc.vectra.api.set.ints.IntOrderedSet;
import com.cleanroommc.vectra.api.set.ints.IntSet;
import com.cleanroommc.vectra.api.set.ints.IntSortedSet;
import com.cleanroommc.vectra.api.set.longs.LongSet;
import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.api.set.objs.ObjSortedSet;
import com.cleanroommc.vectra.api.table.objs.ObjInt2LongTable;
import com.cleanroommc.vectra.api.table.objs.ObjInt2LongTableCursor;
import com.cleanroommc.vectra.map.bytes.Byte2BooleanHashMap;
import com.cleanroommc.vectra.map.bytes.Byte2IntHashMap;
import com.cleanroommc.vectra.map.ints.Int2IntHashMap;
import com.cleanroommc.vectra.map.longs.Long2ObjHashMap;
import com.cleanroommc.vectra.map.objs.Obj2LongHashMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjHashMap;
import com.cleanroommc.vectra.set.ints.IntHashSet;
import com.cleanroommc.vectra.set.longs.LongHashSet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImmutablesTest {

    private static void refuses(Runnable write) {
        assertThatThrownBy(write::run).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void sets() {
        IntOrderedSet ordered = IntOrderedSet.of(3, 1, 2);
        assertThat(ordered.toIntArray()).containsExactly(3, 1, 2);
        assertThat(ordered.reversed().toIntArray()).containsExactly(2, 1, 3);
        refuses(() -> ordered.add(4));
        refuses(() -> ordered.reversed().removeFirstInt());
        refuses(() -> ordered.addAll(new int[0]));
        IntIterator it = ordered.iterator();
        it.nextInt();
        refuses(it::remove);
        assertThatThrownBy(() -> IntOrderedSet.of(1, 1)).isInstanceOf(IllegalArgumentException.class);

        IntSortedSet mutable = IntSortedSet.create((a, b) -> Integer.compare(b, a));
        mutable.addAll(1, 5, 3);
        IntSortedSet copy = IntSortedSet.copyOf(mutable);
        assertThat(copy.toIntArray()).containsExactly(5, 3, 1);
        assertThat(copy.floor(4, -1)).isEqualTo(5);
        assertThat(IntSortedSet.copyOf(copy)).isSameAs(copy);
        mutable.clear();
        assertThat(copy.size()).isEqualTo(3);

        ObjSet<String> set = ObjSet.of("a", "b");
        assertThat(set.contains("a")).isTrue();
        refuses(() -> set.remove("a"));
        Iterator<String> words = set.iterator();
        words.next();
        refuses(words::remove);

        ObjSortedSet<String> sorted = ObjSortedSet.<String>builder(Comparator.reverseOrder()).add("a").add("c").build();
        assertThat(sorted.first()).isEqualTo("c");
        assertThat(sorted.reversed().first()).isEqualTo("a");
        refuses(sorted::removeFirst);
    }

    @Test
    void queues() {
        IntPriorityQueue queue = IntPriorityQueue.of(5, 1, 3);
        assertThat(queue.firstInt()).isEqualTo(1);
        refuses(queue::removeFirstInt);
        LongSequence sequence = LongSequence.of(1, 2, 3);
        assertThat(sequence.lastLong()).isEqualTo(3);
        refuses(() -> sequence.addFirst(0));
    }

    @Test
    void maps() {
        Int2IntOrderedMap ordered = Int2IntOrderedMap.of(3, 30, 1, 10);
        assertThat(ordered.firstKey()).isEqualTo(3);
        refuses(() -> ordered.put(2, 20));
        refuses(() -> ordered.incrementAndGet(3));
        Int2IntCursor cursor = ordered.cursor();
        cursor.next();
        assertThat(cursor.key()).isEqualTo(3);
        refuses(() -> cursor.value(1));
        refuses(cursor::remove);
        refuses(() -> ordered.asMap().put(5, 5));

        Long2LongSortedMap sorted = Long2LongSortedMap.builder().put(5, 1).put(2, 1).build();
        assertThat(sorted.firstKey()).isEqualTo(2);
        assertThat(sorted.reversed().firstKey()).isEqualTo(5);
        assertThatThrownBy(() -> Long2LongSortedMap.builder()
                .put(1, 1)
                .put(1, 2)).isInstanceOf(IllegalArgumentException.class);

        Obj2ObjSortedMap<String, String> words = Obj2ObjSortedMap.of("b", "B", "a", "A");
        assertThat(words.firstKey()).isEqualTo("a");
        refuses(() -> words.putIfAbsent("c", "C"));

        Int2ObjBiMap<String> bimap = Int2ObjBiMap.of(1, "one", 2, "two");
        Obj2IntBiMap<String> inverse = bimap.inverse();
        assertThat(inverse.get("two")).isEqualTo(2);
        refuses(() -> inverse.put("three", 3));
        assertThatThrownBy(() -> Int2ObjBiMap.of(1, "x", 2, "x")).isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, 1, 5, 100, 3000 })
    void frozenHashTablesMatchTheirSource(int size) {
        SplittableRandom random = new SplittableRandom(size);
        int[] probes = new int[size * 2 + 3];
        for (int i = 0; i < probes.length; i++) {
            probes[i] = random.nextInt(-size * 4 - 1, size * 4 + 1);
        }
        probes[0] = 0;
        Int2IntHashMap ints = new Int2IntHashMap();
        Long2ObjHashMap<String> longs = new Long2ObjHashMap<>();
        Obj2LongHashMap<String> strings = new Obj2LongHashMap<>();
        Obj2ObjHashMap<String, String> pairs = new Obj2ObjHashMap<>();
        IntHashSet intSet = new IntHashSet();
        LongHashSet longSet = new LongHashSet();
        for (int i = 0; i < size; i++) {
            int key = probes[random.nextInt(probes.length)];
            ints.put(key, i);
            longs.put(key * 31L, "v" + i);
            strings.put("k" + key, i * 7L);
            pairs.put("k" + key, "v" + i);
            intSet.add(key);
            longSet.add(key * 31L);
        }
        Int2IntMap frozenInts = Int2IntMap.copyOf(ints);
        Long2ObjMap<String> frozenLongs = Long2ObjMap.copyOf(longs);
        Obj2LongMap<String> frozenStrings = Obj2LongMap.copyOf(strings);
        Obj2ObjMap<String, String> frozenPairs = Obj2ObjMap.copyOf(pairs);
        IntSet frozenIntSet = IntSet.copyOf(intSet);
        LongSet frozenLongSet = LongSet.copyOf(longSet);
        for (int key : probes) {
            assertThat(frozenInts.getOrDefault(key, -1)).isEqualTo(ints.getOrDefault(key, -1));
            assertThat(frozenInts.getOptional(key)).isEqualTo(ints.getOptional(key));
            assertThat(frozenLongs.get(key * 31L)).isEqualTo(longs.get(key * 31L));
            assertThat(frozenLongs.containsKey(key * 31L)).isEqualTo(longs.containsKey(key * 31L));
            assertThat(frozenStrings.getOrDefault("k" + key, -1)).isEqualTo(strings.getOrDefault("k" + key, -1));
            assertThat(frozenStrings.containsKey("k" + key)).isEqualTo(strings.containsKey("k" + key));
            assertThat(frozenPairs.get("k" + key)).isEqualTo(pairs.get("k" + key));
            assertThat(frozenIntSet.contains(key)).isEqualTo(intSet.contains(key));
            assertThat(frozenLongSet.contains(key * 31L)).isEqualTo(longSet.contains(key * 31L));
        }
        assertThat(frozenInts).isEqualTo(ints).hasSameHashCodeAs(ints);
        assertThat(frozenLongs).isEqualTo(longs).hasSameHashCodeAs(longs);
        assertThat(frozenStrings).isEqualTo(strings).hasSameHashCodeAs(strings);
        assertThat(frozenPairs).isEqualTo(pairs).hasSameHashCodeAs(pairs);
        assertThat(frozenIntSet).isEqualTo(intSet).hasSameHashCodeAs(intSet);
        assertThat(frozenLongSet).isEqualTo(longSet).hasSameHashCodeAs(longSet);
        assertThat(ints).isEqualTo(frozenInts);

        Int2IntHashMap walked = new Int2IntHashMap();
        Int2IntCursor cursor = frozenInts.cursor();
        assertThatThrownBy(cursor::key).isInstanceOf(IllegalStateException.class);
        while (cursor.hasNext()) {
            cursor.next();
            walked.put(cursor.key(), cursor.value());
        }
        assertThatThrownBy(cursor::next).isInstanceOf(NoSuchElementException.class);
        assertThat(walked).isEqualTo(ints);
        Obj2ObjHashMap<String, String> walkedPairs = new Obj2ObjHashMap<>();
        for (Obj2ObjCursor<String, String> c = frozenPairs.cursor(); c.hasNext();) {
            c.next();
            walkedPairs.put(c.key(), c.value());
        }
        assertThat(walkedPairs).isEqualTo(pairs);
        IntHashSet walkedSet = new IntHashSet();
        for (IntIterator it = frozenIntSet.iterator(); it.hasNext();) {
            walkedSet.add(it.nextInt());
        }
        assertThat(walkedSet).isEqualTo(intSet);
        assertThat(frozenLongs.keyStream().sorted().toArray()).isEqualTo(longs.keyStream().sorted().toArray());
        assertThat(frozenStrings.valueStream().sum()).isEqualTo(strings.valueStream().sum());
        assertThat(frozenLongSet.longStream().sorted().toArray()).isEqualTo(longSet.longStream().sorted().toArray());
    }

    @Test
    void byteKeyedMapsRankAcrossWords() {
        SplittableRandom random = new SplittableRandom(7);
        Byte2IntHashMap ints = new Byte2IntHashMap();
        Byte2BooleanHashMap flags = new Byte2BooleanHashMap();
        for (int k = 0; k < 256; k++) {
            if (random.nextInt(3) != 0) {
                ints.put((byte) k, k * 31);
                flags.put((byte) k, k % 3 == 0);
            }
        }
        Byte2IntMap frozenInts = Byte2IntMap.copyOf(ints);
        Byte2BooleanMap frozenFlags = Byte2BooleanMap.copyOf(flags);
        assertThat(frozenInts.size()).isEqualTo(ints.size());
        assertThat(frozenFlags.size()).isEqualTo(flags.size());
        for (int k = 0; k < 256; k++) {
            assertThat(frozenInts.getOrDefault((byte) k, -1)).isEqualTo(ints.getOrDefault((byte) k, -1));
            assertThat(frozenFlags.get((byte) k)).isEqualTo(flags.get((byte) k));
        }
    }

    @Test
    void multimapsAndTables() {
        Int2IntMultimap list = Int2IntMultimap.builder().put(1, 2).put(1, 2).put(3, 4).build();
        assertThat(list.count(1)).isEqualTo(2);
        refuses(() -> list.put(5, 5));
        refuses(() -> list.get(1).add(9));
        Int2IntMultimap set = Int2IntMultimap.set();
        set.put(1, 2);
        set.put(1, 2);
        assertThat(Int2IntMultimap.copyOf(set).count(1)).isEqualTo(1);

        Obj2ObjMultimap<String, String> empty = Obj2ObjMultimap.of();
        assertThat(empty.isEmpty()).isTrue();
        refuses(() -> empty.put("a", "b"));

        ObjInt2LongTable<String> table = ObjInt2LongTable.<String>builder().put("a", 1, 10L).put("b", 2, 20L).build();
        assertThat(table.get("b", 2)).isEqualTo(20L);
        refuses(() -> table.addAndGet("a", 1, 1));
        ObjInt2LongTableCursor<String> cursor = table.cursor();
        cursor.next();
        refuses(cursor::remove);
        assertThat(ObjInt2LongTable.copyOf(table)).isSameAs(table);
        assertThat(table).isEqualTo(ObjInt2LongTable.copyOf(ObjInt2LongTable.<String>builder()
                        .put("b", 2, 20L)
                        .put("a", 1, 10L)
                        .build()));
    }

}
