/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.DoubleBooleanConsumer;
import com.cleanroommc.vectra.api.function.DoubleBooleanPredicate;
import com.cleanroommc.vectra.api.function.DoubleBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.DoubleToBooleanFunction;
import com.cleanroommc.vectra.api.map.doubles.Double2BooleanCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2BooleanMap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.map.doubles.Double2BooleanHashMap;
import com.cleanroommc.vectra.view.doubles.Double2BooleanMapView;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableDouble2BooleanMap implements Double2BooleanMap, Immutable {

    private static final Double2BooleanMap EMPTY = new ImmutableDouble2BooleanMap(new Double2BooleanHashMap());

    private final double[] keys;
    private final long[] values;
    private final int size;
    private final boolean containsZero;

    private ImmutableDouble2BooleanMap(Double2BooleanHashMap map) {
        int capacity = Linear.frozenCapacityFor(map.size());
        keys = new double[capacity + 1];
        values = new long[Bits.words(capacity + 1)];
        size = map.size();
        containsZero = map.containsKey(0);
        map.forEach(this::fill);
    }

    public static Double2BooleanMap empty() {
        return EMPTY;
    }

    public static Double2BooleanMap of(double[] keys, boolean[] values) {
        Double2BooleanHashMap map = new Double2BooleanHashMap(keys.length);
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], values[i]);
            if (map.size() == i) {
                throw new IllegalArgumentException("Duplicate key: " + keys[i]);
            }
        }
        return new ImmutableDouble2BooleanMap(map);
    }

    public static Double2BooleanMap copyOf(Double2BooleanMap map) {
        if (map instanceof ImmutableDouble2BooleanMap) {
            return map;
        }
        return map.isEmpty() ? EMPTY : new ImmutableDouble2BooleanMap(new Double2BooleanHashMap(map));
    }

    public static Double2BooleanMap wrap(Double2BooleanHashMap map) {
        return map.isEmpty() ? EMPTY : new ImmutableDouble2BooleanMap(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean get(double key) {
        double[] keys = this.keys;
        int mask = keys.length - 2;
        if (Double.doubleToRawLongBits(key) == 0) {
            return containsZero ? Bits.get(values, mask + 1) : false;
        }
        long bits = Double.doubleToLongBits(key);
        int i = Hashing.mix(bits) & mask;
        double k = keys[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Double.doubleToRawLongBits(k) == bits) {
            return Bits.get(values, i);
        }
        if (Double.doubleToRawLongBits(k) == 0) {
            return false;
        }
        for (;;) {
            i = (i + 1) & mask;
            k = keys[i];
            if (Double.doubleToRawLongBits(k) == bits) {
                return Bits.get(values, i);
            }
            if (Double.doubleToRawLongBits(k) == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean getOrDefault(double key, boolean fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : Bits.get(values, slot);
    }

    @Override
    public OptionalInt getOptional(double key) {
        int slot = find(key);
        return slot < 0 ? OptionalInt.empty() : OptionalInt.of((Bits.get(values, slot) ? 1 : 0));
    }

    @Override
    public boolean containsKey(double key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(boolean value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public void forEach(DoubleBooleanConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(DoubleBooleanPredicate action) {
        double[] keys = this.keys;
        long[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test(0, Bits.get(values, capacity))) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            double k = keys[i];
            if (Double.doubleToRawLongBits(k) != 0 && !action.test(k, Bits.get(values, i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean put(double key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean putIfAbsent(double key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Double2BooleanMap map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean updateAndGet(double key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getAndUpdate(double key, BooleanUnaryOperator update) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(double key, DoubleToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfPresent(double key, DoubleBooleanToBooleanFunction remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean merge(double key, boolean value, BooleanBinaryOperator remapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(DoubleBooleanPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream keyStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofDouble(keys, containsZero ? keys.length - 1 : -1, size,
                        keys, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public IntStream valueStream() {
        return StreamSupport.intStream(SlotSpliterator.ofBoolean(keys, containsZero ? keys.length - 1 : -1, size,
                        values, Spliterator.NONNULL),
                false);
    }

    @Override
    public Double2BooleanCursor cursor() {
        return new Double2BooleanCursor() {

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
                double[] keys = ImmutableDouble2BooleanMap.this.keys;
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
    public Map<Double, Boolean> asMap() {
        return new Double2BooleanMapView(this);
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

    private void fill(double key, boolean value) {
        int mask = keys.length - 2;
        if (Double.doubleToRawLongBits(key) == 0) {
            Bits.set(values, mask + 1, value);
            return;
        }
        int i = Hashing.mix(key) & mask;
        while (Double.doubleToRawLongBits(keys[i]) != 0) {
            i = (i + 1) & mask;
        }

        // Lookups compare raw bits, so every NaN is stored as the canonical one.
        keys[i] = Double.longBitsToDouble(Double.doubleToLongBits(key));
        Bits.set(values, i, value);
    }

}
