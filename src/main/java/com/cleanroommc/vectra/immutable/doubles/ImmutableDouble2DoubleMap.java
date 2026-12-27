/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleDoubleConsumer;
import com.cleanroommc.vectra.api.function.DoubleDoublePredicate;
import com.cleanroommc.vectra.api.map.doubles.Double2DoubleCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2DoubleMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.doubles.Double2DoubleHashMap;
import com.cleanroommc.vectra.view.doubles.Double2DoubleMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.StreamSupport;

public final class ImmutableDouble2DoubleMap implements Double2DoubleMap, Immutable {

    private static final Double2DoubleMap EMPTY = new ImmutableDouble2DoubleMap(new Double2DoubleHashMap());

    private final double[] keys;
    private final double[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableDouble2DoubleMap(Double2DoubleHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new double[capacity + 1];
        values = new double[capacity + 1];
        size = map.size();
        containsZero = map.containsKey(0);
        map.forEach(this::fill);
    }

    public static Double2DoubleMap empty() {
        return EMPTY;
    }

    public static Double2DoubleMap of(double[] keysAndValues) {
        if ((keysAndValues.length & 1) != 0) {
            throw new IllegalArgumentException("Odd number of keys and values: " + keysAndValues.length);
        }
        if (keysAndValues.length == 0) {
            return EMPTY;
        }
        Double2DoubleHashMap map = new Double2DoubleHashMap(keysAndValues.length >> 1);
        for (int i = 0; i < keysAndValues.length; i += 2) {
            map.put(keysAndValues[i], keysAndValues[i + 1]);
            if (map.size() == i >> 1) {
                throw new IllegalArgumentException("Duplicate key: " + keysAndValues[i]);
            }
        }
        return new ImmutableDouble2DoubleMap(map);
    }

    public static Double2DoubleMap copyOf(Double2DoubleMap map) {
        if (map instanceof ImmutableDouble2DoubleMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableDouble2DoubleMap(new Double2DoubleHashMap(map));
    }

    public static Double2DoubleMap wrap(Double2DoubleHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableDouble2DoubleMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public double get(double key) {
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
    public double getOrDefault(double key, double fallback) {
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
    public boolean containsValue(double value) {
        return !forEachWhile((_, v) -> Double.doubleToLongBits(v) != Double.doubleToLongBits(value));
    }

    @Override
    public void forEach(DoubleDoubleConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(DoubleDoublePredicate action) {
        double[] keys = this.keys;
        double[] values = this.values;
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
    public double put(double key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double putIfAbsent(double key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Double2DoubleMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(double key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndAdd(double key, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double updateAndGet(double key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getAndUpdate(double key, DoubleUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(double key, DoubleUnaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfPresent(double key, DoubleBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double merge(double key, double value, DoubleBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(DoubleDoublePredicate filter) {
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
        return StreamSupport.doubleStream(SlotSpliterator.ofDouble(keys, containsZero ? keys.length - 1 : -1, size,
                        values, Spliterator.NONNULL),
                false);
    }

    @Override
    public Double2DoubleCursor cursor() {
        return new Double2DoubleCursor() {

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
                double[] keys = ImmutableDouble2DoubleMap.this.keys;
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
            public double value() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                return values[current];
            }

            @Override
            public void value(double value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public Map<Double, Double> asMap() {
        return new Double2DoubleMapView(this);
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

    private void fill(double key, double value) {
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
