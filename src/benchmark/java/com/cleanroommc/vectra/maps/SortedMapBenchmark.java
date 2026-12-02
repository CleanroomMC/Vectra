/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.Pools;
import com.cleanroommc.vectra.Queries;
import com.cleanroommc.vectra.map.ints.Int2IntTreeMap;
import com.cleanroommc.vectra.map.longs.Long2IntTreeMap;
import com.cleanroommc.vectra.map.objs.Obj2IntTreeMap;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntMaps;
import it.unimi.dsi.fastutil.ints.Int2IntRBTreeMap;
import it.unimi.dsi.fastutil.ints.Int2IntSortedMap;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntMaps;
import it.unimi.dsi.fastutil.longs.Long2IntRBTreeMap;
import it.unimi.dsi.fastutil.longs.Long2IntSortedMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntRBTreeMap;
import it.unimi.dsi.fastutil.objects.Object2IntSortedMap;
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

import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import java.util.function.IntConsumer;
import java.util.function.IntUnaryOperator;
import java.util.function.LongSupplier;

/**
 * Tree maps with {@code int} values against fastutil's red-black trees and {@link TreeMap}. Keys are addressed by
 * index into a pool of the key type. Each trial uses one implementation, so the adapter stays monomorphic.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class SortedMapBenchmark {

    static final int QUERIES = 1 << 16;

    @Param("80") public int hitRate;

    @Param("42") public long seed;

    @Param({ "16", "4096", "262144" }) public int size;

    @Param({ "int", "long", "obj" }) public String key;

    @Param({ "vectra", "fastutil", "jdk" }) public String impl;

    private int[] ints;
    private long[] longs;
    private String[] objs;
    private int[] probeInts;
    private long[] probeLongs;
    private String[] probeObjs;
    private int[] lookups;
    private Sorted map;
    private Sorted churnMap;
    private int head;
    private int at;

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(seed);
        ints = Pools.ints(random, size * 2);
        longs = Pools.longs(random, size * 2);
        objs = Pools.names(longs);
        int n = Queries.length(size);
        probeInts = Pools.ints(random, n);
        probeLongs = Pools.longs(random, n);
        probeObjs = Pools.names(probeLongs);
        map = fill(size);
        churnMap = fill(size);
        lookups = new int[n];
        for (int i = 0; i < n; i++) {
            lookups[i] = Queries.lookup(random, size, ints.length, hitRate);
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

    /**
     * Greatest key at or below a random probe, which mostly misses an exact key.
     */
    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int floorKey() {
        int mask = lookups.length - 1;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            sum += map.floorKey(at++ & mask);
        }
        this.at = at;
        return sum;
    }

    @Benchmark
    public Sorted fill() {
        return fill(size);
    }

    private Sorted fill(int count) {
        Sorted map = map();
        for (int i = 0; i < count; i++) {
            map.put(i, i);
        }
        return map;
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

    @Benchmark
    public long iterate() {
        return map.sum();
    }

    // fastutil has no floor query, so it goes through a head map view
    private Sorted map() {
        int[] ints = this.ints;
        long[] longs = this.longs;
        String[] objs = this.objs;
        int[] probeInts = this.probeInts;
        long[] probeLongs = this.probeLongs;
        String[] probeObjs = this.probeObjs;
        return switch (key + "/" + impl) {
            case "int/vectra" -> {
                var m = new Int2IntTreeMap();
                yield new Sorted(i -> m.get(ints[i]), (i, v) -> m.put(ints[i], v), i -> m.remove(ints[i]),
                        i -> m.floorKey(probeInts[i], -1),
                        () -> {
                            long[] sum = { 0 };
                            m.forEach((k, v) -> sum[0] += k ^ v);
                            return sum[0];
                        });
            }
            case "int/redblack" -> {
                var m = new Int2IntRedBlackMap();
                yield new Sorted(i -> m.get(ints[i]), (i, v) -> m.put(ints[i], v), i -> m.remove(ints[i]),
                        i -> m.floorKey(probeInts[i], -1),
                        () -> {
                            long[] sum = { 0 };
                            m.forEach((k, v) -> sum[0] += k ^ v);
                            return sum[0];
                        });
            }
            case "int/bplus" -> {
                var m = new Int2IntBPlusTreeMap();
                yield new Sorted(i -> m.get(ints[i]), (i, v) -> m.put(ints[i], v), i -> m.remove(ints[i]),
                        i -> m.floorKey(probeInts[i], -1),
                        () -> {
                            long[] sum = { 0 };
                            m.forEach((k, v) -> sum[0] += k ^ v);
                            return sum[0];
                        });
            }
            case "int/fastutil" -> {
                var m = new Int2IntRBTreeMap();
                yield new Sorted(i -> m.get(ints[i]), (i, v) -> m.put(ints[i], v), i -> m.remove(ints[i]), i -> {
                    if (probeInts[i] == Integer.MAX_VALUE) {
                        return m.lastIntKey();
                    }
                    Int2IntSortedMap head = m.headMap(probeInts[i] + 1);
                    return head.isEmpty() ? -1 : head.lastIntKey();
                }, () -> {
                    long sum = 0;
                    for (Int2IntMap.Entry e : Int2IntMaps.fastIterable(m)) {
                        sum += e.getIntKey() ^ e.getIntValue();
                    }
                    return sum;
                });
            }
            case "int/jdk" -> {
                var m = new TreeMap<Integer, Integer>();
                yield new Sorted(i -> m.getOrDefault(ints[i], 0), (i, v) -> m.put(ints[i], v), i -> m.remove(ints[i]),
                        i -> {
                            Integer floor = m.floorKey(probeInts[i]);
                            return floor == null ? -1 : floor;
                        },
                        () -> {
                            long sum = 0;
                            for (Map.Entry<Integer, Integer> e : m.entrySet()) {
                                sum += e.getKey() ^ e.getValue();
                            }
                            return sum;
                        });
            }
            case "long/vectra" -> {
                var m = new Long2IntTreeMap();
                yield new Sorted(i -> m.get(longs[i]), (i, v) -> m.put(longs[i], v), i -> m.remove(longs[i]),
                        i -> (int) m.floorKey(probeLongs[i], -1),
                        () -> {
                            long[] sum = { 0 };
                            m.forEach((k, v) -> sum[0] += k ^ v);
                            return sum[0];
                        });
            }
            case "long/fastutil" -> {
                var m = new Long2IntRBTreeMap();
                yield new Sorted(i -> m.get(longs[i]), (i, v) -> m.put(longs[i], v), i -> m.remove(longs[i]), i -> {
                    if (probeLongs[i] == Long.MAX_VALUE) {
                        return (int) m.lastLongKey();
                    }
                    Long2IntSortedMap head = m.headMap(probeLongs[i] + 1);
                    return head.isEmpty() ? -1 : (int) head.lastLongKey();
                }, () -> {
                    long sum = 0;
                    for (Long2IntMap.Entry e : Long2IntMaps.fastIterable(m)) {
                        sum += e.getLongKey() ^ e.getIntValue();
                    }
                    return sum;
                });
            }
            case "long/jdk" -> {
                var m = new TreeMap<Long, Integer>();
                yield new Sorted(i -> m.getOrDefault(longs[i], 0), (i, v) -> m.put(longs[i], v),
                        i -> m.remove(longs[i]),
                        i -> {
                            Long floor = m.floorKey(probeLongs[i]);
                            return floor == null ? -1 : (int) (long) floor;
                        },
                        () -> {
                            long sum = 0;
                            for (Map.Entry<Long, Integer> e : m.entrySet()) {
                                sum += e.getKey() ^ e.getValue();
                            }
                            return sum;
                        });
            }
            case "obj/vectra" -> {
                var m = new Obj2IntTreeMap<String>();
                yield new Sorted(i -> m.get(objs[i]), (i, v) -> m.put(objs[i], v), i -> m.remove(objs[i]), i -> {
                    String floor = m.floorKey(probeObjs[i]);
                    return floor == null ? -1 : floor.hashCode();
                }, () -> {
                    long[] sum = { 0 };
                    m.forEach((k, v) -> sum[0] += k.hashCode() ^ v);
                    return sum[0];
                });
            }
            case "obj/redblack" -> {
                var m = new Obj2IntRedBlackMap<String>();
                yield new Sorted(i -> m.get(objs[i]), (i, v) -> m.put(objs[i], v), i -> m.remove(objs[i]), i -> {
                    String floor = m.floorKey(probeObjs[i]);
                    return floor == null ? -1 : floor.hashCode();
                }, () -> {
                    long[] sum = { 0 };
                    m.forEach((k, v) -> sum[0] += k.hashCode() ^ v);
                    return sum[0];
                });
            }
            case "obj/bplus" -> {
                var m = new Obj2IntBPlusTreeMap<String>();
                yield new Sorted(i -> m.get(objs[i]), (i, v) -> m.put(objs[i], v), i -> m.remove(objs[i]), i -> {
                    String floor = m.floorKey(probeObjs[i]);
                    return floor == null ? -1 : floor.hashCode();
                }, () -> {
                    long[] sum = { 0 };
                    m.forEach((k, v) -> sum[0] += k.hashCode() ^ v);
                    return sum[0];
                });
            }
            case "obj/fastutil" -> {
                var m = new Object2IntRBTreeMap<String>();
                yield new Sorted(i -> m.getInt(objs[i]), (i, v) -> m.put(objs[i], v), i -> m.removeInt(objs[i]), i -> {
                    String probe = probeObjs[i];
                    if (m.containsKey(probe)) {
                        return probe.hashCode();
                    }
                    Object2IntSortedMap<String> head = m.headMap(probe);
                    return head.isEmpty() ? -1 : head.lastKey().hashCode();
                }, () -> {
                    long sum = 0;
                    for (Object2IntMap.Entry<String> e : Object2IntMaps.fastIterable(m)) {
                        sum += e.getKey().hashCode() ^ e.getIntValue();
                    }
                    return sum;
                });
            }
            case "obj/jdk" -> {
                var m = new TreeMap<String, Integer>();
                yield new Sorted(i -> m.getOrDefault(objs[i], 0), (i, v) -> m.put(objs[i], v), i -> m.remove(objs[i]),
                        i -> {
                            String floor = m.floorKey(probeObjs[i]);
                            return floor == null ? -1 : floor.hashCode();
                        },
                        () -> {
                            long sum = 0;
                            for (Map.Entry<String, Integer> e : m.entrySet()) {
                                sum += e.getKey().hashCode() ^ e.getValue();
                            }
                            return sum;
                        });
            }
            default -> throw new IllegalArgumentException(key + "/" + impl);
        };
    }

    /**
     * One sorted map under test. Keys are pool indices, and floor queries index the probe pool.
     */
    public record Sorted(IntUnaryOperator lookup,
            Put store,
            IntConsumer delete,
            IntUnaryOperator floor,
            LongSupplier total) {

        int get(int key) {
            return lookup.applyAsInt(key);
        }

        void put(int key, int value) {
            store.put(key, value);
        }

        void remove(int key) {
            delete.accept(key);
        }

        int floorKey(int probe) {
            return floor.applyAsInt(probe);
        }

        long sum() {
            return total.getAsLong();
        }

        interface Put {

            void put(int key, int value);

        }

    }

}
