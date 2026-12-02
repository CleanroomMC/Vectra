/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view;

import com.cleanroommc.vectra.api.map.ints.Int2IntMap;
import com.cleanroommc.vectra.api.map.ints.Int2LongMap;
import com.cleanroommc.vectra.api.map.ints.Int2ObjMap;
import com.cleanroommc.vectra.api.map.longs.Long2IntMap;
import com.cleanroommc.vectra.api.map.longs.Long2LongMap;
import com.cleanroommc.vectra.api.map.longs.Long2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.api.map.objs.Obj2LongMap;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Stream;

import static com.cleanroommc.vectra.Threads.THREADS;
import static com.cleanroommc.vectra.Threads.concurrently;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Removing an entry through a JDK view of a concurrent map checks the value and removes the key in one step.
 */
class EntryRemovalTest {

    private static final String KEY = "key";

    static Stream<Counter> counters() {
        Int2IntMap int2int = Int2IntMap.concurrent();
        Int2LongMap int2long = Int2LongMap.concurrent();
        Int2ObjMap<Integer> int2obj = Int2ObjMap.concurrent();
        Long2IntMap long2int = Long2IntMap.concurrent();
        Long2LongMap long2long = Long2LongMap.concurrent();
        Long2ObjMap<Integer> long2obj = Long2ObjMap.concurrent();
        Stream<Counter> primitives = Stream.of(new Counter("Int2Int", int2int.asMap(), 7,
                        () -> int2int.incrementAndGet(7)),
                new Counter("Int2Long", int2long.asMap(), 7, () -> int2long.incrementAndGet(7)), new Counter("Int2Obj",
                        int2obj.asMap(), 7, () -> int2obj.merge(7, 1, Integer::sum)),
                new Counter("Long2Int", long2int.asMap(), 7L, () -> long2int.incrementAndGet(7)), new Counter(
                        "Long2Long", long2long.asMap(), 7L, () -> long2long.incrementAndGet(7)),
                new Counter("Long2Obj", long2obj.asMap(), 7L, () -> long2obj.merge(7, 1, Integer::sum)));
        Stream<Counter> equal = Stream.of(ints("Obj2Int", Obj2IntMap.concurrent(), new String(KEY)), ints("WeakObj2Int",
                        Obj2IntMap.concurrentWeak(), new String(KEY)),
                longs("Obj2Long", Obj2LongMap.concurrent(), new String(KEY)), longs("WeakObj2Long",
                        Obj2LongMap.concurrentWeak(), new String(KEY)),
                objs("Obj2Obj", Obj2ObjMap.concurrent(), new String(KEY)), objs("WeakObj2Obj",
                        Obj2ObjMap.concurrentWeak(), new String(KEY)));
        Stream<Counter> identical = Stream.of(ints("Ref2Int", Obj2IntMap.concurrentIdentity(), KEY), ints("WeakRef2Int",
                        Obj2IntMap.concurrentWeakIdentity(), KEY),
                longs("Ref2Long", Obj2LongMap.concurrentIdentity(), KEY), longs("WeakRef2Long",
                        Obj2LongMap.concurrentWeakIdentity(), KEY),
                objs("Ref2Obj", Obj2ObjMap.concurrentIdentity(), KEY), objs("WeakRef2Obj",
                        Obj2ObjMap.concurrentWeakIdentity(), KEY));
        return Stream.of(primitives, equal, identical).flatMap(s -> s);
    }

    private static Counter ints(String name, Obj2IntMap<String> map, String key) {
        return new Counter(name, map.asMap(), key, () -> map.incrementAndGet(KEY));
    }

    private static Counter longs(String name, Obj2LongMap<String> map, String key) {
        return new Counter(name, map.asMap(), key, () -> map.incrementAndGet(KEY));
    }

    private static Counter objs(String name, Obj2ObjMap<String, Integer> map, String key) {
        return new Counter(name, map.asMap(), key, () -> map.merge(KEY, 1, Integer::sum));
    }

    @ParameterizedTest
    @MethodSource("counters")
    void noIncrementIsLost(Counter counter) throws InterruptedException {
        int perThread = 5_000;
        LongAdder removed = new LongAdder();
        concurrently(id -> {
            for (int i = 0; i < perThread; i++) {
                counter.increment.run();
                Number value = counter.view.get(counter.key);
                if (value != null && counter.view.entrySet().remove(Map.entry(counter.key, value))) {
                    removed.add(value.longValue());
                }
            }
        });
        Number left = counter.view.get(counter.key);
        assertThat(removed.sum() + (left == null ? 0 : left.longValue())).isEqualTo((long) THREADS * perThread);
    }

    /**
     * One counter in a map, and the view to remove it through.
     *
     * @param key the counter's key, equal to the stored key but another instance where the map allows it
     */
    record Counter(String name, Map<?, ? extends Number> view, Object key, Runnable increment) {

        @Override
        public String toString() {
            return name;
        }

    }

}
