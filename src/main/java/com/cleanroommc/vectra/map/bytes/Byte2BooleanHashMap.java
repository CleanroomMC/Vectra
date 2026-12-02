/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.bytes;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.ByteBooleanConsumer;
import com.cleanroommc.vectra.api.function.ByteBooleanPredicate;
import com.cleanroommc.vectra.api.function.ByteBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.ByteToBooleanFunction;
import com.cleanroommc.vectra.api.map.bytes.Byte2BooleanCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2BooleanMap;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.bytes.Byte2BooleanMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Direct {@link Byte2BooleanMap}. A 256-slot value array is indexed by the unsigned key, so nothing hashes or probes, and
 * a 256-bit set records which keys are present. Absent slots hold false.
 *
 * <p>Use this map for frequent lookups and updates across the byte range. The first insertion allocates
 * space for every possible key. For a fixed, sparse set of keys, {@link Byte2BooleanMap#copyOf} packs the
 * values into a smaller array.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Byte2BooleanHashMap implements Byte2BooleanMap, Trimmable {

    private final long[] present = new long[4];

    private long[] values = SharedArrays.LONGS_4;
    private int size;

    /**
     * Creates an empty map.
     */
    public Byte2BooleanHashMap() { }

    /**
     * Creates an empty map. Every map holds all 256 keys without resizing, so {@code expectedSize} is only checked.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    public Byte2BooleanHashMap(int expectedSize) {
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
    public Byte2BooleanHashMap(Byte2BooleanMap map) {
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean get(byte key) {
        return Bits.get(values, key & 0xFF);
    }

    @Override
    public boolean getOrDefault(byte key, boolean fallback) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? Bits.get(values, i) : fallback;
    }

    @Override
    public OptionalInt getOptional(byte key) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? OptionalInt.of((Bits.get(values, i) ? 1 : 0)) : OptionalInt.empty();
    }

    @Override
    public boolean containsKey(byte key) {
        return Bits.get(present, key & 0xFF);
    }

    @Override
    public boolean containsValue(boolean value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public boolean put(byte key, boolean value) {
        int i = key & 0xFF;
        claim(i);
        boolean old = Bits.get(values, i);
        Bits.set(values, i, value);
        return old;
    }

    @Override
    public boolean putIfAbsent(byte key, boolean value) {
        int i = key & 0xFF;
        if (!claim(i)) {
            return Bits.get(values, i);
        }
        Bits.set(values, i, value);
        return false;
    }

    @Override
    public boolean remove(byte key) {
        int i = key & 0xFF;
        if (!Bits.get(present, i)) {
            return false;
        }
        boolean old = Bits.get(values, i);
        eraseAt(i);
        return old;
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(present, 0);
            Arrays.fill(values, 0L);
            size = 0;
        }
    }

    @Override
    public void trimToSize() {
        if (size == 0) {
            values = SharedArrays.LONGS_4;
        }
    }

    @Override
    public boolean flip(byte key) {
        int i = key & 0xFF;
        claim(i);
        return Bits.flip(values, i);
    }

    @Override
    public boolean updateAndGet(byte key, BooleanUnaryOperator update) {
        int i = key & 0xFF;
        boolean value = update.applyAsBoolean(Bits.get(values, i));
        claim(i);
        Bits.set(values, i, value);
        return value;
    }

    @Override
    public boolean getAndUpdate(byte key, BooleanUnaryOperator update) {
        int i = key & 0xFF;
        boolean old = Bits.get(values, i);
        boolean value = update.applyAsBoolean(old);
        claim(i);
        Bits.set(values, i, value);
        return old;
    }

    @Override
    public boolean computeIfAbsent(byte key, ByteToBooleanFunction mapping) {
        int i = key & 0xFF;
        if (Bits.get(present, i)) {
            return Bits.get(values, i);
        }
        boolean value = mapping.applyAsBoolean(key);
        claim(i);
        Bits.set(values, i, value);
        return value;
    }

    @Override
    public boolean computeIfPresent(byte key, ByteBooleanToBooleanFunction remapping) {
        int i = key & 0xFF;
        if (!Bits.get(present, i)) {
            return false;
        }
        boolean value = remapping.applyAsBoolean(key, Bits.get(values, i));
        Bits.set(values, i, value);
        return value;
    }

    @Override
    public boolean merge(byte key, boolean value, BooleanBinaryOperator remapping) {
        int i = key & 0xFF;
        boolean next = Bits.get(present, i) ? remapping.applyAsBoolean(Bits.get(values, i), value) : value;
        claim(i);
        Bits.set(values, i, next);
        return next;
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
        long[] present = this.present;
        long[] values = this.values;
        for (int i = Bits.next(present, 0); i < 256; i = Bits.next(present, i + 1)) {
            if (!action.test((byte) i, Bits.get(values, i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(ByteBooleanPredicate filter) {
        int before = size;
        long[] present = this.present;
        for (int i = Bits.next(present, 0); i < 256; i = Bits.next(present, i + 1)) {
            if (filter.test((byte) i, Bits.get(values, i))) {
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
        return StreamSupport.intStream(SlotSpliterator.ofBoolean(new SlotSpliterator.Bitmap(present), -1, size, values,
                        Spliterator.NONNULL),
                false);
    }

    @Override
    public Byte2BooleanCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Byte, Boolean> asMap() {
        return new Byte2BooleanMapView(this);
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
        if (values == SharedArrays.LONGS_4) {
            values = new long[Bits.words(256)];
        }
        size++;
        return true;
    }

    private void eraseAt(int i) {
        Bits.set(present, i, false);
        Bits.set(values, i, false);
        size--;
    }

    private final class Cursor implements Byte2BooleanCursor {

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
        public boolean value() {
            return Bits.get(values, slot());
        }

        @Override
        public void value(boolean value) {
            Bits.set(values, slot(), value);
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
