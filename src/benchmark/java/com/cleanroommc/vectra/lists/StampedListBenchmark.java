/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.lists;

import com.cleanroommc.vectra.list.ints.StampedIntList;
import com.cleanroommc.vectra.list.longs.StampedLongList;
import com.cleanroommc.vectra.list.objs.StampedObjList;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntLists;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.longs.LongLists;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.ThreadParams;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.function.IntBinaryOperator;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;

/**
 * Stamped lists shared by multiple threads, against a synchronized {@link ArrayList}, fastutil behind {@code synchronize}
 * and {@link CopyOnWriteArrayList}. The list keeps its size, since writes only replace elements. Scores are
 * throughput across all threads.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Threads(8)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class StampedListBenchmark {

    static final int OPS = 1024;

    @Param({ "16", "4096", "262144" }) public int size;

    @Param({ "vectra", "jdk", "fastutil", "cow" }) public String impl;

    @Param({ "int", "long", "obj" }) public String type;

    Integer[] boxes;
    Elements list;

    @Setup
    public void setup() {
        boxes = new Integer[size];
        for (int i = 0; i < size; i++) {
            boxes[i] = 1_000_000 + i;
        }
        list = elements();
    }

    @Benchmark
    @OperationsPerInvocation(OPS)
    public int get(Cursor cursor) {
        int[] idx = cursor.indices;
        int next = cursor.next;
        int sum = 0;
        for (int i = 0; i < OPS; i++) {
            sum += list.get(idx[next++ & (idx.length - 1)]);
        }
        cursor.next = next;
        return sum;
    }

    // Nine reads to one write
    @Benchmark
    @OperationsPerInvocation(OPS)
    public int mixed(Cursor cursor) {
        int[] idx = cursor.indices;
        int next = cursor.next;
        int sum = 0;
        for (int i = 0; i < OPS; i++) {
            int at = idx[next++ & (idx.length - 1)];
            sum += i % 10 == 0 ? list.set(at, idx[next & (idx.length - 1)]) : list.get(at);
        }
        cursor.next = next;
        return sum;
    }

    // Per call, over the whole list
    @Benchmark
    public int iterate() {
        return list.sum();
    }

    private Elements elements() {
        Integer[] b = boxes;
        return switch (type + "/" + impl) {
            case "int/vectra" -> {
                var l = new StampedIntList();
                for (int i = 0; i < size; i++) {
                    l.add(i);
                }
                yield new Elements(l::get, l::set, () -> {
                    int[] t = { 0 };
                    l.forEach(v -> t[0] += v);
                    return t[0];
                });
            }
            case "long/vectra" -> {
                var l = new StampedLongList();
                for (int i = 0; i < size; i++) {
                    l.add(i);
                }
                yield new Elements(i -> (int) l.get(i), (i, v) -> (int) l.set(i, v), () -> {
                    long[] t = { 0 };
                    l.forEach(v -> t[0] += v);
                    return (int) t[0];
                });
            }
            case "obj/vectra" -> {
                var l = new StampedObjList<Integer>();
                for (int i = 0; i < size; i++) {
                    l.add(b[i]);
                }
                yield new Elements(l::get, (i, v) -> l.set(i, b[v]), () -> {
                    int[] t = { 0 };
                    l.forEach(v -> t[0] += v);
                    return t[0];
                });
            }
            case "int/fastutil" -> {
                IntList l = IntLists.synchronize(new IntArrayList());
                for (int i = 0; i < size; i++) {
                    l.add(i);
                }
                yield new Elements(l::getInt, l::set, () -> {
                    synchronized (l) {
                        int t = 0;
                        for (int i = 0, n = l.size(); i < n; i++) {
                            t += l.getInt(i);
                        }
                        return t;
                    }
                });
            }
            case "long/fastutil" -> {
                LongList l = LongLists.synchronize(new LongArrayList());
                for (int i = 0; i < size; i++) {
                    l.add(i);
                }
                yield new Elements(i -> (int) l.getLong(i), (i, v) -> (int) l.set(i, v), () -> {
                    synchronized (l) {
                        long t = 0;
                        for (int i = 0, n = l.size(); i < n; i++) {
                            t += l.getLong(i);
                        }
                        return (int) t;
                    }
                });
            }
            default -> boxed();
        };
    }

    private Elements boxed() {
        Integer[] b = boxes;
        List<Object> initial = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            switch (type) {
                case "long" -> initial.add((long) i);
                case "int" -> initial.add(i);
                default -> initial.add(b[i]);
            }
        }
        List<Object> l = switch (impl) {
            case "cow" -> new CopyOnWriteArrayList<>(initial);
            case "fastutil" -> Collections.synchronizedList(new ObjectArrayList<>(initial));
            case "jdk" -> Collections.synchronizedList(initial);
            default -> throw new IllegalArgumentException(impl);
        };
        IntSupplier sum = () -> {
            long t = 0;
            for (Object v : l) {
                t += ((Number) v).longValue();
            }
            return (int) t;
        };
        IntSupplier total = l instanceof CopyOnWriteArrayList
                ? sum
                : () -> {
                    synchronized (l) {
                        return sum.getAsInt();
                    }
                };
        return switch (type) {
            case "int" -> new Elements(i -> (Integer) l.get(i), (i, v) -> (Integer) l.set(i, v), total);
            case "long" ->
                    new Elements(i -> (int) (long) (Long) l.get(i), (i, v) -> (int) (long) (Long) l.set(i, (long) v),
                            total);
            default -> new Elements(i -> (Integer) l.get(i), (i, v) -> (Integer) l.set(i, b[v]), total);
        };
    }

    record Elements(IntUnaryOperator at, IntBinaryOperator replace, IntSupplier total) {

        int get(int i) {
            return at.applyAsInt(i);
        }

        int set(int i, int v) {
            return replace.applyAsInt(i, v);
        }

        int sum() {
            return total.getAsInt();
        }

    }

    @State(Scope.Thread)
    public static class Cursor {

        int[] indices;
        int next;

        @Setup
        public void setup(StampedListBenchmark bench, ThreadParams params) {
            SplittableRandom random = new SplittableRandom(params.getThreadIndex());
            indices = new int[Math.max(1 << 16, bench.size)];
            for (int i = 0; i < indices.length; i++) {
                indices[i] = random.nextInt(bench.size);
            }
        }

    }

}
