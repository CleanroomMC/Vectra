/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.ByteBooleanConsumer;
import com.cleanroommc.vectra.api.function.ByteBooleanPredicate;
import com.cleanroommc.vectra.api.function.ByteBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.ByteToBooleanFunction;
import com.cleanroommc.vectra.api.map.bytes.Byte2BooleanCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2BooleanMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.bytes.Byte2BooleanHashMap;
import com.cleanroommc.vectra.view.bytes.Byte2BooleanMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Values sit densely in key order, and a 256-bit set of present keys ranks a key to its value.
 */
public final class ImmutableByte2BooleanMap implements Byte2BooleanMap, Immutable {

    private static final Byte2BooleanMap EMPTY = new ImmutableByte2BooleanMap(new Byte2BooleanHashMap());

    private final long[] present = new long[4];
    private final long[] values;
    private final int ranks;

    private ImmutableByte2BooleanMap(Byte2BooleanHashMap map) {
        values = new long[Bits.words(map.size())];
        int[] n = { 0 };

        // the direct map visits keys in ascending unsigned order, which is rank order
        map.forEach((k, v) -> {
            Bits.set(present, k & 0xFF, true);
            Bits.set(values, n[0]++, v);
        });
        ranks = Bits.ranks(present);
    }

    public static Byte2BooleanMap empty() {
        return EMPTY;
    }

    public static Byte2BooleanMap of(byte[] keys, boolean[] values) {
        Byte2BooleanHashMap map = new Byte2BooleanHashMap();
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableByte2BooleanMap(map);
    }

    public static Byte2BooleanMap copyOf(Byte2BooleanMap map) {
        if (map instanceof ImmutableByte2BooleanMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableByte2BooleanMap(new Byte2BooleanHashMap(map));
    }

    public static Byte2BooleanMap wrap(Byte2BooleanHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableByte2BooleanMap(map);
    }

    @Override
    public int size() {
        return (ranks >>> 24) + Long.bitCount(present[3]);
    }

    @Override
    public boolean get(byte key) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? Bits.get(values, Bits.rank(present, ranks, i)) : false;
    }

    @Override
    public boolean getOrDefault(byte key, boolean fallback) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? Bits.get(values, Bits.rank(present, ranks, i)) : fallback;
    }

    @Override
    public OptionalInt getOptional(byte key) {
        int i = key & 0xFF;
        return Bits.get(present, i)
                ? OptionalInt.of((Bits.get(values, Bits.rank(present, ranks, i)) ? 1 : 0))
                : OptionalInt.empty();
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
        int n = 0;
        for (int i = Bits.next(present, 0); i < 256; i = Bits.next(present, i + 1)) {
            if (!action.test((byte) i, Bits.get(values, n++))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean put(byte key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean putIfAbsent(byte key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Byte2BooleanMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean updateAndGet(byte key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndUpdate(byte key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(byte key, ByteToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfPresent(byte key, ByteBooleanToBooleanFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean merge(byte key, boolean value, BooleanBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ByteBooleanPredicate filter) {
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
        return ArraySpliterators.streamBits(values, 0, size());
    }

    @Override
    public Byte2BooleanCursor cursor() {
        return new Byte2BooleanCursor() {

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
            public boolean value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return Bits.get(values, rank);
            }

            @Override
            public void value(boolean value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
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

}
