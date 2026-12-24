/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.doubles;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.DoubleCharConsumer;
import com.cleanroommc.vectra.api.function.DoubleCharPredicate;
import com.cleanroommc.vectra.api.function.DoubleCharToCharFunction;
import com.cleanroommc.vectra.api.function.DoubleIntToIntFunction;
import com.cleanroommc.vectra.api.function.DoubleToCharFunction;
import com.cleanroommc.vectra.api.map.doubles.Double2CharCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2CharMap;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.doubles.Double2CharMapView;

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
 * Concurrent {@link Double2CharMap}. Every operation on a single key is atomic and linearizable, and lookups never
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
public final class ConcurrentDouble2CharHashMap extends ConcurrentDoubleHashCore implements Double2CharMap {

    /**
     * Creates an empty map.
     */
    public ConcurrentDouble2CharHashMap() {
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
    public ConcurrentDouble2CharHashMap(int expectedSize) {
        super(Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentDouble2CharHashMap(Double2CharMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public char get(double key) {
        return (char) ((int) lookup(key));
    }

    @Override
    public char getOrDefault(double key, char fallback) {
        long v = lookup(key);
        return (char) ((v & LIVE) != 0 ? (int) v : fallback);
    }

    @Override
    public OptionalInt getOptional(double key) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? OptionalInt.of((int) v) : OptionalInt.empty();
    }

    @Override
    public boolean containsKey(double key) {
        return (lookup(key) & LIVE) != 0;
    }

    @Override
    public boolean containsValue(char value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public char put(double key, char value) {
        return (char) write(key, PUT, value, null);
    }

    @Override
    public char putIfAbsent(double key, char value) {
        return (char) write(key, PUT_IF_ABSENT, value, null);
    }

    @Override
    public char remove(double key) {
        return (char) write(key, REMOVE, 0, null);
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public char addAndGet(double key, char delta) {
        return (char) (write(key, SUM_AND_GET, 0, (IntUnaryOperator) v -> (char) (v + delta)));
    }

    @Override
    public char getAndAdd(double key, char delta) {
        return (char) (write(key, GET_AND_SUM, 0, (IntUnaryOperator) v -> (char) (v + delta)));
    }

    @Override
    public char updateAndGet(double key, CharUnaryOperator update) {
        return (char) (write(key, UPDATE_AND_GET, 0, (IntUnaryOperator) v -> (char) (update.applyAsChar((char) v))));
    }

    @Override
    public char getAndUpdate(double key, CharUnaryOperator update) {
        return (char) (write(key, GET_AND_UPDATE, 0, (IntUnaryOperator) v -> (char) (update.applyAsChar((char) v))));
    }

    @Override
    public char computeIfAbsent(double key, DoubleToCharFunction mapping) {
        return (char) (write(key, COMPUTE_IF_ABSENT, 0, (DoubleToIntFunction) k -> (char) (mapping.applyAsChar(k))));
    }

    @Override
    public char computeIfPresent(double key, DoubleCharToCharFunction remapping) {
        return (char) (write(key, COMPUTE_IF_PRESENT, 0, (DoubleIntToIntFunction) (k,
                        v) -> (char) (remapping.applyAsChar(k, (char) v))));
    }

    @Override
    public char merge(double key, char value, CharBinaryOperator remapping) {
        return (char) (write(key, MERGE, value, (IntBinaryOperator) (a, b) -> (char) (remapping.applyAsChar((char) a,
                        (char) b))));
    }

    @Override
    public void forEach(DoubleCharConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(DoubleCharPredicate action) {
        return scan((k, v) -> action.test(k, (char) v));
    }

    @Override
    public boolean removeIf(DoubleCharPredicate filter) {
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
        return DoubleStream.of(new Cursor().keys);
    }

    @Override
    public IntStream valueStream() {
        return ArraySpliterators.stream(new Cursor().values);
    }

    @Override
    public Double2CharCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Double, Character> asMap() {
        return new Double2CharMapView(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    private Character putBoxed(double key, char value) {
        boolean[] present = new boolean[1];
        char old = (char) write(key, PUT, value, present);
        return present[0] ? old : null;
    }

    private Character removeBoxed(double key) {
        boolean[] present = new boolean[1];
        char old = (char) write(key, REMOVE, 0, present);
        return present[0] ? old : null;
    }

    private boolean removeEntry(double key, char value) {
        return write(key, REMOVE_IF, value, null) != 0;
    }

    private final class Cursor implements Double2CharCursor {

        final double[] keys;
        final char[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            double[][] snapshotKeys = { new double[Math.max(size(), 8)] };
            char[][] snapshotValues = { new char[snapshotKeys[0].length] };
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
        public char value() {
            return values[current()];
        }

        @Override
        public void value(char value) {
            int i = current();
            put(keys[i], value);
            values[i] = value;
        }

        @Override
        public void remove() {
            ConcurrentDouble2CharHashMap.this.remove(keys[current()]);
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
