/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.Pools;
import com.cleanroommc.vectra.Queries;
import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.concurrent.ints.ConcurrentInt2IntHashMap;
import com.cleanroommc.vectra.concurrent.ints.ConcurrentInt2LongHashMap;
import com.cleanroommc.vectra.concurrent.ints.ConcurrentInt2ObjHashMap;
import com.cleanroommc.vectra.concurrent.ints.ConcurrentIntHashSet;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2IntHashMap;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2LongHashMap;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLong2ObjHashMap;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLongHashSet;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObj2IntHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObj2LongHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObj2ObjHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObjHashSet;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentWeakObj2IntHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentWeakObj2LongHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentWeakObj2ObjHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentWeakObjHashSet;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentRef2IntHashMap;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentRef2LongHashMap;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentRef2ObjHashMap;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentRefHashSet;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentWeakRef2IntHashMap;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentWeakRef2LongHashMap;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentWeakRef2ObjHashMap;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentWeakRefHashSet;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntMaps;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2LongMap;
import it.unimi.dsi.fastutil.ints.Int2LongMaps;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.ints.IntSets;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntMaps;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongMaps;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongMaps;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntMaps;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2LongMap;
import it.unimi.dsi.fastutil.objects.Reference2LongMaps;
import it.unimi.dsi.fastutil.objects.Reference2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceSet;
import it.unimi.dsi.fastutil.objects.ReferenceSets;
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
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.ThreadParams;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.LongFunction;

