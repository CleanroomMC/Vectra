/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.Pools;
import com.cleanroommc.vectra.Queries;
import com.cleanroommc.vectra.weak.objs.WeakObj2IntHashMap;
import com.cleanroommc.vectra.weak.objs.WeakObj2LongHashMap;
import com.cleanroommc.vectra.weak.objs.WeakObj2ObjHashMap;
import com.cleanroommc.vectra.weak.objs.WeakObjHashSet;
import com.cleanroommc.vectra.weak.refs.WeakRef2IntHashMap;
import com.cleanroommc.vectra.weak.refs.WeakRef2LongHashMap;
import com.cleanroommc.vectra.weak.refs.WeakRef2ObjHashMap;
import com.cleanroommc.vectra.weak.refs.WeakRefHashSet;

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
import org.openjdk.jmh.annotations.TearDown;
import org.openjdk.jmh.annotations.Warmup;

import java.util.Collections;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Weak-keyed maps and sets against {@link WeakHashMap}, the only weak map in the JDK or fastutil. The benchmark holds
 * every key strongly, so nothing is collected. {@code obj} keys are {@code String}s and {@code ref} keys plain objects,
 * whose {@code equals} is identity, so {@link WeakHashMap} does the same job for both. Sets answer {@code get} with {@code contains} and have no {@code addAndGet}.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class WeakMapBenchmark {

    static final int QUERIES = 1 << 16;

    private static final Integer ONE = 1;

    @Param("80") public int hitRate;

    @Param("42") public long seed;

    @Param({ "16", "4096", "65536", "1048576" }) public int size;

    @Param({ "vectra", "jdk" }) public String impl;

    @Param({ "obj2int", "obj2long", "obj2obj", "ref2int", "ref2long", "ref2obj" }) public String pair;

    private Object[] objs;
    private int[] hits;
    private int[] lookups;
    private Table map;
    private Table churnMap;
    private int head;
    private int at;

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(seed);
        String[] names = Pools.names(Pools.longs(random, size + Math.max(1024, size)));
        objs = new Object[size + Math.max(1024, size)];
        for (int i = 0; i < objs.length; i++) {
            objs[i] = pair.startsWith("obj") ? names[i] : new Object();
        }
        map = fill(size);
        churnMap = fill(size);
        hits = new int[Queries.length(size)];
        lookups = new int[hits.length];
        for (int i = 0; i < hits.length; i++) {
            hits[i] = random.nextInt(size);
            lookups[i] = Queries.lookup(random, size, objs.length, hitRate);
        }
    }

    @TearDown(Level.Iteration)
    public void check() {
        if (map.size() != size || churnMap.size() != size) {
            throw new IllegalStateException("Expected " + size + " entries: " + map.size() + ", " + churnMap.size());
        }
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int get() {
        int[] keys = lookups;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            sum += map.get(keys[at++ & (keys.length - 1)]);
        }
        this.at = at;
        return sum;
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int addAndGet() {
        int[] keys = hits;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            sum += map.addAndGet(keys[at++ & (keys.length - 1)], 1);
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
            table.put(i, i);
        }
        return table;
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public void churn() {
        int n = size * 2;
        int h = head;
        for (int i = 0; i < QUERIES; i++) {
            churnMap.remove(h);
            churnMap.put((h + size) % n, i);
            h = h + 1 == n ? 0 : h + 1;
        }
        head = h;
    }

    private Table table() {
        Object[] o = objs;
        return switch (pair + "/" + impl) {
            case "obj2int/vectra" -> {
                var m = new WeakObj2IntHashMap<Object>();
                yield new Table(m::size, k -> m.get(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> m.addAndGet(o[(int) k], d));
            }
            case "ref2int/vectra" -> {
                var m = new WeakRef2IntHashMap<Object>();
                yield new Table(m::size, k -> m.get(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> m.addAndGet(o[(int) k], d));
            }
            case "obj2long/vectra" -> {
                var m = new WeakObj2LongHashMap<Object>();
                yield new Table(m::size, k -> (int) m.get(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> (int) m.addAndGet(o[(int) k], d));
            }
            case "ref2long/vectra" -> {
                var m = new WeakRef2LongHashMap<Object>();
                yield new Table(m::size, k -> (int) m.get(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> (int) m.addAndGet(o[(int) k], d));
            }

            // Object values share one boxed value, so puts and lookups measure the table. addAndGet boxes each
            // result in every implementation
            case "obj2obj/vectra" -> {
                var m = new WeakObj2ObjHashMap<Object, Integer>();
                yield new Table(m::size, k -> m.get(o[(int) k]) == null ? 0 : 1, (k, _) -> m.put(o[(int) k], ONE),
                        k -> m.remove(o[(int) k]), (k, d) -> m.merge(o[(int) k], d, Integer::sum));
            }
            case "ref2obj/vectra" -> {
                var m = new WeakRef2ObjHashMap<Object, Integer>();
                yield new Table(m::size, k -> m.get(o[(int) k]) == null ? 0 : 1, (k, _) -> m.put(o[(int) k], ONE),
                        k -> m.remove(o[(int) k]), (k, d) -> m.merge(o[(int) k], d, Integer::sum));
            }
            case "objset/vectra" -> {
                var s = new WeakObjHashSet<Object>();
                yield new Table(s::size, k -> s.contains(o[(int) k]) ? 1 : 0, (k, _) -> s.add(o[(int) k]),
                        k -> s.remove(o[(int) k]), null);
            }
            case "refset/vectra" -> {
                var s = new WeakRefHashSet<Object>();
                yield new Table(s::size, k -> s.contains(o[(int) k]) ? 1 : 0, (k, _) -> s.add(o[(int) k]),
                        k -> s.remove(o[(int) k]), null);
            }
            case "obj2int/jdk", "ref2int/jdk" -> {
                var m = new WeakHashMap<Object, Integer>();
                yield new Table(m::size, k -> m.getOrDefault(o[(int) k], 0), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> m.merge(o[(int) k], d, Integer::sum));
            }
            case "obj2long/jdk", "ref2long/jdk" -> {
                var m = new WeakHashMap<Object, Long>();
                yield new Table(m::size, k -> (int) (long) m.getOrDefault(o[(int) k], 0L), (k, v) -> m.put(o[(int) k],
                                (long) v),
                        k -> m.remove(o[(int) k]), (k, d) -> (int) (long) m.merge(o[(int) k], (long) d, Long::sum));
            }
            case "obj2obj/jdk", "ref2obj/jdk" -> {
                var m = new WeakHashMap<Object, Integer>();
                yield new Table(m::size, k -> m.get(o[(int) k]) == null ? 0 : 1, (k, _) -> m.put(o[(int) k], ONE),
                        k -> m.remove(o[(int) k]), (k, d) -> m.merge(o[(int) k], d, Integer::sum));
            }
            case "objset/jdk", "refset/jdk" -> {
                Set<Object> s = Collections.newSetFromMap(new WeakHashMap<>());
                yield new Table(s::size, k -> s.contains(o[(int) k]) ? 1 : 0, (k, _) -> s.add(o[(int) k]),
                        k -> s.remove(o[(int) k]), null);
            }
            default -> throw new IllegalArgumentException(pair + "/" + impl);
        };
    }

}
