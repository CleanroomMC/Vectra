/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.sets;

import com.cleanroommc.vectra.set.ints.IntBitSet;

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

import java.util.BitSet;
import java.util.concurrent.TimeUnit;

/**
 * Two disjoint sets of 2,048 small ids that each held one large id for a while. The large id leaves a long array
 * behind, which scans should not walk.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(1)
public class BitSetSpikeBenchmark {

    private static final int SPIKE = (1 << 22) - 1;

    @Param({ "vectra", "jdk" }) public String impl;

    private Pair pair;

    @Setup
    public void setup() {
        pair = impl.equals("vectra") ? new VectraPair() : new JdkPair();
        for (int i = 0; i < 4096; i += 2) {
            pair.add(i);
        }
        pair.add(SPIKE);
        pair.remove(SPIKE);
        if (pair.intersects()) {
            throw new IllegalStateException("The sets must be disjoint");
        }
    }

    /**
     * Scans after the large id left.
     */
    @Benchmark
    public boolean intersects() {
        return pair.intersects();
    }

    /**
     * The large id comes and goes with no scan between.
     */
    @Benchmark
    public void oscillate() {
        pair.add(SPIKE);
        pair.remove(SPIKE);
    }

    /**
     * Every scan follows a large id that just left.
     */
    @Benchmark
    public boolean oscillateAndScan() {
        pair.add(SPIKE);
        pair.remove(SPIKE);
        return pair.intersects();
    }

    /**
     * Adds and removes {@code value} in one set and its odd or even neighbour in the other.
     */
    private interface Pair {

        void add(int value);

        void remove(int value);

        boolean intersects();

    }

    private static final class VectraPair implements Pair {

        private final IntBitSet a = new IntBitSet();
        private final IntBitSet b = new IntBitSet();

        @Override
        public void add(int value) {
            a.add(value);
            b.add(value ^ 1);
        }

        @Override
        public void remove(int value) {
            a.removeValue(value);
            b.removeValue(value ^ 1);
        }

        @Override
        public boolean intersects() {
            return a.intersects(b);
        }

    }

    private static final class JdkPair implements Pair {

        private final BitSet a = new BitSet();
        private final BitSet b = new BitSet();

        @Override
        public void add(int value) {
            a.set(value);
            b.set(value ^ 1);
        }

        @Override
        public void remove(int value) {
            a.clear(value);
            b.clear(value ^ 1);
        }

        @Override
        public boolean intersects() {
            return a.intersects(b);
        }

    }

}
