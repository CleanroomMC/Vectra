/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.Pools;
import com.cleanroommc.vectra.Queries;
import com.cleanroommc.vectra.map.ints.Int2LongHashMap;
import com.cleanroommc.vectra.map.ints.Int2ObjHashMap;
import com.cleanroommc.vectra.map.longs.Long2LongHashMap;
import com.cleanroommc.vectra.map.objs.Obj2LongHashMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjHashMap;
import com.cleanroommc.vectra.map.refs.Ref2LongHashMap;
import com.cleanroommc.vectra.map.refs.Ref2ObjHashMap;

import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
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

import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntSupplier;

/**
 * Hash map pairs that {@link LongMapBenchmark}, {@link RefMapBenchmark} and the layout benchmarks leave out, against
 * fastutil and the JDK. Object keys are {@code String}s for {@code obj} and plain objects for {@code ref}, and the
 * {@code long} handed to the table indexes them.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class HashMapBenchmark {

    static final int QUERIES = 1 << 16;

    private static final Integer ONE = 1;

    @Param("80") public int hitRate;

    @Param("42") public long seed;

    @Param({ "16", "4096", "65536", "1048576" }) public int size;

    @Param({ "vectra", "fastutil", "jdk" }) public String impl;

    @Param({ "int2long", "int2obj", "long2long", "obj2long", "obj2obj", "ref2long", "ref2obj" }) public String pair;

    private long[] pool;
    private Object[] objs;
    private long[] hits;
    private long[] lookups;
    private Table map;
    private Table churnMap;
    private int head;
    private int at;

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(seed);
        int n = size + Math.max(1024, size);
        if (pair.startsWith("int2")) {
            pool = Arrays.stream(Pools.ints(random, n)).asLongStream().toArray();
        } else if (pair.startsWith("long2")) {
            pool = Pools.longs(random, n);
        } else {
            pool = new long[n];
            String[] names = Pools.names(Pools.longs(random, n));
            objs = new Object[n];
            for (int i = 0; i < n; i++) {
                pool[i] = i;
                objs[i] = pair.startsWith("obj2") ? names[i] : new Object();
            }
        }
        map = fill(size);
        churnMap = fill(size);
        hits = new long[Queries.length(size)];
        lookups = new long[hits.length];
        for (int i = 0; i < hits.length; i++) {
            hits[i] = pool[random.nextInt(size)];
            lookups[i] = pool[Queries.lookup(random, size, pool.length, hitRate)];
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
        long[] keys = lookups;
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
        long[] keys = hits;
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
            table.put(pool[i], i);
        }
        return table;
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public void churn() {
        long[] pool = this.pool;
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
        Object[] o = objs;
        return switch (pair + "/" + impl) {
            case "int2long/vectra" -> {
                var m = new Int2LongHashMap();
                yield new Table(m::size, k -> (int) m.get((int) k), (k, v) -> m.put((int) k, v), k -> m.remove((int) k),
                        (k, d) -> (int) m.addAndGet((int) k, d));
            }
            case "int2long/fastutil" -> {
                var m = new Int2LongOpenHashMap();
                yield new Table(m::size, k -> (int) m.get((int) k), (k, v) -> m.put((int) k, v), k -> m.remove((int) k),
                        (k, d) -> (int) (m.addTo((int) k, d) + d));
            }
            case "int2long/jdk" -> {
                var m = new HashMap<Integer, Long>();
                yield new Table(m::size, k -> (int) (long) m.getOrDefault((int) k, 0L), (k, v) -> m.put((int) k,
                                (long) v),
                        k -> m.remove((int) k), (k, d) -> (int) (long) m.merge((int) k, (long) d, Long::sum));
            }
            case "long2long/vectra" -> {
                var m = new Long2LongHashMap();
                yield new Table(m::size, k -> (int) m.get(k), m::put, m::remove, (k, d) -> (int) m.addAndGet(k, d));
            }
            case "long2long/fastutil" -> {
                var m = new Long2LongOpenHashMap();
                yield new Table(m::size, k -> (int) m.get(k), m::put, m::remove, (k, d) -> (int) (m.addTo(k, d) + d));
            }
            case "long2long/jdk" -> {
                var m = new HashMap<Long, Long>();
                yield new Table(m::size, k -> (int) (long) m.getOrDefault(k, 0L), (k, v) -> m.put(k, (long) v),
                        m::remove, (k, d) -> (int) (long) m.merge(k, (long) d, Long::sum));
            }
            case "obj2long/vectra" -> {
                var m = new Obj2LongHashMap<Object>();
                yield new Table(m::size, k -> (int) m.get(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> (int) m.addAndGet(o[(int) k], d));
            }
            case "obj2long/fastutil" -> {
                var m = new Object2LongOpenHashMap<Object>();
                yield new Table(m::size, k -> (int) m.getLong(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.removeLong(o[(int) k]), (k, d) -> (int) (m.addTo(o[(int) k], d) + d));
            }
            case "obj2long/jdk" -> {
                var m = new HashMap<Object, Long>();
                yield new Table(m::size, k -> (int) (long) m.getOrDefault(o[(int) k], 0L), (k, v) -> m.put(o[(int) k],
                                (long) v),
                        k -> m.remove(o[(int) k]), (k, d) -> (int) (long) m.merge(o[(int) k], (long) d, Long::sum));
            }
            case "ref2long/vectra" -> {
                var m = new Ref2LongHashMap<Object>();
                yield new Table(m::size, k -> (int) m.get(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> (int) m.addAndGet(o[(int) k], d));
            }
            case "ref2long/fastutil" -> {
                var m = new Reference2LongOpenHashMap<Object>();
                yield new Table(m::size, k -> (int) m.getLong(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.removeLong(o[(int) k]), (k, d) -> (int) (m.addTo(o[(int) k], d) + d));
            }
            case "ref2long/jdk" -> {
                var m = new IdentityHashMap<Object, Long>();
                yield new Table(m::size, k -> (int) (long) m.getOrDefault(o[(int) k], 0L), (k, v) -> m.put(o[(int) k],
                                (long) v),
                        k -> m.remove(o[(int) k]), (k, d) -> (int) (long) m.merge(o[(int) k], (long) d, Long::sum));
            }

            // Object values share one boxed value, so puts and lookups measure the table and not value allocation.
            // addAndGet boxes each result in every implementation
            case "int2obj/vectra" -> {
                var m = new Int2ObjHashMap<Integer>();
                yield new Table(m::size, k -> m.get((int) k) == null ? 0 : 1, (k, _) -> m.put((int) k, ONE),
                        k -> m.remove((int) k), (k, d) -> m.merge((int) k, d, Integer::sum));
            }
            case "int2obj/fastutil" -> {
                var m = new Int2ObjectOpenHashMap<Integer>();
                yield new Table(m::size, k -> m.get((int) k) == null ? 0 : 1, (k, _) -> m.put((int) k, ONE),
                        k -> m.remove((int) k), (k, d) -> m.merge((int) k, Integer.valueOf(d), Integer::sum));
            }
            case "int2obj/jdk" -> {
                var m = new HashMap<Integer, Integer>();
                yield new Table(m::size, k -> m.get((int) k) == null ? 0 : 1, (k, _) -> m.put((int) k, ONE),
                        k -> m.remove((int) k), (k, d) -> m.merge((int) k, d, Integer::sum));
            }
            case "obj2obj/vectra" -> {
                var m = new Obj2ObjHashMap<Object, Integer>();
                yield objTable(m::size, m::get, m::put, m::remove, m::merge);
            }
            case "obj2obj/fastutil" -> {
                var m = new Object2ObjectOpenHashMap<Object, Integer>();
                yield objTable(m::size, m::get, m::put, m::remove, m::merge);
            }
            case "obj2obj/jdk" -> {
                var m = new HashMap<Object, Integer>();
                yield objTable(m::size, m::get, m::put, m::remove, m::merge);
            }
            case "ref2obj/vectra" -> {
                var m = new Ref2ObjHashMap<Object, Integer>();
                yield objTable(m::size, m::get, m::put, m::remove, m::merge);
            }
            case "ref2obj/fastutil" -> {
                var m = new Reference2ObjectOpenHashMap<Object, Integer>();
                yield objTable(m::size, m::get, m::put, m::remove, m::merge);
            }
            case "ref2obj/jdk" -> {
                var m = new IdentityHashMap<Object, Integer>();
                yield objTable(m::size, m::get, m::put, m::remove, m::merge);
            }
            default -> throw new IllegalArgumentException(pair + "/" + impl);
        };
    }

    private Table objTable(IntSupplier size, Function<Object, Integer> get, BiFunction<Object, Integer, Integer> put,
            Function<Object, Integer> remove, Merge merge) {
        Object[] o = objs;
        return new Table(size, k -> get.apply(o[(int) k]) == null ? 0 : 1, (k, _) -> put.apply(o[(int) k], ONE),
                k -> remove.apply(o[(int) k]), (k, d) -> merge.merge(o[(int) k], d, Integer::sum));
    }

    interface Merge {

        Integer merge(Object key, Integer value, BiFunction<? super Integer, ? super Integer, ? extends Integer> f);

    }

}
