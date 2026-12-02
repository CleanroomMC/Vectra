/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.doubles;

import com.cleanroommc.vectra.api.bimap.chars.Char2DoubleBiMap;
import com.cleanroommc.vectra.api.bimap.doubles.Double2CharBiMap;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharDoubleConsumer;
import com.cleanroommc.vectra.api.function.CharDoublePredicate;
import com.cleanroommc.vectra.api.function.CharDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.function.CharToDoubleFunction;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.DoubleCharConsumer;
import com.cleanroommc.vectra.api.function.DoubleCharPredicate;
import com.cleanroommc.vectra.api.function.DoubleCharToCharFunction;
import com.cleanroommc.vectra.api.function.DoubleToCharFunction;
import com.cleanroommc.vectra.api.map.chars.Char2DoubleCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2CharCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2CharMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.chars.Char2DoubleHashMap;
import com.cleanroommc.vectra.map.doubles.Double2CharHashMap;
import com.cleanroommc.vectra.view.chars.Char2DoubleMapView;
import com.cleanroommc.vectra.view.doubles.Double2CharMapView;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

/**
 * {@link Double2CharBiMap} over two hash maps, {@link Double2CharHashMap} forward and {@link Char2DoubleHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Double2CharHashBiMap implements Double2CharBiMap {

    private final Double2CharHashMap forward;
    private final Char2DoubleHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Double2CharHashBiMap() {
        forward = new Double2CharHashMap();
        backward = new Char2DoubleHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Double2CharHashBiMap(int expectedSize) {
        forward = new Double2CharHashMap(expectedSize);
        backward = new Char2DoubleHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Double2CharHashBiMap(Double2CharMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public char forcePut(double key, char value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public char get(double key) {
        return forward.get(key);
    }

    @Override
    public char getOrDefault(double key, char fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(double key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(double key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(char value) {
        return backward.containsKey(value);
    }

    @Override
    public char put(double key, char value) {
        return bind(key, value, false);
    }

    @Override
    public char putIfAbsent(double key, char value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public char remove(double key) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        char old = forward.remove(key);
        backward.remove(old);
        return old;
    }

    @Override
    public void clear() {
        forward.clear();
        backward.clear();
    }

    @Override
    public char addAndGet(double key, char delta) {
        char value = (char) (forward.get(key) + delta);
        bind(key, value, false);
        return value;
    }

    @Override
    public char getAndAdd(double key, char delta) {
        char old = forward.get(key);
        bind(key, (char) (old + delta), false);
        return old;
    }

    @Override
    public char updateAndGet(double key, CharUnaryOperator update) {
        char value = update.applyAsChar(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public char getAndUpdate(double key, CharUnaryOperator update) {
        char old = forward.get(key);
        bind(key, update.applyAsChar(old), false);
        return old;
    }

    @Override
    public char computeIfAbsent(double key, DoubleToCharFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        char value = mapping.applyAsChar(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public char computeIfPresent(double key, DoubleCharToCharFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        char value = remapping.applyAsChar(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public char merge(double key, char value, CharBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        char merged = remapping.applyAsChar(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(DoubleCharConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleCharPredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleCharPredicate filter) {
        int before = forward.size();
        for (Double2CharCursor cursor = cursor(); cursor.hasNext();) {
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
    public IntStream valueStream() {
        return forward.valueStream();
    }

    @Override
    public Double2CharCursor cursor() {
        Double2CharCursor cursor = forward.cursor();
        return new Double2CharCursor() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
                char old = cursor.value();
                if (old == value) {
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
                char old = cursor.value();
                cursor.remove();
                backward.remove(old);
            }

        };
    }

    @Override
    public Map<Double, Character> asMap() {
        return new Double2CharMapView(this);
    }

    @Override
    public Char2DoubleBiMap inverse() {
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
    private char bind(double key, char value, boolean force) {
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
        char old = forward.put(key, value);
        if (forward.size() == size) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Char2DoubleBiMap {

        @Override
        public double forcePut(char key, double value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public double get(char key) {
            return backward.get(key);
        }

        @Override
        public double getOrDefault(char key, double fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalDouble getOptional(char key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(char key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(double value) {
            return forward.containsKey(value);
        }

        @Override
        public double put(char key, double value) {
            return bind(key, value, false);
        }

        @Override
        public double putIfAbsent(char key, double value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public double remove(char key) {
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
        public double addAndGet(char key, double delta) {
            double value = backward.get(key) + delta;
            bind(key, value, false);
            return value;
        }

        @Override
        public double getAndAdd(char key, double delta) {
            double old = backward.get(key);
            bind(key, old + delta, false);
            return old;
        }

        @Override
        public double updateAndGet(char key, DoubleUnaryOperator update) {
            double value = update.applyAsDouble(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public double getAndUpdate(char key, DoubleUnaryOperator update) {
            double old = backward.get(key);
            bind(key, update.applyAsDouble(old), false);
            return old;
        }

        @Override
        public double computeIfAbsent(char key, CharToDoubleFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            double value = mapping.applyAsDouble(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public double computeIfPresent(char key, CharDoubleToDoubleFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            double value = remapping.applyAsDouble(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public double merge(char key, double value, DoubleBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            double merged = remapping.applyAsDouble(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(CharDoubleConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(CharDoublePredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(CharDoublePredicate filter) {
            int before = backward.size();
            for (Char2DoubleCursor cursor = cursor(); cursor.hasNext();) {
                cursor.next();
                if (filter.test(cursor.key(), cursor.value())) {
                    cursor.remove();
                }
            }
            return backward.size() != before;
        }

        @Override
        public IntStream keyStream() {
            return backward.keyStream();
        }

        @Override
        public DoubleStream valueStream() {
            return backward.valueStream();
        }

        @Override
        public Char2DoubleCursor cursor() {
            Char2DoubleCursor cursor = backward.cursor();
            return new Char2DoubleCursor() {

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
        public Map<Character, Double> asMap() {
            return new Char2DoubleMapView(this);
        }

        @Override
        public Double2CharBiMap inverse() {
            return Double2CharHashBiMap.this;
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
        private double bind(char key, double value, boolean force) {
            // One probe both checks the value is free and binds it
            int size = forward.size();
            char prev = forward.putIfAbsent(value, key);
            if (forward.size() == size) {
                if (prev == key) {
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
