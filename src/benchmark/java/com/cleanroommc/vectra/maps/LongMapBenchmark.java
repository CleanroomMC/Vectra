/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.Pools;
import com.cleanroommc.vectra.Queries;
import com.cleanroommc.vectra.map.longs.Long2IntHashMap;
import com.cleanroommc.vectra.map.longs.Long2ObjHashMap;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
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
import org.openjdk.jmh.annotations.TearDown;
import org.openjdk.jmh.annotations.Warmup;

import java.util.Arrays;
import java.util.HashMap;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;

/**
 * Long-keyed maps against fastutil and {@link HashMap}. Each trial uses one implementation, so the table interface
 * stays monomorphic.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class LongMapBenchmark {

    /**
     * The query sequence spans the working set.
     */
    static final int QUERIES = 1 << 16;

    private static final Integer ONE = 1;

    @Param("80") public int hitRate;

    @Param("42") public long seed;

    @Param({ "16", "4096", "65536", "1048576" }) public int size;

    @Param({ "vectra", "fastutil", "jdk" }) public String impl;

    @Param({ "random", "blockpos", "blockpos112" }) public String keys;

    @Param({ "long2int", "long2obj" }) public String pair;

    private long[] pool;
    private long[] hits;
    private long[] lookups;
    private Table map;
    private Table churnMap;
    private int head;
    private int at;

    /**
     * Packed {@code BlockPos} keys, 26 bits of x and z and 12 of y, from a 16 block tall layer of chunks, in shuffled
     * order. Minecraft 1.12.2 keeps z in the low bits, and current versions keep y there.
     */
    static long[] blockPositions(SplittableRandom random, int count, int ybit, int zbit) {
        int side = (int) Math.ceil(Math.sqrt(count / 16.0));
        long[] keys = new long[side * side * 16];
        int i = 0;
        for (int x = -side / 2; x < side - side / 2; x++) {
            for (int z = -side / 2; z < side - side / 2; z++) {
                for (int y = 60; y < 76; y++) {
                    keys[i++] = (x & 0x3FFFFFFL) << 38 | (z & 0x3FFFFFFL) << zbit | (y & 0xFFFL) << ybit;
                }
            }
        }
        for (int j = keys.length - 1; j > 0; j--) {
            int r = random.nextInt(j + 1);
            long t = keys[j];
            keys[j] = keys[r];
            keys[r] = t;
        }
        return Arrays.copyOf(keys, count);
    }

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(seed);
        pool = switch (keys) {
            case "random" -> Pools.longs(random, size + Math.max(size, 1024));
            case "blockpos" -> blockPositions(random, size * 2, 0, 12);
            case "blockpos112" -> blockPositions(random, size * 2, 26, 0);
            default -> throw new IllegalArgumentException(keys);
        };
        map = fill(size);
        churnMap = fill(size);
        hits = new long[Queries.length(size)];
        lookups = new long[hits.length];
        for (int i = 0; i < hits.length; i++) {
            hits[i] = pool[random.nextInt(size)];
            lookups[i] = pool[Queries.lookup(random, size, pool.length, hitRate)];
        }
    }

    /**
     * Fails a run whose workload changed the number of entries.
     */
    @TearDown(Level.Iteration)
    public void check() {
        if (map.size() != size || churnMap.size() != size) {
            throw new IllegalStateException("Expected " + size + " entries: " + map.size() + ", " + churnMap.size());
        }
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int get() {
        long[] keys = lookups;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            sum += map.get(keys[at++ & (keys.length - 1)]);
        }
        this.at = at;
        return sum;
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int addAndGet() {
        long[] keys = hits;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            sum += map.addAndGet(keys[at++ & (keys.length - 1)], 1);
        }
        this.at = at;
        return sum;
    }

    @Benchmark
    public Table fill() {
        return fill(size);
    }

    private Table fill(int count) {
        Table table = table();
        for (int i = 0; i < count; i++) {
            table.put(pool[i], i);
        }
        return table;
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public void churn() {
        long[] pool = this.pool;
        int n = size * 2;
        int h = head;
        for (int i = 0; i < QUERIES; i++) {
            churnMap.remove(pool[h]);
            churnMap.put(pool[(h + size) % n], i);
            h = h + 1 == n ? 0 : h + 1;
        }
        head = h;
    }

    private Table table() {
        return switch (pair + "/" + impl) {
            case "long2int/vectra" -> {
                var m = new Long2IntHashMap();
                yield new Table(m::size, m::get, m::put, m::remove, m::addAndGet);
            }
            case "long2int/fastutil" -> {
                var m = new Long2IntOpenHashMap();
                yield new Table(m::size, m::get, m::put, m::remove, (k, d) -> m.addTo(k, d) + d);
            }
            case "long2int/jdk" -> {
                var m = new HashMap<Long, Integer>();
                yield new Table(m::size, k -> m.getOrDefault(k, 0), m::put, m::remove, (k, d) -> m.merge(k, d,
                                Integer::sum));
            }

            // Object values share one boxed value, so lookups measure the table and not value allocation. addAndGet
            // boxes each result in every implementation
            case "long2obj/vectra" -> {
                var m = new Long2ObjHashMap<Integer>();
                yield new Table(m::size, k -> m.get(k) == null ? 0 : 1, (k, _) -> m.put(k, ONE), m::remove, (k,
                                d) -> m.merge(k, d, Integer::sum));
            }
            case "long2obj/fastutil" -> {
                var m = new Long2ObjectOpenHashMap<Integer>();
                yield new Table(m::size, k -> m.get(k) == null ? 0 : 1, (k, _) -> m.put(k, ONE), m::remove, (k,
                                d) -> m.merge(k, Integer.valueOf(d), Integer::sum));
            }
            case "long2obj/jdk" -> {
                var m = new HashMap<Long, Integer>();
                yield new Table(m::size, k -> m.get(k) == null ? 0 : 1, (k, _) -> m.put(k, ONE), m::remove, (k,
                                d) -> m.merge(k, d, Integer::sum));
            }
            default -> throw new IllegalArgumentException(pair + "/" + impl);
        };
    }

}
