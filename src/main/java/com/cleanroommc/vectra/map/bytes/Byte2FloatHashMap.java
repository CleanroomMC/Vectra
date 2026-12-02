/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.bytes;

import com.cleanroommc.vectra.api.function.ByteFloatConsumer;
import com.cleanroommc.vectra.api.function.ByteFloatPredicate;
import com.cleanroommc.vectra.api.function.ByteFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.ByteToFloatFunction;
import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2FloatCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2FloatMap;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.bytes.Byte2FloatMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Direct {@link Byte2FloatMap}. A 256-slot value array is indexed by the unsigned key, so nothing hashes or probes, and
 * a 256-bit set records which keys are present. Absent slots hold 0.
 *
 * <p>Use this map for frequent lookups and updates across the byte range. The first insertion allocates
 * space for every possible key. For a fixed, sparse set of keys, {@link Byte2FloatMap#copyOf} packs the
 * values into a smaller array.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Byte2FloatHashMap implements Byte2FloatMap, Trimmable {

    private final long[] present = new long[4];

    private float[] values = SharedArrays.FLOATS_256;
    private int size;

    /**
     * Creates an empty map.
     */
    public Byte2FloatHashMap() { }

    /**
     * Creates an empty map. Every map holds all 256 keys without resizing, so {@code expectedSize} is only checked.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    public Byte2FloatHashMap(int expectedSize) {
        if (expectedSize < 0) {
            throw new IllegalArgumentException("Negative expected size: " + expectedSize);
        }
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Byte2FloatHashMap(Byte2FloatMap map) {
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public float get(byte key) {
        return values[key & 0xFF];
    }

    @Override
    public float getOrDefault(byte key, float fallback) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? values[i] : fallback;
    }

    @Override
    public OptionalDouble getOptional(byte key) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? OptionalDouble.of(values[i]) : OptionalDouble.empty();
    }

    @Override
    public boolean containsKey(byte key) {
        return Bits.get(present, key & 0xFF);
    }

    @Override
    public boolean containsValue(float value) {
        return !forEachWhile((_, v) -> Float.floatToIntBits(v) != Float.floatToIntBits(value));
    }

    @Override
    public float put(byte key, float value) {
        int i = key & 0xFF;
        claim(i);
        float old = values[i];
        values[i] = value;
        return old;
    }

    @Override
    public float putIfAbsent(byte key, float value) {
        int i = key & 0xFF;
        if (!claim(i)) {
            return values[i];
        }
        values[i] = value;
        return 0;
    }

    @Override
    public float remove(byte key) {
        int i = key & 0xFF;
        if (!Bits.get(present, i)) {
            return 0;
        }
        float old = values[i];
        eraseAt(i);
        return old;
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(present, 0);
            Arrays.fill(values, 0);
            size = 0;
        }
    }

    @Override
    public void trimToSize() {
        if (size == 0) {
            values = SharedArrays.FLOATS_256;
        }
    }

    @Override
    public float addAndGet(byte key, float delta) {
        int i = key & 0xFF;
        claim(i);
        return values[i] += delta;
    }

    @Override
    public float getAndAdd(byte key, float delta) {
        int i = key & 0xFF;
        claim(i);
        float old = values[i];
        values[i] = old + delta;
        return old;
    }

    @Override
    public float updateAndGet(byte key, FloatUnaryOperator update) {
        int i = key & 0xFF;
        float value = update.applyAsFloat(values[i]);
        claim(i);
        values[i] = value;
        return value;
    }

    @Override
    public float getAndUpdate(byte key, FloatUnaryOperator update) {
        int i = key & 0xFF;
        float old = values[i];
        float value = update.applyAsFloat(old);
        claim(i);
        values[i] = value;
        return old;
    }

    @Override
    public float computeIfAbsent(byte key, ByteToFloatFunction mapping) {
        int i = key & 0xFF;
        if (Bits.get(present, i)) {
            return values[i];
        }
        float value = mapping.applyAsFloat(key);
        claim(i);
        values[i] = value;
        return value;
    }

    @Override
    public float computeIfPresent(byte key, ByteFloatToFloatFunction remapping) {
        int i = key & 0xFF;
        if (!Bits.get(present, i)) {
            return 0;
        }
        float value = remapping.applyAsFloat(key, values[i]);
        values[i] = value;
        return value;
    }

    @Override
    public float merge(byte key, float value, FloatBinaryOperator remapping) {
        int i = key & 0xFF;
        float next = Bits.get(present, i) ? remapping.applyAsFloat(values[i], value) : value;
        claim(i);
        values[i] = next;
        return next;
    }

    @Override
    public void forEach(ByteFloatConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ByteFloatPredicate action) {
        long[] present = this.present;
        float[] values = this.values;
        for (int i = Bits.next(present, 0); i < 256; i = Bits.next(present, i + 1)) {
            if (!action.test((byte) i, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(ByteFloatPredicate filter) {
        int before = size;
        long[] present = this.present;
        for (int i = Bits.next(present, 0); i < 256; i = Bits.next(present, i + 1)) {
            if (filter.test((byte) i, values[i])) {
                eraseAt(i);
            }
        }
        return size != before;
    }

    @Override
    public IntStream keyStream() {
        return StreamSupport.intStream(SlotSpliterator.ofByte(new SlotSpliterator.Bitmap(present), -1, size,
                        SharedArrays.BYTE_KEYS, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public DoubleStream valueStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofFloat(new SlotSpliterator.Bitmap(present), -1, size, values,
                        Spliterator.NONNULL),
                false);
    }

    @Override
    public Byte2FloatCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Byte, Float> asMap() {
        return new Byte2FloatMapView(this);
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

    /**
     * Marks slot {@code i} present, allocating the value array if needed. Returns {@code true} if it was absent.
     */
    private boolean claim(int i) {
        if (Bits.get(present, i)) {
            return false;
        }
        Bits.set(present, i, true);
        if (values == SharedArrays.FLOATS_256) {
            values = new float[256];
        }
        size++;
        return true;
    }

    private void eraseAt(int i) {
        Bits.set(present, i, false);
        values[i] = 0;
        size--;
    }

    private final class Cursor implements Byte2FloatCursor {

        private int next = Bits.next(present, 0);
        private int current = -1;

        @Override
        public boolean hasNext() {
            return next < 256;
        }

        @Override
        public void next() {
            if (next >= 256) {
                throw new NoSuchElementException();
            }
            current = next;
            next = Bits.next(present, next + 1);
        }

        @Override
        public byte key() {
            return (byte) slot();
        }

        @Override
        public float value() {
            return values[slot()];
        }

        @Override
        public void value(float value) {
            values[slot()] = value;
        }

        @Override
        public void remove() {
            eraseAt(slot());
            current = -1;
        }

        private int slot() {
            if (current < 0) {
                throw new IllegalStateException();
            }
            return current;
        }

    }

}
