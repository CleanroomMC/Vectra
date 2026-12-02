/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.Universes;
import com.cleanroommc.vectra.enums.Enum2IntMap;
import com.cleanroommc.vectra.enums.Enum2LongMap;
import com.cleanroommc.vectra.enums.Enum2ObjMap;

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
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
import org.openjdk.jmh.annotations.Warmup;

import java.util.EnumMap;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.ToIntFunction;

/**
 * Enum maps against {@link EnumMap} and fastutil's identity hash maps, which is what fastutil offers for enum keys.
 * Every constant holds a value. Each trial uses one implementation, so the adapter stays monomorphic.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class EnumMapBenchmark {

    static final int OPS = 1 << 16;

    private static final String VALUE = "value";

    @Param({ "facing", "wide" }) public String universe;

    @Param({ "int", "long", "obj" }) public String value;

    @Param({ "vectra", "jdk", "fastutil" }) public String impl;

    private Enum<?>[] queries;
    private Ordinals map;
    private int at;

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(42);
        Enum<?>[] constants = Universes.of(universe).getEnumConstants();
        map = map(Universes.of(universe));
        for (Enum<?> e : constants) {
            map.update(e);
        }
        queries = new Enum<?>[OPS];
        for (int i = 0; i < OPS; i++) {
            queries[i] = constants[random.nextInt(constants.length)];
        }
    }

    @Benchmark
    @OperationsPerInvocation(OPS)
    public int get() {
        Ordinals map = this.map;
        Enum<?>[] queries = this.queries;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < OPS; i++) {
            sum += map.get(queries[at++ & (OPS - 1)]);
        }
        this.at = at;
        return sum;
    }

    /**
     * Adds 1 to a primitive value, or replaces an object value.
     */
    @Benchmark
    @OperationsPerInvocation(OPS)
    public int update() {
        Ordinals map = this.map;
        Enum<?>[] queries = this.queries;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < OPS; i++) {
            sum += map.update(queries[at++ & (OPS - 1)]);
        }
        this.at = at;
        return sum;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private Ordinals map(Class type) {
        return switch (value + "/" + impl) {
            case "int/vectra" -> {
                Enum2IntMap m = new Enum2IntMap(type);
                yield new Ordinals(m::get, k -> m.addAndGet(k, 1));
            }
            case "int/jdk" -> {
                EnumMap m = new EnumMap(type);
                yield new Ordinals(k -> (Integer) m.getOrDefault(k, 0), k -> (Integer) m.merge(k, 1, (a,
                                        b) -> (Integer) a + (Integer) b));
            }
            case "int/fastutil" -> {
                var m = new Reference2IntOpenHashMap<Enum<?>>();
                yield new Ordinals(m::getInt, k -> m.addTo(k, 1) + 1);
            }
            case "long/vectra" -> {
                Enum2LongMap m = new Enum2LongMap(type);
                yield new Ordinals(k -> (int) m.get(k), k -> (int) m.addAndGet(k, 1));
            }
            case "long/jdk" -> {
                EnumMap m = new EnumMap(type);
                yield new Ordinals(k -> (int) (long) (Long) m.getOrDefault(k, 0L), k -> (int) (long) (Long) m.merge(k,
                                1L, (a, b) -> (Long) a + (Long) b));
            }
            case "long/fastutil" -> {
                var m = new Reference2LongOpenHashMap<Enum<?>>();
                yield new Ordinals(k -> (int) m.getLong(k), k -> (int) m.addTo(k, 1) + 1);
            }
            case "obj/vectra" -> {
                Enum2ObjMap m = new Enum2ObjMap(type);
                yield new Ordinals(k -> m.get(k).hashCode(), k -> {
                    Object old = m.put(k, VALUE);
                    return old == null ? 0 : 1;
                });
            }
            case "obj/jdk" -> {
                EnumMap m = new EnumMap(type);
                yield new Ordinals(k -> m.get(k).hashCode(), k -> m.put(k, VALUE) == null ? 0 : 1);
            }
            case "obj/fastutil" -> {
                var m = new Reference2ObjectOpenHashMap<Enum<?>, String>();
                yield new Ordinals(k -> m.get(k).hashCode(), k -> m.put(k, VALUE) == null ? 0 : 1);
            }
            default -> throw new IllegalArgumentException(value + "/" + impl);
        };
    }

    /**
     * One enum map under test. Both operations return a digest of the value.
     */
    private record Ordinals(ToIntFunction<Enum<?>> lookup, ToIntFunction<Enum<?>> updater) {

        int get(Enum<?> key) {
            return lookup.applyAsInt(key);
        }

        int update(Enum<?> key) {
            return updater.applyAsInt(key);
        }

    }

}
