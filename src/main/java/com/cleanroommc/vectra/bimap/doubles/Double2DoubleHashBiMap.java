/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.doubles;

import com.cleanroommc.vectra.api.bimap.doubles.Double2DoubleBiMap;
import com.cleanroommc.vectra.api.function.DoubleDoubleConsumer;
import com.cleanroommc.vectra.api.function.DoubleDoublePredicate;
import com.cleanroommc.vectra.api.map.doubles.Double2DoubleCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2DoubleMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.doubles.Double2DoubleHashMap;
import com.cleanroommc.vectra.view.doubles.Double2DoubleMapView;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;

/**
 * {@link Double2DoubleBiMap} over two hash maps, {@link Double2DoubleHashMap} forward and {@link Double2DoubleHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Double2DoubleHashBiMap implements Double2DoubleBiMap {

    private final Double2DoubleHashMap forward;
    private final Double2DoubleHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Double2DoubleHashBiMap() {
        forward = new Double2DoubleHashMap();
        backward = new Double2DoubleHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Double2DoubleHashBiMap(int expectedSize) {
        forward = new Double2DoubleHashMap(expectedSize);
        backward = new Double2DoubleHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Double2DoubleHashBiMap(Double2DoubleMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public double forcePut(double key, double value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public double get(double key) {
        return forward.get(key);
    }

    @Override
    public double getOrDefault(double key, double fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(double key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(double key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(double value) {
        return backward.containsKey(value);
    }

    @Override
    public double put(double key, double value) {
        return bind(key, value, false);
    }

    @Override
    public double putIfAbsent(double key, double value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public double remove(double key) {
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
    public double addAndGet(double key, double delta) {
        double value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public double getAndAdd(double key, double delta) {
        double old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public double updateAndGet(double key, DoubleUnaryOperator update) {
        double value = update.applyAsDouble(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public double getAndUpdate(double key, DoubleUnaryOperator update) {
        double old = forward.get(key);
        bind(key, update.applyAsDouble(old), false);
        return old;
    }

    @Override
    public double computeIfAbsent(double key, DoubleUnaryOperator mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        double value = mapping.applyAsDouble(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public double computeIfPresent(double key, DoubleBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        double value = remapping.applyAsDouble(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public double merge(double key, double value, DoubleBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        double merged = remapping.applyAsDouble(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(DoubleDoubleConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleDoublePredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleDoublePredicate filter) {
        int before = forward.size();
        for (Double2DoubleCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return forward.size() != before;
    }

    @Override
    public DoubleStream keyStream() {
        return forward.keyStream();
    }

    @Override
    public DoubleStream valueStream() {
        return forward.valueStream();
    }

    @Override
    public Double2DoubleCursor cursor() {
        Double2DoubleCursor cursor = forward.cursor();
        return new Double2DoubleCursor() {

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
    public Map<Double, Double> asMap() {
        return new Double2DoubleMapView(this);
    }

    @Override
    public Double2DoubleBiMap inverse() {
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
    private double bind(double key, double value, boolean force) {
        // One probe both checks the value is free and binds it
        int size = backward.size();
        double prev = backward.putIfAbsent(value, key);
        if (backward.size() == size) {
            if (Double.doubleToLongBits(prev) == Double.doubleToLongBits(key)) {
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
    private final class Inverse implements Double2DoubleBiMap {

        @Override
        public double forcePut(double key, double value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public double get(double key) {
            return backward.get(key);
        }

        @Override
        public double getOrDefault(double key, double fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalDouble getOptional(double key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(double key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(double value) {
            return forward.containsKey(value);
        }

        @Override
        public double put(double key, double value) {
            return bind(key, value, false);
        }

        @Override
        public double putIfAbsent(double key, double value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public double remove(double key) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            double old = backward.remove(key);
            forward.remove(old);
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public double addAndGet(double key, double delta) {
            double value = backward.get(key) + delta;
            bind(key, value, false);
            return value;
        }

        @Override
        public double getAndAdd(double key, double delta) {
            double old = backward.get(key);
            bind(key, old + delta, false);
            return old;
        }

        @Override
        public double updateAndGet(double key, DoubleUnaryOperator update) {
            double value = update.applyAsDouble(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public double getAndUpdate(double key, DoubleUnaryOperator update) {
            double old = backward.get(key);
            bind(key, update.applyAsDouble(old), false);
            return old;
        }

        @Override
        public double computeIfAbsent(double key, DoubleUnaryOperator mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            double value = mapping.applyAsDouble(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public double computeIfPresent(double key, DoubleBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            double value = remapping.applyAsDouble(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public double merge(double key, double value, DoubleBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            double merged = remapping.applyAsDouble(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(DoubleDoubleConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(DoubleDoublePredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(DoubleDoublePredicate filter) {
            int before = backward.size();
            for (Double2DoubleCursor cursor = cursor(); cursor.hasNext();) {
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
        public DoubleStream valueStream() {
            return backward.valueStream();
        }

        @Override
        public Double2DoubleCursor cursor() {
            Double2DoubleCursor cursor = backward.cursor();
            return new Double2DoubleCursor() {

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
                public double value() {
                    return cursor.value();
                }

                @Override
                public void value(double value) {
                    double old = cursor.value();
                    if (Double.doubleToLongBits(old) == Double.doubleToLongBits(value)) {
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
                    double old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<Double, Double> asMap() {
            return new Double2DoubleMapView(this);
        }

        @Override
        public Double2DoubleBiMap inverse() {
            return Double2DoubleHashBiMap.this;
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
        private double bind(double key, double value, boolean force) {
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
            double old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
