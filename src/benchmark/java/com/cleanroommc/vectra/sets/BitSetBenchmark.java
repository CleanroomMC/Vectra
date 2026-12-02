/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.sets;

import com.cleanroommc.vectra.set.ints.IntBitSet;
import com.cleanroommc.vectra.set.ints.IntHashSet;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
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

import java.util.BitSet;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;

/**
 * {@link IntBitSet} against {@link BitSet} and the hash sets, over dense ids such as block state or entity ids. Half
 * the universe is set. Each trial uses one implementation, so the adapter stays monomorphic.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class BitSetBenchmark {

    static final int OPS = 1 << 16;

    @Param({ "4096", "1048576" }) public int universe;

    @Param({ "vectra", "jdk", "hash", "fastutil" }) public String impl;

    private int[] queries;
    private Bits bits;
    private int at;

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(42);
        bits = bits();
        for (int i = 0; i < universe; i++) {
            if (random.nextBoolean()) {
                bits.add(i);
            }
        }
        queries = random.ints(OPS, 0, universe).toArray();
    }

    @Benchmark
    @OperationsPerInvocation(OPS)
    public int contains() {
        Bits bits = this.bits;
        int[] queries = this.queries;
        int hits = 0;
        int at = this.at;
        for (int i = 0; i < OPS; i++) {
            if (bits.contains(queries[at++ & (OPS - 1)])) {
                hits++;
            }
        }
        this.at = at;
        return hits;
    }

    /**
     * Flips one id per call, so the set keeps its density.
     */
    @Benchmark
    @OperationsPerInvocation(OPS)
    public void toggle() {
        Bits bits = this.bits;
        int[] queries = this.queries;
        int at = this.at;
        for (int i = 0; i < OPS; i++) {
            int v = queries[at++ & (OPS - 1)];
            if (bits.contains(v)) {
                bits.remove(v);
            } else {
                bits.add(v);
            }
        }
        this.at = at;
    }

    @Benchmark
    public long iterate() {
        return bits.sum();
    }

    private Bits bits() {
        return switch (impl) {
            case "vectra", "vectraNext" -> {
                var s = new IntBitSet();
                yield new Bits() {

                    @Override
                    public boolean contains(int value) {
                        return s.contains(value);
                    }

                    @Override
                    public void add(int value) {
                        s.add(value);
                    }

                    @Override
                    public void remove(int value) {
                        s.removeValue(value);
                    }

                    @Override
                    public long sum() {
                        if (impl.equals("vectraNext")) {
                            long sum = 0;
                            for (int i = s.nextSetBit(0); i >= 0; i = s.nextSetBit(i + 1)) {
                                sum += i;
                            }
                            return sum;
                        }
                        long[] sum = { 0 };
                        s.forEach(v -> sum[0] += v);
                        return sum[0];
                    }

                };
            }
            case "jdk" -> {
                var s = new BitSet();
                yield new Bits() {

                    @Override
                    public boolean contains(int value) {
                        return s.get(value);
                    }

                    @Override
                    public void add(int value) {
                        s.set(value);
                    }

                    @Override
                    public void remove(int value) {
                        s.clear(value);
                    }

                    @Override
                    public long sum() {
                        long sum = 0;
                        for (int i = s.nextSetBit(0); i >= 0; i = s.nextSetBit(i + 1)) {
                            sum += i;
                        }
                        return sum;
                    }

                };
            }
            case "hash" -> {
                var s = new IntHashSet();
                yield new Bits() {

                    @Override
                    public boolean contains(int value) {
                        return s.contains(value);
                    }

                    @Override
                    public void add(int value) {
                        s.add(value);
                    }

                    @Override
                    public void remove(int value) {
                        s.removeValue(value);
                    }

                    @Override
                    public long sum() {
                        long[] sum = { 0 };
                        s.forEach(v -> sum[0] += v);
                        return sum[0];
                    }

                };
            }
            case "fastutil" -> {
                var s = new IntOpenHashSet();
                yield new Bits() {

                    @Override
                    public boolean contains(int value) {
                        return s.contains(value);
                    }

                    @Override
                    public void add(int value) {
                        s.add(value);
                    }

                    @Override
                    public void remove(int value) {
                        s.remove(value);
                    }

                    @Override
                    public long sum() {
                        long[] sum = { 0 };
                        s.forEach(v -> sum[0] += v);
                        return sum[0];
                    }

                };
            }
            default -> throw new IllegalArgumentException(impl);
        };
    }

    private interface Bits {

        boolean contains(int value);

        void add(int value);

        void remove(int value);

        long sum();

    }

}
