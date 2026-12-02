/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.ints;

import com.cleanroommc.vectra.api.bimap.floats.Float2IntBiMap;
import com.cleanroommc.vectra.api.bimap.ints.Int2FloatBiMap;
import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatIntConsumer;
import com.cleanroommc.vectra.api.function.FloatIntPredicate;
import com.cleanroommc.vectra.api.function.FloatIntToIntFunction;
import com.cleanroommc.vectra.api.function.FloatToIntFunction;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.IntFloatConsumer;
import com.cleanroommc.vectra.api.function.IntFloatPredicate;
import com.cleanroommc.vectra.api.function.IntFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.IntToFloatFunction;
import com.cleanroommc.vectra.api.map.floats.Float2IntCursor;
import com.cleanroommc.vectra.api.map.ints.Int2FloatCursor;
import com.cleanroommc.vectra.api.map.ints.Int2FloatMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.floats.Float2IntHashMap;
import com.cleanroommc.vectra.map.ints.Int2FloatHashMap;
import com.cleanroommc.vectra.view.floats.Float2IntMapView;
import com.cleanroommc.vectra.view.ints.Int2FloatMapView;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

/**
 * {@link Int2FloatBiMap} over two hash maps, {@link Int2FloatHashMap} forward and {@link Float2IntHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Int2FloatHashBiMap implements Int2FloatBiMap {

    private final Int2FloatHashMap forward;
    private final Float2IntHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Int2FloatHashBiMap() {
        forward = new Int2FloatHashMap();
        backward = new Float2IntHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Int2FloatHashBiMap(int expectedSize) {
        forward = new Int2FloatHashMap(expectedSize);
        backward = new Float2IntHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Int2FloatHashBiMap(Int2FloatMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public float forcePut(int key, float value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public float get(int key) {
        return forward.get(key);
    }

    @Override
    public float getOrDefault(int key, float fallback) {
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
    public boolean containsValue(float value) {
        return backward.containsKey(value);
    }

    @Override
    public float put(int key, float value) {
        return bind(key, value, false);
    }

    @Override
    public float putIfAbsent(int key, float value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public float remove(int key) {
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
    public float addAndGet(int key, float delta) {
        float value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public float getAndAdd(int key, float delta) {
        float old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public float updateAndGet(int key, FloatUnaryOperator update) {
        float value = update.applyAsFloat(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public float getAndUpdate(int key, FloatUnaryOperator update) {
        float old = forward.get(key);
        bind(key, update.applyAsFloat(old), false);
        return old;
    }

    @Override
    public float computeIfAbsent(int key, IntToFloatFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        float value = mapping.applyAsFloat(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public float computeIfPresent(int key, IntFloatToFloatFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        float value = remapping.applyAsFloat(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public float merge(int key, float value, FloatBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        float merged = remapping.applyAsFloat(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(IntFloatConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntFloatPredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntFloatPredicate filter) {
        int before = forward.size();
        for (Int2FloatCursor cursor = cursor(); cursor.hasNext();) {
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
    public Int2FloatCursor cursor() {
        Int2FloatCursor cursor = forward.cursor();
        return new Int2FloatCursor() {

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
    public Map<Integer, Float> asMap() {
        return new Int2FloatMapView(this);
    }

    @Override
    public Float2IntBiMap inverse() {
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
    private float bind(int key, float value, boolean force) {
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
        float old = forward.put(key, value);
        if (forward.size() == size) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Float2IntBiMap {

        @Override
        public int forcePut(float key, int value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public int get(float key) {
            return backward.get(key);
        }

        @Override
        public int getOrDefault(float key, int fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(float key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(float key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(int value) {
            return forward.containsKey(value);
        }

        @Override
        public int put(float key, int value) {
            return bind(key, value, false);
        }

        @Override
        public int putIfAbsent(float key, int value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public int remove(float key) {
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
        public int addAndGet(float key, int delta) {
            int value = backward.get(key) + delta;
            bind(key, value, false);
            return value;
        }

        @Override
        public int getAndAdd(float key, int delta) {
            int old = backward.get(key);
            bind(key, old + delta, false);
            return old;
        }

        @Override
        public int updateAndGet(float key, IntUnaryOperator update) {
            int value = update.applyAsInt(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public int getAndUpdate(float key, IntUnaryOperator update) {
            int old = backward.get(key);
            bind(key, update.applyAsInt(old), false);
            return old;
        }

        @Override
        public int computeIfAbsent(float key, FloatToIntFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            int value = mapping.applyAsInt(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public int computeIfPresent(float key, FloatIntToIntFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            int value = remapping.applyAsInt(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public int merge(float key, int value, IntBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            int merged = remapping.applyAsInt(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(FloatIntConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(FloatIntPredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(FloatIntPredicate filter) {
            int before = backward.size();
            for (Float2IntCursor cursor = cursor(); cursor.hasNext();) {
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
        public Float2IntCursor cursor() {
            Float2IntCursor cursor = backward.cursor();
            return new Float2IntCursor() {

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
        public Map<Float, Integer> asMap() {
            return new Float2IntMapView(this);
        }

        @Override
        public Int2FloatBiMap inverse() {
            return Int2FloatHashBiMap.this;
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
        private int bind(float key, int value, boolean force) {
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
            int old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
