/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.queues;

import com.cleanroommc.vectra.Pools;
import com.cleanroommc.vectra.Queries;
import com.cleanroommc.vectra.queue.ints.IntHeapPriorityQueue;
import com.cleanroommc.vectra.queue.longs.LongHeapPriorityQueue;
import com.cleanroommc.vectra.queue.objs.ObjHeapPriorityQueue;

import it.unimi.dsi.fastutil.objects.ObjectHeapPriorityQueue;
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

import java.util.PriorityQueue;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/**
 * Heaps against fastutil's heaps and {@link PriorityQueue}, shaped like a scheduled tick queue. Elements are addressed
 * by index into a pool of random values of the element type. Each trial uses one implementation, so the adapter stays
 * monomorphic.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class PriorityQueueBenchmark {

    static final int OPS = 1 << 16;

    @Param({ "16", "4096", "262144" }) public int size;

    @Param({ "int", "long", "obj" }) public String type;

    @Param({ "vectra", "fastutil", "jdk" }) public String impl;

    private int[] ints;
    private long[] longs;
    private String[] objs;
    private int mask;
    private Queue queue;
    private int at;

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(42);
        int n = Queries.length(size);
        mask = n - 1;
        ints = Pools.ints(random, n);
        longs = Pools.longs(random, n);
        objs = Pools.names(longs);
        queue = queue();
        for (int i = 0; i < size; i++) {
            queue.add(i);
        }
    }

    /**
     * Polls the earliest element and adds a new one at a steady size.
     */
    @Benchmark
    @OperationsPerInvocation(OPS)
    public int reschedule() {
        Queue queue = this.queue;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < OPS; i++) {
            sum += queue.poll();
            queue.add(at++ & mask);
        }
        this.at = at;
        return sum;
    }

    @Benchmark
    public int fillDrain() {
        Queue queue = queue();
        for (int i = 0; i < size; i++) {
            queue.add(i);
        }
        int sum = 0;
        for (int i = 0; i < size; i++) {
            sum += queue.poll();
        }
        return sum;
    }

    private Queue queue() {
        int[] ints = this.ints;
        long[] longs = this.longs;
        String[] objs = this.objs;
        return switch (type + "/" + impl) {
            case "int/vectra" -> {
                var q = new IntHeapPriorityQueue();
                yield new Queue(i -> q.add(ints[i]), q::removeFirstInt);
            }
            case "int/fastutil" -> {
                var q = new it.unimi.dsi.fastutil.ints.IntHeapPriorityQueue();
                yield new Queue(i -> q.enqueue(ints[i]), q::dequeueInt);
            }
            case "int/jdk" -> {
                var q = new PriorityQueue<Integer>();
                yield new Queue(i -> q.add(ints[i]), q::poll);
            }
            case "long/vectra" -> {
                var q = new LongHeapPriorityQueue();
                yield new Queue(i -> q.add(longs[i]), () -> (int) q.removeFirstLong());
            }
            case "long/fastutil" -> {
                var q = new it.unimi.dsi.fastutil.longs.LongHeapPriorityQueue();
                yield new Queue(i -> q.enqueue(longs[i]), () -> (int) q.dequeueLong());
            }
            case "long/jdk" -> {
                var q = new PriorityQueue<Long>();
                yield new Queue(i -> q.add(longs[i]), () -> (int) (long) q.poll());
            }
            case "obj/vectra" -> {
                var q = new ObjHeapPriorityQueue<String>();
                yield new Queue(i -> q.add(objs[i]), () -> q.removeFirst().hashCode());
            }
            case "obj/fastutil" -> {
                var q = new ObjectHeapPriorityQueue<String>();
                yield new Queue(i -> q.enqueue(objs[i]), () -> q.dequeue().hashCode());
            }
            case "obj/jdk" -> {
                var q = new PriorityQueue<String>();
                yield new Queue(i -> q.add(objs[i]), () -> q.poll().hashCode());
            }
            default -> throw new IllegalArgumentException(type + "/" + impl);
        };
    }

    /**
     * One queue under test. Adds take a pool index, polls return a digest of the element.
     */
    private record Queue(IntConsumer adder, IntSupplier poller) {

        void add(int index) {
            adder.accept(index);
        }

        int poll() {
            return poller.getAsInt();
        }

    }

}
