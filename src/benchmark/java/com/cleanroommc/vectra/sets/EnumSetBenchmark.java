/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.sets;

import com.cleanroommc.vectra.Universes;
import com.cleanroommc.vectra.enums.EnumBitSet;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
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

import java.util.EnumSet;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;

/**
 * {@link EnumBitSet} against {@link EnumSet} and fastutil's identity hash set, which is what fastutil offers for enum
 * elements. Each trial uses one implementation, so the adapter stays monomorphic.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class EnumSetBenchmark {

    static final int OPS = 1 << 16;

    @Param({ "facing", "wide" }) public String universe;

    @Param({ "vectra", "jdk", "fastutil" }) public String impl;

    private Enum<?>[] queries;
    private Bits bits;
    private int at;

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(42);
        Enum<?>[] constants = Universes.of(universe).getEnumConstants();
        bits = bits(Universes.of(universe));
        for (Enum<?> e : constants) {
            if (random.nextBoolean()) {
                bits.add(e);
            }
        }
        queries = new Enum<?>[OPS];
        for (int i = 0; i < OPS; i++) {
            queries[i] = constants[random.nextInt(constants.length)];
        }
    }

    @Benchmark
    @OperationsPerInvocation(OPS)
    public int contains() {
        Bits bits = this.bits;
        Enum<?>[] queries = this.queries;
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

    @Benchmark
    @OperationsPerInvocation(OPS)
    public void toggle() {
        Bits bits = this.bits;
        Enum<?>[] queries = this.queries;
        int at = this.at;
        for (int i = 0; i < OPS; i++) {
            Enum<?> e = queries[at++ & (OPS - 1)];
            if (bits.contains(e)) {
                bits.remove(e);
            } else {
                bits.add(e);
            }
        }
        this.at = at;
    }

    @Benchmark
    public int iterate() {
        return bits.sumOrdinals();
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private Bits bits(Class type) {
        return switch (impl) {
            case "vectra" -> {
                EnumBitSet s = new EnumBitSet(type);
                yield new Bits() {

                    @Override
                    public boolean contains(Enum<?> value) {
                        return s.contains(value);
                    }

                    @Override
                    public void add(Enum<?> value) {
                        s.add(value);
                    }

                    @Override
                    public void remove(Enum<?> value) {
                        s.remove(value);
                    }

                    @Override
                    public int sumOrdinals() {
                        int[] sum = { 0 };
                        s.forEach(e -> sum[0] += ((Enum<?>) e).ordinal());
                        return sum[0];
                    }

                };
            }
            case "jdk" -> {
                EnumSet s = EnumSet.noneOf(type);
                yield new Bits() {

                    @Override
                    public boolean contains(Enum<?> value) {
                        return s.contains(value);
                    }

                    @Override
                    public void add(Enum<?> value) {
                        s.add(value);
                    }

                    @Override
                    public void remove(Enum<?> value) {
                        s.remove(value);
                    }

                    @Override
                    public int sumOrdinals() {
                        int[] sum = { 0 };
                        s.forEach(e -> sum[0] += ((Enum<?>) e).ordinal());
                        return sum[0];
                    }

                };
            }
            case "fastutil" -> {
                var s = new ReferenceOpenHashSet<Enum<?>>();
                yield new Bits() {

                    @Override
                    public boolean contains(Enum<?> value) {
                        return s.contains(value);
                    }

                    @Override
                    public void add(Enum<?> value) {
                        s.add(value);
                    }

                    @Override
                    public void remove(Enum<?> value) {
                        s.remove(value);
                    }

                    @Override
                    public int sumOrdinals() {
                        int[] sum = { 0 };
                        s.forEach(e -> sum[0] += e.ordinal());
                        return sum[0];
                    }

                };
            }
            default -> throw new IllegalArgumentException(impl);
        };
    }

    private interface Bits {

        boolean contains(Enum<?> value);

        void add(Enum<?> value);

        void remove(Enum<?> value);

        int sumOrdinals();

    }

}
