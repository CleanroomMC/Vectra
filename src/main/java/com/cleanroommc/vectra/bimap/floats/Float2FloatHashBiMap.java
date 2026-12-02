/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.floats;

import com.cleanroommc.vectra.api.bimap.floats.Float2FloatBiMap;
import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatFloatConsumer;
import com.cleanroommc.vectra.api.function.FloatFloatPredicate;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.map.floats.Float2FloatCursor;
import com.cleanroommc.vectra.api.map.floats.Float2FloatMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.floats.Float2FloatHashMap;
import com.cleanroommc.vectra.view.floats.Float2FloatMapView;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.DoubleStream;

/**
 * {@link Float2FloatBiMap} over two hash maps, {@link Float2FloatHashMap} forward and {@link Float2FloatHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Float2FloatHashBiMap implements Float2FloatBiMap {

    private final Float2FloatHashMap forward;
    private final Float2FloatHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Float2FloatHashBiMap() {
        forward = new Float2FloatHashMap();
        backward = new Float2FloatHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Float2FloatHashBiMap(int expectedSize) {
        forward = new Float2FloatHashMap(expectedSize);
        backward = new Float2FloatHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Float2FloatHashBiMap(Float2FloatMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public float forcePut(float key, float value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public float get(float key) {
        return forward.get(key);
    }

    @Override
    public float getOrDefault(float key, float fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(float key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(float key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(float value) {
        return backward.containsKey(value);
    }

    @Override
    public float put(float key, float value) {
        return bind(key, value, false);
    }

    @Override
    public float putIfAbsent(float key, float value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public float remove(float key) {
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
    public float addAndGet(float key, float delta) {
        float value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public float getAndAdd(float key, float delta) {
        float old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public float updateAndGet(float key, FloatUnaryOperator update) {
        float value = update.applyAsFloat(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public float getAndUpdate(float key, FloatUnaryOperator update) {
        float old = forward.get(key);
        bind(key, update.applyAsFloat(old), false);
        return old;
    }

    @Override
    public float computeIfAbsent(float key, FloatUnaryOperator mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        float value = mapping.applyAsFloat(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public float computeIfPresent(float key, FloatBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        float value = remapping.applyAsFloat(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public float merge(float key, float value, FloatBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        float merged = remapping.applyAsFloat(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(FloatFloatConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatFloatPredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatFloatPredicate filter) {
        int before = forward.size();
        for (Float2FloatCursor cursor = cursor(); cursor.hasNext();) {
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
    public Float2FloatCursor cursor() {
        Float2FloatCursor cursor = forward.cursor();
        return new Float2FloatCursor() {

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
    public Map<Float, Float> asMap() {
        return new Float2FloatMapView(this);
    }

    @Override
    public Float2FloatBiMap inverse() {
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
    private float bind(float key, float value, boolean force) {
        // One probe both checks the value is free and binds it
        int size = backward.size();
        float prev = backward.putIfAbsent(value, key);
        if (backward.size() == size) {
            if (Float.floatToIntBits(prev) == Float.floatToIntBits(key)) {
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
    private final class Inverse implements Float2FloatBiMap {

        @Override
        public float forcePut(float key, float value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public float get(float key) {
            return backward.get(key);
        }

        @Override
        public float getOrDefault(float key, float fallback) {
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
        public boolean containsValue(float value) {
            return forward.containsKey(value);
        }

        @Override
        public float put(float key, float value) {
            return bind(key, value, false);
        }

        @Override
        public float putIfAbsent(float key, float value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public float remove(float key) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            float old = backward.remove(key);
            forward.remove(old);
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public float addAndGet(float key, float delta) {
            float value = backward.get(key) + delta;
            bind(key, value, false);
            return value;
        }

        @Override
        public float getAndAdd(float key, float delta) {
            float old = backward.get(key);
            bind(key, old + delta, false);
            return old;
        }

        @Override
        public float updateAndGet(float key, FloatUnaryOperator update) {
            float value = update.applyAsFloat(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public float getAndUpdate(float key, FloatUnaryOperator update) {
            float old = backward.get(key);
            bind(key, update.applyAsFloat(old), false);
            return old;
        }

        @Override
        public float computeIfAbsent(float key, FloatUnaryOperator mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            float value = mapping.applyAsFloat(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public float computeIfPresent(float key, FloatBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            float value = remapping.applyAsFloat(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public float merge(float key, float value, FloatBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            float merged = remapping.applyAsFloat(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(FloatFloatConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(FloatFloatPredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(FloatFloatPredicate filter) {
            int before = backward.size();
            for (Float2FloatCursor cursor = cursor(); cursor.hasNext();) {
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
        public Float2FloatCursor cursor() {
            Float2FloatCursor cursor = backward.cursor();
            return new Float2FloatCursor() {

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
                public float value() {
                    return cursor.value();
                }

                @Override
                public void value(float value) {
                    float old = cursor.value();
                    if (Float.floatToIntBits(old) == Float.floatToIntBits(value)) {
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
                    float old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<Float, Float> asMap() {
            return new Float2FloatMapView(this);
        }

        @Override
        public Float2FloatBiMap inverse() {
            return Float2FloatHashBiMap.this;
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
        private float bind(float key, float value, boolean force) {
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
            float old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
