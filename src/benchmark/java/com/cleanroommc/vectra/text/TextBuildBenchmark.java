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
 * Builds each index from scratch and runs one query, so lazy structures pay their bake inside the measurement.
 * {@link SuffixGramSet} is compared with {@link GramMapIndex}, HEI's approach, and {@link PrefixArraySet}
 * with a {@link TreeSet}.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 3, time = 2)
@Measurement(iterations = 5, time = 2)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class TextBuildBenchmark {

    @Param({ "1000", "10000", "100000" }) public int size;

    @Param({ "vectra", "reference" }) public String impl;

    private String[] names;

    @Setup(Level.Trial)
    public void setup() {
        names = Names.generate(size, 42);
    }

    @Benchmark
    public Object substring(Blackhole bh) {
        if (impl.equals("reference")) {
            GramMapIndex index = new GramMapIndex(names);
            index.forEach("ore", bh::consume);
            return index;
        }
        SuffixGramSet set = new SuffixGramSet(size);
        for (String name : names) {
            set.add(name);
        }
        set.forEachContaining("ore", bh::consume);
        return set;
    }

    @Benchmark
    public Object prefix(Blackhole bh) {
        String prefix = names[0].substring(0, names[0].indexOf(':') + 1);
        if (impl.equals("reference")) {
            TreeSet<String> set = new TreeSet<>();
            for (String name : names) {
                set.add(name);
            }
            for (String match : set.subSet(prefix, prefix + Character.MAX_VALUE)) {
                bh.consume(match);
            }
            return set;
        }
        PrefixArraySet set = new PrefixArraySet(size);
        for (String name : names) {
            set.add(name);
        }
        set.forEachStartingWith(prefix, bh::consume);
        return set;
    }

}
