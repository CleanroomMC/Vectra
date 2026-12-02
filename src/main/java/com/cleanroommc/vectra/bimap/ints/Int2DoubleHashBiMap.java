/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.ints;

import com.cleanroommc.vectra.api.bimap.doubles.Double2IntBiMap;
import com.cleanroommc.vectra.api.bimap.ints.Int2DoubleBiMap;
import com.cleanroommc.vectra.api.function.DoubleIntConsumer;
import com.cleanroommc.vectra.api.function.DoubleIntPredicate;
import com.cleanroommc.vectra.api.function.DoubleIntToIntFunction;
import com.cleanroommc.vectra.api.function.IntDoubleConsumer;
import com.cleanroommc.vectra.api.function.IntDoublePredicate;
import com.cleanroommc.vectra.api.function.IntDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.map.doubles.Double2IntCursor;
import com.cleanroommc.vectra.api.map.ints.Int2DoubleCursor;
import com.cleanroommc.vectra.api.map.ints.Int2DoubleMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.doubles.Double2IntHashMap;
import com.cleanroommc.vectra.map.ints.Int2DoubleHashMap;
import com.cleanroommc.vectra.view.doubles.Double2IntMapView;
import com.cleanroommc.vectra.view.ints.Int2DoubleMapView;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleToIntFunction;
import java.util.function.DoubleUnaryOperator;
import java.util.function.IntBinaryOperator;
import java.util.function.IntToDoubleFunction;
import java.util.function.IntUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

