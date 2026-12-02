/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.layouts;

import com.cleanroommc.vectra.Queries;
import com.cleanroommc.vectra.api.function.HashStrategy;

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
public class Obj2IntLayoutBenchmark {

    /**
     * Too many queries for the branch predictor to learn the sequence, so lookups and misses pay realistic mispredicts.
     */
    static final int QUERIES = 1 << 16;

    /**
     * Same hash as the record, so only the equality path differs.
     */
    private static final HashStrategy<Object> POS = new HashStrategy<>() {

        @Override
        public int hashCode(Object key) {
            Pos p = (Pos) key;
            return (p.x() * 31 + p.y()) * 31 + p.z();
        }

        @Override
        public boolean equals(Object a, Object b) {
            Pos p = (Pos) a;
            Pos q = (Pos) b;
            return p.x() == q.x() && p.y() == q.y() && p.z() == q.z();
        }

    };

    private static final HashStrategy<Object> STRING = new HashStrategy<>() {

        @Override
        public int hashCode(Object key) {
            return key.hashCode();
        }

        @Override
        public boolean equals(Object a, Object b) {
            return a.equals(b);
        }

    };

    @Param("80") public int hitRate;

    @Param("42") public long seed;

    @Param({ "16", "4096", "65536", "1048576" }) public int size;

    @Param({ "vectra", "custom", "swiss", "linear", "hashed", "hashedHalf", "packed", "fastutil", "jdk" })
    public String layout;

    @Param({ "string", "pos" }) public String keys;

    private Object[] pool;
    private Object[] lookups;
    private ObjIntTable<Object> map;
    private ObjIntTable<Object> churnMap;
    private int head;
    private int at;

    private static Object copy(Object key) {
        return key instanceof Pos(int x, int y, int z) ? new Pos(x, y, z) : new String(((String) key).toCharArray());
    }

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(seed);
        int[] ints = LayoutKeys.randomInts(random, size * 2);
        pool = new Object[ints.length];
        for (int i = 0; i < ints.length; i++) {
            pool[i] = keys.equals("string")
                    ? "minecraft:block_" + Integer.toHexString(ints[i])
                    : new Pos(ints[i] >> 20, ints[i] & 0xFF, ints[i] >> 8 & 0xFFF);
        }
        map = fill(size);
        churnMap = fill(size);
        lookups = new Object[Queries.length(size)];
        for (int i = 0; i < lookups.length; i++) {
            // Fresh instances so equals runs instead of the identity shortcut
            lookups[i] = copy(pool[Queries.lookup(random, size, pool.length, hitRate)]);
        }
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int get() {
        Object[] keys = lookups;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            sum += map.get(keys[at++ & (keys.length - 1)]);
        }
        this.at = at;
        return sum;
    }

    @Benchmark
    public ObjIntTable<Object> fill() {
        return fill(size);
    }

    private ObjIntTable<Object> fill(int count) {
        ObjIntTable<Object> table = layout.equals("custom")
                ? Baselines.customTable(keys.equals("pos") ? POS : STRING)
                : Baselines.objTable(layout);
        for (int i = 0; i < count; i++) {
            table.put(pool[i], i);
        }
        return table;
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int churn() {
        Object[] pool = this.pool;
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

    record Pos(int x, int y, int z) { }

}
