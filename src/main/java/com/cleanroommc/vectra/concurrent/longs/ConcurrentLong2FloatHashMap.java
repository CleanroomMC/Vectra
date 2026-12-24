/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.longs;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.LongFloatConsumer;
import com.cleanroommc.vectra.api.function.LongFloatPredicate;
import com.cleanroommc.vectra.api.function.LongFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.LongIntToIntFunction;
import com.cleanroommc.vectra.api.function.LongToFloatFunction;
import com.cleanroommc.vectra.api.map.longs.Long2FloatCursor;
import com.cleanroommc.vectra.api.map.longs.Long2FloatMap;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.longs.Long2FloatMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.LongToIntFunction;
import java.util.stream.DoubleStream;
import java.util.stream.LongStream;

/**
 * Concurrent {@link Long2FloatMap}. Every operation on a single key is atomic and linearizable, and lookups never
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
public final class ConcurrentLong2FloatHashMap extends ConcurrentLongHashCore implements Long2FloatMap {

    /**
     * Creates an empty map.
     */
    public ConcurrentLong2FloatHashMap() {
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
    public ConcurrentLong2FloatHashMap(int expectedSize) {
        super(Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public ConcurrentLong2FloatHashMap(Long2FloatMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public float get(long key) {
        return Float.intBitsToFloat((int) lookup(key));
    }

    @Override
    public float getOrDefault(long key, float fallback) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? Float.intBitsToFloat((int) v) : fallback;
    }

    @Override
    public OptionalDouble getOptional(long key) {
        long v = lookup(key);
        return (v & LIVE) != 0 ? OptionalDouble.of(Float.intBitsToFloat((int) v)) : OptionalDouble.empty();
    }

    @Override
    public boolean containsKey(long key) {
        return (lookup(key) & LIVE) != 0;
    }

    @Override
    public boolean containsValue(float value) {
        return !forEachWhile((_, v) -> Float.floatToIntBits(v) != Float.floatToIntBits(value));
    }

    @Override
    public float put(long key, float value) {
        return Float.intBitsToFloat(write(key, PUT, Float.floatToIntBits(value), null));
    }

    @Override
    public float putIfAbsent(long key, float value) {
        return Float.intBitsToFloat(write(key, PUT_IF_ABSENT, Float.floatToIntBits(value), null));
    }

    @Override
    public float remove(long key) {
        return Float.intBitsToFloat(write(key, REMOVE, 0, null));
    }

    @Override
    public void clear() {
        forEach((k, _) -> remove(k));
    }

    @Override
    public float addAndGet(long key, float delta) {
        return Float.intBitsToFloat(write(key, SUM_AND_GET, 0,
                (IntUnaryOperator) v -> Float.floatToIntBits(Float.intBitsToFloat(v) + delta)));
    }

    @Override
    public float getAndAdd(long key, float delta) {
        return Float.intBitsToFloat(write(key, GET_AND_SUM, 0,
                (IntUnaryOperator) v -> Float.floatToIntBits(Float.intBitsToFloat(v) + delta)));
    }

    @Override
    public float updateAndGet(long key, FloatUnaryOperator update) {
        return Float.intBitsToFloat(write(key, UPDATE_AND_GET, 0,
                (IntUnaryOperator) v -> Float.floatToIntBits(update.applyAsFloat(Float.intBitsToFloat(v)))));
    }

    @Override
    public float getAndUpdate(long key, FloatUnaryOperator update) {
        return Float.intBitsToFloat(write(key, GET_AND_UPDATE, 0,
                (IntUnaryOperator) v -> Float.floatToIntBits(update.applyAsFloat(Float.intBitsToFloat(v)))));
    }

    @Override
    public float computeIfAbsent(long key, LongToFloatFunction mapping) {
        return Float.intBitsToFloat(write(key, COMPUTE_IF_ABSENT, 0,
                (LongToIntFunction) k -> Float.floatToIntBits(mapping.applyAsFloat(k))));
    }

    @Override
    public float computeIfPresent(long key, LongFloatToFloatFunction remapping) {
        return Float.intBitsToFloat(write(key, COMPUTE_IF_PRESENT, 0, (LongIntToIntFunction) (k,
                        v) -> Float.floatToIntBits(remapping.applyAsFloat(k, Float.intBitsToFloat(v)))));
    }

    @Override
    public float merge(long key, float value, FloatBinaryOperator remapping) {
        return Float.intBitsToFloat(write(key, MERGE, Float.floatToIntBits(value), (IntBinaryOperator) (a,
                        b) -> Float.floatToIntBits(remapping.applyAsFloat(Float.intBitsToFloat(a),
                        Float.intBitsToFloat(b)))));
    }

    @Override
    public void forEach(LongFloatConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(LongFloatPredicate action) {
        return scan((k, v) -> action.test(k, Float.intBitsToFloat(v)));
    }

    @Override
    public boolean removeIf(LongFloatPredicate filter) {
        boolean[] removed = { false };
        forEach((k, v) -> {
            if (filter.test(k, v)) {
                removed[0] |= write(k, REMOVE_IF, Float.floatToIntBits(v), null) != 0;
            }
        });
        return removed[0];
    }

    @Override
    public LongStream keyStream() {
        return LongStream.of(new Cursor().keys);
    }

    @Override
    public DoubleStream valueStream() {
        return ArraySpliterators.stream(new Cursor().values);
    }

    @Override
    public Long2FloatCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Long, Float> asMap() {
        return new Long2FloatMapView(this, this::putBoxed, this::removeBoxed, this::removeEntry);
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

    private Float putBoxed(long key, float value) {
        boolean[] present = new boolean[1];
        float old = Float.intBitsToFloat(write(key, PUT, Float.floatToIntBits(value), present));
        return present[0] ? old : null;
    }

    private Float removeBoxed(long key) {
        boolean[] present = new boolean[1];
        float old = Float.intBitsToFloat(write(key, REMOVE, 0, present));
        return present[0] ? old : null;
    }

    private boolean removeEntry(long key, float value) {
        return write(key, REMOVE_IF, Float.floatToIntBits(value), null) != 0;
    }

    private final class Cursor implements Long2FloatCursor {

        final long[] keys;
        final float[] values;

        private int pos = -1;
        private boolean removed;

        Cursor() {
            long[][] snapshotKeys = { new long[Math.max(size(), 8)] };
            float[][] snapshotValues = { new float[snapshotKeys[0].length] };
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
        public float value() {
            return values[current()];
        }

        @Override
        public void value(float value) {
            int i = current();
            put(keys[i], value);
            values[i] = value;
        }

        @Override
        public void remove() {
            ConcurrentLong2FloatHashMap.this.remove(keys[current()]);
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
