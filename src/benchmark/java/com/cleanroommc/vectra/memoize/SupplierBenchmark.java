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

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class SupplierBenchmark {

    static final int QUERIES = 1 << 16;

    @Param({ "vectra", "holder" }) public String impl;

    private Supplier<Object> supplier;
    private Supplier<Object> expiring;

    @Setup(Level.Trial)
    public void setup() {
        Supplier<Object> source = Object::new;
        Duration lifetime = Duration.ofHours(1);
        if (impl.equals("vectra")) {
            supplier = Memoize.supplier(source);
            expiring = Memoize.supplier(source, lifetime);
        } else {
            supplier = new Holder(source, 0);
            expiring = new Holder(source, lifetime.toNanos());
        }
        supplier.get();
        expiring.get();
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public long supplier() {
        long sum = 0;
        for (int i = 0; i < QUERIES; i++) {
            sum += System.identityHashCode(supplier.get());
        }
        return sum;
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public long expiringSupplier() {
        long sum = 0;
        for (int i = 0; i < QUERIES; i++) {
            sum += System.identityHashCode(expiring.get());
        }
        return sum;
    }

    private static final class Holder implements Supplier<Object> {

        private final Supplier<Object> source;
        private final long lifetime;

        private volatile Entry entry;

        private Holder(Supplier<Object> source, long lifetime) {
            this.source = source;
            this.lifetime = lifetime;
        }

        @Override
        public Object get() {
            Entry current = entry;
            if (current == null || lifetime != 0 && System.nanoTime() - current.time >= lifetime) {
                synchronized (this) {
                    current = entry;
                    if (current == null || lifetime != 0 && System.nanoTime() - current.time >= lifetime) {
                        entry = current = new Entry(source.get(), System.nanoTime());
                    }
                }
            }
            return current.value;
        }

        private record Entry(Object value, long time) { }

    }

}
