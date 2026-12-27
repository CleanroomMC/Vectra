/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.ShortBooleanConsumer;
import com.cleanroommc.vectra.api.function.ShortBooleanPredicate;
import com.cleanroommc.vectra.api.function.ShortBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.ShortToBooleanFunction;
import com.cleanroommc.vectra.api.map.shorts.Short2BooleanCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2BooleanMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.shorts.Short2BooleanHashMap;
import com.cleanroommc.vectra.view.shorts.Short2BooleanMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableShort2BooleanMap implements Short2BooleanMap, Immutable {

    private static final Short2BooleanMap EMPTY = new ImmutableShort2BooleanMap(new Short2BooleanHashMap());

    private final short[] keys;
    private final long[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableShort2BooleanMap(Short2BooleanHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new short[capacity + 1];
        values = new long[Bits.words(capacity + 1)];
        size = map.size();
        containsZero = map.containsKey((short) 0);
        map.forEach(this::fill);
    }

    public static Short2BooleanMap empty() {
        return EMPTY;
    }

    public static Short2BooleanMap of(short[] keys, boolean[] values) {
        Short2BooleanHashMap map = new Short2BooleanHashMap(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableShort2BooleanMap(map);
    }

    public static Short2BooleanMap copyOf(Short2BooleanMap map) {
        if (map instanceof ImmutableShort2BooleanMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableShort2BooleanMap(new Short2BooleanHashMap(map));
    }

    public static Short2BooleanMap wrap(Short2BooleanHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableShort2BooleanMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean get(short key) {
        short[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? Bits.get(values, mask + 1) : false;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            short k = keys[i];
            if (k == key) {
                return Bits.get(values, i);
            }
            if (k == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean getOrDefault(short key, boolean fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : Bits.get(values, slot);
    }

    @Override
    public OptionalInt getOptional(short key) {
        int slot = find(key);
        return slot < 0 ? OptionalInt.empty() : OptionalInt.of((Bits.get(values, slot) ? 1 : 0));
    }

    @Override
    public boolean containsKey(short key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(boolean value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(ShortBooleanConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ShortBooleanPredicate action) {
        short[] keys = this.keys;
        long[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test((short) 0, Bits.get(values, capacity))) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            short k = keys[i];
            if (k != 0 && !action.test(k, Bits.get(values, i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean put(short key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean putIfAbsent(short key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Short2BooleanMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean updateAndGet(short key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndUpdate(short key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(short key, ShortToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfPresent(short key, ShortBooleanToBooleanFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean merge(short key, boolean value, BooleanBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ShortBooleanPredicate filter) {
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
        return StreamSupport.intStream(SlotSpliterator.ofBoolean(keys, containsZero ? keys.length - 1 : -1, size,
                        values, Spliterator.NONNULL),
                false);
    }

    @Override
    public Short2BooleanCursor cursor() {
        return new Short2BooleanCursor() {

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
                short[] keys = ImmutableShort2BooleanMap.this.keys;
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
            public boolean value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return Bits.get(values, current);
            }

            @Override
            public void value(boolean value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Short, Boolean> asMap() {
        return new Short2BooleanMapView(this);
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

    private void fill(short key, boolean value) {
        int mask = keys.length - 2;
        if (key == 0) {
            Bits.set(values, mask + 1, value);
            return;
        }
        int i = Hashing.mix(key) & mask;
        while (keys[i] != 0) {
            i = (i + 1) & mask;
        }
        keys[i] = key;
        Bits.set(values, i, value);
    }

}
