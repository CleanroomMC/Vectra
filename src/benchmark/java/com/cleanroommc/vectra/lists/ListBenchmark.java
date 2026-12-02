/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.lists;

import com.cleanroommc.vectra.list.ints.IntArrayList;
import com.cleanroommc.vectra.list.longs.LongArrayList;
import com.cleanroommc.vectra.list.objs.ObjArrayList;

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

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;

/**
 * Array lists against fastutil and {@link ArrayList}. Object lists hold a pool of distinct {@code Integer}s.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class ListBenchmark {

    static final int QUERIES = 1 << 16;

    @Param({ "16", "4096", "262144" }) public int size;

    @Param({ "vectra", "fastutil", "jdk" }) public String impl;

    @Param({ "int", "long", "obj" }) public String type;

    private Integer[] boxes;
    private int[] indices;
    private Elements list;
    private int at;

    @Setup(Level.Trial)
    public void setup() {
        boxes = new Integer[size + 1];
        for (int i = 0; i <= size; i++) {
            boxes[i] = 1_000_000 + i;
        }
        list = fill();
        SplittableRandom random = new SplittableRandom(42);
        indices = new int[Math.max(QUERIES, size)];
        for (int i = 0; i < indices.length; i++) {
            indices[i] = random.nextInt(size);
        }
    }

    @TearDown(Level.Iteration)
    public void check() {
        if (list.size() != size) {
            throw new IllegalStateException("Expected " + size + " elements: " + list.size());
        }
    }

    @Benchmark
    public Elements fill() {
        Elements l = elements();
        for (int i = 0; i < size; i++) {
            l.add(i);
        }
        return l;
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int get() {
        int[] idx = indices;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            sum += list.get(idx[at++ & (idx.length - 1)]);
        }
        this.at = at;
        return sum;
    }

    // Per call, over the whole list
    @Benchmark
    public int iterate() {
        return list.sum();
    }

    // A miss scans the whole list
    @Benchmark
    public int indexOfMiss() {
        return list.indexOf(size);
    }

    @Benchmark
    public int insertRemoveMiddle() {
        list.insert(size >> 1, size);
        return list.removeAt(size >> 1);
    }

    private Elements elements() {
        Integer[] b = boxes;
        return switch (type + "/" + impl) {
            case "int/vectra" -> {
                var l = new IntArrayList();
                yield new Elements(l::size, v -> l.add(v), l::get,
                        () -> {
                            int[] t = { 0 };
                            l.forEach(v -> t[0] += v);
                            return t[0];
                        },
                        l::indexOf, l::add, l::removeAt);
            }
            case "int/fastutil" -> {
                var l = new it.unimi.dsi.fastutil.ints.IntArrayList();
                yield new Elements(l::size, v -> l.add(v), l::getInt,
                        () -> {
                            int[] t = { 0 };
                            l.forEach((int v) -> t[0] += v);
                            return t[0];
                        },
                        l::indexOf, l::add, l::removeInt);
            }
            case "long/vectra" -> {
                var l = new LongArrayList();
                yield new Elements(l::size, v -> l.add(v), i -> (int) l.get(i),
                        () -> {
                            long[] t = { 0 };
                            l.forEach(v -> t[0] += v);
                            return (int) t[0];
                        },
                        v -> l.indexOf(v), (i, v) -> l.add(i, v), i -> (int) l.removeAt(i));
            }
            case "long/fastutil" -> {
                var l = new it.unimi.dsi.fastutil.longs.LongArrayList();
                yield new Elements(l::size, v -> l.add(v), i -> (int) l.getLong(i),
                        () -> {
                            long[] t = { 0 };
                            l.forEach((long v) -> t[0] += v);
                            return (int) t[0];
                        },
                        v -> l.indexOf(v), (i, v) -> l.add(i, v), i -> (int) l.removeLong(i));
            }
            case "obj/vectra" -> {
                var l = new ObjArrayList<Integer>();
                yield new Elements(l::size, v -> l.add(b[v]), i -> l.get(i),
                        () -> {
                            int[] t = { 0 };
                            l.forEach(v -> t[0] += v);
                            return t[0];
                        },
                        v -> l.indexOf(b[v]), (i, v) -> l.add(i, b[v]), i -> l.removeAt(i));
            }
            case "obj/fastutil" -> boxed(new it.unimi.dsi.fastutil.objects.ObjectArrayList<>());
            case "int/jdk", "long/jdk", "obj/jdk" -> boxed(new ArrayList<>());
            default -> throw new IllegalArgumentException(type + "/" + impl);
        };
    }

    // The JDK list boxes int and long elements as a user would. The pool keeps object lists free of allocation
    private Elements boxed(List<Object> l) {
        Integer[] b = boxes;
        return switch (type) {
            case "int" ->
                    new Elements(l::size, v -> l.add(v), i -> (Integer) l.get(i),
                            () -> {
                                int t = 0;
                                for (Object v : l) {
                                    t += (Integer) v;
                                }
                                return t;
                            },
                            v -> l.indexOf(v), (i, v) -> l.add(i, v), i -> (Integer) l.remove(i));
            case "long" ->
                    new Elements(l::size, v -> l.add((long) v), i -> (int) (long) (Long) l.get(i),
                            () -> {
                                long t = 0;
                                for (Object v : l) {
                                    t += (Long) v;
                                }
                                return (int) t;
                            },
                            v -> l.indexOf((long) v), (i, v) -> l.add(i, (long) v),
                            i -> (int) (long) (Long) l.remove(i));
            default ->
                    new Elements(l::size, v -> l.add(b[v]), i -> (Integer) l.get(i),
                            () -> {
                                int t = 0;
                                for (Object v : l) {
                                    t += (Integer) v;
                                }
                                return t;
                            },
                            v -> l.indexOf(b[v]), (i, v) -> l.add(i, b[v]), i -> (Integer) l.remove(i));
        };
    }

    interface Insert {

        void insert(int index, int value);

    }

    public record Elements(IntSupplier count,
            IntPredicate append,
            IntUnaryOperator at,
            IntSupplier total,
            IntUnaryOperator find,
            Insert insertion,
            IntUnaryOperator removal) {

        int size() {
            return count.getAsInt();
        }

        void add(int v) {
            append.test(v);
        }

        int get(int i) {
            return at.applyAsInt(i);
        }

        int sum() {
            return total.getAsInt();
        }

        int indexOf(int v) {
            return find.applyAsInt(v);
        }

        void insert(int i, int v) {
            insertion.insert(i, v);
        }

        int removeAt(int i) {
            return removal.applyAsInt(i);
        }

    }

}
