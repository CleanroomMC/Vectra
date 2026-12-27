/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntShortConsumer;
import com.cleanroommc.vectra.api.function.IntShortPredicate;
import com.cleanroommc.vectra.api.function.IntShortToShortFunction;
import com.cleanroommc.vectra.api.function.IntToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.ints.Int2ShortCursor;
import com.cleanroommc.vectra.api.map.ints.Int2ShortMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.ints.Int2ShortHashMap;
import com.cleanroommc.vectra.view.ints.Int2ShortMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableInt2ShortMap implements Int2ShortMap, Immutable {

    private static final Int2ShortMap EMPTY = new ImmutableInt2ShortMap(new Int2ShortHashMap());

    private final int[] keys;
    private final short[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableInt2ShortMap(Int2ShortHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new int[capacity + 1];
        values = new short[capacity + 1];
        size = map.size();
        containsZero = map.containsKey(0);
        map.forEach(this::fill);
    }

    public static Int2ShortMap empty() {
        return EMPTY;
    }

    public static Int2ShortMap of(int[] keys, short[] values) {
        Int2ShortHashMap map = new Int2ShortHashMap(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableInt2ShortMap(map);
    }

    public static Int2ShortMap copyOf(Int2ShortMap map) {
        if (map instanceof ImmutableInt2ShortMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableInt2ShortMap(new Int2ShortHashMap(map));
    }

    public static Int2ShortMap wrap(Int2ShortHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableInt2ShortMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public short get(int key) {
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
    public short getOrDefault(int key, short fallback) {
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
    public boolean containsValue(short value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(IntShortConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(IntShortPredicate action) {
        int[] keys = this.keys;
        short[] values = this.values;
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
    public short put(int key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short putIfAbsent(int key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Int2ShortMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(int key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAdd(int key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short updateAndGet(int key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndUpdate(int key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(int key, IntToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfPresent(int key, IntShortToShortFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short merge(int key, short value, ShortBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(IntShortPredicate filter) {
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
        return StreamSupport.intStream(SlotSpliterator.ofShort(keys, containsZero ? keys.length - 1 : -1, size, values,
                        Spliterator.NONNULL),
                false);
    }

    @Override
    public Int2ShortCursor cursor() {
        return new Int2ShortCursor() {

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
                int[] keys = ImmutableInt2ShortMap.this.keys;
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
            public short value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[current];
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
    public Map<Integer, Short> asMap() {
        return new Int2ShortMapView(this);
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

    private void fill(int key, short value) {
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
