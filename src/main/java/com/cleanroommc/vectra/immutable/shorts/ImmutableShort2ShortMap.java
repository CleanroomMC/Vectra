/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortShortConsumer;
import com.cleanroommc.vectra.api.function.ShortShortPredicate;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.shorts.Short2ShortCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2ShortMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.shorts.Short2ShortHashMap;
import com.cleanroommc.vectra.view.shorts.Short2ShortMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableShort2ShortMap implements Short2ShortMap, Immutable {

    private static final Short2ShortMap EMPTY = new ImmutableShort2ShortMap(new Short2ShortHashMap());

    private final short[] keys;
    private final short[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableShort2ShortMap(Short2ShortHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new short[capacity + 1];
        values = new short[capacity + 1];
        size = map.size();
        containsZero = map.containsKey((short) 0);
        map.forEach(this::fill);
    }

    public static Short2ShortMap empty() {
        return EMPTY;
    }

    public static Short2ShortMap of(short[] keysAndValues) {
        if ((keysAndValues.length & 1) != 0) {
            throw new IllegalArgumentException("Odd number of keys and values: " + keysAndValues.length);
        }
        if (keysAndValues.length == 0) {
            return EMPTY;
        }
        Short2ShortHashMap map = new Short2ShortHashMap(keysAndValues.length >> 1);
        for (int i = 0; i < keysAndValues.length; i += 2) {
            map.put(keysAndValues[i], keysAndValues[i + 1]);
            if (map.size() == i >> 1) {
                throw new IllegalArgumentException("Duplicate key: " + keysAndValues[i]);
            }
        }
        return new ImmutableShort2ShortMap(map);
    }

    public static Short2ShortMap copyOf(Short2ShortMap map) {
        if (map instanceof ImmutableShort2ShortMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableShort2ShortMap(new Short2ShortHashMap(map));
    }

    public static Short2ShortMap wrap(Short2ShortHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableShort2ShortMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public short get(short key) {
        short[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? values[mask + 1] : 0;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            short k = keys[i];
            if (k == key) {
                return values[i];
            }
            if (k == 0) {
                return 0;
            }
        }
    }

    @Override
    public short getOrDefault(short key, short fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalInt getOptional(short key) {
        int slot = find(key);
        return slot < 0 ? OptionalInt.empty() : OptionalInt.of(values[slot]);
    }

    @Override
    public boolean containsKey(short key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(short value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(ShortShortConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ShortShortPredicate action) {
        short[] keys = this.keys;
        short[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test((short) 0, values[capacity])) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            short k = keys[i];
            if (k != 0 && !action.test(k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public short put(short key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short putIfAbsent(short key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Short2ShortMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(short key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndAdd(short key, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short updateAndGet(short key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short getAndUpdate(short key, ShortUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(short key, ShortUnaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfPresent(short key, ShortBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short merge(short key, short value, ShortBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ShortShortPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
        return StreamSupport.intStream(SlotSpliterator.ofShort(keys, containsZero ? keys.length - 1 : -1, size, keys,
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
    public Short2ShortCursor cursor() {
        return new Short2ShortCursor() {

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
                short[] keys = ImmutableShort2ShortMap.this.keys;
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
            public short key() {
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
    public Map<Short, Short> asMap() {
        return new Short2ShortMapView(this);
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
    private int find(short key) {
        short[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? mask + 1 : -1;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            short k = keys[i];
            if (k == key) {
                return i;
            }
            if (k == 0) {
                return -1;
            }
        }
    }

    private void fill(short key, short value) {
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
