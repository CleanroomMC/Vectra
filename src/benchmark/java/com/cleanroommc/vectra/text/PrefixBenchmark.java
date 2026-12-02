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

import java.util.TreeSet;
import java.util.concurrent.TimeUnit;

/**
 * Prefix queries against {@link PrefixArraySet}, a {@link TreeSet} range view and a linear scan. Prefixes are a mod
 * id plus {@code extra} characters of the name, and each call hands every match to the blackhole.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class PrefixBenchmark {

    static final int QUERIES = 1 << 12;

    @Param({ "1000", "10000", "100000" }) public int size;

    @Param({ "0", "2", "6" }) public int extra;

    @Param({ "vectra", "treeset", "scan" }) public String impl;

    private String[] names;
    private String[] prefixes;
    private PrefixArraySet vectra;
    private TreeSet<String> tree;
    private int at;

    @Setup(Level.Trial)
    public void setup() {
        names = Names.generate(size, 42);
        prefixes = Names.prefixes(names, extra, QUERIES, 7);
        switch (impl) {
            case "vectra" -> {
                vectra = new PrefixArraySet(size);
                for (String name : names) {
                    vectra.add(name);
                }
                vectra.anyStartsWith("");
            }
            case "treeset" -> {
                tree = new TreeSet<>();
                for (String name : names) {
                    tree.add(name);
                }
            }
            case "scan" -> { }
            default -> throw new IllegalArgumentException(impl);
        }
    }

    @Benchmark
    public void query(Blackhole bh) {
        String prefix = prefixes[at++ & (QUERIES - 1)];
        switch (impl) {
            case "vectra" -> vectra.forEachStartingWith(prefix, bh::consume);
            case "treeset" -> {
                for (String match : tree.subSet(prefix, prefix + Character.MAX_VALUE)) {
                    bh.consume(match);
                }
            }
            default -> {
                for (String name : names) {
                    if (name.startsWith(prefix)) {
                        bh.consume(name);
                    }
                }
            }
        }
    }

}
