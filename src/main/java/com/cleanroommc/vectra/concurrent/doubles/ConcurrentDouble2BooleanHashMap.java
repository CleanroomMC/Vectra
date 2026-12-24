/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.doubles;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.DoubleBooleanConsumer;
import com.cleanroommc.vectra.api.function.DoubleBooleanPredicate;
import com.cleanroommc.vectra.api.function.DoubleBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.DoubleIntToIntFunction;
import com.cleanroommc.vectra.api.function.DoubleToBooleanFunction;
import com.cleanroommc.vectra.api.map.doubles.Double2BooleanCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2BooleanMap;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.doubles.Double2BooleanMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.function.DoubleToIntFunction;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

/**
 * Concurrent {@link Double2BooleanMap}. Every operation on a single key is atomic and linearizable, and lookups never
 * block. Updates are CAS loops that only wait while another thread allocates a larger table or runs a mapping function
 * for the same key.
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
public final class ConcurrentDouble2BooleanHashMap extends ConcurrentDoubleHashCore implements Double2BooleanMap {

    /**
     * Creates an empty map.
     */
    public ConcurrentDouble2BooleanHashMap() {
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
    public ConcurrentDouble2BooleanHashMap(int expectedSize) {
        super(Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentDouble2BooleanHashMap(Double2BooleanMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public boolean get(double key) {
        return ((int) lookup(key) != 0);
    }

    @Override
    public boolean getOrDefault(double key, boolean fallback) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? ((int) v != 0) : fallback;
    }

    @Override
    public OptionalInt getOptional(double key) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? OptionalInt.of((((int) v != 0) ? 1 : 0)) : OptionalInt.empty();
    }

    @Override
    public boolean containsKey(double key) {
        return (lookup(key) & LIVE) != 0;
    }

    @Override
    public boolean containsValue(boolean value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public boolean put(double key, boolean value) {
        return (write(key, PUT, (value ? 1 : 0), null) != 0);
    }

    @Override
    public boolean putIfAbsent(double key, boolean value) {
        return (write(key, PUT_IF_ABSENT, (value ? 1 : 0), null) != 0);
    }

    @Override
    public boolean remove(double key) {
        return (write(key, REMOVE, 0, null) != 0);
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public boolean updateAndGet(double key, BooleanUnaryOperator update) {
        return (write(key, UPDATE_AND_GET, 0, (IntUnaryOperator) v -> (update.applyAsBoolean((v != 0)) ? 1 : 0)) != 0);
    }

    @Override
    public boolean getAndUpdate(double key, BooleanUnaryOperator update) {
        return (write(key, GET_AND_UPDATE, 0, (IntUnaryOperator) v -> (update.applyAsBoolean((v != 0)) ? 1 : 0)) != 0);
    }

    @Override
    public boolean computeIfAbsent(double key, DoubleToBooleanFunction mapping) {
        return (write(key, COMPUTE_IF_ABSENT, 0, (DoubleToIntFunction) k -> (mapping.applyAsBoolean(k) ? 1 : 0)) != 0);
    }

    @Override
    public boolean computeIfPresent(double key, DoubleBooleanToBooleanFunction remapping) {
        return (write(key, COMPUTE_IF_PRESENT, 0, (DoubleIntToIntFunction) (k, v) -> (remapping.applyAsBoolean(k,
                                (v != 0))
                                ? 1
                                : 0))
                != 0);
    }

    @Override
    public boolean merge(double key, boolean value, BooleanBinaryOperator remapping) {
        return (write(key, MERGE, (value ? 1 : 0), (IntBinaryOperator) (a, b) -> (remapping.applyAsBoolean((a != 0),
                                (b != 0))
                                ? 1
                                : 0))
                != 0);
    }

    @Override
    public void forEach(DoubleBooleanConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(DoubleBooleanPredicate action) {
        return scan((k, v) -> action.test(k, (v != 0)));
    }

    @Override
    public boolean removeIf(DoubleBooleanPredicate filter) {
        boolean[] removed = { false };
        forEach((k, v) -> {
            if (filter.test(k, v)) {
                removed[0] |= write(k, REMOVE_IF, (v ? 1 : 0), null) != 0;
            }
        });
        return removed[0];
    }

    @Override
    public DoubleStream keyStream() {
        return DoubleStream.of(new Cursor().keys);
    }

    @Override
    public IntStream valueStream() {
        return ArraySpliterators.stream(new Cursor().values);
    }

    @Override
    public Double2BooleanCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Double, Boolean> asMap() {
        return new Double2BooleanMapView(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    private Boolean putBoxed(double key, boolean value) {
        boolean[] present = new boolean[1];
        boolean old = (write(key, PUT, (value ? 1 : 0), present) != 0);
        return present[0] ? old : null;
    }

    private Boolean removeBoxed(double key) {
        boolean[] present = new boolean[1];
        boolean old = (write(key, REMOVE, 0, present) != 0);
        return present[0] ? old : null;
    }

    private boolean removeEntry(double key, boolean value) {
        return write(key, REMOVE_IF, (value ? 1 : 0), null) != 0;
    }

    private final class Cursor implements Double2BooleanCursor {

        final double[] keys;
        final boolean[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            double[][] snapshotKeys = { new double[Math.max(size(), 8)] };
            boolean[][] snapshotValues = { new boolean[snapshotKeys[0].length] };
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
        public double key() {
            return keys[current()];
        }

        @Override
        public boolean value() {
            return values[current()];
        }

        @Override
        public void value(boolean value) {
            int i = current();
            put(keys[i], value);
            values[i] = value;
        }

        @Override
        public void remove() {
            ConcurrentDouble2BooleanHashMap.this.remove(keys[current()]);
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