/**
 * {@link Int2DoubleBiMap} over two hash maps, {@link Int2DoubleHashMap} forward and {@link Double2IntHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Int2DoubleHashBiMap implements Int2DoubleBiMap {

    private final Int2DoubleHashMap forward;
    private final Double2IntHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Int2DoubleHashBiMap() {
        forward = new Int2DoubleHashMap();
        backward = new Double2IntHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Int2DoubleHashBiMap(int expectedSize) {
        forward = new Int2DoubleHashMap(expectedSize);
        backward = new Double2IntHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Int2DoubleHashBiMap(Int2DoubleMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public double forcePut(int key, double value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public double get(int key) {
        return forward.get(key);
    }

    @Override
    public double getOrDefault(int key, double fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(int key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(int key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(double value) {
        return backward.containsKey(value);
    }

    @Override
    public double put(int key, double value) {
        return bind(key, value, false);
    }

    @Override
    public double putIfAbsent(int key, double value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public double remove(int key) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        double old = forward.remove(key);
        backward.remove(old);
        return old;
    }

    @Override
    public void clear() {
        forward.clear();
        backward.clear();
    }

    @Override
    public double addAndGet(int key, double delta) {
        double value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public double getAndAdd(int key, double delta) {
        double old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public double updateAndGet(int key, DoubleUnaryOperator update) {
        double value = update.applyAsDouble(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public double getAndUpdate(int key, DoubleUnaryOperator update) {
        double old = forward.get(key);
        bind(key, update.applyAsDouble(old), false);
        return old;
    }

    @Override
    public double computeIfAbsent(int key, IntToDoubleFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        double value = mapping.applyAsDouble(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public double computeIfPresent(int key, IntDoubleToDoubleFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        double value = remapping.applyAsDouble(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public double merge(int key, double value, DoubleBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        double merged = remapping.applyAsDouble(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(IntDoubleConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntDoublePredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntDoublePredicate filter) {
        int before = forward.size();
        for (Int2DoubleCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return forward.size() != before;
    }

    @Override
    public IntStream keyStream() {
        return forward.keyStream();
    }

    @Override
    public DoubleStream valueStream() {
        return forward.valueStream();
    }

    @Override
    public Int2DoubleCursor cursor() {
        Int2DoubleCursor cursor = forward.cursor();
        return new Int2DoubleCursor() {

            @Override
            public boolean hasNext() {
                return cursor.hasNext();
            }

            @Override
            public void next() {
                cursor.next();
            }

            @Override
            public int key() {
                return cursor.key();
            }

            @Override
            public double value() {
                return cursor.value();
            }

            @Override
            public void value(double value) {
                double old = cursor.value();
                if (Double.doubleToLongBits(old) == Double.doubleToLongBits(value)) {
                    return;
                }
                if (backward.containsKey(value)) {
                    throw duplicate(value);
                }
                backward.remove(old);
                cursor.value(value);
                backward.put(value, cursor.key());
            }

            @Override
            public void remove() {
                double old = cursor.value();
                cursor.remove();
                backward.remove(old);
            }

        };
    }

    @Override
    public Map<Integer, Double> asMap() {
        return new Int2DoubleMapView(this);
    }

    @Override
    public Double2IntBiMap inverse() {
        return new Inverse();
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
     * Maps {@code key} to {@code value} in both directions. Throws if another key holds {@code value}, unless
     * {@code force} is set, which removes that key.
     */
    private double bind(int key, double value, boolean force) {
        // One probe both checks the value is free and binds it
        int size = backward.size();
        int prev = backward.putIfAbsent(value, key);
        if (backward.size() == size) {
            if (prev == key) {
                return forward.get(key);
            }
            if (!force) {
                throw duplicate(value);
            }
            forward.remove(prev);
            backward.put(value, key);
        }
        size = forward.size();
        double old = forward.put(key, value);
        if (forward.size() == size) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Double2IntBiMap {

        @Override
        public int forcePut(double key, int value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public int get(double key) {
            return backward.get(key);
        }

        @Override
        public int getOrDefault(double key, int fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(double key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(double key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(int value) {
            return forward.containsKey(value);
        }

        @Override
        public int put(double key, int value) {
            return bind(key, value, false);
        }

        @Override
        public int putIfAbsent(double key, int value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public int remove(double key) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            int old = backward.remove(key);
            forward.remove(old);
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public int addAndGet(double key, int delta) {
            int value = backward.get(key) + delta;
            bind(key, value, false);
            return value;
        }

        @Override
        public int getAndAdd(double key, int delta) {
            int old = backward.get(key);
            bind(key, old + delta, false);
            return old;
        }

        @Override
        public int updateAndGet(double key, IntUnaryOperator update) {
            int value = update.applyAsInt(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public int getAndUpdate(double key, IntUnaryOperator update) {
            int old = backward.get(key);
            bind(key, update.applyAsInt(old), false);
            return old;
        }

        @Override
        public int computeIfAbsent(double key, DoubleToIntFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            int value = mapping.applyAsInt(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public int computeIfPresent(double key, DoubleIntToIntFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            int value = remapping.applyAsInt(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public int merge(double key, int value, IntBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            int merged = remapping.applyAsInt(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(DoubleIntConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(DoubleIntPredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(DoubleIntPredicate filter) {
            int before = backward.size();
            for (Double2IntCursor cursor = cursor(); cursor.hasNext();) {
                cursor.next();
                if (filter.test(cursor.key(), cursor.value())) {
                    cursor.remove();
                }
            }
            return backward.size() != before;
        }

        @Override
        public DoubleStream keyStream() {
            return backward.keyStream();
        }

        @Override
        public IntStream valueStream() {
            return backward.valueStream();
        }

        @Override
        public Double2IntCursor cursor() {
            Double2IntCursor cursor = backward.cursor();
            return new Double2IntCursor() {

                @Override
                public boolean hasNext() {
                    return cursor.hasNext();
                }

                @Override
                public void next() {
                    cursor.next();
                }

                @Override
                public double key() {
                    return cursor.key();
                }

                @Override
                public int value() {
                    return cursor.value();
                }

                @Override
                public void value(int value) {
                    int old = cursor.value();
                    if (old == value) {
                        return;
                    }
                    if (forward.containsKey(value)) {
                        throw duplicate(value);
                    }
                    forward.remove(old);
                    cursor.value(value);
                    forward.put(value, cursor.key());
                }

                @Override
                public void remove() {
                    int old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<Double, Integer> asMap() {
            return new Double2IntMapView(this);
        }

        @Override
        public Int2DoubleBiMap inverse() {
            return Int2DoubleHashBiMap.this;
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
         * Maps {@code key} to {@code value} in both directions. Throws if another key holds {@code value}, unless
         * {@code force} is set, which removes that key.
         */
        private int bind(double key, int value, boolean force) {
            // One probe both checks the value is free and binds it
            int size = forward.size();
            double prev = forward.putIfAbsent(value, key);
            if (forward.size() == size) {
                if (Double.doubleToLongBits(prev) == Double.doubleToLongBits(key)) {
                    return backward.get(key);
                }
                if (!force) {
                    throw duplicate(value);
                }
                backward.remove(prev);
                forward.put(value, key);
            }
            size = backward.size();
            int old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
