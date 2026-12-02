/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.doubles;

import com.cleanroommc.vectra.api.bimap.doubles.Double2FloatBiMap;
import com.cleanroommc.vectra.api.bimap.floats.Float2DoubleBiMap;
import com.cleanroommc.vectra.api.function.DoubleFloatConsumer;
import com.cleanroommc.vectra.api.function.DoubleFloatPredicate;
import com.cleanroommc.vectra.api.function.DoubleFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.DoubleToFloatFunction;
import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatDoubleConsumer;
import com.cleanroommc.vectra.api.function.FloatDoublePredicate;
import com.cleanroommc.vectra.api.function.FloatDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.function.FloatToDoubleFunction;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.map.doubles.Double2FloatCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2FloatMap;
import com.cleanroommc.vectra.api.map.floats.Float2DoubleCursor;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.doubles.Double2FloatHashMap;
import com.cleanroommc.vectra.map.floats.Float2DoubleHashMap;
import com.cleanroommc.vectra.view.doubles.Double2FloatMapView;
import com.cleanroommc.vectra.view.floats.Float2DoubleMapView;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;

/**
 * {@link Double2FloatBiMap} over two hash maps, {@link Double2FloatHashMap} forward and {@link Float2DoubleHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Double2FloatHashBiMap implements Double2FloatBiMap {

    private final Double2FloatHashMap forward;
    private final Float2DoubleHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Double2FloatHashBiMap() {
        forward = new Double2FloatHashMap();
        backward = new Float2DoubleHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Double2FloatHashBiMap(int expectedSize) {
        forward = new Double2FloatHashMap(expectedSize);
        backward = new Float2DoubleHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Double2FloatHashBiMap(Double2FloatMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public float forcePut(double key, float value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public float get(double key) {
        return forward.get(key);
    }

    @Override
    public float getOrDefault(double key, float fallback) {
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
    public boolean containsValue(float value) {
        return backward.containsKey(value);
    }

    @Override
    public float put(double key, float value) {
        return bind(key, value, false);
    }

    @Override
    public float putIfAbsent(double key, float value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public float remove(double key) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        float old = forward.remove(key);
        backward.remove(old);
        return old;
    }

    @Override
    public void clear() {
        forward.clear();
        backward.clear();
    }

    @Override
    public float addAndGet(double key, float delta) {
        float value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public float getAndAdd(double key, float delta) {
        float old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public float updateAndGet(double key, FloatUnaryOperator update) {
        float value = update.applyAsFloat(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public float getAndUpdate(double key, FloatUnaryOperator update) {
        float old = forward.get(key);
        bind(key, update.applyAsFloat(old), false);
        return old;
    }

    @Override
    public float computeIfAbsent(double key, DoubleToFloatFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        float value = mapping.applyAsFloat(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public float computeIfPresent(double key, DoubleFloatToFloatFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        float value = remapping.applyAsFloat(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public float merge(double key, float value, FloatBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        float merged = remapping.applyAsFloat(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(DoubleFloatConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleFloatPredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleFloatPredicate filter) {
        int before = forward.size();
        for (Double2FloatCursor cursor = cursor(); cursor.hasNext();) {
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
    public Double2FloatCursor cursor() {
        Double2FloatCursor cursor = forward.cursor();
        return new Double2FloatCursor() {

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
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
                float old = cursor.value();
                if (Float.floatToIntBits(old) == Float.floatToIntBits(value)) {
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
                float old = cursor.value();
                cursor.remove();
                backward.remove(old);
            }

        };
    }

    @Override
    public Map<Double, Float> asMap() {
        return new Double2FloatMapView(this);
    }

    @Override
    public Float2DoubleBiMap inverse() {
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
    private float bind(double key, float value, boolean force) {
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
        float old = forward.put(key, value);
        if (forward.size() == size) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Float2DoubleBiMap {

        @Override
        public double forcePut(float key, double value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public double get(float key) {
            return backward.get(key);
        }

        @Override
        public double getOrDefault(float key, double fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalDouble getOptional(float key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(float key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(double value) {
            return forward.containsKey(value);
        }

        @Override
        public double put(float key, double value) {
            return bind(key, value, false);
        }

        @Override
        public double putIfAbsent(float key, double value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public double remove(float key) {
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
        public double addAndGet(float key, double delta) {
            double value = backward.get(key) + delta;
            bind(key, value, false);
            return value;
        }

        @Override
        public double getAndAdd(float key, double delta) {
            double old = backward.get(key);
            bind(key, old + delta, false);
            return old;
        }

        @Override
        public double updateAndGet(float key, DoubleUnaryOperator update) {
            double value = update.applyAsDouble(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public double getAndUpdate(float key, DoubleUnaryOperator update) {
            double old = backward.get(key);
            bind(key, update.applyAsDouble(old), false);
            return old;
        }

        @Override
        public double computeIfAbsent(float key, FloatToDoubleFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            double value = mapping.applyAsDouble(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public double computeIfPresent(float key, FloatDoubleToDoubleFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            double value = remapping.applyAsDouble(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public double merge(float key, double value, DoubleBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            double merged = remapping.applyAsDouble(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(FloatDoubleConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(FloatDoublePredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(FloatDoublePredicate filter) {
            int before = backward.size();
            for (Float2DoubleCursor cursor = cursor(); cursor.hasNext();) {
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
        public Float2DoubleCursor cursor() {
            Float2DoubleCursor cursor = backward.cursor();
            return new Float2DoubleCursor() {

                @Override
                public boolean hasNext() {
                    return cursor.hasNext();
                }

                @Override
                public void next() {
                    cursor.next();
                }

                @Override
                public float key() {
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
        public Map<Float, Double> asMap() {
            return new Float2DoubleMapView(this);
        }

        @Override
        public Double2FloatBiMap inverse() {
            return Double2FloatHashBiMap.this;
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
        private double bind(float key, double value, boolean force) {
            // One probe both checks the value is free and binds it
            int size = forward.size();
            float prev = forward.putIfAbsent(value, key);
            if (forward.size() == size) {
                if (Float.floatToIntBits(prev) == Float.floatToIntBits(key)) {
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
