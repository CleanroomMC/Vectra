/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteCharConsumer;
import com.cleanroommc.vectra.api.function.ByteCharPredicate;
import com.cleanroommc.vectra.api.function.ByteCharToCharFunction;
import com.cleanroommc.vectra.api.function.ByteToCharFunction;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2CharCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2CharMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.bytes.Byte2CharHashMap;
import com.cleanroommc.vectra.view.bytes.Byte2CharMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Values sit densely in key order, and a 256-bit set of present keys ranks a key to its value.
 */
public final class ImmutableByte2CharMap implements Byte2CharMap, Immutable {

    private static final Byte2CharMap EMPTY = new ImmutableByte2CharMap(new Byte2CharHashMap());

    private final long[] present = new long[4];
    private final char[] values;
    private final int ranks;

    private ImmutableByte2CharMap(Byte2CharHashMap map) {
        values = new char[map.size()];
        int[] n = { 0 };

        // the direct map visits keys in ascending unsigned order, which is rank order
        map.forEach((k, v) -> {
            Bits.set(present, k & 0xFF, true);
            values[n[0]++] = v;
        });
        ranks = Bits.ranks(present);
    }

    public static Byte2CharMap empty() {
        return EMPTY;
    }

    public static Byte2CharMap of(byte[] keys, char[] values) {
        Byte2CharHashMap map = new Byte2CharHashMap();
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableByte2CharMap(map);
    }

    public static Byte2CharMap copyOf(Byte2CharMap map) {
        if (map instanceof ImmutableByte2CharMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableByte2CharMap(new Byte2CharHashMap(map));
    }

    public static Byte2CharMap wrap(Byte2CharHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableByte2CharMap(map);
    }

    @Override
    public int size() {
        return values.length;
    }

    @Override
    public char get(byte key) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? values[Bits.rank(present, ranks, i)] : 0;
    }

    @Override
    public char getOrDefault(byte key, char fallback) {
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
    public boolean containsValue(char value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(ByteCharConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ByteCharPredicate action) {
        long[] present = this.present;
        char[] values = this.values;
        int n = 0;
        for (int i = Bits.next(present, 0); i < 256; i = Bits.next(present, i + 1)) {
            if (!action.test((byte) i, values[n++])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public char put(byte key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char putIfAbsent(byte key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Byte2CharMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(byte key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndAdd(byte key, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char updateAndGet(byte key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char getAndUpdate(byte key, CharUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(byte key, ByteToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfPresent(byte key, ByteCharToCharFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char merge(byte key, char value, CharBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ByteCharPredicate filter) {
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
    public Byte2CharCursor cursor() {
        return new Byte2CharCursor() {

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
            public char value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[rank];
            }

            @Override
            public void value(char value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Byte, Character> asMap() {
        return new Byte2CharMapView(this);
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
