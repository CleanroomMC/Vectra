/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.bytes;

import com.cleanroommc.vectra.api.function.ByteIntConsumer;
import com.cleanroommc.vectra.api.function.ByteIntPredicate;
import com.cleanroommc.vectra.api.function.ByteIntToIntFunction;
import com.cleanroommc.vectra.api.function.ByteToIntFunction;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntMap;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.bytes.Byte2IntMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Direct {@link Byte2IntMap}. A 256-slot value array is indexed by the unsigned key, so nothing hashes or probes, and
 * a 256-bit set records which keys are present. Absent slots hold 0.
 *
 * <p>Use this map for frequent lookups and updates across the byte range. The first insertion allocates
 * space for every possible key. For a fixed, sparse set of keys, {@link Byte2IntMap#copyOf} packs the
 * values into a smaller array.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Byte2IntHashMap implements Byte2IntMap, Trimmable {

    private final long[] present = new long[4];

    private int[] values = SharedArrays.INTS_256;
    private int size;

    /**
     * Creates an empty map.
     */
    public Byte2IntHashMap() { }

    /**
     * Creates an empty map. Every map holds all 256 keys without resizing, so {@code expectedSize} is only checked.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    public Byte2IntHashMap(int expectedSize) {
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
    public Byte2IntHashMap(Byte2IntMap map) {
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public int get(byte key) {
        return values[key & 0xFF];
    }

    @Override
    public int getOrDefault(byte key, int fallback) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? values[i] : fallback;
    }

    @Override
    public OptionalInt getOptional(byte key) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? OptionalInt.of(values[i]) : OptionalInt.empty();
    }

    @Override
    public boolean containsKey(byte key) {
        return Bits.get(present, key & 0xFF);
    }

    @Override
    public boolean containsValue(int value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public int put(byte key, int value) {
        int i = key & 0xFF;
        claim(i);
        int old = values[i];
        values[i] = value;
        return old;
    }

    @Override
    public int putIfAbsent(byte key, int value) {
        int i = key & 0xFF;
        if (!claim(i)) {
            return values[i];
        }
        values[i] = value;
        return 0;
    }

    @Override
    public int remove(byte key) {
        int i = key & 0xFF;
        if (!Bits.get(present, i)) {
            return 0;
        }
        int old = values[i];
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
            values = SharedArrays.INTS_256;
        }
    }

    @Override
    public int addAndGet(byte key, int delta) {
        int i = key & 0xFF;
        claim(i);
        return values[i] += delta;
    }

    @Override
    public int getAndAdd(byte key, int delta) {
        int i = key & 0xFF;
        claim(i);
        int old = values[i];
        values[i] = old + delta;
        return old;
    }

    @Override
    public int updateAndGet(byte key, IntUnaryOperator update) {
        int i = key & 0xFF;
        int value = update.applyAsInt(values[i]);
        claim(i);
        values[i] = value;
        return value;
    }

    @Override
    public int getAndUpdate(byte key, IntUnaryOperator update) {
        int i = key & 0xFF;
        int old = values[i];
        int value = update.applyAsInt(old);
        claim(i);
        values[i] = value;
        return old;
    }

    @Override
    public int computeIfAbsent(byte key, ByteToIntFunction mapping) {
        int i = key & 0xFF;
        if (Bits.get(present, i)) {
            return values[i];
        }
        int value = mapping.applyAsInt(key);
        claim(i);
        values[i] = value;
        return value;
    }

    @Override
    public int computeIfPresent(byte key, ByteIntToIntFunction remapping) {
        int i = key & 0xFF;
        if (!Bits.get(present, i)) {
            return 0;
        }
        int value = remapping.applyAsInt(key, values[i]);
        values[i] = value;
        return value;
    }

    @Override
    public int merge(byte key, int value, IntBinaryOperator remapping) {
        int i = key & 0xFF;
        int next = Bits.get(present, i) ? remapping.applyAsInt(values[i], value) : value;
        claim(i);
        values[i] = next;
        return next;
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
        long[] present = this.present;
        int[] values = this.values;
        for (int i = Bits.next(present, 0); i < 256; i = Bits.next(present, i + 1)) {
            if (!action.test((byte) i, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(ByteIntPredicate filter) {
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
    public IntStream valueStream() {
        return StreamSupport.intStream(SlotSpliterator.ofInt(new SlotSpliterator.Bitmap(present), -1, size, values,
                        Spliterator.NONNULL),
                false);
    }

    @Override
    public Byte2IntCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Byte, Integer> asMap() {
        return new Byte2IntMapView(this);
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
        if (values == SharedArrays.INTS_256) {
            values = new int[256];
        }
        size++;
        return true;
    }

    private void eraseAt(int i) {
        Bits.set(present, i, false);
        values[i] = 0;
        size--;
    }

    private final class Cursor implements Byte2IntCursor {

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
        public int value() {
            return values[slot()];
        }

        @Override
        public void value(int value) {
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
