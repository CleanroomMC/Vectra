/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.FloatBooleanConsumer;
import com.cleanroommc.vectra.api.function.FloatBooleanPredicate;
import com.cleanroommc.vectra.api.function.FloatBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.FloatToBooleanFunction;
import com.cleanroommc.vectra.api.map.floats.Float2BooleanCursor;
import com.cleanroommc.vectra.api.map.floats.Float2BooleanMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.floats.Float2BooleanHashMap;
import com.cleanroommc.vectra.view.floats.Float2BooleanMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableFloat2BooleanMap implements Float2BooleanMap, Immutable {

    private static final Float2BooleanMap EMPTY = new ImmutableFloat2BooleanMap(new Float2BooleanHashMap());

    private final float[] keys;
    private final long[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableFloat2BooleanMap(Float2BooleanHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new float[capacity + 1];
        values = new long[Bits.words(capacity + 1)];
        size = map.size();
        containsZero = map.containsKey(0);
        map.forEach(this::fill);
    }

    public static Float2BooleanMap empty() {
        return EMPTY;
    }

    public static Float2BooleanMap of(float[] keys, boolean[] values) {
        Float2BooleanHashMap map = new Float2BooleanHashMap(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableFloat2BooleanMap(map);
    }

    public static Float2BooleanMap copyOf(Float2BooleanMap map) {
        if (map instanceof ImmutableFloat2BooleanMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableFloat2BooleanMap(new Float2BooleanHashMap(map));
    }

    public static Float2BooleanMap wrap(Float2BooleanHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableFloat2BooleanMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean get(float key) {
        float[] keys = this.keys;
        int mask = keys.length - 2;
        if (Float.floatToRawIntBits(key) == 0) {
            return containsZero ? Bits.get(values, mask + 1) : false;
        }
        int bits = Float.floatToIntBits(key);
        int i = Hashing.mix(bits) & mask;
        float k = keys[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Float.floatToRawIntBits(k) == bits) {
            return Bits.get(values, i);
        }
        if (Float.floatToRawIntBits(k) == 0) {
            return false;
        }
        for (;;) {
            i = (i + 1) & mask;
            k = keys[i];
            if (Float.floatToRawIntBits(k) == bits) {
                return Bits.get(values, i);
            }
            if (Float.floatToRawIntBits(k) == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean getOrDefault(float key, boolean fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : Bits.get(values, slot);
    }

    @Override
    public OptionalInt getOptional(float key) {
        int slot = find(key);
        return slot < 0 ? OptionalInt.empty() : OptionalInt.of((Bits.get(values, slot) ? 1 : 0));
    }

    @Override
    public boolean containsKey(float key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(boolean value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(FloatBooleanConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(FloatBooleanPredicate action) {
        float[] keys = this.keys;
        long[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test(0, Bits.get(values, capacity))) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            float k = keys[i];
            if (Float.floatToRawIntBits(k) != 0 && !action.test(k, Bits.get(values, i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean put(float key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean putIfAbsent(float key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Float2BooleanMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean updateAndGet(float key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndUpdate(float key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(float key, FloatToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfPresent(float key, FloatBooleanToBooleanFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean merge(float key, boolean value, BooleanBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(FloatBooleanPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream keyStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofFloat(keys, containsZero ? keys.length - 1 : -1, size, keys,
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
    public Float2BooleanCursor cursor() {
        return new Float2BooleanCursor() {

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
                float[] keys = ImmutableFloat2BooleanMap.this.keys;
                int p = pos - 1;
                if (p == keys.length - 1) {
                    if (containsZero) {
                        pos = p;
                        current = p;
                        return;
                    }
                    p--;
                }
                while (Float.floatToRawIntBits(keys[p]) == 0) {
                    p--;
                }
                pos = p;
                current = p;
            }

            @Override
            public float key() {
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
    public Map<Float, Boolean> asMap() {
        return new Float2BooleanMapView(this);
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
    private int find(float key) {
        float[] keys = this.keys;
        int mask = keys.length - 2;
        if (Float.floatToRawIntBits(key) == 0) {
            return containsZero ? mask + 1 : -1;
        }
        int bits = Float.floatToIntBits(key);
        int i = Hashing.mix(bits) & mask;
        float k = keys[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Float.floatToRawIntBits(k) == bits) {
            return i;
        }
        if (Float.floatToRawIntBits(k) == 0) {
            return -1;
        }
        for (;;) {
            i = (i + 1) & mask;
            k = keys[i];
            if (Float.floatToRawIntBits(k) == bits) {
                return i;
            }
            if (Float.floatToRawIntBits(k) == 0) {
                return -1;
            }
        }
    }

    private void fill(float key, boolean value) {
        int mask = keys.length - 2;
        if (Float.floatToRawIntBits(key) == 0) {
            Bits.set(values, mask + 1, value);
            return;
        }
        int i = Hashing.mix(key) & mask;
        while (Float.floatToRawIntBits(keys[i]) != 0) {
            i = (i + 1) & mask;
        }

        // Lookups compare raw bits, so every NaN is stored as the canonical one.
        keys[i] = Float.intBitsToFloat(Float.floatToIntBits(key));
        Bits.set(values, i, value);
    }

}
