/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.longs;

import com.cleanroommc.vectra.api.bimap.floats.Float2LongBiMap;
import com.cleanroommc.vectra.api.bimap.longs.Long2FloatBiMap;
import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatLongConsumer;
import com.cleanroommc.vectra.api.function.FloatLongPredicate;
import com.cleanroommc.vectra.api.function.FloatLongToLongFunction;
import com.cleanroommc.vectra.api.function.FloatToLongFunction;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.LongFloatConsumer;
import com.cleanroommc.vectra.api.function.LongFloatPredicate;
import com.cleanroommc.vectra.api.function.LongFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.LongToFloatFunction;
import com.cleanroommc.vectra.api.map.floats.Float2LongCursor;
import com.cleanroommc.vectra.api.map.longs.Long2FloatCursor;
import com.cleanroommc.vectra.api.map.longs.Long2FloatMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.floats.Float2LongHashMap;
import com.cleanroommc.vectra.map.longs.Long2FloatHashMap;
import com.cleanroommc.vectra.view.floats.Float2LongMapView;
import com.cleanroommc.vectra.view.longs.Long2FloatMapView;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.LongStream;

/**
 * {@link Long2FloatBiMap} over two hash maps, {@link Long2FloatHashMap} forward and {@link Float2LongHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Long2FloatHashBiMap implements Long2FloatBiMap {

    private final Long2FloatHashMap forward;
    private final Float2LongHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Long2FloatHashBiMap() {
        forward = new Long2FloatHashMap();
        backward = new Float2LongHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Long2FloatHashBiMap(int expectedSize) {
        forward = new Long2FloatHashMap(expectedSize);
        backward = new Float2LongHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Long2FloatHashBiMap(Long2FloatMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public float forcePut(long key, float value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public float get(long key) {
        return forward.get(key);
    }

    @Override
    public float getOrDefault(long key, float fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(long key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(long key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(float value) {
        return backward.containsKey(value);
    }

    @Override
    public float put(long key, float value) {
        return bind(key, value, false);
    }

    @Override
    public float putIfAbsent(long key, float value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public float remove(long key) {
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
    public float addAndGet(long key, float delta) {
        float value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public float getAndAdd(long key, float delta) {
        float old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public float updateAndGet(long key, FloatUnaryOperator update) {
        float value = update.applyAsFloat(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public float getAndUpdate(long key, FloatUnaryOperator update) {
        float old = forward.get(key);
        bind(key, update.applyAsFloat(old), false);
        return old;
    }

    @Override
    public float computeIfAbsent(long key, LongToFloatFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        float value = mapping.applyAsFloat(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public float computeIfPresent(long key, LongFloatToFloatFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        float value = remapping.applyAsFloat(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public float merge(long key, float value, FloatBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        float merged = remapping.applyAsFloat(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(LongFloatConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongFloatPredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongFloatPredicate filter) {
        int before = forward.size();
        for (Long2FloatCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return forward.size() != before;
    }

    @Override
    public LongStream keyStream() {
        return forward.keyStream();
    }

    @Override
    public DoubleStream valueStream() {
        return forward.valueStream();
    }

    @Override
    public Long2FloatCursor cursor() {
        Long2FloatCursor cursor = forward.cursor();
        return new Long2FloatCursor() {

            @Override
            public boolean hasNext() {
                return cursor.hasNext();
            }

            @Override
            public void next() {
                cursor.next();
            }

            @Override
            public long key() {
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
    public Map<Long, Float> asMap() {
        return new Long2FloatMapView(this);
    }

    @Override
    public Float2LongBiMap inverse() {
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
    private float bind(long key, float value, boolean force) {
        // One probe both checks the value is free and binds it
        int size = backward.size();
        long prev = backward.putIfAbsent(value, key);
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
    private final class Inverse implements Float2LongBiMap {

        @Override
        public long forcePut(float key, long value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public long get(float key) {
            return backward.get(key);
        }

        @Override
        public long getOrDefault(float key, long fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalLong getOptional(float key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(float key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(long value) {
            return forward.containsKey(value);
        }

        @Override
        public long put(float key, long value) {
            return bind(key, value, false);
        }

        @Override
        public long putIfAbsent(float key, long value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public long remove(float key) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            long old = backward.remove(key);
            forward.remove(old);
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public long addAndGet(float key, long delta) {
            long value = backward.get(key) + delta;
            bind(key, value, false);
            return value;
        }

        @Override
        public long getAndAdd(float key, long delta) {
            long old = backward.get(key);
            bind(key, old + delta, false);
            return old;
        }

        @Override
        public long updateAndGet(float key, LongUnaryOperator update) {
            long value = update.applyAsLong(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public long getAndUpdate(float key, LongUnaryOperator update) {
            long old = backward.get(key);
            bind(key, update.applyAsLong(old), false);
            return old;
        }

        @Override
        public long computeIfAbsent(float key, FloatToLongFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            long value = mapping.applyAsLong(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public long computeIfPresent(float key, FloatLongToLongFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            long value = remapping.applyAsLong(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public long merge(float key, long value, LongBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            long merged = remapping.applyAsLong(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(FloatLongConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(FloatLongPredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(FloatLongPredicate filter) {
            int before = backward.size();
            for (Float2LongCursor cursor = cursor(); cursor.hasNext();) {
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
        public LongStream valueStream() {
            return backward.valueStream();
        }

        @Override
        public Float2LongCursor cursor() {
            Float2LongCursor cursor = backward.cursor();
            return new Float2LongCursor() {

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
                public long value() {
                    return cursor.value();
                }

                @Override
                public void value(long value) {
                    long old = cursor.value();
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
                    long old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<Float, Long> asMap() {
            return new Float2LongMapView(this);
        }

        @Override
        public Long2FloatBiMap inverse() {
            return Long2FloatHashBiMap.this;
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
        private long bind(float key, long value, boolean force) {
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
            long old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
