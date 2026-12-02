/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.Pools;
import com.cleanroommc.vectra.Queries;
import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.collection.longs.LongIterator;
import com.cleanroommc.vectra.api.multimap.ints.Int2IntMultimap;
import com.cleanroommc.vectra.api.multimap.longs.Long2LongMultimap;
import com.cleanroommc.vectra.api.multimap.objs.Obj2ObjMultimap;
import com.cleanroommc.vectra.multimap.ints.Int2IntListMultimap;
import com.cleanroommc.vectra.multimap.ints.Int2IntSetMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2LongListMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2LongSetMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2ObjListMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2ObjSetMultimap;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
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

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntToLongFunction;
import java.util.function.LongFunction;

/**
 * Multimaps against a fastutil map of fastutil collections and a JDK map of JDK collections. Pairs spread over one
 * key per eight values, shaped like chunk to entity indexes. Pairs are addressed by index into pools of the key and
 * value types. Each trial uses one implementation, so the adapter stays monomorphic.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class MultimapBenchmark {

    static final int QUERIES = 1 << 16;

    @Param("80") public int hitRate;

    @Param({ "1024", "65536", "1048576" }) public int size;

    @Param({ "int2int", "long2long", "obj2obj" }) public String pair;

    @Param({ "list", "set" }) public String kind;

    @Param({ "vectra", "fastutil", "jdk" }) public String impl;

    private int[] intKeys;
    private int[] intValues;
    private long[] longKeys;
    private long[] longValues;
    private String[] objKeys;
    private String[] objValues;
    private int[] queries;
    private int[] entries;
    private Groups map;
    private int at;

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(42);
        int keyCount = Math.max(1, size / 8);
        int[] intPool = Pools.ints(random, keyCount);
        long[] longPool = Pools.longs(random, keyCount);
        String[] objPool = Pools.names(longPool);
        intKeys = new int[size * 2];
        longKeys = new long[size * 2];
        objKeys = new String[size * 2];
        for (int i = 0; i < size; i++) {
            int k = random.nextInt(keyCount);
            intKeys[i] = intPool[k];
            longKeys[i] = longPool[k];
            objKeys[i] = objPool[k];
            intKeys[size + i] = intKeys[i];
            longKeys[size + i] = longKeys[i];
            objKeys[size + i] = objKeys[i];
        }
        intValues = Pools.ints(random, size * 2);
        longValues = Pools.longs(random, size * 2);
        objValues = Pools.names(longValues);
        map = fill();
        queries = random.ints(Queries.length(size), 0, size).toArray();
        entries = new int[queries.length];
        for (int i = 0; i < entries.length; i++) {
            entries[i] = Queries.lookup(random, size, intValues.length, hitRate);
        }
    }

    @Benchmark
    public Groups fill() {
        Groups map = groups();
        for (int i = 0; i < size; i++) {
            map.put(i);
        }
        return map;
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int containsEntry() {
        int[] q = entries;
        int hits = 0;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            if (map.contains(q[at++ & (q.length - 1)])) {
                hits++;
            }
        }
        this.at = at;
        return hits;
    }

    /**
     * Sums the values of one key, as a lookup of every entity in a chunk does.
     */
    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public long sumKey() {
        int[] q = queries;
        long sum = 0;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            sum += map.sum(q[at++ & (q.length - 1)]);
        }
        this.at = at;
        return sum;
    }

    private Groups groups() {
        boolean list = kind.equals("list");
        int[] ik = intKeys;
        int[] iv = intValues;
        long[] lk = longKeys;
        long[] lv = longValues;
        String[] ok = objKeys;
        String[] ov = objValues;
        return switch (pair + "/" + impl) {
            case "int2int/vectra" -> {
                Int2IntMultimap m = list ? new Int2IntListMultimap() : new Int2IntSetMultimap();
                yield new Groups(i -> m.put(ik[i], iv[i]), i -> m.containsEntry(ik[i], iv[i]), i -> {
                    long sum = 0;
                    for (IntIterator it = m.get(ik[i]).iterator(); it.hasNext();) {
                        sum += it.nextInt();
                    }
                    return sum;
                });
            }
            case "int2int/fastutil" -> {
                var m = new Int2ObjectOpenHashMap<IntCollection>();
                IntFunction<IntCollection> bucket = list ? _ -> new IntArrayList() : _ -> new IntOpenHashSet();
                yield new Groups(i -> m.computeIfAbsent(ik[i], bucket).add(iv[i]), i -> {
                    IntCollection values = m.get(ik[i]);
                    return values != null && values.contains(iv[i]);
                }, i -> {
                    IntCollection values = m.get(ik[i]);
                    long sum = 0;
                    if (values != null) {
                        for (var it = values.iterator(); it.hasNext();) {
                            sum += it.nextInt();
                        }
                    }
                    return sum;
                });
            }
            case "int2int/jdk" -> {
                var m = new HashMap<Integer, Collection<Integer>>();
                Function<Integer, Collection<Integer>> bucket = list ? _ -> new ArrayList<>() : _ -> new HashSet<>();
                yield new Groups(i -> m.computeIfAbsent(ik[i], bucket).add(iv[i]), i -> {
                    Collection<Integer> values = m.get(ik[i]);
                    return values != null && values.contains(iv[i]);
                }, i -> {
                    Collection<Integer> values = m.get(ik[i]);
                    long sum = 0;
                    if (values != null) {
                        for (int v : values) {
                            sum += v;
                        }
                    }
                    return sum;
                });
            }
            case "long2long/vectra" -> {
                Long2LongMultimap m = list ? new Long2LongListMultimap() : new Long2LongSetMultimap();
                yield new Groups(i -> m.put(lk[i], lv[i]), i -> m.containsEntry(lk[i], lv[i]), i -> {
                    long sum = 0;
                    for (LongIterator it = m.get(lk[i]).iterator(); it.hasNext();) {
                        sum += it.nextLong();
                    }
                    return sum;
                });
            }
            case "long2long/fastutil" -> {
                var m = new Long2ObjectOpenHashMap<LongCollection>();
                LongFunction<LongCollection> bucket = list ? _ -> new LongArrayList() : _ -> new LongOpenHashSet();
                yield new Groups(i -> m.computeIfAbsent(lk[i], bucket).add(lv[i]), i -> {
                    LongCollection values = m.get(lk[i]);
                    return values != null && values.contains(lv[i]);
                }, i -> {
                    LongCollection values = m.get(lk[i]);
                    long sum = 0;
                    if (values != null) {
                        for (var it = values.iterator(); it.hasNext();) {
                            sum += it.nextLong();
                        }
                    }
                    return sum;
                });
            }
            case "long2long/jdk" -> {
                var m = new HashMap<Long, Collection<Long>>();
                Function<Long, Collection<Long>> bucket = list ? _ -> new ArrayList<>() : _ -> new HashSet<>();
                yield new Groups(i -> m.computeIfAbsent(lk[i], bucket).add(lv[i]), i -> {
                    Collection<Long> values = m.get(lk[i]);
                    return values != null && values.contains(lv[i]);
                }, i -> {
                    Collection<Long> values = m.get(lk[i]);
                    long sum = 0;
                    if (values != null) {
                        for (long v : values) {
                            sum += v;
                        }
                    }
                    return sum;
                });
            }
            case "obj2obj/vectra" -> {
                Obj2ObjMultimap<String, String> m = list ? new Obj2ObjListMultimap<>() : new Obj2ObjSetMultimap<>();
                yield new Groups(i -> m.put(ok[i], ov[i]), i -> m.containsEntry(ok[i], ov[i]), i -> {
                    long sum = 0;
                    for (Iterator<String> it = m.get(ok[i]).iterator(); it.hasNext();) {
                        sum += it.next().hashCode();
                    }
                    return sum;
                });
            }
            case "obj2obj/fastutil" -> {
                var m = new Object2ObjectOpenHashMap<String, ObjectCollection<String>>();
                Function<String, ObjectCollection<String>> bucket = list
                        ? _ -> new ObjectArrayList<>()
                        : _ -> new ObjectOpenHashSet<>();
                yield new Groups(i -> m.computeIfAbsent(ok[i], bucket).add(ov[i]), i -> {
                    ObjectCollection<String> values = m.get(ok[i]);
                    return values != null && values.contains(ov[i]);
                }, i -> {
                    ObjectCollection<String> values = m.get(ok[i]);
                    long sum = 0;
                    if (values != null) {
                        for (var it = values.iterator(); it.hasNext();) {
                            sum += it.next().hashCode();
                        }
                    }
                    return sum;
                });
            }
            case "obj2obj/jdk" -> {
                var m = new HashMap<String, Collection<String>>();
                Function<String, Collection<String>> bucket = list ? _ -> new ArrayList<>() : _ -> new HashSet<>();
                yield new Groups(i -> m.computeIfAbsent(ok[i], bucket).add(ov[i]), i -> {
                    Collection<String> values = m.get(ok[i]);
                    return values != null && values.contains(ov[i]);
                }, i -> {
                    Collection<String> values = m.get(ok[i]);
                    long sum = 0;
                    if (values != null) {
                        for (String v : values) {
                            sum += v.hashCode();
                        }
                    }
                    return sum;
                });
            }
            default -> throw new IllegalArgumentException(pair + "/" + impl);
        };
    }

    /**
     * One multimap under test. Every operation takes the pool index of a key and value pair.
     */
    public record Groups(IntConsumer adder, IntPredicate finder, IntToLongFunction summer) {

        void put(int index) {
            adder.accept(index);
        }

        boolean contains(int index) {
            return finder.test(index);
        }

        long sum(int index) {
            return summer.applyAsLong(index);
        }

    }

}
