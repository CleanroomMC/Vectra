/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.Queries;
import com.cleanroommc.vectra.map.objs.Obj2IntHashMap;
import com.cleanroommc.vectra.map.refs.Ref2IntHashMap;

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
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

import java.util.IdentityHashMap;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;

/**
 * Identity-keyed maps, shaped like block state to id lookups. Keys are distinct objects with the default
 * {@code hashCode}, so the equals-based map hashes the same way and only its compare differs.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class RefMapBenchmark {

    static final int QUERIES = 1 << 16;

    @Param("80") public int hitRate;

    @Param("42") public long seed;

    @Param({ "16", "4096", "65536", "1048576" }) public int size;

    @Param({ "vectra", "fastutil", "jdk", "equals" }) public String impl;

    private Object[] pool;
    private Object[] lookups;
    private Table map;
    private Table churnMap;
    private int head;
    private int at;

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(seed);
        pool = new Object[size + Math.max(1024, size)];
        for (int i = 0; i < pool.length; i++) {
            pool[i] = new Object();
        }
        map = fill(size);
        churnMap = fill(size);
        lookups = new Object[Queries.length(size)];
        for (int i = 0; i < lookups.length; i++) {
            lookups[i] = pool[Queries.lookup(random, size, pool.length, hitRate)];
        }
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int get() {
        Object[] keys = lookups;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            sum += map.get(keys[at++ & (keys.length - 1)]);
        }
        this.at = at;
        return sum;
    }

    @Benchmark
    public Table fill() {
        return fill(size);
    }

    private Table fill(int count) {
        Table table = table();
        for (int i = 0; i < count; i++) {
            table.put(pool[i], i);
        }
        return table;
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public void churn() {
        Object[] pool = this.pool;
        int n = size * 2;
        int h = head;
        for (int i = 0; i < QUERIES; i++) {
            churnMap.remove(pool[h]);
            churnMap.put(pool[(h + size) % n], i);
            h = h + 1 == n ? 0 : h + 1;
        }
        head = h;
    }

    private Table table() {
        return switch (impl) {
            case "vectra" -> {
                var m = new Ref2IntHashMap<>();
                yield new Table(m::get, m::put, m::remove);
            }
            case "fastutil" -> {
                var m = new Reference2IntOpenHashMap<>();
                yield new Table(m::getInt, m::put, m::removeInt);
            }
            case "jdk" -> {
                var m = new IdentityHashMap<Object, Integer>();
                yield new Table(k -> m.getOrDefault(k, 0), m::put, m::remove);
            }
            case "equals" -> {
                var m = new Obj2IntHashMap<>();
                yield new Table(m::get, m::put, m::remove);
            }
            default -> throw new IllegalArgumentException(impl);
        };
    }

    record Table(ToIntFunction<Object> lookup, ObjIntConsumer<Object> store, Consumer<Object> delete) {

        int get(Object key) {
            return lookup.applyAsInt(key);
        }

        void put(Object key, int value) {
            store.accept(key, value);
        }

        void remove(Object key) {
            delete.accept(key);
        }

    }

}
