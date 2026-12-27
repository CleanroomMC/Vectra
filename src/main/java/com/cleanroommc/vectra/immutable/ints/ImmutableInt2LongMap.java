/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntLongConsumer;
import com.cleanroommc.vectra.api.function.IntLongPredicate;
import com.cleanroommc.vectra.api.function.IntLongToLongFunction;
import com.cleanroommc.vectra.api.map.ints.Int2LongCursor;
import com.cleanroommc.vectra.api.map.ints.Int2LongMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.ints.Int2LongHashMap;
import com.cleanroommc.vectra.view.ints.Int2LongMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalLong;
import java.util.Spliterator;
import java.util.function.IntToLongFunction;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.StreamSupport;

public final class ImmutableInt2LongMap implements Int2LongMap, Immutable {

    private static final Int2LongMap EMPTY = new ImmutableInt2LongMap(new Int2LongHashMap());

    private final int[] keys;
    private final long[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableInt2LongMap(Int2LongHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new int[capacity + 1];
        values = new long[capacity + 1];
        size = map.size();
        containsZero = map.containsKey(0);
        map.forEach(this::fill);
    }

    public static Int2LongMap empty() {
        return EMPTY;
    }

    public static Int2LongMap of(int[] keys, long[] values) {
        Int2LongHashMap map = new Int2LongHashMap(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableInt2LongMap(map);
    }

    public static Int2LongMap copyOf(Int2LongMap map) {
        if (map instanceof ImmutableInt2LongMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableInt2LongMap(new Int2LongHashMap(map));
    }

    public static Int2LongMap wrap(Int2LongHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableInt2LongMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public long get(int key) {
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
    public long getOrDefault(int key, long fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalLong getOptional(int key) {
        int slot = find(key);
        return slot < 0 ? OptionalLong.empty() : OptionalLong.of(values[slot]);
    }

    @Override
    public boolean containsKey(int key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(long value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(IntLongConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(IntLongPredicate action) {
        int[] keys = this.keys;
        long[] values = this.values;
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
    public long put(int key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long putIfAbsent(int key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Int2LongMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(int key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndAdd(int key, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long updateAndGet(int key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getAndUpdate(int key, LongUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(int key, IntToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfPresent(int key, IntLongToLongFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long merge(int key, long value, LongBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(IntLongPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return StreamSupport.intStream(SlotSpliterator.ofInt(keys, containsZero ? keys.length - 1 : -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public LongStream valueStream() {
        return StreamSupport.longStream(SlotSpliterator.ofLong(keys, containsZero ? keys.length - 1 : -1, size, values,
                        Spliterator.NONNULL),
                false);
    }

    @Override
    public Int2LongCursor cursor() {
        return new Int2LongCursor() {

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
                int[] keys = ImmutableInt2LongMap.this.keys;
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
            public long value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[current];
            }

            @Override
            public void value(long value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Integer, Long> asMap() {
        return new Int2LongMapView(this);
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

    private void fill(int key, long value) {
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
