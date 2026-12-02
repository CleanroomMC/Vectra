/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.layouts;

import com.cleanroommc.vectra.Queries;
import com.cleanroommc.vectra.map.refs.Ref2IntHashMap;
import com.cleanroommc.vectra.map.refs.Ref2LongHashMap;
import com.cleanroommc.vectra.map.refs.Ref2ObjHashMap;
import com.cleanroommc.vectra.set.refs.RefHashSet;

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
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

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;

/**
 * Identity lookups where every implementation sees the same identity hashes. Small sizes spread queries over many
 * maps so one lucky or unlucky cluster layout does not decide the result.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(value = 2, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class RefProbeBenchmark {

    static final int QUERIES = 1 << 16;

    @Param({ "16", "1048576" }) public int size;

    @Param("80") public int hitRate;

    @Param({ "vectra", "fastutil", "jdk" }) public String impl;

    @Param({ "obj", "long", "longAdd", "int", "set" }) public String pair;

    private int[] maps;
    private Object[] lookups;
    private Probe[] probes;
    private int at;

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(42);
        int count = size <= 16 ? 64 : 1;
        int poolSize = size + Math.max(1024, size);
        probes = new Probe[count];
        Object[][] pools = new Object[count][];
        for (int m = 0; m < count; m++) {
            Object[] pool = new Object[poolSize];
            for (int i = 0; i < pool.length; i++) {
                pool[i] = new Object();
            }
            pools[m] = pool;
            probes[m] = probe(pool);
        }
        lookups = new Object[Queries.length(size * count)];
        maps = new int[lookups.length];
        for (int i = 0; i < lookups.length; i++) {
            int m = random.nextInt(count);
            maps[i] = m;
            lookups[i] = pools[m][Queries.lookup(random, size, poolSize, hitRate)];
        }
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int get() {
        Object[] keys = lookups;
        int[] maps = this.maps;
        Probe[] probes = this.probes;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            int q = at++ & (keys.length - 1);
            sum += probes[maps[q]].get(keys[q]) == null ? 0 : 1;
        }
        this.at = at;
        return sum;
    }

    private Probe probe(Object[] pool) {
        return switch (pair + "/" + impl) {
            case "obj/vectra" -> fill(new Ref2ObjHashMap<Object, Integer>(), pool, Ref2ObjHashMap::put)::get;
            case "obj/fastutil" ->
                    fill(new Reference2ObjectOpenHashMap<Object, Integer>(), pool,
                            Reference2ObjectOpenHashMap::put)::get;
            case "obj/jdk" -> fill(new IdentityHashMap<Object, Integer>(), pool, IdentityHashMap::put)::get;
            case "long/vectra" -> {
                var m = fill(new Ref2LongHashMap<>(), pool, (t, k, v) -> t.put(k, v));
                yield k -> m.get(k) == 0 ? null : k;
            }
            case "long/fastutil" -> {
                var m = fill(new Reference2LongOpenHashMap<>(), pool, (t, k, v) -> t.put(k, v));
                yield k -> m.getLong(k) == 0 ? null : k;
            }
            case "long/jdk" -> fill(new IdentityHashMap<Object, Long>(), pool, (t, k, v) -> t.put(k, (long) v))::get;
            case "longAdd/vectra" -> {
                var m = fill(new Ref2LongHashMap<>(), pool, (t, k, v) -> t.put(k, v));
                yield k -> m.addAndGet(k, 1) == 0 ? null : k;
            }
            case "longAdd/fastutil" -> {
                var m = fill(new Reference2LongOpenHashMap<>(), pool, (t, k, v) -> t.put(k, v));
                yield k -> m.addTo(k, 1) == -1 ? null : k;
            }
            case "longAdd/jdk" -> {
                var m = fill(new IdentityHashMap<Object, Long>(), pool, (t, k, v) -> t.put(k, (long) v));
                yield k -> m.merge(k, 1L, Long::sum);
            }
            case "int/vectra" -> {
                var m = fill(new Ref2IntHashMap<>(), pool, Ref2IntHashMap::put);
                yield k -> m.get(k) == 0 ? null : k;
            }
            case "int/fastutil" -> {
                var m = fill(new Reference2IntOpenHashMap<>(), pool, Reference2IntOpenHashMap::put);
                yield k -> m.getInt(k) == 0 ? null : k;
            }
            case "int/jdk" -> fill(new IdentityHashMap<Object, Integer>(), pool, IdentityHashMap::put)::get;
            case "set/vectra" -> {
                var m = fill(new RefHashSet<>(), pool, (t, k, _) -> t.add(k));
                yield k -> m.contains(k) ? k : null;
            }
            case "set/fastutil" -> {
                var m = fill(new ReferenceOpenHashSet<>(), pool, (t, k, _) -> t.add(k));
                yield k -> m.contains(k) ? k : null;
            }
            case "set/jdk" -> {
                var m = fill(Collections.newSetFromMap(new IdentityHashMap<>()), pool, (t, k, _) -> t.add(k));
                yield k -> m.contains(k) ? k : null;
            }
            default -> throw new IllegalArgumentException(pair + "/" + impl);
        };
    }

    private <T> T fill(T table, Object[] pool, Store<T> store) {
        for (int i = 0; i < size; i++) {
            store.put(table, pool[i], i + 1);
        }
        return table;
    }

    interface Store<T> {

        void put(T table, Object key, int value);

    }

    interface Probe {

        Object get(Object key);

    }

}
