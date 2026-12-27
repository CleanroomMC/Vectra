/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.IntByteConsumer;
import com.cleanroommc.vectra.api.function.IntBytePredicate;
import com.cleanroommc.vectra.api.function.IntByteToByteFunction;
import com.cleanroommc.vectra.api.function.IntToByteFunction;
import com.cleanroommc.vectra.api.map.ints.Int2ByteCursor;
import com.cleanroommc.vectra.api.map.ints.Int2ByteMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.ints.Int2ByteHashMap;
import com.cleanroommc.vectra.view.ints.Int2ByteMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableInt2ByteMap implements Int2ByteMap, Immutable {

    private static final Int2ByteMap EMPTY = new ImmutableInt2ByteMap(new Int2ByteHashMap());

    private final int[] keys;
    private final byte[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableInt2ByteMap(Int2ByteHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new int[capacity + 1];
        values = new byte[capacity + 1];
        size = map.size();
        containsZero = map.containsKey(0);
        map.forEach(this::fill);
    }

    public static Int2ByteMap empty() {
        return EMPTY;
    }

    public static Int2ByteMap of(int[] keys, byte[] values) {
        Int2ByteHashMap map = new Int2ByteHashMap(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableInt2ByteMap(map);
    }

    public static Int2ByteMap copyOf(Int2ByteMap map) {
        if (map instanceof ImmutableInt2ByteMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableInt2ByteMap(new Int2ByteHashMap(map));
    }

    public static Int2ByteMap wrap(Int2ByteHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableInt2ByteMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public byte get(int key) {
        int[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? values[mask + 1] : 0;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            int k = keys[i];
            if (k == key) {
                return values[i];
            }
            if (k == 0) {
                return 0;
            }
        }
    }

    @Override
    public byte getOrDefault(int key, byte fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalInt getOptional(int key) {
        int slot = find(key);
        return slot < 0 ? OptionalInt.empty() : OptionalInt.of(values[slot]);
    }

    @Override
    public boolean containsKey(int key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(byte value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(IntByteConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(IntBytePredicate action) {
        int[] keys = this.keys;
        byte[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test(0, values[capacity])) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            int k = keys[i];
            if (k != 0 && !action.test(k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public byte put(int key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte putIfAbsent(int key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Int2ByteMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(int key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndAdd(int key, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte updateAndGet(int key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte getAndUpdate(int key, ByteUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(int key, IntToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfPresent(int key, IntByteToByteFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte merge(int key, byte value, ByteBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(IntBytePredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return StreamSupport.intStream(SlotSpliterator.ofInt(keys, containsZero ? keys.length - 1 : -1, size, keys,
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
    public Int2ByteCursor cursor() {
        return new Int2ByteCursor() {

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
                int[] keys = ImmutableInt2ByteMap.this.keys;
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
            public int key() {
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
    public Map<Integer, Byte> asMap() {
        return new Int2ByteMapView(this);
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
    private int find(int key) {
        int[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? mask + 1 : -1;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            int k = keys[i];
            if (k == key) {
                return i;
            }
            if (k == 0) {
                return -1;
            }
        }
    }

    private void fill(int key, byte value) {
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
