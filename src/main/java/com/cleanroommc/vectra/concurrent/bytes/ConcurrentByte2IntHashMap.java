/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.bytes;

import com.cleanroommc.vectra.api.function.ByteIntConsumer;
import com.cleanroommc.vectra.api.function.ByteIntPredicate;
import com.cleanroommc.vectra.api.function.ByteIntToIntFunction;
import com.cleanroommc.vectra.api.function.ByteToIntFunction;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntMap;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.bytes.Byte2IntMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/**
 * Concurrent {@link Byte2IntMap}. Every operation on a single key is atomic and linearizable, and lookups never block.
 *
 * <p>Values sit in a direct table of 256 {@code long} words indexed by the unsigned key, so nothing hashes, probes or
 * resizes. Each update is one CAS on the key's word. The table is allocated by the first insertion.
 *
 * <p>The mapping functions of {@code updateAndGet}, {@code computeIfAbsent}, {@code merge} and the like may run more
 * than once under contention, and only the result that wins the CAS is kept. They must be free of side effects.
 *
 * <p>{@code size}, {@code forEach}, {@code clear}, cursors and streams are weakly consistent. Cursors and streams
 * traverse a snapshot taken when they are created.
 */
public final class ConcurrentByte2IntHashMap extends ConcurrentByteHashCore implements Byte2IntMap {

    /**
     * Creates an empty map.
     */
    public ConcurrentByte2IntHashMap() {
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
    public ConcurrentByte2IntHashMap(int expectedSize) {
        super(Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentByte2IntHashMap(Byte2IntMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int get(byte key) {
        return (int) lookup(key);
    }

    @Override
    public int getOrDefault(byte key, int fallback) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? (int) v : fallback;
    }

    @Override
    public OptionalInt getOptional(byte key) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? OptionalInt.of((int) v) : OptionalInt.empty();
    }

    @Override
    public boolean containsKey(byte key) {
        return (lookup(key) & LIVE) != 0;
    }

    @Override
    public boolean containsValue(int value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public int put(byte key, int value) {
        return write(key, PUT, value, null);
    }

    @Override
    public int putIfAbsent(byte key, int value) {
        return write(key, PUT_IF_ABSENT, value, null);
    }

    @Override
    public int remove(byte key) {
        return write(key, REMOVE, 0, null);
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public int addAndGet(byte key, int delta) {
        return write(key, ADD_AND_GET, delta, null);
    }

    @Override
    public int getAndAdd(byte key, int delta) {
        return write(key, GET_AND_ADD, delta, null);
    }

    @Override
    public int updateAndGet(byte key, IntUnaryOperator update) {
        return write(key, UPDATE_AND_GET, 0, update);
    }

    @Override
    public int getAndUpdate(byte key, IntUnaryOperator update) {
        return write(key, GET_AND_UPDATE, 0, update);
    }

    @Override
    public int computeIfAbsent(byte key, ByteToIntFunction mapping) {
        return write(key, COMPUTE_IF_ABSENT, 0, mapping);
    }

    @Override
    public int computeIfPresent(byte key, ByteIntToIntFunction remapping) {
        return write(key, COMPUTE_IF_PRESENT, 0, remapping);
    }

    @Override
    public int merge(byte key, int value, IntBinaryOperator remapping) {
        return write(key, MERGE, value, remapping);
    }

    @Override
    public void forEach(ByteIntConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ByteIntPredicate action) {
        return scan(action);
    }

    @Override
    public boolean removeIf(ByteIntPredicate filter) {
        boolean[] removed = { false };
        forEach((k, v) -> {
            if (filter.test(k, v)) {
                removed[0] |= write(k, REMOVE_IF, v, null) != 0;
            }
        });
        return removed[0];
    }

    @Override
    public IntStream keyStream() {
        return ArraySpliterators.stream(new Cursor().keys);
    }

    @Override
    public IntStream valueStream() {
        return IntStream.of(new Cursor().values);
    }

    @Override
    public Byte2IntCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Byte, Integer> asMap() {
        return new Byte2IntMapView(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    private Integer putBoxed(byte key, int value) {
        boolean[] present = new boolean[1];
        int old = write(key, PUT, value, present);
        return present[0] ? old : null;
    }

    private Integer removeBoxed(byte key) {
        boolean[] present = new boolean[1];
        int old = write(key, REMOVE, 0, present);
        return present[0] ? old : null;
    }

    private boolean removeEntry(byte key, int value) {
        return write(key, REMOVE_IF, value, null) != 0;
    }

    private final class Cursor implements Byte2IntCursor {

        final byte[] keys;
        final int[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            byte[][] snapshotKeys = { new byte[Math.max(size(), 8)] };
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
        public byte key() {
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
            ConcurrentByte2IntHashMap.this.remove(keys[current()]);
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
