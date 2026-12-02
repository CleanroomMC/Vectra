/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.shorts;

import com.cleanroommc.vectra.api.bimap.doubles.Double2ShortBiMap;
import com.cleanroommc.vectra.api.bimap.shorts.Short2DoubleBiMap;
import com.cleanroommc.vectra.api.function.DoubleShortConsumer;
import com.cleanroommc.vectra.api.function.DoubleShortPredicate;
import com.cleanroommc.vectra.api.function.DoubleShortToShortFunction;
import com.cleanroommc.vectra.api.function.DoubleToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortDoubleConsumer;
import com.cleanroommc.vectra.api.function.ShortDoublePredicate;
import com.cleanroommc.vectra.api.function.ShortDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.function.ShortToDoubleFunction;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.doubles.Double2ShortCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2DoubleCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2DoubleMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.doubles.Double2ShortHashMap;
import com.cleanroommc.vectra.map.shorts.Short2DoubleHashMap;
import com.cleanroommc.vectra.view.doubles.Double2ShortMapView;
import com.cleanroommc.vectra.view.shorts.Short2DoubleMapView;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

/**
 * {@link Short2DoubleBiMap} over two hash maps, {@link Short2DoubleHashMap} forward and {@link Double2ShortHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Short2DoubleHashBiMap implements Short2DoubleBiMap {

    private final Short2DoubleHashMap forward;
    private final Double2ShortHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Short2DoubleHashBiMap() {
        forward = new Short2DoubleHashMap();
        backward = new Double2ShortHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Short2DoubleHashBiMap(int expectedSize) {
        forward = new Short2DoubleHashMap(expectedSize);
        backward = new Double2ShortHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Short2DoubleHashBiMap(Short2DoubleMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public double forcePut(short key, double value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public double get(short key) {
        return forward.get(key);
    }

    @Override
    public double getOrDefault(short key, double fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(short key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(short key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(double value) {
        return backward.containsKey(value);
    }

    @Override
    public double put(short key, double value) {
        return bind(key, value, false);
    }

    @Override
    public double putIfAbsent(short key, double value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public double remove(short key) {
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
    public double addAndGet(short key, double delta) {
        double value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public double getAndAdd(short key, double delta) {
        double old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public double updateAndGet(short key, DoubleUnaryOperator update) {
        double value = update.applyAsDouble(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public double getAndUpdate(short key, DoubleUnaryOperator update) {
        double old = forward.get(key);
        bind(key, update.applyAsDouble(old), false);
        return old;
    }

    @Override
    public double computeIfAbsent(short key, ShortToDoubleFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        double value = mapping.applyAsDouble(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public double computeIfPresent(short key, ShortDoubleToDoubleFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        double value = remapping.applyAsDouble(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public double merge(short key, double value, DoubleBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        double merged = remapping.applyAsDouble(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(ShortDoubleConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortDoublePredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortDoublePredicate filter) {
        int before = forward.size();
        for (Short2DoubleCursor cursor = cursor(); cursor.hasNext();) {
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
    public Short2DoubleCursor cursor() {
        Short2DoubleCursor cursor = forward.cursor();
        return new Short2DoubleCursor() {

            @Override
            public boolean hasNext() {
                return cursor.hasNext();
            }

            @Override
            public void next() {
                cursor.next();
            }

            @Override
            public short key() {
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
    public Map<Short, Double> asMap() {
        return new Short2DoubleMapView(this);
    }

    @Override
    public Double2ShortBiMap inverse() {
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
    private double bind(short key, double value, boolean force) {
        // One probe both checks the value is free and binds it
        int size = backward.size();
        short prev = backward.putIfAbsent(value, key);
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
    private final class Inverse implements Double2ShortBiMap {

        @Override
        public short forcePut(double key, short value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public short get(double key) {
            return backward.get(key);
        }

        @Override
        public short getOrDefault(double key, short fallback) {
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
        public boolean containsValue(short value) {
            return forward.containsKey(value);
        }

        @Override
        public short put(double key, short value) {
            return bind(key, value, false);
        }

        @Override
        public short putIfAbsent(double key, short value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public short remove(double key) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            short old = backward.remove(key);
            forward.remove(old);
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public short addAndGet(double key, short delta) {
            short value = (short) (backward.get(key) + delta);
            bind(key, value, false);
            return value;
        }

        @Override
        public short getAndAdd(double key, short delta) {
            short old = backward.get(key);
            bind(key, (short) (old + delta), false);
            return old;
        }

        @Override
        public short updateAndGet(double key, ShortUnaryOperator update) {
            short value = update.applyAsShort(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public short getAndUpdate(double key, ShortUnaryOperator update) {
            short old = backward.get(key);
            bind(key, update.applyAsShort(old), false);
            return old;
        }

        @Override
        public short computeIfAbsent(double key, DoubleToShortFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            short value = mapping.applyAsShort(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public short computeIfPresent(double key, DoubleShortToShortFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            short value = remapping.applyAsShort(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public short merge(double key, short value, ShortBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            short merged = remapping.applyAsShort(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(DoubleShortConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(DoubleShortPredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(DoubleShortPredicate filter) {
            int before = backward.size();
            for (Double2ShortCursor cursor = cursor(); cursor.hasNext();) {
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
        public Double2ShortCursor cursor() {
            Double2ShortCursor cursor = backward.cursor();
            return new Double2ShortCursor() {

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
                public short value() {
                    return cursor.value();
                }

                @Override
                public void value(short value) {
                    short old = cursor.value();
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
                    short old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<Double, Short> asMap() {
            return new Double2ShortMapView(this);
        }

        @Override
        public Short2DoubleBiMap inverse() {
            return Short2DoubleHashBiMap.this;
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
        private short bind(double key, short value, boolean force) {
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
            short old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
