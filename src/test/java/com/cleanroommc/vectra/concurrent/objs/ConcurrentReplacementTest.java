/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.objs;

import com.cleanroommc.vectra.concurrent.floats.ConcurrentFloat2DoubleHashMap;
import com.cleanroommc.vectra.concurrent.ints.ConcurrentInt2LongHashMap;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class ConcurrentReplacementTest {

    @Test
    void removedKeyDoesNotOwnItsReplacement() {
        var objects = new ConcurrentObj2ObjHashMap<List<Integer>, String>();
        var ints = new ConcurrentObj2IntHashMap<List<Integer>>();
        var longs = new ConcurrentObj2LongHashMap<List<Integer>>();
        var doubles = new ConcurrentObj2DoubleHashMap<List<Integer>>();
        var set = new ConcurrentObjHashSet<List<Integer>>();
        var key = List.of(1);
        var old = new ArrayList<>(key);
        objects.put(old, "old");
        ints.put(old, 1);
        longs.put(old, 1);
        doubles.put(old, 1);
        set.add(old);
        objects.remove(old);
        ints.remove(old);
        longs.remove(old);
        doubles.remove(old);
        set.remove(old);

        objects.put(key, "new");
        ints.addAndGet(key, 2);
        longs.computeIfAbsent(key, _ -> 3);
        doubles.putIfAbsent(key, 4);
        assertThat(set.addOrGet(key)).isSameAs(key);
        assertThat(objects.get(old)).isEqualTo("new");
        assertThat(ints.get(old)).isEqualTo(2);
        assertThat(longs.get(old)).isEqualTo(3);
        old.clear();
        assertThat(objects.get(key)).isEqualTo("new");
        assertThat(ints.get(key)).isEqualTo(2);
        assertThat(longs.get(key)).isEqualTo(3);
        assertThat(doubles.get(key)).isEqualTo(4);
        assertThat(set.contains(key)).isTrue();
    }

    @Test
    void aRemovedKeyCannotHideAnotherKeyWithTheSameHash() {
        var objects = new ConcurrentObj2ObjHashMap<Key, String>();
        var ints = new ConcurrentObj2IntHashMap<Key>();
        var longs = new ConcurrentObj2LongHashMap<Key>();
        var doubles = new ConcurrentObj2DoubleHashMap<Key>();
        var set = new ConcurrentObjHashSet<Key>();
        Key old = new Key(1);
        Key live = new Key(2);
        for (Key key : List.of(old, live)) {
            objects.put(key, "value");
            ints.put(key, 2);
            longs.put(key, 3);
            doubles.put(key, 4);
            set.add(key);
        }
        objects.remove(old);
        ints.remove(old);
        longs.remove(old);
        doubles.remove(old);
        set.remove(old);

        old.id = live.id;
        assertThat(objects.get(live)).isEqualTo("value");
        assertThat(ints.get(live)).isEqualTo(2);
        assertThat(longs.get(live)).isEqualTo(3);
        assertThat(doubles.get(live)).isEqualTo(4);
        assertThat(set.contains(live)).isTrue();
        assertThat(objects.putIfAbsent(old, "duplicate")).isEqualTo("value");
        assertThat(ints.addAndGet(old, 1)).isEqualTo(3);
        assertThat(longs.putIfAbsent(old, 9)).isEqualTo(3);
        assertThat(doubles.getAndAdd(old, 1)).isEqualTo(4);
        assertThat(set.addOrGet(old)).isSameAs(live);
        assertThat(objects.size()).isOne();
        assertThat(ints.size()).isOne();
        assertThat(longs.size()).isOne();
        assertThat(doubles.size()).isOne();
        assertThat(set.size()).isOne();
    }

    @Test
    void freshEqualKeysReuseOneSlot() {
        var objects = new ConcurrentObj2ObjHashMap<Key, Integer>(16384);
        var ints = new ConcurrentObj2IntHashMap<Key>(16384);
        var longs = new ConcurrentObj2LongHashMap<Key>(16384);
        var set = new ConcurrentObjHashSet<Key>(16384);
        for (int i = 0; i < 4096; i++) {
            Key key = new Key(1);
            objects.put(key, i);
            ints.addAndGet(key, 1);
            longs.put(key, i);
            assertThat(set.addOrGet(key)).isSameAs(key);
            objects.remove(key);
            ints.remove(key);
            longs.remove(key);
            set.remove(key);
            assertThat(key.comparisons).isZero();
        }
        assertThat(objects.table.used.sum()).isOne();
        assertThat(objects.size()).isZero();
        assertThat(ints.table.used.sum()).isOne();
        assertThat(ints.size()).isZero();
        assertThat(longs.table.used.sum()).isOne();
        assertThat(longs.size()).isZero();
        assertThat(set.table.used.sum()).isOne();
        assertThat(set.size()).isZero();
    }

    @Test
    void rejectedFunctionsLeaveSlotsUsable() throws Exception {
        var doubles = new ConcurrentFloat2DoubleHashMap(1);
        var longs = new ConcurrentInt2LongHashMap(1);
        doubles.put(1, 3);
        longs.put(0, 4);
        CompletableFuture.runAsync(() -> {
            assertThatNullPointerException().isThrownBy(() -> doubles.updateAndGet(1, null));
            assertThatNullPointerException().isThrownBy(() -> longs.getAndUpdate(0, null));
            assertThatNullPointerException().isThrownBy(() -> doubles.computeIfAbsent(2, null));
            assertThatNullPointerException().isThrownBy(() -> longs.computeIfPresent(0, null));
            assertThatNullPointerException().isThrownBy(() -> doubles.merge(1, 2, null));
            assertThat(doubles.get(1)).isEqualTo(3);
            assertThat(longs.addAndGet(0, 1)).isEqualTo(5);
            for (int i = 2; i < 1000; i++) {
                doubles.put(i, i);
                longs.put(i, i);
            }
            assertThat(doubles.get(1)).isEqualTo(3);
            assertThat(longs.get(0)).isEqualTo(5);
        }).get(5, TimeUnit.SECONDS);
    }

    private static final class Key {

        int id;
        int comparisons;

        Key(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 1;
        }

        @Override
        public boolean equals(Object other) {
            comparisons++;
            return other instanceof Key k && id == k.id;
        }

    }

}
