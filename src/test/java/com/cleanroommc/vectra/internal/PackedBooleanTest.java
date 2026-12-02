/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.internal;

import com.cleanroommc.vectra.api.map.ints.Int2BooleanMap;
import com.cleanroommc.vectra.api.table.ints.IntInt2BooleanTable;
import com.cleanroommc.vectra.list.booleans.StampedBooleanList;
import com.cleanroommc.vectra.map.bytes.Byte2BooleanHashMap;
import com.cleanroommc.vectra.map.floats.Float2BooleanHashMap;
import com.cleanroommc.vectra.map.ints.Int2BooleanHashMap;
import com.cleanroommc.vectra.map.ints.Int2BooleanLinkedMap;
import com.cleanroommc.vectra.map.objs.Obj2BooleanHashMap;
import com.cleanroommc.vectra.queue.booleans.BooleanArrayDeque;
import com.cleanroommc.vectra.table.ints.IntInt2BooleanHashTable;
import com.cleanroommc.vectra.table.ints.IntInt2ObjHashTable;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;

class PackedBooleanTest {

    @Test
    void overlappingCopiesPreserveTheSurroundingBits() {
        var random = new Random(98);
        for (int i = 0; i < 5000; i++) {
            long[] words = random.longs(5).toArray();
            long[] expected = words.clone();
            int length = random.nextInt(321);
            int from = random.nextInt(321 - length);
            int to = random.nextInt(321 - length);
            for (int j = 0; j < length; j++) {
                Bits.set(expected, to + j, Bits.get(words, from + j));
            }
            Bits.copy(words, from, words, to, length);
            assertThat(words).isEqualTo(expected);
        }
    }

    @Test
    void editsCrossWordAndRingBoundaries() {
        var random = new Random(8);
        var deque = new BooleanArrayDeque(256);
        var list = new StampedBooleanList();
        var model = new ArrayList<Boolean>();
        for (int i = 0; i < 256; i++) {
            boolean value = random.nextBoolean();
            deque.addLast(value);
            list.add(value);
            model.add(value);
        }
        for (int i = 0; i < 512; i++) {
            int index = random.nextInt(256);
            var it = deque.iterator();
            for (int j = 0; j <= index; j++) {
                it.nextBoolean();
            }
            it.remove();
            assertThat(list.removeAt(index)).isEqualTo(model.remove(index));
            boolean value = random.nextBoolean();
            deque.addFirst(value);
            list.add(0, value);
            model.add(0, value);
            assertThat(list.asList()).isEqualTo(model);
            assertThat(deque.toBooleanArray()).isEqualTo(list.toBooleanArray());
        }
        deque.addLast(true);
        list.add(true);
        assertThat(deque.toBooleanArray()).isEqualTo(list.toBooleanArray());
    }

    @Test
    void fullAndPartialGridsKeepFalseDistinctFromMissing() {
        var source = new IntInt2BooleanHashTable();
        for (int i = 0; i < 81; i++) {
            source.put(i / 9 - 4, i % 9, i % 2 != 0);
        }
        for (int size : new int[] { 81, 80 }) {
            var table = IntInt2BooleanTable.copyOf(source);
            assertThat(table.contains(0, 4)).isEqualTo(size == 81);
            assertThat(table.getOrDefault(0, 4, true)).isEqualTo(size == 80);
            assertThat(table.contains(Integer.MAX_VALUE, 1)).isFalse();
            assertThat(table.getOrDefault(-5, 0, true)).isTrue();
            var cursor = table.cursor();
            int count = 0;
            while (cursor.hasNext()) {
                cursor.next();
                assertThat(source.contains(cursor.row(), cursor.column())).isTrue();
                assertThat(cursor.value()).isEqualTo(source.get(cursor.row(), cursor.column()));
                count++;
            }
            assertThat(count).isEqualTo(size);
            var copy = new IntInt2BooleanHashTable();
            table.forEach(copy::put);
            assertThat(copy).isEqualTo(source);
            source.remove(0, 4);
        }
    }

    @Test
    void flipInvertsAndInserts() {
        var random = new SplittableRandom(5);
        List<Int2BooleanMap> maps = List.of(new Int2BooleanHashMap(0), new Int2BooleanLinkedMap());
        var bytes = new Byte2BooleanHashMap();
        var floats = new Float2BooleanHashMap();
        var objects = new Obj2BooleanHashMap<Integer>();
        var model = new HashMap<Integer, Boolean>();
        for (int i = 0; i < 20_000; i++) {
            int key = random.nextInt(100);
            if (random.nextInt(4) == 0) {
                model.remove(key);
                maps.forEach(map -> map.remove(key));
                bytes.remove((byte) key);
                floats.remove(key);
                objects.remove(key);
                continue;
            }
            boolean expected = model.merge(key, true, (old, _) -> !old);
            maps.forEach(map -> assertThat(map.flip(key)).isEqualTo(expected));
            assertThat(bytes.flip((byte) key)).isEqualTo(expected);
            assertThat(floats.flip(key)).isEqualTo(expected);
            assertThat(objects.flip(key)).isEqualTo(expected);
        }
        maps.forEach(map -> assertThat(map.asMap()).isEqualTo(model));
        assertThat(objects.asMap()).isEqualTo(model);
        assertThat(bytes.size()).isEqualTo(model.size());
        assertThat(floats.size()).isEqualTo(model.size());
    }

    @Test
    void packedCellsMatchHashMap() {
        var random = new SplittableRandom(6);
        var flags = new IntInt2BooleanHashTable(0);
        var objects = new IntInt2ObjHashTable<String>(0);
        var model = new HashMap<List<Integer>, String>();
        for (int i = 0; i < 40_000; i++) {
            int row = random.nextInt(-4, 5);
            int column = random.nextInt(-4, 5);
            String value = Integer.toString(random.nextInt(100));
            if (random.nextInt(3) == 0) {
                assertThat(objects.remove(row, column)).isEqualTo(model.remove(List.of(row, column)));
                flags.remove(row, column);
            } else {
                assertThat(objects.put(row, column, value)).isEqualTo(model.put(List.of(row, column), value));
                flags.put(row, column, value.length() == 1);
            }
            if (i % 500 == 0) {
                for (var cursor = objects.cursor(); cursor.hasNext();) {
                    cursor.next();
                    assertThat(cursor.value()).isEqualTo(model.get(List.of(cursor.row(), cursor.column())));
                    if (random.nextBoolean()) {
                        model.remove(List.of(cursor.row(), cursor.column()));
                        flags.remove(cursor.row(), cursor.column());
                        cursor.remove();
                    }
                }
            }
            assertThat(objects.size()).isEqualTo(model.size());
            assertThat(flags.size()).isEqualTo(model.size());
        }
        var seen = new HashMap<List<Integer>, String>();
        objects.forEach((row, column, value) -> seen.put(List.of(row, column), value));
        assertThat(seen).isEqualTo(model);
        flags.forEach((row, column, value) -> assertThat(value).isEqualTo(model.get(List.of(row, column)).length()
                        == 1));
        flags.clear();
        assertThat(flags.contains(0, 0)).isFalse();
    }

}
