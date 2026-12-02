/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.api.map.bytes.Byte2IntMap;
import com.cleanroommc.vectra.api.table.ints.IntInt2BooleanTable;
import com.cleanroommc.vectra.list.booleans.StampedBooleanList;
import com.cleanroommc.vectra.map.bytes.Byte2IntHashMap;
import com.cleanroommc.vectra.map.chars.Char2IntHashMap;
import com.cleanroommc.vectra.map.doubles.Double2IntHashMap;
import com.cleanroommc.vectra.map.floats.Float2IntHashMap;
import com.cleanroommc.vectra.map.ints.Int2BooleanHashMap;
import com.cleanroommc.vectra.map.shorts.Short2IntHashMap;
import com.cleanroommc.vectra.table.ints.IntInt2BooleanHashTable;

import it.unimi.dsi.fastutil.booleans.BooleanArrayList;
import it.unimi.dsi.fastutil.booleans.BooleanLists;
import it.unimi.dsi.fastutil.bytes.Byte2IntOpenHashMap;
import it.unimi.dsi.fastutil.chars.Char2IntOpenHashMap;
import it.unimi.dsi.fastutil.doubles.Double2IntOpenHashMap;
import it.unimi.dsi.fastutil.floats.Float2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2IntOpenHashMap;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(1)
public class PrimitiveMapBenchmark {

    private final int[] queries = new int[65536];

    @Param({ "64", "256" }) public int width;

    @Param({ "vectra", "fastutil", "jdk" }) public String impl;
    private IntUnaryOperator bytes;
    private IntUnaryOperator shorts;
    private IntUnaryOperator chars;
    private IntUnaryOperator floats;
    private IntUnaryOperator doubles;
    private IntPredicate flip;
    private IntPredicate edit;
    private IntPredicate cell;
    private int next;

    @Setup
    public void setup() {
        var random = new SplittableRandom(42);
        int size = width * width;
        for (int i = 0; i < queries.length; i++) {
            queries[i] = random.nextInt(size);
        }
        switch (impl) {
            case "vectra", "frozen" -> {
                var byteMap = new Byte2IntHashMap();
                var shortMap = new Short2IntHashMap();
                var charMap = new Char2IntHashMap();
                var floatMap = new Float2IntHashMap();
                var doubleMap = new Double2IntHashMap();
                var flags = new Int2BooleanHashMap();
                var list = new StampedBooleanList();
                var table = new IntInt2BooleanHashTable();
                for (int i = 0; i < width; i++) {
                    byteMap.put((byte) i, i);
                }
                for (int i = 0; i < size; i++) {
                    shortMap.put((short) i, i);
                    charMap.put((char) i, i);
                    floatMap.put(i * 0.125F, i);
                    doubleMap.put(i * 0.125, i);
                    boolean value = random.nextBoolean();
                    flags.put(i, value);
                    list.add(value);
                    table.put(i / width, i % width, value);
                }
                boolean frozen = impl.equals("frozen");
                Byte2IntMap lookup = frozen ? Byte2IntMap.copyOf(byteMap) : byteMap;
                IntInt2BooleanTable cells = frozen ? IntInt2BooleanTable.copyOf(table) : table;
                bytes = i -> lookup.get((byte) i);
                cell = i -> cells.get(i / width, i % width);
                flip = flags::flip;
                shorts = i -> shortMap.get((short) i);
                chars = i -> charMap.get((char) i);
                floats = i -> floatMap.get(i * 0.125F);
                doubles = i -> doubleMap.get(i * 0.125);
                edit = i -> {
                    boolean old = list.removeAt(i);
                    list.add(i, !old);
                    return old;
                };
            }
            case "fastutil" -> {
                var byteMap = new Byte2IntOpenHashMap();
                var shortMap = new Short2IntOpenHashMap();
                var charMap = new Char2IntOpenHashMap();
                var floatMap = new Float2IntOpenHashMap();
                var doubleMap = new Double2IntOpenHashMap();
                var flags = new Int2BooleanOpenHashMap();
                var list = BooleanLists.synchronize(new BooleanArrayList());
                var table = new Long2BooleanOpenHashMap();
                for (int i = 0; i < width; i++) {
                    byteMap.put((byte) i, i);
                }
                for (int i = 0; i < size; i++) {
                    shortMap.put((short) i, i);
                    charMap.put((char) i, i);
                    floatMap.put(i * 0.125F, i);
                    doubleMap.put(i * 0.125, i);
                    boolean value = random.nextBoolean();
                    flags.put(i, value);
                    list.add(value);
                    table.put((long) (i / width) << 32 | i % width, value);
                }
                bytes = i -> byteMap.get((byte) i);
                cell = i -> table.get((long) (i / width) << 32 | i % width);
                flip = i -> flags.compute(i, (_, value) -> !value);
                shorts = i -> shortMap.get((short) i);
                chars = i -> charMap.get((char) i);
                floats = i -> floatMap.get(i * 0.125F);
                doubles = i -> doubleMap.get(i * 0.125);
                edit = i -> {
                    boolean old = list.removeBoolean(i);
                    list.add(i, !old);
                    return old;
                };
            }
            case "jdk" -> {
                var byteMap = new HashMap<Byte, Integer>();
                var shortMap = new HashMap<Short, Integer>();
                var charMap = new HashMap<Character, Integer>();
                var floatMap = new HashMap<Float, Integer>();
                var doubleMap = new HashMap<Double, Integer>();
                var flags = new HashMap<Integer, Boolean>();
                var list = Collections.synchronizedList(new ArrayList<Boolean>());
                var table = new HashMap<Long, Boolean>();
                for (int i = 0; i < width; i++) {
                    byteMap.put((byte) i, i);
                }
                for (int i = 0; i < size; i++) {
                    shortMap.put((short) i, i);
                    charMap.put((char) i, i);
                    floatMap.put(i * 0.125F, i);
                    doubleMap.put(i * 0.125, i);
                    boolean value = random.nextBoolean();
                    flags.put(i, value);
                    list.add(value);
                    table.put((long) (i / width) << 32 | i % width, value);
                }
                bytes = i -> byteMap.get((byte) i);
                cell = i -> table.get((long) (i / width) << 32 | i % width);
                flip = i -> flags.compute(i, (_, value) -> !value);
                shorts = i -> shortMap.get((short) i);
                chars = i -> charMap.get((char) i);
                floats = i -> floatMap.get(i * 0.125F);
                doubles = i -> doubleMap.get(i * 0.125);
                edit = i -> {
                    boolean old = list.remove(i);
                    list.add(i, !old);
                    return old;
                };
            }
            default -> throw new IllegalArgumentException(impl);
        }
    }

    @Benchmark
    public int byteGet() {
        return bytes.applyAsInt(query() % width);
    }

    @Benchmark
    public int shortGet() {
        return shorts.applyAsInt(query());
    }

    @Benchmark
    public int charGet() {
        return chars.applyAsInt(query());
    }

    @Benchmark
    public int floatGet() {
        return floats.applyAsInt(query());
    }

    @Benchmark
    public int doubleGet() {
        return doubles.applyAsInt(query());
    }

    @Benchmark
    public boolean flip() {
        return flip.test(query());
    }

    @Benchmark
    public boolean editList() {
        return edit.test(query());
    }

    @Benchmark
    public boolean tableGet() {
        return cell.test(query());
    }

    private int query() {
        return queries[next++ & (queries.length - 1)];
    }

}
