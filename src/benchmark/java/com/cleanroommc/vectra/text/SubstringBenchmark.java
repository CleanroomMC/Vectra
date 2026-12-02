/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.text;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

import java.util.concurrent.TimeUnit;

/**
 * Substring queries against {@link SuffixGramSet}, {@link GramMapIndex} for HEI's approach, and a linear scan. Each
 * call hands every match to the blackhole, so the cost covers finding and walking the results.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class SubstringBenchmark {

    static final int QUERIES = 1 << 12;

    @Param({ "1000", "10000", "100000" }) public int size;

    @Param({ "1", "3", "6" }) public int length;

    @Param({ "vectra", "hei", "scan" }) public String impl;

    private String[] names;
    private String[] parts;
    private SuffixGramSet vectra;
    private GramMapIndex hei;
    private int at;

    @Setup(Level.Trial)
    public void setup() {
        names = Names.generate(size, 42);
        parts = Names.parts(names, length, QUERIES, 7);
        switch (impl) {
            case "vectra" -> {
                vectra = new SuffixGramSet(size);
                for (String name : names) {
                    vectra.add(name);
                }
                vectra.anyContains("");
            }
            case "hei" -> hei = new GramMapIndex(names);
            case "scan" -> { }
            default -> throw new IllegalArgumentException(impl);
        }
    }

    @Benchmark
    public void query(Blackhole bh) {
        String part = parts[at++ & (QUERIES - 1)];
        switch (impl) {
            case "vectra" -> vectra.forEachContaining(part, bh::consume);
            case "hei" -> hei.forEach(part, bh::consume);
            default -> {
                for (String name : names) {
                    if (name.contains(part)) {
                        bh.consume(name);
                    }
                }
            }
        }
    }

}
