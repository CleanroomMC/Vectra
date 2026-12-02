/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.objs;

import com.cleanroommc.vectra.api.bimap.doubles.Double2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2DoubleBiMap;
import com.cleanroommc.vectra.api.function.DoubleObjConsumer;
import com.cleanroommc.vectra.api.function.DoubleObjFunction;
import com.cleanroommc.vectra.api.function.DoubleObjPredicate;
import com.cleanroommc.vectra.api.function.ObjDoublePredicate;
import com.cleanroommc.vectra.api.function.ObjDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.doubles.Double2ObjHashMap;
import com.cleanroommc.vectra.map.objs.Obj2DoubleHashMap;
import com.cleanroommc.vectra.view.doubles.Double2ObjMapView;
import com.cleanroommc.vectra.view.objs.Obj2DoubleMapView;

import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.function.BiFunction;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleFunction;
import java.util.function.DoubleUnaryOperator;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ToDoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

/**
 * {@link Obj2DoubleBiMap} over two hash maps, {@link Obj2DoubleHashMap} forward and {@link Double2ObjHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <K> the key type
 */
public final class Obj2DoubleHashBiMap<K> implements Obj2DoubleBiMap<K> {

    private final Obj2DoubleHashMap<K> forward;
    private final Double2ObjHashMap<K> backward;

    /**
     * Creates an empty bimap.
     */
    public Obj2DoubleHashBiMap() {
        forward = new Obj2DoubleHashMap<>();
        backward = new Double2ObjHashMap<>();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Obj2DoubleHashBiMap(int expectedSize) {
        forward = new Obj2DoubleHashMap<>(expectedSize);
        backward = new Double2ObjHashMap<>(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Obj2DoubleHashBiMap(Obj2DoubleMap<? extends K> map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public double forcePut(K key, double value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public double get(K key) {
        return forward.get(key);
    }

    @Override
    public double getOrDefault(K key, double fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalDouble getOptional(K key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(K key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(double value) {
        return backward.containsKey(value);
    }

    @Override
    public double put(K key, double value) {
        return bind(key, value, false);
    }

    @Override
    public double putIfAbsent(K key, double value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public double remove(K key) {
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
    public double addAndGet(K key, double delta) {
        double value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public double getAndAdd(K key, double delta) {
        double old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public double updateAndGet(K key, DoubleUnaryOperator update) {
        double value = update.applyAsDouble(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public double getAndUpdate(K key, DoubleUnaryOperator update) {
        double old = forward.get(key);
        bind(key, update.applyAsDouble(old), false);
        return old;
    }

    @Override
    public double computeIfAbsent(K key, ToDoubleFunction<? super K> mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        double value = mapping.applyAsDouble(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public double computeIfPresent(K key, ObjDoubleToDoubleFunction<? super K> remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        double value = remapping.applyAsDouble(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public double merge(K key, double value, DoubleBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        double merged = remapping.applyAsDouble(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(ObjDoubleConsumer<? super K> action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjDoublePredicate<? super K> action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjDoublePredicate<? super K> filter) {
        int before = forward.size();
        for (Obj2DoubleCursor<K> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return forward.size() != before;
    }

    @Override
    public Stream<K> keyStream() {
        return forward.keyStream();
    }

    @Override
    public DoubleStream valueStream() {
        return forward.valueStream();
    }

    @Override
    public Obj2DoubleCursor<K> cursor() {
        Obj2DoubleCursor<K> cursor = forward.cursor();
        return new Obj2DoubleCursor<K>() {

            @Override
            public boolean hasNext() {
                return cursor.hasNext();
            }

            @Override
            public void next() {
                cursor.next();
            }

            @Override
            public K key() {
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
    public Map<K, Double> asMap() {
        return new Obj2DoubleMapView<>(this);
    }

    @Override
    public Double2ObjBiMap<K> inverse() {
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
    private double bind(K key, double value, boolean force) {
        // One probe both checks the value is free and binds it
        int size = backward.size();
        K prev = backward.putIfAbsent(value, key);
        if (backward.size() == size) {
            if (prev.equals(key)) {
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
    private final class Inverse implements Double2ObjBiMap<K> {

        @Override
        public K forcePut(double key, K value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public K get(double key) {
            return backward.get(key);
        }

        @Override
        public K getOrDefault(double key, K fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public boolean containsKey(double key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(K value) {
            return forward.containsKey(value);
        }

        @Override
        public K put(double key, K value) {
            return bind(key, value, false);
        }

        @Override
        public K putIfAbsent(double key, K value) {
            K old = backward.get(key);
            return old != null ? old : bind(key, value, false);
        }

        @Override
        public K remove(double key) {
            K old = backward.remove(key);
            if (old != null) {
                forward.remove(old);
            }
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public K computeIfAbsent(double key, DoubleFunction<? extends K> mapping) {
            K old = backward.get(key);
            if (old != null) {
                return old;
            }
            K value = mapping.apply(key);
            if (value != null) {
                bind(key, value, false);
            }
            return value;
        }

        @Override
        public K computeIfPresent(double key, DoubleObjFunction<? super K, ? extends K> remapping) {
            K old = backward.get(key);
            if (old == null) {
                return null;
            }
            K value = remapping.apply(key, old);
            if (value == null) {
                remove(key);
            } else {
                bind(key, value, false);
            }
            return value;
        }

        @Override
        public K compute(double key, DoubleObjFunction<? super K, ? extends K> remapping) {
            K old = backward.get(key);
            K value = remapping.apply(key, old);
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
        public K merge(double key, K value, BiFunction<? super K, ? super K, ? extends K> remapping) {
            Objects.requireNonNull(value);
            K old = backward.get(key);
            K merged = old == null ? value : remapping.apply(old, value);
            if (merged == null) {
                remove(key);
            } else {
                bind(key, merged, false);
            }
            return merged;
        }

        @Override
        public void forEach(DoubleObjConsumer<? super K> action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(DoubleObjPredicate<? super K> action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(DoubleObjPredicate<? super K> filter) {
            int before = backward.size();
            for (Double2ObjCursor<K> cursor = cursor(); cursor.hasNext();) {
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
        public Stream<K> valueStream() {
            return backward.valueStream();
        }

        @Override
        public Double2ObjCursor<K> cursor() {
            Double2ObjCursor<K> cursor = backward.cursor();
            return new Double2ObjCursor<K>() {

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
                public K value() {
                    return cursor.value();
                }

                @Override
                public void value(K value) {
                    Objects.requireNonNull(value);
                    K old = cursor.value();
                    if (old.equals(value)) {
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
                    K old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<Double, K> asMap() {
            return new Double2ObjMapView<>(this);
        }

        @Override
        public Obj2DoubleBiMap<K> inverse() {
            return Obj2DoubleHashBiMap.this;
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
        private K bind(double key, K value, boolean force) {
            Objects.requireNonNull(value);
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
            K old = backward.put(key, value);
            if (old != null) {
                forward.remove(old);
            }
            return old;
        }

    }

}
