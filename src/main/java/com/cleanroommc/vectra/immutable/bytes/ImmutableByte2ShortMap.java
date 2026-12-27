/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteShortConsumer;
import com.cleanroommc.vectra.api.function.ByteShortPredicate;
import com.cleanroommc.vectra.api.function.ByteShortToShortFunction;
import com.cleanroommc.vectra.api.function.ByteToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2ShortCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2ShortMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.bytes.Byte2ShortHashMap;
import com.cleanroommc.vectra.view.bytes.Byte2ShortMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Values sit densely in key order, and a 256-bit set of present keys ranks a key to its value.
 */
public final class ImmutableByte2ShortMap implements Byte2ShortMap, Immutable {

    private static final Byte2ShortMap EMPTY = new ImmutableByte2ShortMap(new Byte2ShortHashMap());

    private final long[] present = new long[4];
    private final short[] values;
    private final int ranks;

    private ImmutableByte2ShortMap(Byte2ShortHashMap map) {
        values = new short[map.size()];
        int[] n = { 0 };

        // the direct map visits keys in ascending unsigned order, which is rank order
        map.forEach((k, v) -> {
            Bits.set(present, k & 0xFF, true);
            values[n[0]++] = v;
        });
        ranks = Bits.ranks(present);
    }

    public static Byte2ShortMap empty() {
        return EMPTY;
    }

    public static Byte2ShortMap of(byte[] keys, short[] values) {
        Byte2ShortHashMap map = new Byte2ShortHashMap();
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableByte2ShortMap(map);
    }

    public static Byte2ShortMap copyOf(Byte2ShortMap map) {
        if (map instanceof ImmutableByte2ShortMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableByte2ShortMap(new Byte2ShortHashMap(map));
    }

    public static Byte2ShortMap wrap(Byte2ShortHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableByte2ShortMap(map);
    }

    @Override
    public int size() {
        return values.length;
    }

    @Override
    public short get(byte key) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? values[Bits.rank(present, ranks, i)] : 0;
    }

    @Override
    public short getOrDefault(byte key, short fallback) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? values[Bits.rank(present, ranks, i)] : fallback;
    }

    @Override
    public OptionalInt getOptional(byte key) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? OptionalInt.of(values[Bits.rank(present, ranks, i)]) : OptionalInt.empty();
    }

    @Override
    public boolean containsKey(byte key) {
        return Bits.get(present, key & 0xFF);
    }

    @Override
    public boolean containsValue(short value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(ByteShortConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ByteShortPredicate action) {
        long[] present = this.present;
        short[] values = this.values;
        int n = 0;
        for (int i = Bits.next(present, 0); i < 256; i = Bits.next(present, i + 1)) {
            if (!action.test((byte) i, values[n++])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public short put(byte key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short putIfAbsent(byte key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Byte2ShortMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(byte key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAdd(byte key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short updateAndGet(byte key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndUpdate(byte key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(byte key, ByteToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfPresent(byte key, ByteShortToShortFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short merge(byte key, short value, ShortBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ByteShortPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return StreamSupport.intStream(SlotSpliterator.ofByte(new SlotSpliterator.Bitmap(present), -1, size(),
                        SharedArrays.BYTE_KEYS, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public IntStream valueStream() {
        return ArraySpliterators.stream(values, 0, size());
    }

    @Override
    public Byte2ShortCursor cursor() {
        return new Byte2ShortCursor() {

            private int next = Bits.next(present, 0);
            private int current = -1;
            private int rank = -1;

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
                rank++;
                next = Bits.next(present, next + 1);
            }

            @Override
            public byte key() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return (byte) current;
            }

            @Override
            public short value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[rank];
            }

            @Override
            public void value(short value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Byte, Short> asMap() {
        return new Byte2ShortMapView(this);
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

}
