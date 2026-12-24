/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.shorts;

import com.cleanroommc.vectra.api.function.ShortIntConsumer;
import com.cleanroommc.vectra.api.function.ShortIntPredicate;
import com.cleanroommc.vectra.api.function.ShortIntToIntFunction;
import com.cleanroommc.vectra.api.function.ShortToIntFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2IntCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2IntMap;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.shorts.Short2IntMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/**
 * Concurrent {@link Short2IntMap}. Every operation on a single key is atomic and linearizable, and lookups never block.
 * Updates are CAS loops that only wait while another thread allocates a larger table or runs a mapping function for the
 * same key.
 *
 * <p>Each slot is one {@code long} word holding the key, the slot state and the value, so each update is one CAS on
 * that word. A key is written once into its slot and stays there until the table is replaced, so removal leaves the key
 * behind with a tombstone state. Growth copies live entries into a larger table, and threads that run into a copy help
 * finish it in chunks.
 *
 * <p>The mapping functions of {@code updateAndGet}, {@code computeIfAbsent}, {@code merge} and the like run once per
 * call. Other writes to the key wait for them, and lookups still see the value from before.
 *
 * <p>{@code size}, {@code forEach}, {@code clear}, cursors and streams are weakly consistent. Cursors and streams
 * traverse a snapshot taken when they are created.
 */
public final class ConcurrentShort2IntHashMap extends ConcurrentShortHashCore implements Short2IntMap {

    /**
     * Creates an empty map.
     */
    public ConcurrentShort2IntHashMap() {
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
    public ConcurrentShort2IntHashMap(int expectedSize) {
        super(Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentShort2IntHashMap(Short2IntMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int get(short key) {
        return (int) lookup(key);
    }

    @Override
    public int getOrDefault(short key, int fallback) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? (int) v : fallback;
    }

    @Override
    public OptionalInt getOptional(short key) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? OptionalInt.of((int) v) : OptionalInt.empty();
    }

    @Override
    public boolean containsKey(short key) {
        return (lookup(key) & LIVE) != 0;
    }

    @Override
    public boolean containsValue(int value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public int put(short key, int value) {
        return write(key, PUT, value, null);
    }

    @Override
    public int putIfAbsent(short key, int value) {
        return write(key, PUT_IF_ABSENT, value, null);
    }

    @Override
    public int remove(short key) {
        return write(key, REMOVE, 0, null);
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public int addAndGet(short key, int delta) {
        return write(key, ADD_AND_GET, delta, null);
    }

    @Override
    public int getAndAdd(short key, int delta) {
        return write(key, GET_AND_ADD, delta, null);
    }

    @Override
    public int updateAndGet(short key, IntUnaryOperator update) {
        return write(key, UPDATE_AND_GET, 0, update);
    }

    @Override
    public int getAndUpdate(short key, IntUnaryOperator update) {
        return write(key, GET_AND_UPDATE, 0, update);
    }

    @Override
    public int computeIfAbsent(short key, ShortToIntFunction mapping) {
        return write(key, COMPUTE_IF_ABSENT, 0, mapping);
    }

    @Override
    public int computeIfPresent(short key, ShortIntToIntFunction remapping) {
        return write(key, COMPUTE_IF_PRESENT, 0, remapping);
    }

    @Override
    public int merge(short key, int value, IntBinaryOperator remapping) {
        return write(key, MERGE, value, remapping);
    }

    @Override
    public void forEach(ShortIntConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ShortIntPredicate action) {
        return scan(action);
    }

    @Override
    public boolean removeIf(ShortIntPredicate filter) {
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
    public Short2IntCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Short, Integer> asMap() {
        return new Short2IntMapView(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    private Integer putBoxed(short key, int value) {
        boolean[] present = new boolean[1];
        int old = write(key, PUT, value, present);
        return present[0] ? old : null;
    }

    private Integer removeBoxed(short key) {
        boolean[] present = new boolean[1];
        int old = write(key, REMOVE, 0, present);
        return present[0] ? old : null;
    }

    private boolean removeEntry(short key, int value) {
        return write(key, REMOVE_IF, value, null) != 0;
    }

    private final class Cursor implements Short2IntCursor {

        final short[] keys;
        final int[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            short[][] snapshotKeys = { new short[Math.max(size(), 8)] };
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
        public short key() {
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
            ConcurrentShort2IntHashMap.this.remove(keys[current()]);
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
