/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteIntConsumer;
import com.cleanroommc.vectra.api.function.ByteIntPredicate;
import com.cleanroommc.vectra.api.function.ByteIntToIntFunction;
import com.cleanroommc.vectra.api.function.ByteToIntFunction;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.bytes.Byte2IntHashMap;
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
 * Values sit densely in key order, and a 256-bit set of present keys ranks a key to its value.
 */
public final class ImmutableByte2IntMap implements Byte2IntMap, Immutable {

    private static final Byte2IntMap EMPTY = new ImmutableByte2IntMap(new Byte2IntHashMap());

    private final long[] present = new long[4];
    private final int[] values;
    private final int ranks;

    private ImmutableByte2IntMap(Byte2IntHashMap map) {
        values = new int[map.size()];
        int[] n = { 0 };

        // the direct map visits keys in ascending unsigned order, which is rank order
        map.forEach((k, v) -> {
            Bits.set(present, k & 0xFF, true);
            values[n[0]++] = v;
        });
        ranks = Bits.ranks(present);
    }

    public static Byte2IntMap empty() {
        return EMPTY;
    }

    public static Byte2IntMap of(byte[] keys, int[] values) {
        Byte2IntHashMap map = new Byte2IntHashMap();
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableByte2IntMap(map);
    }

    public static Byte2IntMap copyOf(Byte2IntMap map) {
        if (map instanceof ImmutableByte2IntMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableByte2IntMap(new Byte2IntHashMap(map));
    }

    public static Byte2IntMap wrap(Byte2IntHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableByte2IntMap(map);
    }

    @Override
    public int size() {
        return values.length;
    }

    @Override
    public int get(byte key) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? values[Bits.rank(present, ranks, i)] : 0;
    }

    @Override
    public int getOrDefault(byte key, int fallback) {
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
    public boolean containsValue(int value) {
        return !forEachWhile((_, v) -> v != value);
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
        int n = 0;
        for (int i = Bits.next(present, 0); i < 256; i = Bits.next(present, i + 1)) {
            if (!action.test((byte) i, values[n++])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int put(byte key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int putIfAbsent(byte key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Byte2IntMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(byte key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndAdd(byte key, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int updateAndGet(byte key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getAndUpdate(byte key, IntUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(byte key, ByteToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfPresent(byte key, ByteIntToIntFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int merge(byte key, int value, IntBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ByteIntPredicate filter) {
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
        return Arrays.stream(values, 0, size());
    }

    @Override
    public Byte2IntCursor cursor() {
        return new Byte2IntCursor() {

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
            public int value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[rank];
            }

            @Override
            public void value(int value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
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

}
