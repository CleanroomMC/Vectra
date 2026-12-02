/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.chars;

import com.cleanroommc.vectra.api.bimap.chars.Char2FloatBiMap;
import com.cleanroommc.vectra.api.bimap.floats.Float2CharBiMap;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharFloatConsumer;
import com.cleanroommc.vectra.api.function.CharFloatPredicate;
import com.cleanroommc.vectra.api.function.CharFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.CharToFloatFunction;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatCharConsumer;
import com.cleanroommc.vectra.api.function.FloatCharPredicate;
import com.cleanroommc.vectra.api.function.FloatCharToCharFunction;
import com.cleanroommc.vectra.api.function.FloatToCharFunction;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.map.chars.Char2FloatCursor;
import com.cleanroommc.vectra.api.map.chars.Char2FloatMap;
import com.cleanroommc.vectra.api.map.floats.Float2CharCursor;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.chars.Char2FloatHashMap;
import com.cleanroommc.vectra.map.floats.Float2CharHashMap;
import com.cleanroommc.vectra.view.chars.Char2FloatMapView;
import com.cleanroommc.vectra.view.floats.Float2CharMapView;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

/**
 * {@link Char2FloatBiMap} over two hash maps, {@link Char2FloatHashMap} forward and {@link Float2CharHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Char2FloatHashBiMap implements Char2FloatBiMap {

    private final Char2FloatHashMap forward;
    private final Float2CharHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Char2FloatHashBiMap() {
        forward = new Char2FloatHashMap();
        backward = new Float2CharHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Char2FloatHashBiMap(int expectedSize) {
        forward = new Char2FloatHashMap(expectedSize);
        backward = new Float2CharHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Char2FloatHashBiMap(Char2FloatMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public float forcePut(char key, float value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public float get(char key) {
        return forward.get(key);
    }

    @Override
    public float getOrDefault(char key, float fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(char key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(char key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(float value) {
        return backward.containsKey(value);
    }

    @Override
    public float put(char key, float value) {
        return bind(key, value, false);
    }

    @Override
    public float putIfAbsent(char key, float value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public float remove(char key) {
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
    public float addAndGet(char key, float delta) {
        float value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public float getAndAdd(char key, float delta) {
        float old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public float updateAndGet(char key, FloatUnaryOperator update) {
        float value = update.applyAsFloat(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public float getAndUpdate(char key, FloatUnaryOperator update) {
        float old = forward.get(key);
        bind(key, update.applyAsFloat(old), false);
        return old;
    }

    @Override
    public float computeIfAbsent(char key, CharToFloatFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        float value = mapping.applyAsFloat(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public float computeIfPresent(char key, CharFloatToFloatFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        float value = remapping.applyAsFloat(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public float merge(char key, float value, FloatBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        float merged = remapping.applyAsFloat(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(CharFloatConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharFloatPredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharFloatPredicate filter) {
        int before = forward.size();
        for (Char2FloatCursor cursor = cursor(); cursor.hasNext();) {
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
    public Char2FloatCursor cursor() {
        Char2FloatCursor cursor = forward.cursor();
        return new Char2FloatCursor() {

            @Override
            public boolean hasNext() {
                return cursor.hasNext();
            }

            @Override
            public void next() {
                cursor.next();
            }

            @Override
            public char key() {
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
    public Map<Character, Float> asMap() {
        return new Char2FloatMapView(this);
    }

    @Override
    public Float2CharBiMap inverse() {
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
    private float bind(char key, float value, boolean force) {
        // One probe both checks the value is free and binds it
        int size = backward.size();
        char prev = backward.putIfAbsent(value, key);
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
    private final class Inverse implements Float2CharBiMap {

        @Override
        public char forcePut(float key, char value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public char get(float key) {
            return backward.get(key);
        }

        @Override
        public char getOrDefault(float key, char fallback) {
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
        public boolean containsValue(char value) {
            return forward.containsKey(value);
        }

        @Override
        public char put(float key, char value) {
            return bind(key, value, false);
        }

        @Override
        public char putIfAbsent(float key, char value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public char remove(float key) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            char old = backward.remove(key);
            forward.remove(old);
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public char addAndGet(float key, char delta) {
            char value = (char) (backward.get(key) + delta);
            bind(key, value, false);
            return value;
        }

        @Override
        public char getAndAdd(float key, char delta) {
            char old = backward.get(key);
            bind(key, (char) (old + delta), false);
            return old;
        }

        @Override
        public char updateAndGet(float key, CharUnaryOperator update) {
            char value = update.applyAsChar(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public char getAndUpdate(float key, CharUnaryOperator update) {
            char old = backward.get(key);
            bind(key, update.applyAsChar(old), false);
            return old;
        }

        @Override
        public char computeIfAbsent(float key, FloatToCharFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            char value = mapping.applyAsChar(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public char computeIfPresent(float key, FloatCharToCharFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            char value = remapping.applyAsChar(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public char merge(float key, char value, CharBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            char merged = remapping.applyAsChar(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(FloatCharConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(FloatCharPredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(FloatCharPredicate filter) {
            int before = backward.size();
            for (Float2CharCursor cursor = cursor(); cursor.hasNext();) {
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
        public Float2CharCursor cursor() {
            Float2CharCursor cursor = backward.cursor();
            return new Float2CharCursor() {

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
                public char value() {
                    return cursor.value();
                }

                @Override
                public void value(char value) {
                    char old = cursor.value();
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
                    char old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<Float, Character> asMap() {
            return new Float2CharMapView(this);
        }

        @Override
        public Char2FloatBiMap inverse() {
            return Char2FloatHashBiMap.this;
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
        private char bind(float key, char value, boolean force) {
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
            char old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
