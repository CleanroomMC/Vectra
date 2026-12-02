/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.bytes;

import com.cleanroommc.vectra.api.bimap.bytes.Byte2DoubleBiMap;
import com.cleanroommc.vectra.api.bimap.doubles.Double2ByteBiMap;
import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteDoubleConsumer;
import com.cleanroommc.vectra.api.function.ByteDoublePredicate;
import com.cleanroommc.vectra.api.function.ByteDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.function.ByteToDoubleFunction;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.DoubleByteConsumer;
import com.cleanroommc.vectra.api.function.DoubleBytePredicate;
import com.cleanroommc.vectra.api.function.DoubleByteToByteFunction;
import com.cleanroommc.vectra.api.function.DoubleToByteFunction;
import com.cleanroommc.vectra.api.map.bytes.Byte2DoubleCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2DoubleMap;
import com.cleanroommc.vectra.api.map.doubles.Double2ByteCursor;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.bytes.Byte2DoubleHashMap;
import com.cleanroommc.vectra.map.doubles.Double2ByteHashMap;
import com.cleanroommc.vectra.view.bytes.Byte2DoubleMapView;
import com.cleanroommc.vectra.view.doubles.Double2ByteMapView;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

/**
 * {@link Byte2DoubleBiMap} over two hash maps, {@link Byte2DoubleHashMap} forward and {@link Double2ByteHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Byte2DoubleHashBiMap implements Byte2DoubleBiMap {

    private final Byte2DoubleHashMap forward;
    private final Double2ByteHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Byte2DoubleHashBiMap() {
        forward = new Byte2DoubleHashMap();
        backward = new Double2ByteHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Byte2DoubleHashBiMap(int expectedSize) {
        forward = new Byte2DoubleHashMap(expectedSize);
        backward = new Double2ByteHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Byte2DoubleHashBiMap(Byte2DoubleMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public double forcePut(byte key, double value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public double get(byte key) {
        return forward.get(key);
    }

    @Override
    public double getOrDefault(byte key, double fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(byte key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(byte key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(double value) {
        return backward.containsKey(value);
    }

    @Override
    public double put(byte key, double value) {
        return bind(key, value, false);
    }

    @Override
    public double putIfAbsent(byte key, double value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public double remove(byte key) {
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
    public double addAndGet(byte key, double delta) {
        double value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public double getAndAdd(byte key, double delta) {
        double old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public double updateAndGet(byte key, DoubleUnaryOperator update) {
        double value = update.applyAsDouble(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public double getAndUpdate(byte key, DoubleUnaryOperator update) {
        double old = forward.get(key);
        bind(key, update.applyAsDouble(old), false);
        return old;
    }

    @Override
    public double computeIfAbsent(byte key, ByteToDoubleFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        double value = mapping.applyAsDouble(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public double computeIfPresent(byte key, ByteDoubleToDoubleFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        double value = remapping.applyAsDouble(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public double merge(byte key, double value, DoubleBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        double merged = remapping.applyAsDouble(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(ByteDoubleConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteDoublePredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteDoublePredicate filter) {
        int before = forward.size();
        for (Byte2DoubleCursor cursor = cursor(); cursor.hasNext();) {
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
    public Byte2DoubleCursor cursor() {
        Byte2DoubleCursor cursor = forward.cursor();
        return new Byte2DoubleCursor() {

            @Override
            public boolean hasNext() {
                return cursor.hasNext();
            }

            @Override
            public void next() {
                cursor.next();
            }

            @Override
            public byte key() {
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
    public Map<Byte, Double> asMap() {
        return new Byte2DoubleMapView(this);
    }

    @Override
    public Double2ByteBiMap inverse() {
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
    private double bind(byte key, double value, boolean force) {
        // One probe both checks the value is free and binds it
        int size = backward.size();
        byte prev = backward.putIfAbsent(value, key);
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
    private final class Inverse implements Double2ByteBiMap {

        @Override
        public byte forcePut(double key, byte value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public byte get(double key) {
            return backward.get(key);
        }

        @Override
        public byte getOrDefault(double key, byte fallback) {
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
        public boolean containsValue(byte value) {
            return forward.containsKey(value);
        }

        @Override
        public byte put(double key, byte value) {
            return bind(key, value, false);
        }

        @Override
        public byte putIfAbsent(double key, byte value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public byte remove(double key) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            byte old = backward.remove(key);
            forward.remove(old);
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public byte addAndGet(double key, byte delta) {
            byte value = (byte) (backward.get(key) + delta);
            bind(key, value, false);
            return value;
        }

        @Override
        public byte getAndAdd(double key, byte delta) {
            byte old = backward.get(key);
            bind(key, (byte) (old + delta), false);
            return old;
        }

        @Override
        public byte updateAndGet(double key, ByteUnaryOperator update) {
            byte value = update.applyAsByte(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public byte getAndUpdate(double key, ByteUnaryOperator update) {
            byte old = backward.get(key);
            bind(key, update.applyAsByte(old), false);
            return old;
        }

        @Override
        public byte computeIfAbsent(double key, DoubleToByteFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            byte value = mapping.applyAsByte(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public byte computeIfPresent(double key, DoubleByteToByteFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            byte value = remapping.applyAsByte(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public byte merge(double key, byte value, ByteBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            byte merged = remapping.applyAsByte(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(DoubleByteConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(DoubleBytePredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(DoubleBytePredicate filter) {
            int before = backward.size();
            for (Double2ByteCursor cursor = cursor(); cursor.hasNext();) {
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
        public Double2ByteCursor cursor() {
            Double2ByteCursor cursor = backward.cursor();
            return new Double2ByteCursor() {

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
                public byte value() {
                    return cursor.value();
                }

                @Override
                public void value(byte value) {
                    byte old = cursor.value();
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
                    byte old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<Double, Byte> asMap() {
            return new Double2ByteMapView(this);
        }

        @Override
        public Byte2DoubleBiMap inverse() {
            return Byte2DoubleHashBiMap.this;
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
        private byte bind(double key, byte value, boolean force) {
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
            byte old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
