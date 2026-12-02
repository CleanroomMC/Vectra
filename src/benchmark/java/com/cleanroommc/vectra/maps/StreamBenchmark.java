/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.Pools;
import com.cleanroommc.vectra.map.longs.Long2ObjHashMap;
import com.cleanroommc.vectra.set.ints.IntHashSet;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import java.util.HashMap;
import java.util.HashSet;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;

/**
 * Each call traverses the whole table through a stream.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class StreamBenchmark {

    @Param({ "16", "4096", "65536", "1048576" }) public int size;

    @Param({ "vectra", "fastutil", "jdk" }) public String impl;

    private IntSupplier set;
    private LongSupplier keys;
    private LongSupplier values;

    @Setup
    public void setup() {
        SplittableRandom random = new SplittableRandom(42);
        int[] ints = Pools.ints(random, size);
        long[] longs = Pools.longs(random, size);
        switch (impl) {
            case "vectra" -> {
                var s = new IntHashSet();
                var m = new Long2ObjHashMap<String>();
                for (int i = 0; i < size; i++) {
                    s.add(ints[i]);
                    m.put(longs[i], (i & 1) == 0 ? "x" : "yy");
                }
                set = () -> s.intStream().sum();
                keys = () -> m.keyStream().sum();
                values = () -> m.valueStream().filter(v -> v.length() == 1).count();
            }
            case "fastutil" -> {
                var s = new IntOpenHashSet();
                var m = new Long2ObjectOpenHashMap<String>();
                for (int i = 0; i < size; i++) {
                    s.add(ints[i]);
                    m.put(longs[i], (i & 1) == 0 ? "x" : "yy");
                }
                set = () -> s.intStream().sum();
                keys = () -> m.keySet().longStream().sum();
                values = () -> m.values().stream().filter(v -> v.length() == 1).count();
            }
            case "jdk" -> {
                var s = new HashSet<Integer>();
                var m = new HashMap<Long, String>();
                for (int i = 0; i < size; i++) {
                    s.add(ints[i]);
                    m.put(longs[i], (i & 1) == 0 ? "x" : "yy");
                }
                set = () -> s.stream().mapToInt(Integer::intValue).sum();
                keys = () -> m.keySet().stream().mapToLong(Long::longValue).sum();
                values = () -> m.values().stream().filter(v -> v.length() == 1).count();
            }
            default -> throw new IllegalArgumentException(impl);
        }
    }

    @Benchmark
    public int setStream() {
        return set.getAsInt();
    }

    @Benchmark
    public long keyStream() {
        return keys.getAsLong();
    }

    @Benchmark
    public long valueStream() {
        return values.getAsLong();
    }

}
