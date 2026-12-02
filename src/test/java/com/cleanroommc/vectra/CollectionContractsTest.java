/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.concurrent.ints.ConcurrentInt2IntHashMap;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentRef2ObjHashMap;
import com.cleanroommc.vectra.list.ints.IntArrayList;
import com.cleanroommc.vectra.list.longs.LongArrayList;
import com.cleanroommc.vectra.map.objs.Obj2IntCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2IntHashMap;
import com.cleanroommc.vectra.map.refs.Ref2IntHashMap;
import com.cleanroommc.vectra.weak.objs.WeakObj2IntHashMap;
import com.cleanroommc.vectra.weak.objs.WeakObjArrayList;
import com.cleanroommc.vectra.weak.refs.WeakRef2IntHashMap;
import com.cleanroommc.vectra.weak.refs.WeakRefArrayList;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CollectionContractsTest {

    private static boolean removeBeforeThrowing(long value) {
        if (value == 3) {
            throw new IllegalStateException();
        }
        return value == 1;
    }

    @Test
    void throwingFilterKeepsUnprocessedListElements() {
        IntArrayList ints = new IntArrayList();
        LongArrayList longs = new LongArrayList();
        ints.addAll(1, 2, 3, 4);
        longs.addAll(1, 2, 3, 4);
        assertThatThrownBy(() -> ints.removeIf(CollectionContractsTest::removeBeforeThrowing)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> longs.removeIf(CollectionContractsTest::removeBeforeThrowing)).isInstanceOf(IllegalStateException.class);
        assertThat(ints.toIntArray()).containsExactly(2, 3, 4);
        assertThat(longs.toLongArray()).containsExactly(2, 3, 4);

        for (var list : List.of(new WeakObjArrayList<String>(), new WeakRefArrayList<String>())) {
            for (String value : List.of("1", "2", "3", "4")) {
                list.add(value);
            }
            assertThatThrownBy(() -> list.removeIf(v -> removeBeforeThrowing(
                    Integer.parseInt(v)))).isInstanceOf(IllegalStateException.class);
            assertThat(list.toArray()).containsExactly("2", "3", "4");
        }
    }

    @Test
    void concurrentRemoveIfKeepsReplacement() throws Exception {
        ConcurrentInt2IntHashMap map = new ConcurrentInt2IntHashMap();
        map.put(0, 1);
        CountDownLatch observed = new CountDownLatch(1);
        CountDownLatch replaced = new CountDownLatch(1);
        FutureTask<Boolean> removed = new FutureTask<>(() -> map.removeIf((_, v) -> {
            observed.countDown();
            try {
                assertThat(replaced.await(5, TimeUnit.SECONDS)).isTrue();
            } catch (InterruptedException e) {
                throw new AssertionError(e);
            }
            return v == 1;
        }));
        Thread.startVirtualThread(removed);
        try {
            assertThat(observed.await(5, TimeUnit.SECONDS)).isTrue();
            assertThat(map.put(0, 2)).isEqualTo(1);
        } finally {
            replaced.countDown();
        }
        assertThat(removed.get(5, TimeUnit.SECONDS)).isFalse();
        assertThat(map.get(0)).isEqualTo(2);
        map.put(0, 0);
        assertThat(map.removeIf((_, v) -> v == 0)).isTrue();
        assertThat(map.containsKey(0)).isFalse();

        ConcurrentRef2ObjHashMap<String, String> objects = new ConcurrentRef2ObjHashMap<>();
        String previous = new String("value");
        String replacement = new String("value");
        objects.put("key", previous);
        assertThat(objects.removeIf((k, v) -> {
            objects.put(k, replacement);
            return v == previous;
        })).isFalse();
        assertThat(objects.get("key")).isSameAs(replacement);
    }

    @Test
    void identityMapsCompareOnlyWithIdentityMaps() {
        String key = new String("same");
        Ref2IntHashMap<String> identity = new Ref2IntHashMap<>();
        WeakRef2IntHashMap<String> weakIdentity = new WeakRef2IntHashMap<>();
        Obj2IntHashMap<String> regular = new Obj2IntHashMap<>();
        identity.put(key, 5);
        weakIdentity.put(key, 5);
        regular.put(key, 5);

        assertThat(identity).isNotEqualTo(regular);
        assertThat(regular).isNotEqualTo(identity);
        assertThat(identity.asMap()).isNotEqualTo(regular.asMap());
        assertThat(regular.asMap()).isNotEqualTo(identity.asMap());
        assertThat(identity).isEqualTo(weakIdentity).hasSameHashCodeAs(weakIdentity);
        assertThat(identity.hashCode()).isEqualTo(System.identityHashCode(key) ^ 5);
    }

    @Test
    void customMapHashUsesTheSameStrategyAsEquality() {
        HashStrategy<int[]> strategy = new HashStrategy<>() {

            @Override
            public int hashCode(int[] key) {
                return Arrays.hashCode(key);
            }

            @Override
            public boolean equals(int[] a, int[] b) {
                return Arrays.equals(a, b);
            }

        };
        Obj2IntCustomHashMap<int[]> a = new Obj2IntCustomHashMap<>(strategy);
        Obj2IntCustomHashMap<int[]> b = new Obj2IntCustomHashMap<>(strategy);
        a.put(new int[] { 3 }, 5);
        b.put(new int[] { 3 }, 5);

        assertThat(a).isEqualTo(b).hasSameHashCodeAs(b);
        assertThat(a.asMap()).isEqualTo(b.asMap()).hasSameHashCodeAs(b.asMap());
        assertThat(a.asMap().entrySet()).isEqualTo(b.asMap().entrySet());
        assertThat(a.asMap().entrySet().hashCode()).isEqualTo(a.hashCode());
    }

    @Test
    void boxedPutUsesKeyPresenceEvenWhenAnUnrelatedKeyIsCollected() {
        WeakObj2IntHashMap<Object> map = new WeakObj2IntHashMap<>();
        Object[] other = { new Object() };
        map.put(other[0], 7);
        Object key = new Object() {

            @Override
            public int hashCode() {
                if (other[0] != null) {
                    other[0] = null;
                    try {
                        Collect.awaitSize(map::size, 0);
                    } catch (InterruptedException e) {
                        throw new AssertionError(e);
                    }
                }
                return 71;
            }

            @Override
            public boolean equals(Object o) {
                return this == o;
            }

        };

        var view = map.asMap();
        assertThat(view.put(key, 0)).isNull();
        assertThat(view.put(key, 9)).isZero();
        assertThat(view.remove(key)).isEqualTo(9);
        assertThat(view.remove(key)).isNull();
    }

}
