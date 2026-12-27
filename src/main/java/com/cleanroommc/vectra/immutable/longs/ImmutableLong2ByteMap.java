/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.LongByteConsumer;
import com.cleanroommc.vectra.api.function.LongBytePredicate;
import com.cleanroommc.vectra.api.function.LongByteToByteFunction;
import com.cleanroommc.vectra.api.function.LongToByteFunction;
import com.cleanroommc.vectra.api.map.longs.Long2ByteCursor;
import com.cleanroommc.vectra.api.map.longs.Long2ByteMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.longs.Long2ByteHashMap;
import com.cleanroommc.vectra.view.longs.Long2ByteMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.StreamSupport;

public final class ImmutableLong2ByteMap implements Long2ByteMap, Immutable {

    private static final Long2ByteMap EMPTY = new ImmutableLong2ByteMap(new Long2ByteHashMap());

    private final long[] keys;
    private final byte[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableLong2ByteMap(Long2ByteHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new long[capacity + 1];
        values = new byte[capacity + 1];
        size = map.size();
        containsZero = map.containsKey(0);
        map.forEach(this::fill);
    }

    public static Long2ByteMap empty() {
        return EMPTY;
    }

    public static Long2ByteMap of(long[] keys, byte[] values) {
        Long2ByteHashMap map = new Long2ByteHashMap(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableLong2ByteMap(map);
    }

    public static Long2ByteMap copyOf(Long2ByteMap map) {
        if (map instanceof ImmutableLong2ByteMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableLong2ByteMap(new Long2ByteHashMap(map));
    }

    public static Long2ByteMap wrap(Long2ByteHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableLong2ByteMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public byte get(long key) {
        long[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? values[mask + 1] : 0;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            long k = keys[i];
            if (k == key) {
                return values[i];
            }
            if (k == 0) {
                return 0;
            }
        }
    }

    @Override
    public byte getOrDefault(long key, byte fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalInt getOptional(long key) {
        int slot = find(key);
        return slot < 0 ? OptionalInt.empty() : OptionalInt.of(values[slot]);
    }

    @Override
    public boolean containsKey(long key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(byte value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(LongByteConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(LongBytePredicate action) {
        long[] keys = this.keys;
        byte[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test(0, values[capacity])) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            long k = keys[i];
            if (k != 0 && !action.test(k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public byte put(long key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte putIfAbsent(long key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Long2ByteMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(long key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAdd(long key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte updateAndGet(long key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndUpdate(long key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(long key, LongToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfPresent(long key, LongByteToByteFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte merge(long key, byte value, ByteBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(LongBytePredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public LongStream keyStream() {
        return StreamSupport.longStream(SlotSpliterator.ofLong(keys, containsZero ? keys.length - 1 : -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public IntStream valueStream() {
        return StreamSupport.intStream(SlotSpliterator.ofByte(keys, containsZero ? keys.length - 1 : -1, size, values,
                        Spliterator.NONNULL),
                false);
    }

    @Override
    public Long2ByteCursor cursor() {
        return new Long2ByteCursor() {

            private int pos = keys.length;
            private int remaining = size;
            private int current = -1;

            @Override
            public boolean hasNext() {
                return remaining != 0;
            }

            @Override
            public void next() {
                if (remaining == 0) {
                    throw new NoSuchElementException();
                }
                remaining--;
                long[] keys = ImmutableLong2ByteMap.this.keys;
                int p = pos - 1;
                if (p == keys.length - 1) {
                    if (containsZero) {
                        pos = p;
                        current = p;
                        return;
                    }
                    p--;
                }
                while (keys[p] == 0) {
                    p--;
                }
                pos = p;
                current = p;
            }

            @Override
            public long key() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return keys[current];
            }

            @Override
            public byte value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[current];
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
    public Map<Long, Byte> asMap() {
        return new Long2ByteMapView(this);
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
     * Returns the slot holding {@code key}, or {@code -1}.
     */
    private int find(long key) {
        long[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? mask + 1 : -1;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            long k = keys[i];
            if (k == key) {
                return i;
            }
            if (k == 0) {
                return -1;
            }
        }
    }

    private void fill(long key, byte value) {
        int mask = keys.length - 2;
        if (key == 0) {
            values[mask + 1] = value;
            return;
        }
        int i = Hashing.mix(key) & mask;
        while (keys[i] != 0) {
            i = (i + 1) & mask;
        }
        keys[i] = key;
        values[i] = value;
    }

}
