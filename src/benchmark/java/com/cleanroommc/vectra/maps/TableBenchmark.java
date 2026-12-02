/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.maps;

import com.cleanroommc.vectra.Pools;
import com.cleanroommc.vectra.Queries;
import com.cleanroommc.vectra.table.ints.IntInt2IntHashTable;
import com.cleanroommc.vectra.table.longs.LongLong2IntHashTable;
import com.cleanroommc.vectra.table.objs.ObjObj2IntHashTable;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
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

import java.util.HashMap;
import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;

/**
 * Tables against the usual workarounds, one map keyed by a packed {@code long} or a pair record, and a nested map per
 * row. {@code longlong} cannot pack into one {@code long}, so its packed form is a pair record. Cells come from a square grid, so every row holds many columns. Each trial uses one implementation, so the
 * adapter stays monomorphic.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(value = 1, jvmArgsAppend = { "-Xms4g", "-Xmx4g" })
public class TableBenchmark {

    static final int QUERIES = 1 << 16;

    @Param("80") public int hitRate;

    @Param("42") public long seed;

    @Param({ "16", "4096", "262144" }) public int size;

    @Param({ "intint", "longlong", "objobj" }) public String pair;

    @Param({ "vectra", "packed", "nested", "jdk" }) public String impl;

    private int[] rows;
    private int[] columns;
    private long[] longRows;
    private long[] longColumns;
    private String[] rowNames;
    private String[] columnNames;
    private int[] lookups;
    private Cells table;
    private Cells churnTable;
    private int head;
    private int at;

    private static long pack(int row, int column) {
        return (long) row << 32 | (column & 0xFFFFFFFFL);
    }

    @Setup(Level.Trial)
    public void setup() {
        SplittableRandom random = new SplittableRandom(seed);
        int side = (int) Math.ceil(Math.sqrt(size * 2.0));
        int[] cells = new int[side * side];
        for (int i = 0; i < cells.length; i++) {
            cells[i] = i;
        }
        for (int i = cells.length - 1; i > 0; i--) {
            int r = random.nextInt(i + 1);
            int t = cells[i];
            cells[i] = cells[r];
            cells[r] = t;
        }
        int[] rowIds = Pools.ints(random, side);
        int[] columnIds = Pools.ints(random, side);
        long[] longRowIds = Pools.longs(random, side);
        long[] longColumnIds = Pools.longs(random, side);
        int n = size * 2;
        rows = new int[n];
        columns = new int[n];
        longRows = new long[n];
        longColumns = new long[n];
        rowNames = new String[n];
        columnNames = new String[n];
        for (int i = 0; i < n; i++) {
            int row = cells[i] / side;
            int column = cells[i] % side;
            rows[i] = rowIds[row];
            columns[i] = columnIds[column];
            longRows[i] = longRowIds[row];
            longColumns[i] = longColumnIds[column];
            rowNames[i] = "row" + rows[i];
            columnNames[i] = "column" + columns[i];
        }
        table = fill(size);
        churnTable = fill(size);
        lookups = new int[Queries.length(size)];
        for (int i = 0; i < lookups.length; i++) {
            lookups[i] = Queries.lookup(random, size, rows.length, hitRate);
        }
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public int get() {
        int[] cells = lookups;
        int sum = 0;
        int at = this.at;
        for (int i = 0; i < QUERIES; i++) {
            sum += table.get(cells[at++ & (cells.length - 1)]);
        }
        this.at = at;
        return sum;
    }

    @Benchmark
    public Cells fill() {
        return fill(size);
    }

    private Cells fill(int count) {
        Cells table = table();
        for (int i = 0; i < count; i++) {
            table.put(i, i);
        }
        return table;
    }

    @Benchmark
    @OperationsPerInvocation(QUERIES)
    public void churn() {
        int n = size * 2;
        int h = head;
        for (int i = 0; i < QUERIES; i++) {
            churnTable.remove(h);
            churnTable.put((h + size) % n, i);
            h = h + 1 == n ? 0 : h + 1;
        }
        head = h;
    }

    private Cells table() {
        int[] r = rows;
        int[] c = columns;
        long[] lr = longRows;
        long[] lc = longColumns;
        String[] rn = rowNames;
        String[] cn = columnNames;
        return switch (pair + "/" + impl) {
            case "intint/vectra" -> {
                var t = new IntInt2IntHashTable();
                yield new Cells(i -> t.get(r[i], c[i]), (i, v) -> t.put(r[i], c[i], v), i -> t.remove(r[i], c[i]));
            }
            case "intint/packed" -> {
                var t = new Long2IntOpenHashMap();
                yield new Cells(i -> t.get(pack(r[i], c[i])), (i, v) -> t.put(pack(r[i], c[i]), v), i -> t.remove(pack(
                                r[i], c[i])));
            }
            case "intint/nested" -> {
                var t = new Int2ObjectOpenHashMap<Int2IntOpenHashMap>();
                yield new Cells(i -> {
                    Int2IntOpenHashMap row = t.get(r[i]);
                    return row == null ? 0 : row.get(c[i]);
                }, (i, v) -> t.computeIfAbsent(r[i], _ -> new Int2IntOpenHashMap()).put(c[i], v), i -> {
                    Int2IntOpenHashMap row = t.get(r[i]);
                    if (row != null) {
                        row.remove(c[i]);
                        if (row.isEmpty()) {
                            t.remove(r[i]);
                        }
                    }
                });
            }
            case "intint/jdk" -> {
                var t = new HashMap<Long, Integer>();
                yield new Cells(i -> t.getOrDefault(pack(r[i], c[i]), 0), (i, v) -> t.put(pack(r[i], c[i]), v),
                        i -> t.remove(pack(r[i], c[i])));
            }
            case "longlong/vectra" -> {
                var t = new LongLong2IntHashTable();
                yield new Cells(i -> t.get(lr[i], lc[i]), (i, v) -> t.put(lr[i], lc[i], v), i -> t.remove(lr[i],
                                lc[i]));
            }
            case "longlong/packed" -> {
                var t = new Object2IntOpenHashMap<LongPair>();
                yield new Cells(i -> t.getInt(new LongPair(lr[i], lc[i])), (i, v) -> t.put(new LongPair(lr[i], lc[i]),
                                v),
                        i -> t.removeInt(new LongPair(lr[i], lc[i])));
            }
            case "longlong/nested" -> {
                var t = new Long2ObjectOpenHashMap<Long2IntOpenHashMap>();
                yield new Cells(i -> {
                    Long2IntOpenHashMap row = t.get(lr[i]);
                    return row == null ? 0 : row.get(lc[i]);
                }, (i, v) -> t.computeIfAbsent(lr[i], _ -> new Long2IntOpenHashMap()).put(lc[i], v), i -> {
                    Long2IntOpenHashMap row = t.get(lr[i]);
                    if (row != null) {
                        row.remove(lc[i]);
                        if (row.isEmpty()) {
                            t.remove(lr[i]);
                        }
                    }
                });
            }
            case "longlong/jdk" -> {
                var t = new HashMap<LongPair, Integer>();
                yield new Cells(i -> t.getOrDefault(new LongPair(lr[i], lc[i]), 0), (i, v) -> t.put(new LongPair(lr[i],
                                        lc[i]),
                                v),
                        i -> t.remove(new LongPair(lr[i], lc[i])));
            }
            case "objobj/vectra" -> {
                var t = new ObjObj2IntHashTable<String, String>();
                yield new Cells(i -> t.get(rn[i], cn[i]), (i, v) -> t.put(rn[i], cn[i], v), i -> t.remove(rn[i],
                                cn[i]));
            }
            case "objobj/packed" -> {
                var t = new Object2IntOpenHashMap<Pair>();
                yield new Cells(i -> t.getInt(new Pair(rn[i], cn[i])), (i, v) -> t.put(new Pair(rn[i], cn[i]), v),
                        i -> t.removeInt(new Pair(rn[i], cn[i])));
            }
            case "objobj/nested" -> {
                var t = new HashMap<String, Object2IntOpenHashMap<String>>();
                yield new Cells(i -> {
                    Object2IntOpenHashMap<String> row = t.get(rn[i]);
                    return row == null ? 0 : row.getInt(cn[i]);
                }, (i, v) -> t.computeIfAbsent(rn[i], _ -> new Object2IntOpenHashMap<>()).put(cn[i], v), i -> {
                    Object2IntOpenHashMap<String> row = t.get(rn[i]);
                    if (row != null) {
                        row.removeInt(cn[i]);
                        if (row.isEmpty()) {
                            t.remove(rn[i]);
                        }
                    }
                });
            }
            case "objobj/jdk" -> {
                var t = new HashMap<Pair, Integer>();
                yield new Cells(i -> t.getOrDefault(new Pair(rn[i], cn[i]), 0), (i, v) -> t.put(new Pair(rn[i], cn[i]),
                                v),
                        i -> t.remove(new Pair(rn[i], cn[i])));
            }
            default -> throw new IllegalArgumentException(pair + "/" + impl);
        };
    }

    private record Pair(String row, String column) { }

    private record LongPair(long row, long column) { }

    /**
     * One table under test, addressed by the index of a cell in the pool.
     */
    public record Cells(Get lookup, Put store, Remove delete) {

        int get(int cell) {
            return lookup.get(cell);
        }

        void put(int cell, int value) {
            store.put(cell, value);
        }

        void remove(int cell) {
            delete.remove(cell);
        }

        interface Get {

            int get(int cell);

        }

        interface Put {

            void put(int cell, int value);

        }

        interface Remove {

            void remove(int cell);

        }

    }

}
