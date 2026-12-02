/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.queues;

import com.cleanroommc.vectra.Pools;
import com.cleanroommc.vectra.Queries;
import com.cleanroommc.vectra.queue.ints.IntArrayDeque;
import com.cleanroommc.vectra.queue.longs.LongArrayDeque;
import com.cleanroommc.vectra.queue.objs.ObjArrayDeque;

import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.objects.ObjectArrayFIFOQueue;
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

import java.util.ArrayDeque;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/**
 * Deques against fastutil's FIFO queues and {@link ArrayDeque}, shaped like a BFS frontier. Elements are addressed by
 * index into a pool of the element type. Each trial uses one implementation, so the adapter stays monomorphic.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class DequeBenchmark {

    static final int OPS = 1 << 16;

    @Param({ "16", "4096", "262144" }) public int size;

    @Param({ "int", "long", "obj" }) public String type;

    @Param({ "vectra", "fastutil", "jdk" }) public String impl;

    private int[] ints;
    private long[] longs;
    private String[] objs;
    private int mask;
    private Deque deque;
    private int at;

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(42);
        int n = Queries.length(size);
        mask = n - 1;
        ints = Pools.ints(random, n);
        longs = Pools.longs(random, n);
        objs = Pools.names(longs);
        deque = deque();
        for (int i = 0; i < size; i++) {
            deque.addLast(i);
        }
    }

    /**
     * Takes from the head and appends to the tail at a steady size, so the buffer wraps around.
     */
    @Benchmark
    @OperationsPerInvocation(OPS)
    public int fifo() {
        Deque deque = this.deque;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < OPS; i++) {
            sum += deque.removeFirst();
            deque.addLast(at++ & mask);
        }
        this.at = at;
        return sum;
    }

    @Benchmark
    @OperationsPerInvocation(OPS)
    public int lifo() {
        Deque deque = this.deque;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < OPS; i++) {
            deque.addLast(at++ & mask);
            sum += deque.removeLast();
        }
        this.at = at;
        return sum;
    }

    /**
     * Grows a deque from empty to {@code size} and drains it, as one search does.
     */
    @Benchmark
    public int fillDrain() {
        Deque deque = deque();
        for (int i = 0; i < size; i++) {
            deque.addLast(i);
        }
        int sum = 0;
        for (int i = 0; i < size; i++) {
            sum += deque.removeFirst();
        }
        return sum;
    }

    private Deque deque() {
        int[] ints = this.ints;
        long[] longs = this.longs;
        String[] objs = this.objs;
        return switch (type + "/" + impl) {
            case "int/vectra" -> {
                var d = new IntArrayDeque();
                yield new Deque(i -> d.addLast(ints[i]), d::removeFirstInt, d::removeLastInt);
            }
            case "int/fastutil" -> {
                var d = new IntArrayFIFOQueue();
                yield new Deque(i -> d.enqueue(ints[i]), d::dequeueInt, d::dequeueLastInt);
            }
            case "int/jdk" -> {
                var d = new ArrayDeque<Integer>();
                yield new Deque(i -> d.addLast(ints[i]), d::removeFirst, d::removeLast);
            }
            case "long/vectra" -> {
                var d = new LongArrayDeque();
                yield new Deque(i -> d.addLast(longs[i]), () -> (int) d.removeFirstLong(),
                        () -> (int) d.removeLastLong());
            }
            case "long/fastutil" -> {
                var d = new LongArrayFIFOQueue();
                yield new Deque(i -> d.enqueue(longs[i]), () -> (int) d.dequeueLong(), () -> (int) d.dequeueLastLong());
            }
            case "long/jdk" -> {
                var d = new ArrayDeque<Long>();
                yield new Deque(i -> d.addLast(longs[i]), () -> (int) (long) d.removeFirst(),
                        () -> (int) (long) d.removeLast());
            }
            case "obj/vectra" -> {
                var d = new ObjArrayDeque<String>();
                yield new Deque(i -> d.addLast(objs[i]), () -> d.removeFirst().hashCode(),
                        () -> d.removeLast().hashCode());
            }
            case "obj/fastutil" -> {
                var d = new ObjectArrayFIFOQueue<String>();
                yield new Deque(i -> d.enqueue(objs[i]), () -> d.dequeue().hashCode(),
                        () -> d.dequeueLast().hashCode());
            }
            case "obj/jdk" -> {
                var d = new ArrayDeque<String>();
                yield new Deque(i -> d.addLast(objs[i]), () -> d.removeFirst().hashCode(),
                        () -> d.removeLast().hashCode());
            }
            default -> throw new IllegalArgumentException(type + "/" + impl);
        };
    }

    /**
     * One deque under test. Adds take a pool index, removals return a digest of the element.
     */
    private record Deque(IntConsumer add, IntSupplier first, IntSupplier last) {

        void addLast(int index) {
            add.accept(index);
        }

        int removeFirst() {
            return first.getAsInt();
        }

        int removeLast() {
            return last.getAsInt();
        }

    }

}
