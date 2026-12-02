/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.bytes;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.ByteBooleanConsumer;
import com.cleanroommc.vectra.api.function.ByteBooleanPredicate;
import com.cleanroommc.vectra.api.function.ByteBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.ByteIntToIntFunction;
import com.cleanroommc.vectra.api.function.ByteToBooleanFunction;
import com.cleanroommc.vectra.api.function.ByteToIntFunction;
import com.cleanroommc.vectra.api.map.bytes.Byte2BooleanCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2BooleanMap;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.bytes.Byte2BooleanMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/**
 * Concurrent {@link Byte2BooleanMap}. Every operation on a single key is atomic and linearizable, and lookups never block.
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
public final class ConcurrentByte2BooleanHashMap extends ConcurrentByteHashCore implements Byte2BooleanMap {

    /**
     * Creates an empty map.
     */
    public ConcurrentByte2BooleanHashMap() {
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
    public ConcurrentByte2BooleanHashMap(int expectedSize) {
        super(Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentByte2BooleanHashMap(Byte2BooleanMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public boolean get(byte key) {
        return ((int) lookup(key) != 0);
    }

    @Override
    public boolean getOrDefault(byte key, boolean fallback) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? ((int) v != 0) : fallback;
    }

    @Override
    public OptionalInt getOptional(byte key) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? OptionalInt.of((((int) v != 0) ? 1 : 0)) : OptionalInt.empty();
    }

    @Override
    public boolean containsKey(byte key) {
        return (lookup(key) & LIVE) != 0;
    }

    @Override
    public boolean containsValue(boolean value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public boolean put(byte key, boolean value) {
        return (write(key, PUT, (value ? 1 : 0), null) != 0);
    }

    @Override
    public boolean putIfAbsent(byte key, boolean value) {
        return (write(key, PUT_IF_ABSENT, (value ? 1 : 0), null) != 0);
    }

    @Override
    public boolean remove(byte key) {
        return (write(key, REMOVE, 0, null) != 0);
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public boolean updateAndGet(byte key, BooleanUnaryOperator update) {
        return (write(key, UPDATE_AND_GET, 0, (IntUnaryOperator) v -> (update.applyAsBoolean((v != 0)) ? 1 : 0)) != 0);
    }

    @Override
    public boolean getAndUpdate(byte key, BooleanUnaryOperator update) {
        return (write(key, GET_AND_UPDATE, 0, (IntUnaryOperator) v -> (update.applyAsBoolean((v != 0)) ? 1 : 0)) != 0);
    }

    @Override
    public boolean computeIfAbsent(byte key, ByteToBooleanFunction mapping) {
        return (write(key, COMPUTE_IF_ABSENT, 0, (ByteToIntFunction) k -> (mapping.applyAsBoolean(k) ? 1 : 0)) != 0);
    }

    @Override
    public boolean computeIfPresent(byte key, ByteBooleanToBooleanFunction remapping) {
        return (write(key, COMPUTE_IF_PRESENT, 0, (ByteIntToIntFunction) (k, v) -> (remapping.applyAsBoolean(k,
                                (v != 0))
                                ? 1
                                : 0))
                != 0);
    }

    @Override
    public boolean merge(byte key, boolean value, BooleanBinaryOperator remapping) {
        return (write(key, MERGE, (value ? 1 : 0), (IntBinaryOperator) (a, b) -> (remapping.applyAsBoolean((a != 0),
                                (b != 0))
                                ? 1
                                : 0))
                != 0);
    }

    @Override
    public void forEach(ByteBooleanConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ByteBooleanPredicate action) {
        return scan((k, v) -> action.test(k, (v != 0)));
    }

    @Override
    public boolean removeIf(ByteBooleanPredicate filter) {
        boolean[] removed = { false };
        forEach((k, v) -> {
            if (filter.test(k, v)) {
                removed[0] |= write(k, REMOVE_IF, (v ? 1 : 0), null) != 0;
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
    public Byte2BooleanCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Byte, Boolean> asMap() {
        return new Byte2BooleanMapView(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    private Boolean putBoxed(byte key, boolean value) {
        boolean[] present = new boolean[1];
        boolean old = (write(key, PUT, (value ? 1 : 0), present) != 0);
        return present[0] ? old : null;
    }

    private Boolean removeBoxed(byte key) {
        boolean[] present = new boolean[1];
        boolean old = (write(key, REMOVE, 0, present) != 0);
        return present[0] ? old : null;
    }

    private boolean removeEntry(byte key, boolean value) {
        return write(key, REMOVE_IF, (value ? 1 : 0), null) != 0;
    }

    private final class Cursor implements Byte2BooleanCursor {

        final byte[] keys;
        final boolean[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            byte[][] snapshotKeys = { new byte[Math.max(size(), 8)] };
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
        public byte key() {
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
            ConcurrentByte2BooleanHashMap.this.remove(keys[current()]);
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
