/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.layouts;

import com.cleanroommc.vectra.Queries;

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

import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class Int2IntLayoutBenchmark {

    /**
     * Too many queries for the branch predictor to learn the sequence, so lookups and misses pay realistic mispredicts.
     */
    static final int QUERIES = 1 << 16;

    @Param("80") public int hitRate;

    @Param("42") public long seed;

    @Param({ "16", "4096", "65536", "1048576" }) public int size;

    @Param({ "vectra", "swiss", "linear", "interleave", "fastutil", "jdk" }) public String layout;

    @Param({ "random", "packed" }) public String keys;

    private int[] pool;
    private int[] lookups;
    private IntIntTable map;
    private IntIntTable churnMap;
    private int head;
    private int at;

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(seed);
        pool = keys.equals("random")
                ? LayoutKeys.randomInts(random, size * 2)
                : LayoutKeys.packedInts(random, size * 2);
        map = fill(size);
        churnMap = fill(size);
        lookups = new int[Queries.length(size)];
        for (int i = 0; i < lookups.length; i++) {
            lookups[i] = pool[Queries.lookup(random, size, pool.length, hitRate)];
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

    @Benchmark
    public IntIntTable fill() {
        return fill(size);
    }

    private IntIntTable fill(int count) {
        IntIntTable table = Baselines.intTable(layout);
        for (int i = 0; i < count; i++) {
            table.put(pool[i], i);
        }
        return table;
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int churn() {
        int[] pool = this.pool;
        int n = pool.length;
        int h = head;
        int sum = 0;
        for (int i = 0; i < QUERIES; i++) {
            sum += churnMap.remove(pool[h]);
            churnMap.put(pool[(h + size) % n], i);
            h = h + 1 == n ? 0 : h + 1;
        }
        head = h;
        return sum;
    }

}
