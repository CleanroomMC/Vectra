/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.memoize;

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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class MemoizeBenchmark {

    static final int QUERIES = 1 << 16;

    @Param({ "vectra", "jdk" }) public String impl;

    @Param({ "256", "65536" }) public int keys;

    private IntUnaryOperator ints;
    private Function<String, Integer> objs;
    private int[] intQueries;
    private String[] objQueries;

    @Setup(Level.Trial)
    public void setup() {
        IntUnaryOperator square = x -> x * x;
        Function<String, Integer> length = String::length;
        if (impl.equals("vectra")) {
            ints = Memoize.intUnaryOperator(square);
            objs = Memoize.function(length);
        } else {
            ConcurrentHashMap<Integer, Integer> intCache = new ConcurrentHashMap<>();
            ints = key -> intCache.computeIfAbsent(key, square::applyAsInt);
            ConcurrentHashMap<String, Integer> objCache = new ConcurrentHashMap<>();
            objs = key -> objCache.computeIfAbsent(key, length);
        }
        SplittableRandom random = new SplittableRandom(42);
        String[] names = new String[keys];
        for (int i = 0; i < keys; i++) {
            names[i] = "key" + i;
            ints.applyAsInt(i);
            objs.apply(names[i]);
        }
        intQueries = new int[QUERIES];
        objQueries = new String[QUERIES];
        for (int i = 0; i < QUERIES; i++) {
            intQueries[i] = random.nextInt(keys);
            objQueries[i] = names[random.nextInt(keys)];
        }
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public long intFunction() {
        long sum = 0;
        for (int key : intQueries) {
            sum += ints.applyAsInt(key);
        }
        return sum;
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public long objFunction() {
        long sum = 0;
        for (String key : objQueries) {
            sum += objs.apply(key);
        }
        return sum;
    }

}
