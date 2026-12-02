/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.bytes;

import com.cleanroommc.vectra.api.bimap.bytes.Byte2FloatBiMap;
import com.cleanroommc.vectra.api.bimap.floats.Float2ByteBiMap;
import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteFloatConsumer;
import com.cleanroommc.vectra.api.function.ByteFloatPredicate;
import com.cleanroommc.vectra.api.function.ByteFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.ByteToFloatFunction;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatByteConsumer;
import com.cleanroommc.vectra.api.function.FloatBytePredicate;
import com.cleanroommc.vectra.api.function.FloatByteToByteFunction;
import com.cleanroommc.vectra.api.function.FloatToByteFunction;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2FloatCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2FloatMap;
import com.cleanroommc.vectra.api.map.floats.Float2ByteCursor;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.bytes.Byte2FloatHashMap;
import com.cleanroommc.vectra.map.floats.Float2ByteHashMap;
import com.cleanroommc.vectra.view.bytes.Byte2FloatMapView;
import com.cleanroommc.vectra.view.floats.Float2ByteMapView;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

/**
 * {@link Byte2FloatBiMap} over two hash maps, {@link Byte2FloatHashMap} forward and {@link Float2ByteHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Byte2FloatHashBiMap implements Byte2FloatBiMap {

    private final Byte2FloatHashMap forward;
    private final Float2ByteHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Byte2FloatHashBiMap() {
        forward = new Byte2FloatHashMap();
        backward = new Float2ByteHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Byte2FloatHashBiMap(int expectedSize) {
        forward = new Byte2FloatHashMap(expectedSize);
        backward = new Float2ByteHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Byte2FloatHashBiMap(Byte2FloatMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public float forcePut(byte key, float value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public float get(byte key) {
        return forward.get(key);
    }

    @Override
    public float getOrDefault(byte key, float fallback) {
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
    public boolean containsValue(float value) {
        return backward.containsKey(value);
    }

    @Override
    public float put(byte key, float value) {
        return bind(key, value, false);
    }

    @Override
    public float putIfAbsent(byte key, float value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public float remove(byte key) {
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
    public float addAndGet(byte key, float delta) {
        float value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public float getAndAdd(byte key, float delta) {
        float old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public float updateAndGet(byte key, FloatUnaryOperator update) {
        float value = update.applyAsFloat(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public float getAndUpdate(byte key, FloatUnaryOperator update) {
        float old = forward.get(key);
        bind(key, update.applyAsFloat(old), false);
        return old;
    }

    @Override
    public float computeIfAbsent(byte key, ByteToFloatFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        float value = mapping.applyAsFloat(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public float computeIfPresent(byte key, ByteFloatToFloatFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        float value = remapping.applyAsFloat(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public float merge(byte key, float value, FloatBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        float merged = remapping.applyAsFloat(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(ByteFloatConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteFloatPredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteFloatPredicate filter) {
        int before = forward.size();
        for (Byte2FloatCursor cursor = cursor(); cursor.hasNext();) {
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
    public Byte2FloatCursor cursor() {
        Byte2FloatCursor cursor = forward.cursor();
        return new Byte2FloatCursor() {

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
    public Map<Byte, Float> asMap() {
        return new Byte2FloatMapView(this);
    }

    @Override
    public Float2ByteBiMap inverse() {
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
    private float bind(byte key, float value, boolean force) {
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
        float old = forward.put(key, value);
        if (forward.size() == size) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Float2ByteBiMap {

        @Override
        public byte forcePut(float key, byte value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public byte get(float key) {
            return backward.get(key);
        }

        @Override
        public byte getOrDefault(float key, byte fallback) {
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
        public boolean containsValue(byte value) {
            return forward.containsKey(value);
        }

        @Override
        public byte put(float key, byte value) {
            return bind(key, value, false);
        }

        @Override
        public byte putIfAbsent(float key, byte value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public byte remove(float key) {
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
        public byte addAndGet(float key, byte delta) {
            byte value = (byte) (backward.get(key) + delta);
            bind(key, value, false);
            return value;
        }

        @Override
        public byte getAndAdd(float key, byte delta) {
            byte old = backward.get(key);
            bind(key, (byte) (old + delta), false);
            return old;
        }

        @Override
        public byte updateAndGet(float key, ByteUnaryOperator update) {
            byte value = update.applyAsByte(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public byte getAndUpdate(float key, ByteUnaryOperator update) {
            byte old = backward.get(key);
            bind(key, update.applyAsByte(old), false);
            return old;
        }

        @Override
        public byte computeIfAbsent(float key, FloatToByteFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            byte value = mapping.applyAsByte(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public byte computeIfPresent(float key, FloatByteToByteFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            byte value = remapping.applyAsByte(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public byte merge(float key, byte value, ByteBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            byte merged = remapping.applyAsByte(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(FloatByteConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(FloatBytePredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(FloatBytePredicate filter) {
            int before = backward.size();
            for (Float2ByteCursor cursor = cursor(); cursor.hasNext();) {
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
        public Float2ByteCursor cursor() {
            Float2ByteCursor cursor = backward.cursor();
            return new Float2ByteCursor() {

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
        public Map<Float, Byte> asMap() {
            return new Float2ByteMapView(this);
        }

        @Override
        public Byte2FloatBiMap inverse() {
            return Byte2FloatHashBiMap.this;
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
        private byte bind(float key, byte value, boolean force) {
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
            byte old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
