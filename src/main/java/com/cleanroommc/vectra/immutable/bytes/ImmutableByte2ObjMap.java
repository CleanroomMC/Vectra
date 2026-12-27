/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteFunction;
import com.cleanroommc.vectra.api.function.ByteObjConsumer;
import com.cleanroommc.vectra.api.function.ByteObjFunction;
import com.cleanroommc.vectra.api.function.ByteObjPredicate;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.bytes.Byte2ObjHashMap;
import com.cleanroommc.vectra.view.bytes.Byte2ObjMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Spliterator;
import java.util.function.BiFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Values sit densely in key order, and a 256-bit set of present keys ranks a key to its value.
 *
 * @param <V> the value type
 */
@SuppressWarnings("unchecked")
public final class ImmutableByte2ObjMap<V> implements Byte2ObjMap<V>, Immutable {

    @SuppressWarnings("rawtypes")
    private static final ImmutableByte2ObjMap EMPTY = new ImmutableByte2ObjMap(new Byte2ObjHashMap<>());

    private final long[] present = new long[4];
    private final int ranks;
    private final Object[] values;

    private ImmutableByte2ObjMap(Byte2ObjHashMap<V> map) {
        values = new Object[map.size()];
        int[] n = { 0 };

        // the direct map visits keys in ascending unsigned order, which is rank order
        map.forEach((k, v) -> {
            Bits.set(present, k & 0xFF, true);
            values[n[0]++] = v;
        });
        ranks = Bits.ranks(present);
    }

    public static <V> Byte2ObjMap<V> empty() {
        return (Byte2ObjMap<V>) EMPTY;
    }

    public static <V> Byte2ObjMap<V> of(byte[] keys, Object[] values) {
        Byte2ObjHashMap<V> map = new Byte2ObjHashMap<>();
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], (V) values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableByte2ObjMap<>(map);
    }

    public static <V> Byte2ObjMap<V> copyOf(Byte2ObjMap<? extends V> map) {
        if (map instanceof ImmutableByte2ObjMap) {
            return (Byte2ObjMap<V>) map;
        }
        return map.isEmpty() ? empty() : new ImmutableByte2ObjMap<>(new Byte2ObjHashMap<>(map));
    }

    public static <V> Byte2ObjMap<V> wrap(Byte2ObjHashMap<V> map) {
        return map.isEmpty() ? empty() : new ImmutableByte2ObjMap<>(map);
    }

    @Override
    public int size() {
        return values.length;
    }

    @Override
    public V get(byte key) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? (V) values[Bits.rank(present, ranks, i)] : null;
    }

    @Override
    public V getOrDefault(byte key, V fallback) {
        int i = key & 0xFF;
        return Bits.get(present, i) ? (V) values[Bits.rank(present, ranks, i)] : fallback;
    }

    @Override
    public boolean containsKey(byte key) {
        return Bits.get(present, key & 0xFF);
    }

    @Override
    public boolean containsValue(V value) {
        return !forEachWhile((_, v) -> !v.equals(value));
    }

    @Override
    public void forEach(ByteObjConsumer<? super V> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ByteObjPredicate<? super V> action) {
        long[] present = this.present;
        Object[] values = this.values;
        int n = 0;
        for (int i = Bits.next(present, 0); i < 256; i = Bits.next(present, i + 1)) {
            if (!action.test((byte) i, (V) values[n++])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public V put(byte key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V putIfAbsent(byte key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Byte2ObjMap<? extends V> map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(byte key, ByteFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfPresent(byte key, ByteObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V compute(byte key, ByteObjFunction<? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V merge(byte key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ByteObjPredicate<? super V> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return StreamSupport.intStream(SlotSpliterator.ofByte(new SlotSpliterator.Bitmap(present), -1, values.length,
                        SharedArrays.BYTE_KEYS, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public Stream<V> valueStream() {
        return Arrays.stream((V[]) values);
    }

    @Override
    public Byte2ObjCursor<V> cursor() {
        return new Byte2ObjCursor<>() {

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
            public V value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return (V) values[rank];
            }

            @Override
            public void value(V value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Byte, V> asMap() {
        return new Byte2ObjMapView<>(this);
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
