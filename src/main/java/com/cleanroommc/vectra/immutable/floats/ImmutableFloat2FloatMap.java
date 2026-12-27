/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatFloatConsumer;
import com.cleanroommc.vectra.api.function.FloatFloatPredicate;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.map.floats.Float2FloatCursor;
import com.cleanroommc.vectra.api.map.floats.Float2FloatMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.floats.Float2FloatHashMap;
import com.cleanroommc.vectra.view.floats.Float2FloatMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.stream.DoubleStream;
import java.util.stream.StreamSupport;

public final class ImmutableFloat2FloatMap implements Float2FloatMap, Immutable {

    private static final Float2FloatMap EMPTY = new ImmutableFloat2FloatMap(new Float2FloatHashMap());

    private final float[] keys;
    private final float[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableFloat2FloatMap(Float2FloatHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new float[capacity + 1];
        values = new float[capacity + 1];
        size = map.size();
        containsZero = map.containsKey(0);
        map.forEach(this::fill);
    }

    public static Float2FloatMap empty() {
        return EMPTY;
    }

    public static Float2FloatMap of(float[] keysAndValues) {
        if ((keysAndValues.length & 1) != 0) {
            throw new IllegalArgumentException("Odd number of keys and values: " + keysAndValues.length);
        }
        if (keysAndValues.length == 0) {
            return EMPTY;
        }
        Float2FloatHashMap map = new Float2FloatHashMap(keysAndValues.length >> 1);
        for (int i = 0; i < keysAndValues.length; i += 2) {
            map.put(keysAndValues[i], keysAndValues[i + 1]);
            if (map.size() == i >> 1) {
                throw new IllegalArgumentException("Duplicate key: " + keysAndValues[i]);
            }
        }
        return new ImmutableFloat2FloatMap(map);
    }

    public static Float2FloatMap copyOf(Float2FloatMap map) {
        if (map instanceof ImmutableFloat2FloatMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableFloat2FloatMap(new Float2FloatHashMap(map));
    }

    public static Float2FloatMap wrap(Float2FloatHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableFloat2FloatMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public float get(float key) {
        float[] keys = this.keys;
        int mask = keys.length - 2;
        if (Float.floatToRawIntBits(key) == 0) {
            return containsZero ? values[mask + 1] : 0;
        }
        int bits = Float.floatToIntBits(key);
        int i = Hashing.mix(bits) & mask;
        float k = keys[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Float.floatToRawIntBits(k) == bits) {
            return values[i];
        }
        if (Float.floatToRawIntBits(k) == 0) {
            return 0;
        }
        for (;;) {
            i = (i + 1) & mask;
            k = keys[i];
            if (Float.floatToRawIntBits(k) == bits) {
                return values[i];
            }
            if (Float.floatToRawIntBits(k) == 0) {
                return 0;
            }
        }
    }

    @Override
    public float getOrDefault(float key, float fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalDouble getOptional(float key) {
        int slot = find(key);
        return slot < 0 ? OptionalDouble.empty() : OptionalDouble.of(values[slot]);
    }

    @Override
    public boolean containsKey(float key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(float value) {
        return !forEachWhile((_, v) -> Float.floatToIntBits(v) != Float.floatToIntBits(value));
    }

    @Override
    public void forEach(FloatFloatConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(FloatFloatPredicate action) {
        float[] keys = this.keys;
        float[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test(0, values[capacity])) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            float k = keys[i];
            if (Float.floatToRawIntBits(k) != 0 && !action.test(k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public float put(float key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float putIfAbsent(float key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Float2FloatMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(float key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAdd(float key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float updateAndGet(float key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndUpdate(float key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(float key, FloatUnaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfPresent(float key, FloatBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float merge(float key, float value, FloatBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(FloatFloatPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream keyStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofFloat(keys, containsZero ? keys.length - 1 : -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public DoubleStream valueStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofFloat(keys, containsZero ? keys.length - 1 : -1, size,
                        values, Spliterator.NONNULL),
                false);
    }

    @Override
    public Float2FloatCursor cursor() {
        return new Float2FloatCursor() {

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
                float[] keys = ImmutableFloat2FloatMap.this.keys;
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
            public float value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[current];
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
    public Map<Float, Float> asMap() {
        return new Float2FloatMapView(this);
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

    private void fill(float key, float value) {
        int mask = keys.length - 2;
        if (Float.floatToRawIntBits(key) == 0) {
            values[mask + 1] = value;
            return;
        }
        int i = Hashing.mix(key) & mask;
        while (Float.floatToRawIntBits(keys[i]) != 0) {
            i = (i + 1) & mask;
        }

        // Lookups compare raw bits, so every NaN is stored as the canonical one.
        keys[i] = Float.intBitsToFloat(Float.floatToIntBits(key));
        values[i] = value;
    }

}
