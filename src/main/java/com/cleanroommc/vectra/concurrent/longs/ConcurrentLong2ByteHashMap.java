/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.longs;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.LongByteConsumer;
import com.cleanroommc.vectra.api.function.LongBytePredicate;
import com.cleanroommc.vectra.api.function.LongByteToByteFunction;
import com.cleanroommc.vectra.api.function.LongIntToIntFunction;
import com.cleanroommc.vectra.api.function.LongToByteFunction;
import com.cleanroommc.vectra.api.map.longs.Long2ByteCursor;
import com.cleanroommc.vectra.api.map.longs.Long2ByteMap;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.longs.Long2ByteMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.LongToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * Concurrent {@link Long2ByteMap}. Every operation on a single key is atomic and linearizable, and lookups never block.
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
public final class ConcurrentLong2ByteHashMap extends ConcurrentLongHashCore implements Long2ByteMap {

    /**
     * Creates an empty map.
     */
    public ConcurrentLong2ByteHashMap() {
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
    public ConcurrentLong2ByteHashMap(int expectedSize) {
        super(Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentLong2ByteHashMap(Long2ByteMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public byte get(long key) {
        return (byte) ((int) lookup(key));
    }

    @Override
    public byte getOrDefault(long key, byte fallback) {
        long v = lookup(key);
        return (byte) ((v & LIVE) != 0 ? (int) v : fallback);
    }

    @Override
    public OptionalInt getOptional(long key) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? OptionalInt.of((int) v) : OptionalInt.empty();
    }

    @Override
    public boolean containsKey(long key) {
        return (lookup(key) & LIVE) != 0;
    }

    @Override
    public boolean containsValue(byte value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public byte put(long key, byte value) {
        return (byte) write(key, PUT, value, null);
    }

    @Override
    public byte putIfAbsent(long key, byte value) {
        return (byte) write(key, PUT_IF_ABSENT, value, null);
    }

    @Override
    public byte remove(long key) {
        return (byte) write(key, REMOVE, 0, null);
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public byte addAndGet(long key, byte delta) {
        return (byte) (write(key, SUM_AND_GET, 0, (IntUnaryOperator) v -> (byte) (v + delta)));
    }

    @Override
    public byte getAndAdd(long key, byte delta) {
        return (byte) (write(key, GET_AND_SUM, 0, (IntUnaryOperator) v -> (byte) (v + delta)));
    }

    @Override
    public byte updateAndGet(long key, ByteUnaryOperator update) {
        return (byte) (write(key, UPDATE_AND_GET, 0, (IntUnaryOperator) v -> (byte) (update.applyAsByte((byte) v))));
    }

    @Override
    public byte getAndUpdate(long key, ByteUnaryOperator update) {
        return (byte) (write(key, GET_AND_UPDATE, 0, (IntUnaryOperator) v -> (byte) (update.applyAsByte((byte) v))));
    }

    @Override
    public byte computeIfAbsent(long key, LongToByteFunction mapping) {
        return (byte) (write(key, COMPUTE_IF_ABSENT, 0, (LongToIntFunction) k -> (byte) (mapping.applyAsByte(k))));
    }

    @Override
    public byte computeIfPresent(long key, LongByteToByteFunction remapping) {
        return (byte) (write(key, COMPUTE_IF_PRESENT, 0, (LongIntToIntFunction) (k, v) -> (byte) (remapping.applyAsByte(
                        k, (byte) v))));
    }

    @Override
    public byte merge(long key, byte value, ByteBinaryOperator remapping) {
        return (byte) (write(key, MERGE, value, (IntBinaryOperator) (a, b) -> (byte) (remapping.applyAsByte((byte) a,
                        (byte) b))));
    }

    @Override
    public void forEach(LongByteConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(LongBytePredicate action) {
        return scan((k, v) -> action.test(k, (byte) v));
    }

    @Override
    public boolean removeIf(LongBytePredicate filter) {
        boolean[] removed = { false };
        forEach((k, v) -> {
            if (filter.test(k, v)) {
                removed[0] |= write(k, REMOVE_IF, v, null) != 0;
            }
        });
        return removed[0];
    }

    @Override
    public LongStream keyStream() {
        return LongStream.of(new Cursor().keys);
    }

    @Override
    public IntStream valueStream() {
        return ArraySpliterators.stream(new Cursor().values);
    }

    @Override
    public Long2ByteCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Long, Byte> asMap() {
        return new Long2ByteMapView(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    private Byte putBoxed(long key, byte value) {
        boolean[] present = new boolean[1];
        byte old = (byte) write(key, PUT, value, present);
        return present[0] ? old : null;
    }

    private Byte removeBoxed(long key) {
        boolean[] present = new boolean[1];
        byte old = (byte) write(key, REMOVE, 0, present);
        return present[0] ? old : null;
    }

    private boolean removeEntry(long key, byte value) {
        return write(key, REMOVE_IF, value, null) != 0;
    }

    private final class Cursor implements Long2ByteCursor {

        final long[] keys;
        final byte[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            long[][] snapshotKeys = { new long[Math.max(size(), 8)] };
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
        public long key() {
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
            ConcurrentLong2ByteHashMap.this.remove(keys[current()]);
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