/**
 * Shared maps, against {@link ConcurrentHashMap} and fastutil behind {@code synchronize}. Scores are
 * throughput across all threads.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
@Threads(8)
public class ConcurrentMapBenchmark {

    static final int OPS = 1024;

    @Param("80") public int hitRate;

    @Param("42") public long seed;

    @Param({ "16", "4096", "65536", "1048576" }) public int size;

    @Param({ "vectra", "chm", "fastutil" }) public String impl;

    /**
     * Sets answer {@code get} with {@code contains} and have no {@code addAndGet}. {@code long2} keys are random. {@code pos2} keys are packed positions on the same {@code long} maps.
     * {@code obj2} names are numbered, so their hash codes run in sequence. {@code name2} names on the same {@code Obj}
     * maps are random.
     */
    @Param({ "int2int", "long2int", "obj2obj", "name2obj", "ref2obj" }) public String pair;

    Table map;
    long[] keys;

    // Object keys, indexed by the long key so every pair shares one cursor
    Object[] objs;

    /**
     * Spreads an index over packed block coordinates, so long keys differ mostly in their high bits. The first 65,536
     * have 4,096 distinct {@link Long#hashCode} values, which makes this a collision workload for
     * {@link ConcurrentHashMap}. It says nothing about maps of arbitrary keys.
     */
    static long pos(int i) {
        return (long) (i & 0xFFF) << 38 | (long) (i >>> 12 & 0x3FFF) << 12 | i >>> 26;
    }

    private static Table chmInt(LongFunction<Object> key) {
        ConcurrentHashMap<Object, Integer> m = new ConcurrentHashMap<>();
        return new Table(m::size, k -> m.getOrDefault(key.apply(k), 0), (k, v) -> m.put(key.apply(k), v),
                k -> m.remove(key.apply(k)), (k, d) -> m.merge(key.apply(k), d, Integer::sum));
    }

    private static Table chmLong(LongFunction<Object> key) {
        ConcurrentHashMap<Object, Long> m = new ConcurrentHashMap<>();
        return new Table(m::size, k -> (int) (long) m.getOrDefault(key.apply(k), 0L), (k, v) -> m.put(key.apply(k),
                        (long) v),
                k -> m.remove(key.apply(k)), (k, d) -> (int) (long) m.merge(key.apply(k), (long) d, Long::sum));
    }

    @Setup
    public void setup() {
        keys = new long[size * 2];
        objs = new Object[keys.length];
        SplittableRandom random = new SplittableRandom(seed);
        int[] ints = pair.startsWith("int") ? Pools.ints(random, keys.length) : null;
        long[] longs = pair.startsWith("long") ? Pools.longs(random, keys.length) : null;
        String[] names = pair.startsWith("name2") ? Pools.names(Pools.longs(random, keys.length)) : null;
        for (int i = 0; i < keys.length; i++) {
            if (ints != null) {
                keys[i] = ints[i];
            } else if (longs != null) {
                keys[i] = longs[i];
            } else if (pair.startsWith("pos2")) {
                keys[i] = pos(i + 1);
            } else {
                keys[i] = i;
                objs[i] = names != null
                        ? names[i]
                        : pair.replace("weak", "").startsWith("obj") ? "minecraft:block_" + i : new Object();
            }
        }
        map = table();
        for (int i = 0; i < size; i++) {
            map.put(keys[i], i);
        }
        if (pair.equals("obj2objEqual")) {
            // Keep equal lookup keys distinct from the stored instances, with separate backing arrays.
            for (int i = 0; i < size; i++) {
                objs[i] = new String(((String) objs[i]).toCharArray());
            }
        }
    }

    /**
     * Fails a run whose workload changed the number of entries.
     */
    @TearDown(Level.Iteration)
    public void check() {
        if (map.size() != size) {
            throw new IllegalStateException("Expected " + size + " entries: " + map.size());
        }
    }

    @Benchmark
    @OperationsPerInvocation(OPS)
    public int get(Cursor cursor) {
        int sum = 0;
        long[] lookups = cursor.lookups;
        int next = cursor.next;
        for (int i = 0; i < OPS; i++) {
            sum += map.get(lookups[next++ & (lookups.length - 1)]);
        }
        cursor.next = next;
        return sum;
    }

    // Counter updates spread over the whole map
    @Benchmark
    @OperationsPerInvocation(OPS)
    public int addAndGet(Cursor cursor) {
        int sum = 0;
        long[] hits = cursor.hits;
        int next = cursor.next;
        for (int i = 0; i < OPS; i++) {
            sum += map.addAndGet(hits[next++ & (hits.length - 1)], 1);
        }
        cursor.next = next;
        return sum;
    }

    // Counter updates on 16 keys, so threads collide on the same entries
    @Benchmark
    @OperationsPerInvocation(OPS)
    public int hotAddAndGet(Cursor cursor) {
        int sum = 0;
        long[] keys = this.keys;
        int next = cursor.next;
        for (int i = 0; i < OPS; i++) {
            sum += map.addAndGet(keys[next++ & 15], 1);
        }
        cursor.next = next;
        return sum;
    }

    // Nine reads to one counter update
    @Benchmark
    @OperationsPerInvocation(OPS)
    public int mixed(Cursor cursor) {
        int sum = 0;
        long[] hits = cursor.hits;
        long[] lookups = cursor.lookups;
        int next = cursor.next;
        for (int i = 0; i < OPS; i++) {
            int index = next++ & (hits.length - 1);
            sum += i % 10 == 0 ? map.addAndGet(hits[index], 1) : map.get(lookups[index]);
        }
        cursor.next = next;
        return sum;
    }

    // Each thread removes keys it owns and puts the same key back, so a map may revive the slot
    @Benchmark
    @OperationsPerInvocation(OPS)
    public void revive(Cursor cursor) {
        long[] owned = cursor.owned;
        int live = owned.length / 2;
        int turn = cursor.turn;
        for (int i = 0; i < OPS; i++) {
            long key = owned[turn];
            map.remove(key);
            map.put(key, i);
            turn = turn + 1 == live ? 0 : turn + 1;
        }
        cursor.turn = turn;
    }

    // Each thread replaces its oldest key with one that is absent, so the map keeps its size while its keys change
    @Benchmark
    @OperationsPerInvocation(OPS)
    public void churn(Cursor cursor) {
        long[] owned = cursor.owned;
        int live = owned.length / 2;
        int turn = cursor.turn;
        for (int i = 0; i < OPS; i++) {
            map.remove(owned[turn]);
            map.put(owned[turn < live ? turn + live : turn - live], i);
            turn = turn + 1 == owned.length ? 0 : turn + 1;
        }
        cursor.turn = turn;
    }

    private Table table() {
        Object[] o = objs;
        if (pair.startsWith("weak")) {
            return weak();
        }
        if (pair.endsWith("set")) {
            return set();
        }
        if (impl.equals("chm")) {
            LongFunction<Object> key = pair.startsWith("int2")
                    ? k -> (int) k
                    : pair.startsWith("long2") || pair.startsWith("pos2") ? k -> k : k -> o[(int) k];
            return pair.endsWith("2long") ? chmLong(key) : chmInt(key);
        }
        return switch (pair.replace("pos2", "long2").replace("name2", "obj2") + "/" + impl) {
            case "int2int/vectra" -> {
                var m = new ConcurrentInt2IntHashMap();
                yield new Table(m::size, k -> m.get((int) k), (k, v) -> m.put((int) k, v), k -> m.remove((int) k), (k,
                                d) -> m.addAndGet((int) k, d));
            }
            case "int2int/fastutil" -> {
                Int2IntMap m = Int2IntMaps.synchronize(new Int2IntOpenHashMap());
                yield new Table(m::size, k -> m.get((int) k), (k, v) -> m.put((int) k, v), k -> m.remove((int) k), (k,
                                d) -> m.mergeInt((int) k, d, Integer::sum));
            }
            case "long2int/vectra" -> {
                var m = new ConcurrentLong2IntHashMap();
                yield new Table(m::size, m::get, m::put, m::remove, m::addAndGet);
            }
            case "long2int/fastutil" -> {
                Long2IntMap m = Long2IntMaps.synchronize(new Long2IntOpenHashMap());
                yield new Table(m::size, m::get, m::put, m::remove, (k, d) -> m.mergeInt(k, d, Integer::sum));
            }
            case "int2long/vectra" -> {
                var m = new ConcurrentInt2LongHashMap();
                yield new Table(m::size, k -> (int) m.get((int) k), (k, v) -> m.put((int) k, v), k -> m.remove((int) k),
                        (k, d) -> (int) m.addAndGet((int) k, d));
            }
            case "int2long/fastutil" -> {
                Int2LongMap m = Int2LongMaps.synchronize(new Int2LongOpenHashMap());
                yield new Table(m::size, k -> (int) m.get((int) k), (k, v) -> m.put((int) k, v), k -> m.remove((int) k),
                        (k, d) -> (int) m.mergeLong((int) k, d, Long::sum));
            }
            case "long2long/vectra" -> {
                var m = new ConcurrentLong2LongHashMap();
                yield new Table(m::size, k -> (int) m.get(k), m::put, m::remove, (k, d) -> (int) m.addAndGet(k, d));
            }
            case "long2long/fastutil" -> {
                Long2LongMap m = Long2LongMaps.synchronize(new Long2LongOpenHashMap());
                yield new Table(m::size, k -> (int) m.get(k), m::put, m::remove, (k, d) -> (int) m.mergeLong(k, d,
                                Long::sum));
            }
            case "int2obj/vectra" -> {
                var m = new ConcurrentInt2ObjHashMap<Integer>();
                yield new Table(m::size, k -> m.getOrDefault((int) k, 0), (k, v) -> m.put((int) k, v),
                        k -> m.remove((int) k), (k, d) -> m.merge((int) k, d, Integer::sum));
            }
            case "int2obj/fastutil" -> {
                Int2ObjectMap<Integer> m = Int2ObjectMaps.synchronize(new Int2ObjectOpenHashMap<>());
                yield new Table(m::size, k -> m.getOrDefault((int) k, (Integer) 0), (k, v) -> m.put((int) k,
                                (Integer) v),
                        k -> m.remove((int) k), (k, d) -> m.merge((int) k, (Integer) d, Integer::sum));
            }
            case "long2obj/vectra" -> {
                var m = new ConcurrentLong2ObjHashMap<Integer>();
                yield new Table(m::size, k -> m.getOrDefault(k, 0), (k, v) -> m.put(k, v), m::remove, (k, d) -> m.merge(
                                k, d, Integer::sum));
            }
            case "long2obj/fastutil" -> {
                Long2ObjectMap<Integer> m = Long2ObjectMaps.synchronize(new Long2ObjectOpenHashMap<>());
                yield new Table(m::size, k -> m.getOrDefault(k, (Integer) 0), (k, v) -> m.put(k, (Integer) v),
                        m::remove, (k, d) -> m.merge(k, (Integer) d, Integer::sum));
            }
            case "obj2int/vectra" -> {
                var m = new ConcurrentObj2IntHashMap<>();
                yield new Table(m::size, k -> m.get(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> m.addAndGet(o[(int) k], d));
            }
            case "obj2int/fastutil" -> {
                Object2IntMap<Object> m = Object2IntMaps.synchronize(new Object2IntOpenHashMap<>());
                yield new Table(m::size, k -> m.getInt(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.removeInt(o[(int) k]), (k, d) -> m.mergeInt(o[(int) k], d, Integer::sum));
            }
            case "obj2long/vectra" -> {
                var m = new ConcurrentObj2LongHashMap<>();
                yield new Table(m::size, k -> (int) m.get(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> (int) m.addAndGet(o[(int) k], d));
            }
            case "obj2long/fastutil" -> {
                Object2LongMap<Object> m = Object2LongMaps.synchronize(new Object2LongOpenHashMap<>());
                yield new Table(m::size, k -> (int) m.getLong(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.removeLong(o[(int) k]), (k, d) -> (int) m.mergeLong(o[(int) k], d, Long::sum));
            }
            case "obj2obj/vectra", "obj2objEqual/vectra" -> {
                var m = new ConcurrentObj2ObjHashMap<Object, Integer>();
                yield new Table(m::size, k -> m.getOrDefault(o[(int) k], 0), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> m.merge(o[(int) k], d, Integer::sum));
            }
            case "obj2obj/fastutil", "obj2objEqual/fastutil" -> {
                Object2ObjectMap<Object, Integer> m = Object2ObjectMaps.synchronize(new Object2ObjectOpenHashMap<>());
                yield new Table(m::size, k -> m.getOrDefault(o[(int) k], 0), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> m.merge(o[(int) k], d, Integer::sum));
            }
            case "ref2int/vectra" -> {
                var m = new ConcurrentRef2IntHashMap<>();
                yield new Table(m::size, k -> m.get(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> m.addAndGet(o[(int) k], d));
            }
            case "ref2int/fastutil" -> {
                Reference2IntMap<Object> m = Reference2IntMaps.synchronize(new Reference2IntOpenHashMap<>());
                yield new Table(m::size, k -> m.getInt(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.removeInt(o[(int) k]), (k, d) -> m.mergeInt(o[(int) k], d, Integer::sum));
            }
            case "ref2long/vectra" -> {
                var m = new ConcurrentRef2LongHashMap<>();
                yield new Table(m::size, k -> (int) m.get(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> (int) m.addAndGet(o[(int) k], d));
            }
            case "ref2long/fastutil" -> {
                Reference2LongMap<Object> m = Reference2LongMaps.synchronize(new Reference2LongOpenHashMap<>());
                yield new Table(m::size, k -> (int) m.getLong(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.removeLong(o[(int) k]), (k, d) -> (int) m.mergeLong(o[(int) k], d, Long::sum));
            }
            case "ref2obj/vectra" -> {
                var m = new ConcurrentRef2ObjHashMap<Object, Integer>();
                yield new Table(m::size, k -> m.getOrDefault(o[(int) k], 0), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> m.merge(o[(int) k], d, Integer::sum));
            }
            case "ref2obj/fastutil" -> {
                Reference2ObjectMap<Object, Integer> m = Reference2ObjectMaps.synchronize(new Reference2ObjectOpenHashMap<>());
                yield new Table(m::size, k -> m.getOrDefault(o[(int) k], 0), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> m.merge(o[(int) k], d, Integer::sum));
            }
            default -> throw new IllegalArgumentException(pair + "/" + impl);
        };
    }

    private Table set() {
        Object[] o = objs;
        Table.Add none = (_, _) -> {
            throw new UnsupportedOperationException();
        };
        return switch (pair + "/" + impl) {
            case "intset/vectra" -> {
                var s = new ConcurrentIntHashSet();
                yield new Table(s::size, k -> s.contains((int) k) ? 1 : 0, (k, _) -> s.add((int) k),
                        k -> s.removeValue((int) k), none);
            }
            case "longset/vectra" -> {
                var s = new ConcurrentLongHashSet();
                yield new Table(s::size, k -> s.contains(k) ? 1 : 0, (k, _) -> s.add(k), s::removeValue, none);
            }
            case "objset/vectra" -> objSet(new ConcurrentObjHashSet<>(), none);
            case "refset/vectra" -> objSet(new ConcurrentRefHashSet<>(), none);
            case "intset/chm" -> {
                Set<Integer> s = ConcurrentHashMap.newKeySet();
                yield new Table(s::size, k -> s.contains((int) k) ? 1 : 0, (k, _) -> s.add((int) k),
                        k -> s.remove((int) k), none);
            }
            case "longset/chm" -> {
                Set<Long> s = ConcurrentHashMap.newKeySet();
                yield new Table(s::size, k -> s.contains(k) ? 1 : 0, (k, _) -> s.add(k), s::remove, none);
            }
            case "objset/chm", "refset/chm" -> {
                Set<Object> s = ConcurrentHashMap.newKeySet();
                yield new Table(s::size, k -> s.contains(o[(int) k]) ? 1 : 0, (k, _) -> s.add(o[(int) k]),
                        k -> s.remove(o[(int) k]), none);
            }
            case "intset/fastutil" -> {
                IntSet s = IntSets.synchronize(new IntOpenHashSet());
                yield new Table(s::size, k -> s.contains((int) k) ? 1 : 0, (k, _) -> s.add((int) k),
                        k -> s.remove((int) k), none);
            }
            case "longset/fastutil" -> {
                LongSet s = LongSets.synchronize(new LongOpenHashSet());
                yield new Table(s::size, k -> s.contains(k) ? 1 : 0, (k, _) -> s.add(k), s::remove, none);
            }
            case "objset/fastutil" -> {
                ObjectSet<Object> s = ObjectSets.synchronize(new ObjectOpenHashSet<>());
                yield new Table(s::size, k -> s.contains(o[(int) k]) ? 1 : 0, (k, _) -> s.add(o[(int) k]),
                        k -> s.remove(o[(int) k]), none);
            }
            case "refset/fastutil" -> {
                ReferenceSet<Object> s = ReferenceSets.synchronize(new ReferenceOpenHashSet<>());
                yield new Table(s::size, k -> s.contains(o[(int) k]) ? 1 : 0, (k, _) -> s.add(o[(int) k]),
                        k -> s.remove(o[(int) k]), none);
            }
            default -> throw new IllegalArgumentException(pair + "/" + impl);
        };
    }

    private Table weak() {
        Object[] o = objs;
        return switch (pair + "/" + impl) {
            case "weakobj2int/vectra" -> {
                var m = new ConcurrentWeakObj2IntHashMap<>();
                yield new Table(m::size, k -> m.get(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> m.addAndGet(o[(int) k], d));
            }
            case "weakref2int/vectra" -> {
                var m = new ConcurrentWeakRef2IntHashMap<>();
                yield new Table(m::size, k -> m.get(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> m.addAndGet(o[(int) k], d));
            }
            case "weakobj2long/vectra" -> {
                var m = new ConcurrentWeakObj2LongHashMap<>();
                yield new Table(m::size, k -> (int) m.get(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> (int) m.addAndGet(o[(int) k], d));
            }
            case "weakref2long/vectra" -> {
                var m = new ConcurrentWeakRef2LongHashMap<>();
                yield new Table(m::size, k -> (int) m.get(o[(int) k]), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> (int) m.addAndGet(o[(int) k], d));
            }
            case "weakobj2obj/vectra" -> {
                var m = new ConcurrentWeakObj2ObjHashMap<Object, Integer>();
                yield new Table(m::size, k -> m.getOrDefault(o[(int) k], 0), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> m.merge(o[(int) k], d, Integer::sum));
            }
            case "weakref2obj/vectra" -> {
                var m = new ConcurrentWeakRef2ObjHashMap<Object, Integer>();
                yield new Table(m::size, k -> m.getOrDefault(o[(int) k], 0), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> m.merge(o[(int) k], d, Integer::sum));
            }
            case "weakobjset/vectra" -> objSet(new ConcurrentWeakObjHashSet<>(), null);
            case "weakrefset/vectra" -> objSet(new ConcurrentWeakRefHashSet<>(), null);
            case "weakobj2long/jdk", "weakref2long/jdk" -> {
                Map<Object, Long> m = Collections.synchronizedMap(new WeakHashMap<>());
                yield new Table(m::size, k -> (int) (long) m.getOrDefault(o[(int) k], 0L), (k, v) -> m.put(o[(int) k],
                                (long) v),
                        k -> m.remove(o[(int) k]), (k, d) -> (int) (long) m.merge(o[(int) k], (long) d, Long::sum));
            }
            case "weakobjset/jdk", "weakrefset/jdk" -> {
                Set<Object> s = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
                yield new Table(s::size, k -> s.contains(o[(int) k]) ? 1 : 0, (k, _) -> s.add(o[(int) k]),
                        k -> s.remove(o[(int) k]), null);
            }
            default -> {
                if (!impl.equals("jdk")) {
                    throw new IllegalArgumentException(pair + "/" + impl);
                }
                Map<Object, Integer> m = Collections.synchronizedMap(new WeakHashMap<>());
                yield new Table(m::size, k -> m.getOrDefault(o[(int) k], 0), (k, v) -> m.put(o[(int) k], v),
                        k -> m.remove(o[(int) k]), (k, d) -> m.merge(o[(int) k], d, Integer::sum));
            }
        };
    }

    private Table objSet(ObjSet<Object> s, Table.Add none) {
        Object[] o = objs;
        return new Table(s::size, k -> s.contains(o[(int) k]) ? 1 : 0, (k, _) -> s.add(o[(int) k]),
                k -> s.remove(o[(int) k]), none);
    }

    /**
     * One thread's keys and position. The benchmarks keep the position in a local while they loop. A field written on
     * every operation can share a cache line with the map, depending on where the collector puts both, and that costs
     * up to three quarters of the throughput.
     */
    @State(Scope.Thread)
    public static class Cursor {

        long[] hits;
        long[] lookups;

        /**
         * Keys no other thread touches. The first half starts in the map and the second half outside it.
         */
        long[] owned;
        int next;
        int turn;

        @Setup
        public void setup(ConcurrentMapBenchmark bench, ThreadParams params) {
            SplittableRandom random = new SplittableRandom(params.getThreadIndex());
            hits = new long[Queries.length(bench.size)];
            for (int i = 0; i < hits.length; i++) {
                hits[i] = bench.keys[random.nextInt(bench.size)];
            }
            lookups = new long[hits.length];
            for (int i = 0; i < lookups.length; i++) {
                lookups[i] = bench.keys[Queries.lookup(random, bench.size, bench.keys.length, bench.hitRate)];
            }
            int share = bench.size / params.getThreadCount();
            int first = params.getThreadIndex() * share;
            owned = new long[share * 2];
            System.arraycopy(bench.keys, first, owned, 0, share);
            System.arraycopy(bench.keys, bench.size + first, owned, share, share);
        }

    }

}
