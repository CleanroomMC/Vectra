/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.doubles;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.DoubleByteConsumer;
import com.cleanroommc.vectra.api.function.DoubleBytePredicate;
import com.cleanroommc.vectra.api.function.DoubleByteToByteFunction;
import com.cleanroommc.vectra.api.function.DoubleIntToIntFunction;
import com.cleanroommc.vectra.api.function.DoubleToByteFunction;
import com.cleanroommc.vectra.api.map.doubles.Double2ByteCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2ByteMap;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.doubles.Double2ByteMapView;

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
 * Concurrent {@link Double2ByteMap}. Every operation on a single key is atomic and linearizable, and lookups never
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
public final class ConcurrentDouble2ByteHashMap extends ConcurrentDoubleHashCore implements Double2ByteMap {

    /**
     * Creates an empty map.
     */
    public ConcurrentDouble2ByteHashMap() {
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
    public ConcurrentDouble2ByteHashMap(int expectedSize) {
        super(Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentDouble2ByteHashMap(Double2ByteMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public byte get(double key) {
        return (byte) ((int) lookup(key));
    }

    @Override
    public byte getOrDefault(double key, byte fallback) {
        long v = lookup(key);
        return (byte) ((v & LIVE) != 0 ? (int) v : fallback);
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
    public boolean containsValue(byte value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public byte put(double key, byte value) {
        return (byte) write(key, PUT, value, null);
    }

    @Override
    public byte putIfAbsent(double key, byte value) {
        return (byte) write(key, PUT_IF_ABSENT, value, null);
    }

    @Override
    public byte remove(double key) {
        return (byte) write(key, REMOVE, 0, null);
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public byte addAndGet(double key, byte delta) {
        return (byte) (write(key, SUM_AND_GET, 0, (IntUnaryOperator) v -> (byte) (v + delta)));
    }

    @Override
    public byte getAndAdd(double key, byte delta) {
        return (byte) (write(key, GET_AND_SUM, 0, (IntUnaryOperator) v -> (byte) (v + delta)));
    }

    @Override
    public byte updateAndGet(double key, ByteUnaryOperator update) {
        return (byte) (write(key, UPDATE_AND_GET, 0, (IntUnaryOperator) v -> (byte) (update.applyAsByte((byte) v))));
    }

    @Override
    public byte getAndUpdate(double key, ByteUnaryOperator update) {
        return (byte) (write(key, GET_AND_UPDATE, 0, (IntUnaryOperator) v -> (byte) (update.applyAsByte((byte) v))));
    }

    @Override
    public byte computeIfAbsent(double key, DoubleToByteFunction mapping) {
        return (byte) (write(key, COMPUTE_IF_ABSENT, 0, (DoubleToIntFunction) k -> (byte) (mapping.applyAsByte(k))));
    }

    @Override
    public byte computeIfPresent(double key, DoubleByteToByteFunction remapping) {
        return (byte) (write(key, COMPUTE_IF_PRESENT, 0, (DoubleIntToIntFunction) (k,
                        v) -> (byte) (remapping.applyAsByte(k, (byte) v))));
    }

    @Override
    public byte merge(double key, byte value, ByteBinaryOperator remapping) {
        return (byte) (write(key, MERGE, value, (IntBinaryOperator) (a, b) -> (byte) (remapping.applyAsByte((byte) a,
                        (byte) b))));
    }

    @Override
    public void forEach(DoubleByteConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(DoubleBytePredicate action) {
        return scan((k, v) -> action.test(k, (byte) v));
    }

    @Override
    public boolean removeIf(DoubleBytePredicate filter) {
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
    public Double2ByteCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Double, Byte> asMap() {
        return new Double2ByteMapView(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    private Byte putBoxed(double key, byte value) {
        boolean[] present = new boolean[1];
        byte old = (byte) write(key, PUT, value, present);
        return present[0] ? old : null;
    }

    private Byte removeBoxed(double key) {
        boolean[] present = new boolean[1];
        byte old = (byte) write(key, REMOVE, 0, present);
        return present[0] ? old : null;
    }

    private boolean removeEntry(double key, byte value) {
        return write(key, REMOVE_IF, value, null) != 0;
    }

    private final class Cursor implements Double2ByteCursor {

        final double[] keys;
        final byte[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            double[][] snapshotKeys = { new double[Math.max(size(), 8)] };
            byte[][] snapshotValues = { new byte[snapshotKeys[0].length] };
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
        public byte value() {
            return values[current()];
        }

        @Override
        public void value(byte value) {
            int i = current();
            put(keys[i], value);
            values[i] = value;
        }

        @Override
        public void remove() {
            ConcurrentDouble2ByteHashMap.this.remove(keys[current()]);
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
