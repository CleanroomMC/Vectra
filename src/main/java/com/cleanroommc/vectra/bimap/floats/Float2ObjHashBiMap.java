/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.floats;

import com.cleanroommc.vectra.api.bimap.floats.Float2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2FloatBiMap;
import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatFunction;
import com.cleanroommc.vectra.api.function.FloatObjConsumer;
import com.cleanroommc.vectra.api.function.FloatObjFunction;
import com.cleanroommc.vectra.api.function.FloatObjPredicate;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatPredicate;
import com.cleanroommc.vectra.api.function.ObjFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.ToFloatFunction;
import com.cleanroommc.vectra.api.map.floats.Float2ObjCursor;
import com.cleanroommc.vectra.api.map.floats.Float2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatCursor;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.floats.Float2ObjHashMap;
import com.cleanroommc.vectra.map.objs.Obj2FloatHashMap;
import com.cleanroommc.vectra.view.floats.Float2ObjMapView;
import com.cleanroommc.vectra.view.objs.Obj2FloatMapView;

import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.function.BiFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

/**
 * {@link Float2ObjBiMap} over two hash maps, {@link Float2ObjHashMap} forward and {@link Obj2FloatHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <V> the value type
 */
public final class Float2ObjHashBiMap<V> implements Float2ObjBiMap<V> {

    private final Float2ObjHashMap<V> forward;
    private final Obj2FloatHashMap<V> backward;

    /**
     * Creates an empty bimap.
     */
    public Float2ObjHashBiMap() {
        forward = new Float2ObjHashMap<>();
        backward = new Obj2FloatHashMap<>();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Float2ObjHashBiMap(int expectedSize) {
        forward = new Float2ObjHashMap<>(expectedSize);
        backward = new Obj2FloatHashMap<>(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Float2ObjHashBiMap(Float2ObjMap<? extends V> map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public V forcePut(float key, V value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public V get(float key) {
        return forward.get(key);
    }

    @Override
    public V getOrDefault(float key, V fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public boolean containsKey(float key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(V value) {
        return backward.containsKey(value);
    }

    @Override
    public V put(float key, V value) {
        return bind(key, value, false);
    }

    @Override
    public V putIfAbsent(float key, V value) {
        V old = forward.get(key);
        return old != null ? old : bind(key, value, false);
    }

    @Override
    public V remove(float key) {
        V old = forward.remove(key);
        if (old != null) {
            backward.remove(old);
        }
        return old;
    }

    @Override
    public void clear() {
        forward.clear();
        backward.clear();
    }

    @Override
    public V computeIfAbsent(float key, FloatFunction<? extends V> mapping) {
        V old = forward.get(key);
        if (old != null) {
            return old;
        }
        V value = mapping.apply(key);
        if (value != null) {
            bind(key, value, false);
        }
        return value;
    }

    @Override
    public V computeIfPresent(float key, FloatObjFunction<? super V, ? extends V> remapping) {
        V old = forward.get(key);
        if (old == null) {
            return null;
        }
        V value = remapping.apply(key, old);
        if (value == null) {
            remove(key);
        } else {
            bind(key, value, false);
        }
        return value;
    }

    @Override
    public V compute(float key, FloatObjFunction<? super V, ? extends V> remapping) {
        V old = forward.get(key);
        V value = remapping.apply(key, old);
        if (value == null) {
            if (old != null) {
                remove(key);
            }
        } else {
            bind(key, value, false);
        }
        return value;
    }

    @Override
    public V merge(float key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(value);
        V old = forward.get(key);
        V merged = old == null ? value : remapping.apply(old, value);
        if (merged == null) {
            remove(key);
        } else {
            bind(key, merged, false);
        }
        return merged;
    }

    @Override
    public void forEach(FloatObjConsumer<? super V> action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatObjPredicate<? super V> action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatObjPredicate<? super V> filter) {
        int before = forward.size();
        for (Float2ObjCursor<V> cursor = cursor(); cursor.hasNext();) {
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
    public Stream<V> valueStream() {
        return forward.valueStream();
    }

    @Override
    public Float2ObjCursor<V> cursor() {
        Float2ObjCursor<V> cursor = forward.cursor();
        return new Float2ObjCursor<V>() {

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
            public V value() {
                return cursor.value();
            }

            @Override
            public void value(V value) {
                Objects.requireNonNull(value);
                V old = cursor.value();
                if (old.equals(value)) {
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
                V old = cursor.value();
                cursor.remove();
                backward.remove(old);
            }

        };
    }

    @Override
    public Map<Float, V> asMap() {
        return new Float2ObjMapView<>(this);
    }

    @Override
    public Obj2FloatBiMap<V> inverse() {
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
    private V bind(float key, V value, boolean force) {
        Objects.requireNonNull(value);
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
        V old = forward.put(key, value);
        if (old != null) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Obj2FloatBiMap<V> {

        @Override
        public float forcePut(V key, float value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public float get(V key) {
            return backward.get(key);
        }

        @Override
        public float getOrDefault(V key, float fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalDouble getOptional(V key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(V key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(float value) {
            return forward.containsKey(value);
        }

        @Override
        public float put(V key, float value) {
            return bind(key, value, false);
        }

        @Override
        public float putIfAbsent(V key, float value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public float remove(V key) {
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
        public float addAndGet(V key, float delta) {
            float value = backward.get(key) + delta;
            bind(key, value, false);
            return value;
        }

        @Override
        public float getAndAdd(V key, float delta) {
            float old = backward.get(key);
            bind(key, old + delta, false);
            return old;
        }

        @Override
        public float updateAndGet(V key, FloatUnaryOperator update) {
            float value = update.applyAsFloat(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public float getAndUpdate(V key, FloatUnaryOperator update) {
            float old = backward.get(key);
            bind(key, update.applyAsFloat(old), false);
            return old;
        }

        @Override
        public float computeIfAbsent(V key, ToFloatFunction<? super V> mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            float value = mapping.applyAsFloat(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public float computeIfPresent(V key, ObjFloatToFloatFunction<? super V> remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            float value = remapping.applyAsFloat(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public float merge(V key, float value, FloatBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            float merged = remapping.applyAsFloat(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(ObjFloatConsumer<? super V> action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(ObjFloatPredicate<? super V> action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(ObjFloatPredicate<? super V> filter) {
            int before = backward.size();
            for (Obj2FloatCursor<V> cursor = cursor(); cursor.hasNext();) {
                cursor.next();
                if (filter.test(cursor.key(), cursor.value())) {
                    cursor.remove();
                }
            }
            return backward.size() != before;
        }

        @Override
        public Stream<V> keyStream() {
            return backward.keyStream();
        }

        @Override
        public DoubleStream valueStream() {
            return backward.valueStream();
        }

        @Override
        public Obj2FloatCursor<V> cursor() {
            Obj2FloatCursor<V> cursor = backward.cursor();
            return new Obj2FloatCursor<V>() {

                @Override
                public boolean hasNext() {
                    return cursor.hasNext();
                }

                @Override
                public void next() {
                    cursor.next();
                }

                @Override
                public V key() {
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
        public Map<V, Float> asMap() {
            return new Obj2FloatMapView<>(this);
        }

        @Override
        public Float2ObjBiMap<V> inverse() {
            return Float2ObjHashBiMap.this;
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
        private float bind(V key, float value, boolean force) {
            // One probe both checks the value is free and binds it
            int size = forward.size();
            V prev = forward.putIfAbsent(value, key);
            if (forward.size() == size) {
                if (prev.equals(key)) {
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
