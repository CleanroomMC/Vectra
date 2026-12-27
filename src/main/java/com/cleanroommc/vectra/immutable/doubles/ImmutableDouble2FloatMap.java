/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleFloatConsumer;
import com.cleanroommc.vectra.api.function.DoubleFloatPredicate;
import com.cleanroommc.vectra.api.function.DoubleFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.DoubleToFloatFunction;
import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.map.doubles.Double2FloatCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2FloatMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.doubles.Double2FloatHashMap;
import com.cleanroommc.vectra.view.doubles.Double2FloatMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.stream.DoubleStream;
import java.util.stream.StreamSupport;

public final class ImmutableDouble2FloatMap implements Double2FloatMap, Immutable {

    private static final Double2FloatMap EMPTY = new ImmutableDouble2FloatMap(new Double2FloatHashMap());

    private final double[] keys;
    private final float[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableDouble2FloatMap(Double2FloatHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new double[capacity + 1];
        values = new float[capacity + 1];
        size = map.size();
        containsZero = map.containsKey(0);
        map.forEach(this::fill);
    }

    public static Double2FloatMap empty() {
        return EMPTY;
    }

    public static Double2FloatMap of(double[] keys, float[] values) {
        Double2FloatHashMap map = new Double2FloatHashMap(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableDouble2FloatMap(map);
    }

    public static Double2FloatMap copyOf(Double2FloatMap map) {
        if (map instanceof ImmutableDouble2FloatMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableDouble2FloatMap(new Double2FloatHashMap(map));
    }

    public static Double2FloatMap wrap(Double2FloatHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableDouble2FloatMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public float get(double key) {
        double[] keys = this.keys;
        int mask = keys.length - 2;
        if (Double.doubleToRawLongBits(key) == 0) {
            return containsZero ? values[mask + 1] : 0;
        }
        long bits = Double.doubleToLongBits(key);
        int i = Hashing.mix(bits) & mask;
        double k = keys[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Double.doubleToRawLongBits(k) == bits) {
            return values[i];
        }
        if (Double.doubleToRawLongBits(k) == 0) {
            return 0;
        }
        for (;;) {
            i = (i + 1) & mask;
            k = keys[i];
            if (Double.doubleToRawLongBits(k) == bits) {
                return values[i];
            }
            if (Double.doubleToRawLongBits(k) == 0) {
                return 0;
            }
        }
    }

    @Override
    public float getOrDefault(double key, float fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalDouble getOptional(double key) {
        int slot = find(key);
        return slot < 0 ? OptionalDouble.empty() : OptionalDouble.of(values[slot]);
    }

    @Override
    public boolean containsKey(double key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(float value) {
        return !forEachWhile((_, v) -> Float.floatToIntBits(v) != Float.floatToIntBits(value));
    }

    @Override
    public void forEach(DoubleFloatConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(DoubleFloatPredicate action) {
        double[] keys = this.keys;
        float[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test(0, values[capacity])) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            double k = keys[i];
            if (Double.doubleToRawLongBits(k) != 0 && !action.test(k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public float put(double key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float putIfAbsent(double key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Double2FloatMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(double key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndAdd(double key, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float updateAndGet(double key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float getAndUpdate(double key, FloatUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(double key, DoubleToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfPresent(double key, DoubleFloatToFloatFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float merge(double key, float value, FloatBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(DoubleFloatPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream keyStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofDouble(keys, containsZero ? keys.length - 1 : -1, size,
                        keys, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public DoubleStream valueStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofFloat(keys, containsZero ? keys.length - 1 : -1, size,
                        values, Spliterator.NONNULL),
                false);
    }

    @Override
    public Double2FloatCursor cursor() {
        return new Double2FloatCursor() {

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
                double[] keys = ImmutableDouble2FloatMap.this.keys;
                int p = pos - 1;
                if (p == keys.length - 1) {
                    if (containsZero) {
                        pos = p;
                        current = p;
                        return;
                    }
                    p--;
                }
                while (Double.doubleToRawLongBits(keys[p]) == 0) {
                    p--;
                }
                pos = p;
                current = p;
            }

            @Override
            public double key() {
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
    public Map<Double, Float> asMap() {
        return new Double2FloatMapView(this);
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
    private int find(double key) {
        double[] keys = this.keys;
        int mask = keys.length - 2;
        if (Double.doubleToRawLongBits(key) == 0) {
            return containsZero ? mask + 1 : -1;
        }
        long bits = Double.doubleToLongBits(key);
        int i = Hashing.mix(bits) & mask;
        double k = keys[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Double.doubleToRawLongBits(k) == bits) {
            return i;
        }
        if (Double.doubleToRawLongBits(k) == 0) {
            return -1;
        }
        for (;;) {
            i = (i + 1) & mask;
            k = keys[i];
            if (Double.doubleToRawLongBits(k) == bits) {
                return i;
            }
            if (Double.doubleToRawLongBits(k) == 0) {
                return -1;
            }
        }
    }

    private void fill(double key, float value) {
        int mask = keys.length - 2;
        if (Double.doubleToRawLongBits(key) == 0) {
            values[mask + 1] = value;
            return;
        }
        int i = Hashing.mix(key) & mask;
        while (Double.doubleToRawLongBits(keys[i]) != 0) {
            i = (i + 1) & mask;
        }

        // Lookups compare raw bits, so every NaN is stored as the canonical one.
        keys[i] = Double.longBitsToDouble(Double.doubleToLongBits(key));
        values[i] = value;
    }

}
