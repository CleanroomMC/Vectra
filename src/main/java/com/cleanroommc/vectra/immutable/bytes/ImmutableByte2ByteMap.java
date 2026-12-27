/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteByteConsumer;
import com.cleanroommc.vectra.api.function.ByteBytePredicate;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2ByteCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2ByteMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.bytes.Byte2ByteHashMap;
import com.cleanroommc.vectra.view.bytes.Byte2ByteMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Values sit densely in key order, and a 256-bit set of present keys ranks a key to its value.
 */
public final class ImmutableByte2ByteMap implements Byte2ByteMap, Immutable {

    private static final Byte2ByteMap EMPTY = new ImmutableByte2ByteMap(new Byte2ByteHashMap());

    private final long[] present = new long[4];
    private final byte[] values;
    private final int ranks;

    private ImmutableByte2ByteMap(Byte2ByteHashMap map) {
        values = new byte[map.size()];
        int[] n = { 0 };

        // the direct map visits keys in ascending unsigned order, which is rank order
        map.forEach((k, v) -> {
            Bits.set(present, k & 0xFF, true);
            values[n[0]++] = v;
        });
        ranks = Bits.ranks(present);
    }

    public static Byte2ByteMap empty() {
        return EMPTY;
    }

    public static Byte2ByteMap of(byte[] keysAndValues) {
        if ((keysAndValues.length & 1) != 0) {
            throw new IllegalArgumentException("Odd number of keys and values: " + keysAndValues.length);
        }
        byte[] keys = new byte[keysAndValues.length >> 1];
        byte[] values = new byte[keys.length];
        for (int i = 0; i < keys.length; i++) {
            keys[i] = keysAndValues[i << 1];
            values[i] = keysAndValues[(i << 1) + 1];
        }
        return of(keys, values);
    }

    public static Byte2ByteMap of(byte[] keys, byte[] values) {
        Byte2ByteHashMap map = new Byte2ByteHashMap();
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableByte2ByteMap(map);
    }

    public static Byte2ByteMap copyOf(Byte2ByteMap map) {
        if (map instanceof ImmutableByte2ByteMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableByte2ByteMap(new Byte2ByteHashMap(map));
    }

    public static Byte2ByteMap wrap(Byte2ByteHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableByte2ByteMap(map);
    }

    @Override
    public int size() {
        return values.length;
    }

    @Override
    public byte get(byte key) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? values[Bits.rank(present, ranks, i)] : 0;
    }

    @Override
    public byte getOrDefault(byte key, byte fallback) {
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
    public boolean containsValue(byte value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(ByteByteConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ByteBytePredicate action) {
        long[] present = this.present;
        byte[] values = this.values;
        int n = 0;
        for (int i = Bits.next(present, 0); i < 256; i = Bits.next(present, i + 1)) {
            if (!action.test((byte) i, values[n++])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public byte put(byte key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte putIfAbsent(byte key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Byte2ByteMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(byte key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAdd(byte key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte updateAndGet(byte key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndUpdate(byte key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(byte key, ByteUnaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfPresent(byte key, ByteBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte merge(byte key, byte value, ByteBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ByteBytePredicate filter) {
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
    public Byte2ByteCursor cursor() {
        return new Byte2ByteCursor() {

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
            public byte value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[rank];
            }

            @Override
            public void value(byte value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Byte, Byte> asMap() {
        return new Byte2ByteMapView(this);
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
