/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.chars;

import com.cleanroommc.vectra.api.function.CharIntToIntFunction;
import com.cleanroommc.vectra.api.function.CharShortConsumer;
import com.cleanroommc.vectra.api.function.CharShortPredicate;
import com.cleanroommc.vectra.api.function.CharShortToShortFunction;
import com.cleanroommc.vectra.api.function.CharToIntFunction;
import com.cleanroommc.vectra.api.function.CharToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.chars.Char2ShortCursor;
import com.cleanroommc.vectra.api.map.chars.Char2ShortMap;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.chars.Char2ShortMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/**
 * Concurrent {@link Char2ShortMap}. Every operation on a single key is atomic and linearizable, and lookups never
 * block. Updates are CAS loops that only wait while another thread allocates a larger table or runs a mapping function
 * for the same key.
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
public final class ConcurrentChar2ShortHashMap extends ConcurrentCharHashCore implements Char2ShortMap {

    /**
     * Creates an empty map.
     */
    public ConcurrentChar2ShortHashMap() {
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
    public ConcurrentChar2ShortHashMap(int expectedSize) {
        super(Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentChar2ShortHashMap(Char2ShortMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public short get(char key) {
        return (short) ((int) lookup(key));
    }

    @Override
    public short getOrDefault(char key, short fallback) {
        long v = lookup(key);
        return (short) ((v & LIVE) != 0 ? (int) v : fallback);
    }

    @Override
    public OptionalInt getOptional(char key) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? OptionalInt.of((int) v) : OptionalInt.empty();
    }

    @Override
    public boolean containsKey(char key) {
        return (lookup(key) & LIVE) != 0;
    }

    @Override
    public boolean containsValue(short value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public short put(char key, short value) {
        return (short) write(key, PUT, value, null);
    }

    @Override
    public short putIfAbsent(char key, short value) {
        return (short) write(key, PUT_IF_ABSENT, value, null);
    }

    @Override
    public short remove(char key) {
        return (short) write(key, REMOVE, 0, null);
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public short addAndGet(char key, short delta) {
        return (short) (write(key, SUM_AND_GET, 0, (IntUnaryOperator) v -> (short) (v + delta)));
    }

    @Override
    public short getAndAdd(char key, short delta) {
        return (short) (write(key, GET_AND_SUM, 0, (IntUnaryOperator) v -> (short) (v + delta)));
    }

    @Override
    public short updateAndGet(char key, ShortUnaryOperator update) {
        return (short) (write(key, UPDATE_AND_GET, 0,
                (IntUnaryOperator) v -> (short) (update.applyAsShort((short) v))));
    }

    @Override
    public short getAndUpdate(char key, ShortUnaryOperator update) {
        return (short) (write(key, GET_AND_UPDATE, 0,
                (IntUnaryOperator) v -> (short) (update.applyAsShort((short) v))));
    }

    @Override
    public short computeIfAbsent(char key, CharToShortFunction mapping) {
        return (short) (write(key, COMPUTE_IF_ABSENT, 0, (CharToIntFunction) k -> (short) (mapping.applyAsShort(k))));
    }

    @Override
    public short computeIfPresent(char key, CharShortToShortFunction remapping) {
        return (short) (write(key, COMPUTE_IF_PRESENT, 0, (CharIntToIntFunction) (k,
                        v) -> (short) (remapping.applyAsShort(k, (short) v))));
    }

    @Override
    public short merge(char key, short value, ShortBinaryOperator remapping) {
        return (short) (write(key, MERGE, value, (IntBinaryOperator) (a, b) -> (short) (remapping.applyAsShort(
                        (short) a, (short) b))));
    }

    @Override
    public void forEach(CharShortConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(CharShortPredicate action) {
        return scan((k, v) -> action.test(k, (short) v));
    }

    @Override
    public boolean removeIf(CharShortPredicate filter) {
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
        return ArraySpliterators.stream(new Cursor().values);
    }

    @Override
    public Char2ShortCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Character, Short> asMap() {
        return new Char2ShortMapView(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    private Short putBoxed(char key, short value) {
        boolean[] present = new boolean[1];
        short old = (short) write(key, PUT, value, present);
        return present[0] ? old : null;
    }

    private Short removeBoxed(char key) {
        boolean[] present = new boolean[1];
        short old = (short) write(key, REMOVE, 0, present);
        return present[0] ? old : null;
    }

    private boolean removeEntry(char key, short value) {
        return write(key, REMOVE_IF, value, null) != 0;
    }

    private final class Cursor implements Char2ShortCursor {

        final char[] keys;
        final short[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            char[][] snapshotKeys = { new char[Math.max(size(), 8)] };
            short[][] snapshotValues = { new short[snapshotKeys[0].length] };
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
        public char key() {
            return keys[current()];
        }

        @Override
        public short value() {
            return values[current()];
        }

        @Override
        public void value(short value) {
            int i = current();
            put(keys[i], value);
            values[i] = value;
        }

        @Override
        public void remove() {
            ConcurrentChar2ShortHashMap.this.remove(keys[current()]);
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
