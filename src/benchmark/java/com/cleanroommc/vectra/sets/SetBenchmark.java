/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.sets;

import com.cleanroommc.vectra.Pools;
import com.cleanroommc.vectra.Queries;
import com.cleanroommc.vectra.set.ints.IntHashSet;
import com.cleanroommc.vectra.set.ints.IntLinkedSet;
import com.cleanroommc.vectra.set.ints.IntTreeSet;
import com.cleanroommc.vectra.set.longs.LongHashSet;
import com.cleanroommc.vectra.set.longs.LongLinkedSet;
import com.cleanroommc.vectra.set.longs.LongTreeSet;
import com.cleanroommc.vectra.set.objs.ObjHashSet;
import com.cleanroommc.vectra.set.objs.ObjLinkedSet;
import com.cleanroommc.vectra.set.objs.ObjTreeSet;
import com.cleanroommc.vectra.set.refs.RefHashSet;

import it.unimi.dsi.fastutil.ints.IntLinkedOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongRBTreeSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectRBTreeSet;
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
import org.openjdk.jmh.annotations.TearDown;
import org.openjdk.jmh.annotations.Warmup;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;
import java.util.function.IntSupplier;
import java.util.function.LongPredicate;
import java.util.function.LongSupplier;

/**
 * Hash, linked and tree sets against fastutil and the JDK. {@code obj} elements are {@code String}s and {@code ref}
 * elements plain objects, indexed by the {@code long} handed to the set. Only hash sets exist for {@code ref}.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class SetBenchmark {

    static final int QUERIES = 1 << 16;

    @Param("80") public int hitRate;

    @Param("42") public long seed;

    @Param({ "16", "4096", "65536", "1048576" }) public int size;

    @Param({ "vectra", "fastutil", "jdk" }) public String impl;

    @Param({ "int", "long", "obj" }) public String type;

    @Param({ "hash", "linked", "tree" }) public String kind;

    private long[] pool;
    private Object[] objs;
    private long[] lookups;
    private Elements set;
    private Elements churnSet;
    private int head;
    private int at;

    private static Elements ints(IntSet s) {
        return new Elements(s::size, k -> s.contains((int) k), k -> s.add((int) k), k -> s.remove((int) k), () -> {
            long t = 0;
            for (var it = s.iterator(); it.hasNext();) {
                t += it.nextInt();
            }
            return t;
        });
    }

    private static Elements longs(LongSet s) {
        return new Elements(s::size, s::contains, s::add, s::remove, () -> {
            long t = 0;
            for (var it = s.iterator(); it.hasNext();) {
                t += it.nextLong();
            }
            return t;
        });
    }

    @Setup(Level.Trial)
    public void setup() {
        if (type.equals("ref") && !kind.equals("hash")) {
            throw new IllegalArgumentException("No " + kind + " set of references");
        }
        SplittableRandom random = new SplittableRandom(seed);
        int n = size + Math.max(1024, size);
        if (type.equals("int")) {
            pool = Arrays.stream(Pools.ints(random, n)).asLongStream().toArray();
        } else if (type.equals("long")) {
            pool = Pools.longs(random, n);
        } else {
            pool = new long[n];
            String[] names = Pools.names(Pools.longs(random, n));
            objs = new Object[n];
            for (int i = 0; i < n; i++) {
                pool[i] = i;
                objs[i] = type.equals("obj") ? names[i] : new Object();
            }
        }
        set = fill(size);
        churnSet = fill(size);
        lookups = new long[Queries.length(size)];
        for (int i = 0; i < lookups.length; i++) {
            lookups[i] = pool[Queries.lookup(random, size, pool.length, hitRate)];
        }
    }

    @TearDown(Level.Iteration)
    public void check() {
        if (set.size() != size || churnSet.size() != size) {
            throw new IllegalStateException("Expected " + size + " elements: " + set.size() + ", " + churnSet.size());
        }
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int contains() {
        long[] keys = lookups;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            if (set.contains(keys[at++ & (keys.length - 1)])) {
                sum++;
            }
        }
        this.at = at;
        return sum;
    }

    @Benchmark
    public Elements fill() {
        return fill(size);
    }

    private Elements fill(int count) {
        Elements s = elements();
        for (int i = 0; i < count; i++) {
            s.add(pool[i]);
        }
        return s;
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public void churn() {
        long[] pool = this.pool;
        int n = size * 2;
        int h = head;
        for (int i = 0; i < QUERIES; i++) {
            churnSet.remove(pool[h]);
            churnSet.add(pool[(h + size) % n]);
            h = h + 1 == n ? 0 : h + 1;
        }
        head = h;
    }

    @Benchmark
    public long iterate() {
        return set.sum();
    }

    private Elements elements() {
        Object[] o = objs;
        return switch (type + "/" + kind + "/" + impl) {
            case "int/hash/vectra" -> {
                var s = new IntHashSet();
                yield new Elements(s::size, k -> s.contains((int) k), k -> s.add((int) k), k -> s.removeValue((int) k),
                        () -> {
                            long[] t = { 0 };
                            s.forEach(v -> t[0] += v);
                            return t[0];
                        });
            }
            case "int/hash/fastutil" -> ints(new IntOpenHashSet());
            case "int/linked/vectra" -> {
                var s = new IntLinkedSet();
                yield new Elements(s::size, k -> s.contains((int) k), k -> s.add((int) k), k -> s.removeValue((int) k),
                        () -> {
                            long[] t = { 0 };
                            s.forEach(v -> t[0] += v);
                            return t[0];
                        });
            }
            case "int/linked/fastutil" -> ints(new IntLinkedOpenHashSet());
            case "int/tree/vectra" -> {
                var s = new IntTreeSet();
                yield new Elements(s::size, k -> s.contains((int) k), k -> s.add((int) k), k -> s.removeValue((int) k),
                        () -> {
                            long[] t = { 0 };
                            s.forEach(v -> t[0] += v);
                            return t[0];
                        });
            }
            case "int/tree/fastutil" -> ints(new IntRBTreeSet());
            case "long/hash/vectra" -> {
                var s = new LongHashSet();
                yield new Elements(s::size, s::contains, s::add, s::removeValue, () -> {
                    long[] t = { 0 };
                    s.forEach(v -> t[0] += v);
                    return t[0];
                });
            }
            case "long/hash/fastutil" -> longs(new LongOpenHashSet());
            case "long/linked/vectra" -> {
                var s = new LongLinkedSet();
                yield new Elements(s::size, s::contains, s::add, s::removeValue, () -> {
                    long[] t = { 0 };
                    s.forEach(v -> t[0] += v);
                    return t[0];
                });
            }
            case "long/linked/fastutil" -> longs(new LongLinkedOpenHashSet());
            case "long/tree/vectra" -> {
                var s = new LongTreeSet();
                yield new Elements(s::size, s::contains, s::add, s::removeValue, () -> {
                    long[] t = { 0 };
                    s.forEach(v -> t[0] += v);
                    return t[0];
                });
            }
            case "long/tree/fastutil" -> longs(new LongRBTreeSet());
            case "obj/hash/vectra" -> {
                var s = new ObjHashSet<Object>();
                yield new Elements(s::size, k -> s.contains(o[(int) k]), k -> s.add(o[(int) k]),
                        k -> s.remove(o[(int) k]),
                        () -> {
                            long[] t = { 0 };
                            s.forEach(v -> t[0] += v.hashCode());
                            return t[0];
                        });
            }
            case "obj/linked/vectra" -> {
                var s = new ObjLinkedSet<Object>();
                yield new Elements(s::size, k -> s.contains(o[(int) k]), k -> s.add(o[(int) k]),
                        k -> s.remove(o[(int) k]),
                        () -> {
                            long[] t = { 0 };
                            s.forEach(v -> t[0] += v.hashCode());
                            return t[0];
                        });
            }
            case "obj/tree/vectra" -> {
                var s = new ObjTreeSet<Object>();
                yield new Elements(s::size, k -> s.contains(o[(int) k]), k -> s.add(o[(int) k]),
                        k -> s.remove(o[(int) k]),
                        () -> {
                            long[] t = { 0 };
                            s.forEach(v -> t[0] += v.hashCode());
                            return t[0];
                        });
            }
            case "ref/hash/vectra" -> {
                var s = new RefHashSet<Object>();
                yield new Elements(s::size, k -> s.contains(o[(int) k]), k -> s.add(o[(int) k]),
                        k -> s.remove(o[(int) k]),
                        () -> {
                            long[] t = { 0 };
                            s.forEach(v -> t[0] += v.hashCode());
                            return t[0];
                        });
            }
            case "obj/hash/fastutil" -> objs(new ObjectOpenHashSet<>());
            case "obj/linked/fastutil" -> objs(new ObjectLinkedOpenHashSet<>());
            case "obj/tree/fastutil" -> objs(new ObjectRBTreeSet<>());
            case "ref/hash/fastutil" -> objs(new ReferenceOpenHashSet<>());
            case "int/hash/jdk", "long/hash/jdk", "obj/hash/jdk" -> boxed(new HashSet<>());
            case "int/linked/jdk", "long/linked/jdk", "obj/linked/jdk" -> boxed(new LinkedHashSet<>());
            case "int/tree/jdk", "long/tree/jdk", "obj/tree/jdk" -> boxed(new TreeSet<>());
            case "ref/hash/jdk" -> boxed(Collections.newSetFromMap(new IdentityHashMap<>()));
            default -> throw new IllegalArgumentException(type + "/" + kind + "/" + impl);
        };
    }

    private Elements objs(Set<Object> s) {
        Object[] o = objs;
        return new Elements(s::size, k -> s.contains(o[(int) k]), k -> s.add(o[(int) k]), k -> s.remove(o[(int) k]),
                () -> {
                    long t = 0;
                    for (Object v : s) {
                        t += v.hashCode();
                    }
                    return t;
                });
    }

    // Boxes int and long elements on every call, as a JDK user would
    private Elements boxed(Set<Object> s) {
        return switch (type) {
            case "int" ->
                    new Elements(s::size, k -> s.contains((int) k), k -> s.add((int) k), k -> s.remove((int) k), () -> {
                        long t = 0;
                        for (Object v : s) {
                            t += (Integer) v;
                        }
                        return t;
                    });
            case "long" ->
                    new Elements(s::size, k -> s.contains(k), k -> s.add(k), k -> s.remove(k), () -> {
                        long t = 0;
                        for (Object v : s) {
                            t += (Long) v;
                        }
                        return t;
                    });
            default -> objs(s);
        };
    }

    public record Elements(IntSupplier count,
            LongPredicate has,
            LongPredicate insert,
            LongPredicate delete,
            LongSupplier total) {

        int size() {
            return count.getAsInt();
        }

        boolean contains(long key) {
            return has.test(key);
        }

        void add(long key) {
            insert.test(key);
        }

        void remove(long key) {
            delete.test(key);
        }

        long sum() {
            return total.getAsLong();
        }

    }

}
