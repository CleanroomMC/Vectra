/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.Pools;
import com.cleanroommc.vectra.Queries;
import com.cleanroommc.vectra.api.bimap.objs.Obj2IntBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2LongBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2ObjBiMap;
import com.cleanroommc.vectra.bimap.ints.Int2ObjHashBiMap;
import com.cleanroommc.vectra.bimap.longs.Long2ObjHashBiMap;
import com.cleanroommc.vectra.bimap.objs.Obj2ObjHashBiMap;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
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

import java.util.HashMap;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.IntConsumer;
import java.util.function.IntUnaryOperator;

/**
 * Bimaps from ids to names against two hand-synced maps from fastutil and the JDK, shaped like a registry. Ids are
 * {@code int}, {@code long} or distinct objects such as registry entries. Ids and names are addressed by index into
 * pools. Each trial uses one implementation, so the adapter stays monomorphic.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class BiMapBenchmark {

    static final int QUERIES = 1 << 16;

    @Param({ "256", "4096", "65536" }) public int size;

    @Param({ "int", "long", "obj" }) public String key;

    @Param({ "vectra", "fastutil", "jdk" }) public String impl;

    private int[] ints;
    private long[] longs;
    private Object[] objs;
    private String[] names;
    private int[] queries;
    private Registry registry;
    private int at;

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(42);
        ints = Pools.ints(random, size);
        longs = Pools.longs(random, size);
        objs = new Object[size];
        for (int i = 0; i < size; i++) {
            objs[i] = new Object();
        }
        names = Pools.names(Pools.longs(random, size));
        registry = fill();
        queries = random.ints(Queries.length(size), 0, size).toArray();
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int byId() {
        int[] q = queries;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            sum += registry.byId(q[at++ & (q.length - 1)]);
        }
        this.at = at;
        return sum;
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int byName() {
        int[] q = queries;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            sum += registry.byName(q[at++ & (q.length - 1)]);
        }
        this.at = at;
        return sum;
    }

    @Benchmark
    public Registry fill() {
        Registry registry = registry();
        for (int i = 0; i < size; i++) {
            registry.register(i);
        }
        return registry;
    }

    private Registry registry() {
        int[] ints = this.ints;
        long[] longs = this.longs;
        Object[] objs = this.objs;
        String[] names = this.names;
        return switch (key + "/" + impl) {
            case "int/vectra" -> {
                var m = new Int2ObjHashBiMap<String>();
                Obj2IntBiMap<String> inverse = m.inverse();
                yield new Registry(i -> m.put(ints[i], names[i]), i -> m.get(ints[i]).length(),
                        i -> inverse.get(names[i]));
            }

            // The baselines skip the duplicate value check a bimap makes, so they do less work per write
            case "int/fastutil" -> {
                var forward = new Int2ObjectOpenHashMap<String>();
                var backward = new Object2IntOpenHashMap<String>();
                yield new Registry(i -> {
                            forward.put(ints[i], names[i]);
                            backward.put(names[i], ints[i]);
                        },
                        i -> forward.get(ints[i]).length(), i -> backward.getInt(names[i]));
            }
            case "int/jdk" -> {
                var forward = new HashMap<Integer, String>();
                var backward = new HashMap<String, Integer>();
                yield new Registry(i -> {
                            forward.put(ints[i], names[i]);
                            backward.put(names[i], ints[i]);
                        },
                        i -> forward.get(ints[i]).length(), i -> backward.get(names[i]));
            }
            case "long/vectra" -> {
                var m = new Long2ObjHashBiMap<String>();
                Obj2LongBiMap<String> inverse = m.inverse();
                yield new Registry(i -> m.put(longs[i], names[i]), i -> m.get(longs[i]).length(),
                        i -> (int) inverse.get(names[i]));
            }
            case "long/fastutil" -> {
                var forward = new Long2ObjectOpenHashMap<String>();
                var backward = new Object2LongOpenHashMap<String>();
                yield new Registry(i -> {
                            forward.put(longs[i], names[i]);
                            backward.put(names[i], longs[i]);
                        },
                        i -> forward.get(longs[i]).length(), i -> (int) backward.getLong(names[i]));
            }
            case "long/jdk" -> {
                var forward = new HashMap<Long, String>();
                var backward = new HashMap<String, Long>();
                yield new Registry(i -> {
                            forward.put(longs[i], names[i]);
                            backward.put(names[i], longs[i]);
                        },
                        i -> forward.get(longs[i]).length(), i -> (int) (long) backward.get(names[i]));
            }
            case "obj/vectra" -> {
                var m = new Obj2ObjHashBiMap<Object, String>();
                Obj2ObjBiMap<String, Object> inverse = m.inverse();
                yield new Registry(i -> m.put(objs[i], names[i]), i -> m.get(objs[i]).length(),
                        i -> inverse.get(names[i]).hashCode());
            }
            case "obj/fastutil" -> {
                var forward = new Object2ObjectOpenHashMap<Object, String>();
                var backward = new Object2ObjectOpenHashMap<String, Object>();
                yield new Registry(i -> {
                            forward.put(objs[i], names[i]);
                            backward.put(names[i], objs[i]);
                        },
                        i -> forward.get(objs[i]).length(), i -> backward.get(names[i]).hashCode());
            }
            case "obj/jdk" -> {
                var forward = new HashMap<Object, String>();
                var backward = new HashMap<String, Object>();
                yield new Registry(i -> {
                            forward.put(objs[i], names[i]);
                            backward.put(names[i], objs[i]);
                        },
                        i -> forward.get(objs[i]).length(), i -> backward.get(names[i]).hashCode());
            }
            default -> throw new IllegalArgumentException(key + "/" + impl);
        };
    }

    /**
     * One registry under test. Every operation takes the pool index of an id and name pair, and lookups return a
     * digest of the result.
     */
    public record Registry(IntConsumer registrar, IntUnaryOperator forward, IntUnaryOperator backward) {

        void register(int index) {
            registrar.accept(index);
        }

        int byId(int index) {
            return forward.applyAsInt(index);
        }

        int byName(int index) {
            return backward.applyAsInt(index);
        }

    }

}
