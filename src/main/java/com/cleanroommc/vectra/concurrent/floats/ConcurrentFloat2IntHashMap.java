/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.floats;

import com.cleanroommc.vectra.api.function.FloatIntConsumer;
import com.cleanroommc.vectra.api.function.FloatIntPredicate;
import com.cleanroommc.vectra.api.function.FloatIntToIntFunction;
import com.cleanroommc.vectra.api.function.FloatToIntFunction;
import com.cleanroommc.vectra.api.map.floats.Float2IntCursor;
import com.cleanroommc.vectra.api.map.floats.Float2IntMap;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.floats.Float2IntMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

/**
 * Concurrent {@link Float2IntMap}. Every operation on a single key is atomic and linearizable, and lookups never block.
 * Updates are CAS loops that only wait while another thread allocates a larger table or runs a mapping function for the
 * same key.
 *
 * <p>Keys and value words sit side by side in one {@code long[]}. A key is written once into its slot and stays there
 * until the table is replaced, so removal leaves the key behind with a tombstone value. Each update is one CAS on the
 * value word. Growth copies live entries into a larger table, and threads that run into a copy help finish it in
 * chunks.
 *
 * <p>The mapping functions of {@code updateAndGet}, {@code computeIfAbsent}, {@code merge} and the like run once per
 * call. Other writes to the key wait for them, and lookups still see the value from before.
 *
 * <p>{@code size}, {@code forEach}, {@code clear}, cursors and streams are weakly consistent. Cursors and streams
 * traverse a snapshot taken when they are created.
 */
public final class ConcurrentFloat2IntHashMap extends ConcurrentFloatHashCore implements Float2IntMap {

    /**
     * Creates an empty map.
     */
    public ConcurrentFloat2IntHashMap() {
        super(Linear.DEFAULT_CAPACITY);
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before it resizes.
     *
     * <p>A very large {@code expectedSize} is capped at the maximum table size.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public ConcurrentFloat2IntHashMap(int expectedSize) {
        super(Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentFloat2IntHashMap(Float2IntMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int get(float key) {
        return (int) lookup(key);
    }

    @Override
    public int getOrDefault(float key, int fallback) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? (int) v : fallback;
    }

    @Override
    public OptionalInt getOptional(float key) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? OptionalInt.of((int) v) : OptionalInt.empty();
    }

    @Override
    public boolean containsKey(float key) {
        return (lookup(key) & LIVE) != 0;
    }

    @Override
    public boolean containsValue(int value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public int put(float key, int value) {
        return write(key, PUT, value, null);
    }

    @Override
    public int putIfAbsent(float key, int value) {
        return write(key, PUT_IF_ABSENT, value, null);
    }

    @Override
    public int remove(float key) {
        return write(key, REMOVE, 0, null);
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public int addAndGet(float key, int delta) {
        return write(key, ADD_AND_GET, delta, null);
    }

    @Override
    public int getAndAdd(float key, int delta) {
        return write(key, GET_AND_ADD, delta, null);
    }

    @Override
    public int updateAndGet(float key, IntUnaryOperator update) {
        return write(key, UPDATE_AND_GET, 0, update);
    }

    @Override
    public int getAndUpdate(float key, IntUnaryOperator update) {
        return write(key, GET_AND_UPDATE, 0, update);
    }

    @Override
    public int computeIfAbsent(float key, FloatToIntFunction mapping) {
        return write(key, COMPUTE_IF_ABSENT, 0, mapping);
    }

    @Override
    public int computeIfPresent(float key, FloatIntToIntFunction remapping) {
        return write(key, COMPUTE_IF_PRESENT, 0, remapping);
    }

    @Override
    public int merge(float key, int value, IntBinaryOperator remapping) {
        return write(key, MERGE, value, remapping);
    }

    @Override
    public void forEach(FloatIntConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(FloatIntPredicate action) {
        return scan(action);
    }

    @Override
    public boolean removeIf(FloatIntPredicate filter) {
        boolean[] removed = { false };
        forEach((k, v) -> {
            if (filter.test(k, v)) {
                removed[0] |= write(k, REMOVE_IF, v, null) != 0;
            }
        });
        return removed[0];
    }

    @Override
    public DoubleStream keyStream() {
        return ArraySpliterators.stream(new Cursor().keys);
    }

    @Override
    public IntStream valueStream() {
        return IntStream.of(new Cursor().values);
    }

    @Override
    public Float2IntCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Float, Integer> asMap() {
        return new Float2IntMapView(this, this::putBoxed, this::removeBoxed, this::removeEntry);
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.equals(this, o);
    }

    @Override
    public int hashCode() {
        return Contracts.hashCode(this);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private Integer putBoxed(float key, int value) {
        boolean[] present = new boolean[1];
        int old = write(key, PUT, value, present);
        return present[0] ? old : null;
    }

    private Integer removeBoxed(float key) {
        boolean[] present = new boolean[1];
        int old = write(key, REMOVE, 0, present);
        return present[0] ? old : null;
    }

    private boolean removeEntry(float key, int value) {
        return write(key, REMOVE_IF, value, null) != 0;
    }

    private final class Cursor implements Float2IntCursor {

        final float[] keys;
        final int[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            float[][] snapshotKeys = { new float[Math.max(size(), 8)] };
            int[][] snapshotValues = { new int[snapshotKeys[0].length] };
            int[] n = { 0 };
            forEach((k, v) -> {
                if (n[0] == snapshotKeys[0].length) {
                    snapshotKeys[0] = Arrays.copyOf(snapshotKeys[0], n[0] << 1);
                    snapshotValues[0] = Arrays.copyOf(snapshotValues[0], n[0] << 1);
                }
                snapshotKeys[0][n[0]] = k;
                snapshotValues[0][n[0]++] = v;
            });
            keys = Arrays.copyOf(snapshotKeys[0], n[0]);
            values = Arrays.copyOf(snapshotValues[0], n[0]);
        }

        @Override
        public boolean hasNext() {
            return pos + 1 < keys.length;
        }

        @Override
        public void next() {
            if (pos + 1 >= keys.length) {
                throw new NoSuchElementException();
            }
            pos++;
            removed = false;
        }

        @Override
        public float key() {
            return keys[current()];
        }

        @Override
        public int value() {
            return values[current()];
        }

        @Override
        public void value(int value) {
            int i = current();
            put(keys[i], value);
            values[i] = value;
        }

        @Override
        public void remove() {
            ConcurrentFloat2IntHashMap.this.remove(keys[current()]);
            removed = true;
        }

        private int current() {
            if (pos < 0 || removed) {
                throw new IllegalStateException();
            }
            return pos;
        }

    }

}
