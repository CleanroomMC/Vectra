/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteFloatConsumer;
import com.cleanroommc.vectra.api.function.ByteFloatPredicate;
import com.cleanroommc.vectra.api.function.ByteFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.ByteToFloatFunction;
import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2FloatCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2FloatMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.bytes.Byte2FloatHashMap;
import com.cleanroommc.vectra.view.bytes.Byte2FloatMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Values sit densely in key order, and a 256-bit set of present keys ranks a key to its value.
 */
public final class ImmutableByte2FloatMap implements Byte2FloatMap, Immutable {

    private static final Byte2FloatMap EMPTY = new ImmutableByte2FloatMap(new Byte2FloatHashMap());

    private final long[] present = new long[4];
    private final float[] values;
    private final int ranks;

    private ImmutableByte2FloatMap(Byte2FloatHashMap map) {
        values = new float[map.size()];
        int[] n = { 0 };

        // the direct map visits keys in ascending unsigned order, which is rank order
        map.forEach((k, v) -> {
            Bits.set(present, k & 0xFF, true);
            values[n[0]++] = v;
        });
        ranks = Bits.ranks(present);
    }

    public static Byte2FloatMap empty() {
        return EMPTY;
    }

    public static Byte2FloatMap of(byte[] keys, float[] values) {
        Byte2FloatHashMap map = new Byte2FloatHashMap();
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableByte2FloatMap(map);
    }

    public static Byte2FloatMap copyOf(Byte2FloatMap map) {
        if (map instanceof ImmutableByte2FloatMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableByte2FloatMap(new Byte2FloatHashMap(map));
    }

    public static Byte2FloatMap wrap(Byte2FloatHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableByte2FloatMap(map);
    }

    @Override
    public int size() {
        return values.length;
    }

    @Override
    public float get(byte key) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? values[Bits.rank(present, ranks, i)] : 0;
    }

    @Override
    public float getOrDefault(byte key, float fallback) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? values[Bits.rank(present, ranks, i)] : fallback;
    }

    @Override
    public OptionalDouble getOptional(byte key) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? OptionalDouble.of(values[Bits.rank(present, ranks, i)]) : OptionalDouble.empty();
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
        int n = 0;
        for (int i = Bits.next(present, 0); i < 256; i = Bits.next(present, i + 1)) {
            if (!action.test((byte) i, values[n++])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public float put(byte key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float putIfAbsent(byte key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Byte2FloatMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(byte key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAdd(byte key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float updateAndGet(byte key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndUpdate(byte key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(byte key, ByteToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfPresent(byte key, ByteFloatToFloatFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float merge(byte key, float value, FloatBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ByteFloatPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return StreamSupport.intStream(SlotSpliterator.ofByte(new SlotSpliterator.Bitmap(present), -1, size(),
                        SharedArrays.BYTE_KEYS, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public DoubleStream valueStream() {
        return ArraySpliterators.stream(values, 0, size());
    }

    @Override
    public Byte2FloatCursor cursor() {
        return new Byte2FloatCursor() {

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
            public float value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[rank];
            }

            @Override
            public void value(float value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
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

}
