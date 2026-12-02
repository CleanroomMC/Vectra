/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.Pools;
import com.cleanroommc.vectra.Queries;
import com.cleanroommc.vectra.map.ints.Int2IntLinkedMap;
import com.cleanroommc.vectra.map.longs.Long2IntLinkedMap;
import com.cleanroommc.vectra.map.objs.Obj2IntLinkedMap;

import it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntMaps;
import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.BenchmarkParams;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.IntConsumer;
import java.util.function.IntUnaryOperator;
import java.util.function.LongSupplier;

/**
 * Linked maps with {@code int} values against fastutil's linked maps and {@link LinkedHashMap}, shaped like a bounded
 * cache. Keys are addressed by index into a pool of the key type. Each trial uses one implementation, so the adapter
 * stays monomorphic.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class LinkedMapBenchmark {

    static final int QUERIES = 1 << 16;

    @Param("80") public int hitRate;

    @Param("42") public long seed;

    @Param({ "16", "4096", "262144" }) public int size;

    @Param({ "int", "long", "obj" }) public String key;

    @Param({ "vectra", "fastutil", "jdk" }) public String impl;

    private boolean accessOrder;
    private int[] ints;
    private long[] longs;
    private String[] objs;
    private int[] hits;
    private int[] lookups;
    private Linked map;
    private Linked churnMap;
    private int head;
    private int at;

    @Setup(Level.Trial)
    public void setup(BenchmarkParams params) {
        accessOrder = params.getBenchmark().endsWith(".touch");
        SplittableRandom random = new SplittableRandom(seed);
        ints = Pools.ints(random, size * 2);
        longs = Pools.longs(random, size * 2);
        objs = Pools.names(longs);
        map = fill(size);
        churnMap = fill(size);
        hits = new int[Queries.length(size)];
        lookups = new int[hits.length];
        for (int i = 0; i < hits.length; i++) {
            hits[i] = random.nextInt(size);
            lookups[i] = Queries.lookup(random, size, ints.length, hitRate);
        }
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int get() {
        int[] keys = lookups;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            sum += map.get(keys[at++ & (keys.length - 1)]);
        }
        this.at = at;
        return sum;
    }

    /**
     * Moves a hit to the back of the order, as an LRU cache does on access.
     */
    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public void touch() {
        int[] keys = hits;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            map.moveToLast(keys[at++ & (keys.length - 1)]);
        }
        this.at = at;
    }

    /**
     * Evicts the oldest entry and inserts a new one, as a FIFO cache does when full.
     */
    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public void evict() {
        int n = size * 2;
        int h = head;
        for (int i = 0; i < QUERIES; i++) {
            churnMap.removeFirst();
            churnMap.put((h + size) % n, i);
            h = h + 1 == n ? 0 : h + 1;
        }
        head = h;
    }

    @Benchmark
    public long iterate() {
        return map.sum();
    }

    private Linked fill(int count) {
        Linked map = map();
        for (int i = 0; i < count; i++) {
            map.put(i, i);
        }
        return map;
    }

    private Linked map() {
        int[] ints = this.ints;
        long[] longs = this.longs;
        String[] objs = this.objs;
        return switch (key + "/" + impl) {
            case "int/vectra" -> {
                var m = new Int2IntLinkedMap();
                yield new Linked(i -> m.get(ints[i]), (i, v) -> m.put(ints[i], v), () -> m.remove(m.firstKey()),
                        i -> m.moveToLast(ints[i]),
                        () -> {
                            long[] sum = { 0 };
                            m.forEach((k, v) -> sum[0] += k ^ v);
                            return sum[0];
                        });
            }
            case "int/fastutil" -> {
                var m = new Int2IntLinkedOpenHashMap();
                yield new Linked(i -> m.get(ints[i]), (i, v) -> m.put(ints[i], v), m::removeFirstInt,
                        i -> m.getAndMoveToLast(ints[i]),
                        () -> {
                            long sum = 0;
                            for (Int2IntMap.Entry e : Int2IntMaps.fastIterable(m)) {
                                sum += e.getIntKey() ^ e.getIntValue();
                            }
                            return sum;
                        });
            }
            case "int/jdk" -> {
                var m = new LinkedHashMap<Integer, Integer>(16, 0.75F, accessOrder);
                yield new Linked(i -> m.getOrDefault(ints[i], 0), (i, v) -> m.put(ints[i], v), m::pollFirstEntry,
                        i -> m.get(ints[i]),
                        () -> {
                            long sum = 0;
                            for (Map.Entry<Integer, Integer> e : m.entrySet()) {
                                sum += e.getKey() ^ e.getValue();
                            }
                            return sum;
                        });
            }
            case "long/vectra" -> {
                var m = new Long2IntLinkedMap();
                yield new Linked(i -> m.get(longs[i]), (i, v) -> m.put(longs[i], v), () -> m.remove(m.firstKey()),
                        i -> m.moveToLast(longs[i]),
                        () -> {
                            long[] sum = { 0 };
                            m.forEach((k, v) -> sum[0] += k ^ v);
                            return sum[0];
                        });
            }
            case "long/fastutil" -> {
                var m = new Long2IntLinkedOpenHashMap();
                yield new Linked(i -> m.get(longs[i]), (i, v) -> m.put(longs[i], v), m::removeFirstInt,
                        i -> m.getAndMoveToLast(longs[i]),
                        () -> {
                            long sum = 0;
                            for (Long2IntMap.Entry e : Long2IntMaps.fastIterable(m)) {
                                sum += e.getLongKey() ^ e.getIntValue();
                            }
                            return sum;
                        });
            }
            case "long/jdk" -> {
                var m = new LinkedHashMap<Long, Integer>(16, 0.75F, accessOrder);
                yield new Linked(i -> m.getOrDefault(longs[i], 0), (i, v) -> m.put(longs[i], v), m::pollFirstEntry,
                        i -> m.get(longs[i]),
                        () -> {
                            long sum = 0;
                            for (Map.Entry<Long, Integer> e : m.entrySet()) {
                                sum += e.getKey() ^ e.getValue();
                            }
                            return sum;
                        });
            }
            case "obj/vectra" -> {
                var m = new Obj2IntLinkedMap<String>();
                yield new Linked(i -> m.get(objs[i]), (i, v) -> m.put(objs[i], v), () -> m.remove(m.firstKey()),
                        i -> m.moveToLast(objs[i]),
                        () -> {
                            long[] sum = { 0 };
                            m.forEach((k, v) -> sum[0] += k.hashCode() ^ v);
                            return sum[0];
                        });
            }
            case "obj/fastutil" -> {
                var m = new Object2IntLinkedOpenHashMap<String>();
                yield new Linked(i -> m.getInt(objs[i]), (i, v) -> m.put(objs[i], v), m::removeFirstInt,
                        i -> m.getAndMoveToLast(objs[i]),
                        () -> {
                            long sum = 0;
                            for (Object2IntMap.Entry<String> e : Object2IntMaps.fastIterable(m)) {
                                sum += e.getKey().hashCode() ^ e.getIntValue();
                            }
                            return sum;
                        });
            }
            case "obj/jdk" -> {
                var m = new LinkedHashMap<String, Integer>(16, 0.75F, accessOrder);
                yield new Linked(i -> m.getOrDefault(objs[i], 0), (i, v) -> m.put(objs[i], v), m::pollFirstEntry,
                        i -> m.get(objs[i]),
                        () -> {
                            long sum = 0;
                            for (Map.Entry<String, Integer> e : m.entrySet()) {
                                sum += e.getKey().hashCode() ^ e.getValue();
                            }
                            return sum;
                        });
            }
            default -> throw new IllegalArgumentException(key + "/" + impl);
        };
    }

    /**
     * One linked map under test. Keys are pool indices.
     */
    private record Linked(IntUnaryOperator lookup, Put store, Runnable evict, IntConsumer touch, LongSupplier total) {

        int get(int key) {
            return lookup.applyAsInt(key);
        }

        void put(int key, int value) {
            store.put(key, value);
        }

        void removeFirst() {
            evict.run();
        }

        void moveToLast(int key) {
            touch.accept(key);
        }

        long sum() {
            return total.getAsLong();
        }

        interface Put {

            void put(int key, int value);

        }

    }

}
