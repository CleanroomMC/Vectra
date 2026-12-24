/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.ints;

import com.cleanroommc.vectra.api.function.IntIntConsumer;
import com.cleanroommc.vectra.api.function.IntIntPredicate;
import com.cleanroommc.vectra.api.map.ints.Int2IntCursor;
import com.cleanroommc.vectra.api.map.ints.Int2IntMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.ints.Int2IntMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/**
 * Concurrent {@link Int2IntMap}. Every operation on a single key is atomic and linearizable, and lookups never block.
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
public final class ConcurrentInt2IntHashMap extends ConcurrentIntHashCore implements Int2IntMap {

    /**
     * Creates an empty map.
     */
    public ConcurrentInt2IntHashMap() {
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
    public ConcurrentInt2IntHashMap(int expectedSize) {
        super(Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentInt2IntHashMap(Int2IntMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int get(int key) {
        return (int) lookup(key);
    }

    @Override
    public int getOrDefault(int key, int fallback) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? (int) v : fallback;
    }

    @Override
    public OptionalInt getOptional(int key) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? OptionalInt.of((int) v) : OptionalInt.empty();
    }

    @Override
    public boolean containsKey(int key) {
        return (lookup(key) & LIVE) != 0;
    }

    @Override
    public boolean containsValue(int value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public int put(int key, int value) {
        return write(key, PUT, value, null);
    }

    @Override
    public int putIfAbsent(int key, int value) {
        return write(key, PUT_IF_ABSENT, value, null);
    }

    @Override
    public int remove(int key) {
        return write(key, REMOVE, 0, null);
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public int addAndGet(int key, int delta) {
        return write(key, ADD_AND_GET, delta, null);
    }

    @Override
    public int getAndAdd(int key, int delta) {
        return write(key, GET_AND_ADD, delta, null);
    }

    @Override
    public int updateAndGet(int key, IntUnaryOperator update) {
        return write(key, UPDATE_AND_GET, 0, update);
    }

    @Override
    public int getAndUpdate(int key, IntUnaryOperator update) {
        return write(key, GET_AND_UPDATE, 0, update);
    }

    @Override
    public int computeIfAbsent(int key, IntUnaryOperator mapping) {
        return write(key, COMPUTE_IF_ABSENT, 0, mapping);
    }

    @Override
    public int computeIfPresent(int key, IntBinaryOperator remapping) {
        return write(key, COMPUTE_IF_PRESENT, 0, remapping);
    }

    @Override
    public int merge(int key, int value, IntBinaryOperator remapping) {
        return write(key, MERGE, value, remapping);
    }

    @Override
    public void forEach(IntIntConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(IntIntPredicate action) {
        return scan(action);
    }

    @Override
    public boolean removeIf(IntIntPredicate filter) {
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
        return IntStream.of(new Cursor().keys);
    }

    @Override
    public IntStream valueStream() {
        return IntStream.of(new Cursor().values);
    }

    @Override
    public Int2IntCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Integer, Integer> asMap() {
        return new Int2IntMapView(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    private Integer putBoxed(int key, int value) {
        boolean[] present = new boolean[1];
        int old = write(key, PUT, value, present);
        return present[0] ? old : null;
    }

    private Integer removeBoxed(int key) {
        boolean[] present = new boolean[1];
        int old = write(key, REMOVE, 0, present);
        return present[0] ? old : null;
    }

    private boolean removeEntry(int key, int value) {
        return write(key, REMOVE_IF, value, null) != 0;
    }

    private final class Cursor implements Int2IntCursor {

        final int[] keys;
        final int[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            int[][] snapshot = { new int[Math.max(size(), 8)], null };
            snapshot[1] = new int[snapshot[0].length];
            int[] n = { 0 };
            forEach((k, v) -> {
                if (n[0] == snapshot[0].length) {
                    snapshot[0] = Arrays.copyOf(snapshot[0], n[0] << 1);
                    snapshot[1] = Arrays.copyOf(snapshot[1], n[0] << 1);
                }
                snapshot[0][n[0]] = k;
                snapshot[1][n[0]++] = v;
            });
            keys = Arrays.copyOf(snapshot[0], n[0]);
            values = Arrays.copyOf(snapshot[1], n[0]);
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
        public int key() {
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
            ConcurrentInt2IntHashMap.this.remove(keys[current()]);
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
