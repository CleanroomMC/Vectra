/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.bytes;

import com.cleanroommc.vectra.api.function.ByteLongConsumer;
import com.cleanroommc.vectra.api.function.ByteLongPredicate;
import com.cleanroommc.vectra.api.function.ByteLongToLongFunction;
import com.cleanroommc.vectra.api.function.ByteToLongFunction;
import com.cleanroommc.vectra.api.map.bytes.Byte2LongCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2LongMap;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.bytes.Byte2LongMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalLong;
import java.util.Spliterator;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.StreamSupport;

/**
 * Direct {@link Byte2LongMap}. A 256-slot value array is indexed by the unsigned key, so nothing hashes or probes, and
 * a 256-bit set records which keys are present. Absent slots hold 0.
 *
 * <p>Use this map for frequent lookups and updates across the byte range. The first insertion allocates
 * space for every possible key. For a fixed, sparse set of keys, {@link Byte2LongMap#copyOf} packs the
 * values into a smaller array.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Byte2LongHashMap implements Byte2LongMap, Trimmable {

    private final long[] present = new long[4];

    private long[] values = SharedArrays.LONGS_256;
    private int size;

    /**
     * Creates an empty map.
     */
    public Byte2LongHashMap() { }

    /**
     * Creates an empty map. Every map holds all 256 keys without resizing, so {@code expectedSize} is only checked.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    public Byte2LongHashMap(int expectedSize) {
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
    public Byte2LongHashMap(Byte2LongMap map) {
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public long get(byte key) {
        return values[key & 0xFF];
    }

    @Override
    public long getOrDefault(byte key, long fallback) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? values[i] : fallback;
    }

    @Override
    public OptionalLong getOptional(byte key) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? OptionalLong.of(values[i]) : OptionalLong.empty();
    }

    @Override
    public boolean containsKey(byte key) {
        return Bits.get(present, key & 0xFF);
    }

    @Override
    public boolean containsValue(long value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public long put(byte key, long value) {
        int i = key & 0xFF;
        claim(i);
        long old = values[i];
        values[i] = value;
        return old;
    }

    @Override
    public long putIfAbsent(byte key, long value) {
        int i = key & 0xFF;
        if (!claim(i)) {
            return values[i];
        }
        values[i] = value;
        return 0;
    }

    @Override
    public long remove(byte key) {
        int i = key & 0xFF;
        if (!Bits.get(present, i)) {
            return 0;
        }
        long old = values[i];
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
            values = SharedArrays.LONGS_256;
        }
    }

    @Override
    public long addAndGet(byte key, long delta) {
        int i = key & 0xFF;
        claim(i);
        return values[i] += delta;
    }

    @Override
    public long getAndAdd(byte key, long delta) {
        int i = key & 0xFF;
        claim(i);
        long old = values[i];
        values[i] = old + delta;
        return old;
    }

    @Override
    public long updateAndGet(byte key, LongUnaryOperator update) {
        int i = key & 0xFF;
        long value = update.applyAsLong(values[i]);
        claim(i);
        values[i] = value;
        return value;
    }

    @Override
    public long getAndUpdate(byte key, LongUnaryOperator update) {
        int i = key & 0xFF;
        long old = values[i];
        long value = update.applyAsLong(old);
        claim(i);
        values[i] = value;
        return old;
    }

    @Override
    public long computeIfAbsent(byte key, ByteToLongFunction mapping) {
        int i = key & 0xFF;
        if (Bits.get(present, i)) {
            return values[i];
        }
        long value = mapping.applyAsLong(key);
        claim(i);
        values[i] = value;
        return value;
    }

    @Override
    public long computeIfPresent(byte key, ByteLongToLongFunction remapping) {
        int i = key & 0xFF;
        if (!Bits.get(present, i)) {
            return 0;
        }
        long value = remapping.applyAsLong(key, values[i]);
        values[i] = value;
        return value;
    }

    @Override
    public long merge(byte key, long value, LongBinaryOperator remapping) {
        int i = key & 0xFF;
        long next = Bits.get(present, i) ? remapping.applyAsLong(values[i], value) : value;
        claim(i);
        values[i] = next;
        return next;
    }

    @Override
    public void forEach(ByteLongConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ByteLongPredicate action) {
        long[] present = this.present;
        long[] values = this.values;
        for (int i = Bits.next(present, 0); i < 256; i = Bits.next(present, i + 1)) {
            if (!action.test((byte) i, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(ByteLongPredicate filter) {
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
    public LongStream valueStream() {
        return StreamSupport.longStream(SlotSpliterator.ofLong(new SlotSpliterator.Bitmap(present), -1, size, values,
                        Spliterator.NONNULL),
                false);
    }

    @Override
    public Byte2LongCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Byte, Long> asMap() {
        return new Byte2LongMapView(this);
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
        if (values == SharedArrays.LONGS_256) {
            values = new long[256];
        }
        size++;
        return true;
    }

    private void eraseAt(int i) {
        Bits.set(present, i, false);
        values[i] = 0;
        size--;
    }

    private final class Cursor implements Byte2LongCursor {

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
        public long value() {
            return values[slot()];
        }

        @Override
        public void value(long value) {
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
