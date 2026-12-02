/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.Queries;
import com.cleanroommc.vectra.api.map.ints.Int2IntMap;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.map.ints.Int2IntHashMap;
import com.cleanroommc.vectra.map.objs.Obj2IntHashMap;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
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

import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.IntUnaryOperator;
import java.util.function.ToIntFunction;

/**
 * Lookups in a frozen map from {@code copyOf} against the mutable map it copies. Sizes sit just under a growth step,
 * where the mutable table is close to 3/4 full and the frozen one is under half full. At a power of two both tables
 * are half full and score the same.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class ImmutableMapBenchmark {

    static final int QUERIES = 1 << 16;

    @Param("80") public int hitRate;

    @Param({ "3000", "49000", "786000" }) public int size;

    /**
     * {@code frozen} is the Vectra immutable map and {@code mutable} the map it copies. {@code jdk} is
     * {@link Map#copyOf} and {@code fastutil} a trimmed open hash map, since fastutil has no immutable hash map.
     */
    @Param({ "mutable", "frozen", "jdk", "fastutil" }) public String impl;

    private IntUnaryOperator ints;
    private ToIntFunction<Object> strings;
    private int[] intKeys;
    private Object[] stringKeys;
    private int at;

    private static String name(int id) {
        return "minecraft:block_" + Integer.toHexString(id);
    }

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(42);
        int[] pool = random.ints().distinct().limit(size * 2L).toArray();
        Int2IntHashMap intMap = new Int2IntHashMap();
        Obj2IntHashMap<Object> stringMap = new Obj2IntHashMap<>();
        for (int i = 0; i < size; i++) {
            intMap.put(pool[i], i);
            stringMap.put(name(pool[i]), i);
        }
        switch (impl) {
            case "mutable" -> {
                ints = intMap::get;
                strings = stringMap::get;
            }
            case "frozen" -> {
                Int2IntMap i = Int2IntMap.copyOf(intMap);
                Obj2IntMap<Object> o = Obj2IntMap.copyOf(stringMap);
                ints = i::get;
                strings = o::get;
            }
            case "jdk" -> {
                Map<Integer, Integer> i = Map.copyOf(intMap.asMap());
                Map<Object, Integer> o = Map.copyOf(stringMap.asMap());
                ints = k -> i.getOrDefault(k, 0);
                strings = k -> o.getOrDefault(k, 0);
            }
            case "fastutil" -> {
                Int2IntOpenHashMap i = new Int2IntOpenHashMap(intMap.asMap());
                Object2IntOpenHashMap<Object> o = new Object2IntOpenHashMap<>(stringMap.asMap());
                i.trim();
                o.trim();
                ints = i::get;
                strings = o::getInt;
            }
            default -> throw new IllegalArgumentException(impl);
        }
        int queries = Queries.length(size);
        intKeys = new int[queries];
        stringKeys = new Object[queries];
        for (int i = 0; i < queries; i++) {
            intKeys[i] = pool[Queries.lookup(random, size, pool.length, hitRate)];
            // Fresh instances, so equals runs instead of the identity shortcut
            stringKeys[i] = name(intKeys[i]);
        }
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int intGet() {
        IntUnaryOperator map = ints;
        int mask = intKeys.length - 1;
        int at = this.at;
        int sum = 0;
        for (int i = 0; i < QUERIES; i++) {
            sum += map.applyAsInt(intKeys[at++ & mask]);
        }
        this.at = at;
        return sum;
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int stringGet() {
        ToIntFunction<Object> map = strings;
        int mask = stringKeys.length - 1;
        int at = this.at;
        int sum = 0;
        for (int i = 0; i < QUERIES; i++) {
            sum += map.applyAsInt(stringKeys[at++ & mask]);
        }
        this.at = at;
        return sum;
    }

}
