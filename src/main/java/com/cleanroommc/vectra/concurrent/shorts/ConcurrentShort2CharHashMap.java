/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.shorts;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.ShortCharConsumer;
import com.cleanroommc.vectra.api.function.ShortCharPredicate;
import com.cleanroommc.vectra.api.function.ShortCharToCharFunction;
import com.cleanroommc.vectra.api.function.ShortIntToIntFunction;
import com.cleanroommc.vectra.api.function.ShortToCharFunction;
import com.cleanroommc.vectra.api.function.ShortToIntFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2CharCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2CharMap;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.shorts.Short2CharMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/**
 * Concurrent {@link Short2CharMap}. Every operation on a single key is atomic and linearizable, and lookups never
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
public final class ConcurrentShort2CharHashMap extends ConcurrentShortHashCore implements Short2CharMap {

    /**
     * Creates an empty map.
     */
    public ConcurrentShort2CharHashMap() {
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
    public ConcurrentShort2CharHashMap(int expectedSize) {
        super(Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentShort2CharHashMap(Short2CharMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public char get(short key) {
        return (char) ((int) lookup(key));
    }

    @Override
    public char getOrDefault(short key, char fallback) {
        long v = lookup(key);
        return (char) ((v & LIVE) != 0 ? (int) v : fallback);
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
    public boolean containsValue(char value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public char put(short key, char value) {
        return (char) write(key, PUT, value, null);
    }

    @Override
    public char putIfAbsent(short key, char value) {
        return (char) write(key, PUT_IF_ABSENT, value, null);
    }

    @Override
    public char remove(short key) {
        return (char) write(key, REMOVE, 0, null);
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public char addAndGet(short key, char delta) {
        return (char) (write(key, SUM_AND_GET, 0, (IntUnaryOperator) v -> (char) (v + delta)));
    }

    @Override
    public char getAndAdd(short key, char delta) {
        return (char) (write(key, GET_AND_SUM, 0, (IntUnaryOperator) v -> (char) (v + delta)));
    }

    @Override
    public char updateAndGet(short key, CharUnaryOperator update) {
        return (char) (write(key, UPDATE_AND_GET, 0, (IntUnaryOperator) v -> (char) (update.applyAsChar((char) v))));
    }

    @Override
    public char getAndUpdate(short key, CharUnaryOperator update) {
        return (char) (write(key, GET_AND_UPDATE, 0, (IntUnaryOperator) v -> (char) (update.applyAsChar((char) v))));
    }

    @Override
    public char computeIfAbsent(short key, ShortToCharFunction mapping) {
        return (char) (write(key, COMPUTE_IF_ABSENT, 0, (ShortToIntFunction) k -> (char) (mapping.applyAsChar(k))));
    }

    @Override
    public char computeIfPresent(short key, ShortCharToCharFunction remapping) {
        return (char) (write(key, COMPUTE_IF_PRESENT, 0, (ShortIntToIntFunction) (k,
                        v) -> (char) (remapping.applyAsChar(k, (char) v))));
    }

    @Override
    public char merge(short key, char value, CharBinaryOperator remapping) {
        return (char) (write(key, MERGE, value, (IntBinaryOperator) (a, b) -> (char) (remapping.applyAsChar((char) a,
                        (char) b))));
    }

    @Override
    public void forEach(ShortCharConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ShortCharPredicate action) {
        return scan((k, v) -> action.test(k, (char) v));
    }

    @Override
    public boolean removeIf(ShortCharPredicate filter) {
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
    public Short2CharCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Short, Character> asMap() {
        return new Short2CharMapView(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    private Character putBoxed(short key, char value) {
        boolean[] present = new boolean[1];
        char old = (char) write(key, PUT, value, present);
        return present[0] ? old : null;
    }

    private Character removeBoxed(short key) {
        boolean[] present = new boolean[1];
        char old = (char) write(key, REMOVE, 0, present);
        return present[0] ? old : null;
    }

    private boolean removeEntry(short key, char value) {
        return write(key, REMOVE_IF, value, null) != 0;
    }

    private final class Cursor implements Short2CharCursor {

        final short[] keys;
        final char[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            short[][] snapshotKeys = { new short[Math.max(size(), 8)] };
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
        public short key() {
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
            ConcurrentShort2CharHashMap.this.remove(keys[current()]);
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
