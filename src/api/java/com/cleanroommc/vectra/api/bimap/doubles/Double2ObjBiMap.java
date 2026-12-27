/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.bimap.doubles;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.bimap.objs.Obj2DoubleBiMap;
import com.cleanroommc.vectra.api.map.doubles.Double2ObjMap;
import com.cleanroommc.vectra.bimap.doubles.Double2ObjHashBiMap;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDouble2ObjBiMap;

import java.util.Map;

/**
 * Use this {@link Double2ObjMap} for one-to-one mappings that need lookups in both directions.
 * Values must be unique. The live {@link #inverse()} view looks up a key by value without scanning the map.
 *
 * <p>{@code put} and every other write throw {@link IllegalArgumentException} if the new value is already bound to
 * another key, and leave the map unchanged. {@link #forcePut} removes that other key instead.
 *
 * @param <V> the value type
 */
@VectraMetadata(kind = VectraKind.BIMAP, genericArity = 1, jdkEquivalent = Map.class,
        keyType = double.class, valueType = Object.class)
public interface Double2ObjBiMap<V> extends Double2ObjMap<V> {

    /**
     * Returns an empty unmodifiable bimap.
     *
     * @param <V> the value type
     * @return an unmodifiable bimap
     */
    static <V> Double2ObjBiMap<V> of() {
        return ImmutableDouble2ObjBiMap.of();
    }

    /**
     * Returns an unmodifiable bimap of the given entries.
     *
     * @param <V> the value type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @return an unmodifiable bimap
     * @throws IllegalArgumentException if two keys are equal
     */
    static <V> Double2ObjBiMap<V> of(double k1, V v1) {
        return Double2ObjBiMap.<V>builder(1).put(k1, v1).build();
    }

    /**
     * Returns an unmodifiable bimap of the given entries.
     *
     * @param <V> the value type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @param k2 the key of entry 2
     * @param v2 the value of entry 2
     * @return an unmodifiable bimap
     * @throws IllegalArgumentException if two keys are equal
     */
    static <V> Double2ObjBiMap<V> of(double k1, V v1, double k2, V v2) {
        return Double2ObjBiMap.<V>builder(2).put(k1, v1).put(k2, v2).build();
    }

    /**
     * Returns an unmodifiable bimap of the given entries.
     *
     * @param <V> the value type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @param k2 the key of entry 2
     * @param v2 the value of entry 2
     * @param k3 the key of entry 3
     * @param v3 the value of entry 3
     * @return an unmodifiable bimap
     * @throws IllegalArgumentException if two keys are equal
     */
    static <V> Double2ObjBiMap<V> of(double k1, V v1, double k2, V v2, double k3, V v3) {
        return Double2ObjBiMap.<V>builder(3).put(k1, v1).put(k2, v2).put(k3, v3).build();
    }

    /**
     * Returns an unmodifiable bimap of the given entries.
     *
     * @param <V> the value type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @param k2 the key of entry 2
     * @param v2 the value of entry 2
     * @param k3 the key of entry 3
     * @param v3 the value of entry 3
     * @param k4 the key of entry 4
     * @param v4 the value of entry 4
     * @return an unmodifiable bimap
     * @throws IllegalArgumentException if two keys are equal
     */
    static <V> Double2ObjBiMap<V> of(double k1, V v1, double k2, V v2, double k3, V v3, double k4, V v4) {
        return Double2ObjBiMap.<V>builder(4).put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).build();
    }

    /**
     * Returns an unmodifiable bimap of the given entries.
     *
     * @param <V> the value type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @param k2 the key of entry 2
     * @param v2 the value of entry 2
     * @param k3 the key of entry 3
     * @param v3 the value of entry 3
     * @param k4 the key of entry 4
     * @param v4 the value of entry 4
     * @param k5 the key of entry 5
     * @param v5 the value of entry 5
     * @return an unmodifiable bimap
     * @throws IllegalArgumentException if two keys are equal
     */
    static <V> Double2ObjBiMap<V> of(double k1, V v1, double k2, V v2, double k3, V v3, double k4, V v4, double k5,
            V v5) {
        return Double2ObjBiMap.<V>builder(5).put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).put(k5, v5).build();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable bimap.
     *
     * @param <V> the value type
     * @param map the entries to copy
     * @return an unmodifiable bimap containing the entries of {@code map}
     * @throws IllegalArgumentException if two keys map to the same value
     */
    static <V> Double2ObjBiMap<V> copyOf(Double2ObjMap<V> map) {
        return ImmutableDouble2ObjBiMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable bimap.
     *
     * @param <V> the value type
     * @return a new builder
     */
    static <V> Builder<V> builder() {
        return new Builder<>(new Double2ObjHashBiMap<>());
    }

    /**
     * Returns a builder for an unmodifiable bimap, sized for {@code expectedSize} entries.
     *
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <V> Builder<V> builder(int expectedSize) {
        return new Builder<>(new Double2ObjHashBiMap<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link Double2ObjHashBiMap}.
     *
     * @param <V> the value type
     * @return a new map
     */
    static <V> Double2ObjBiMap<V> create() {
        return new Double2ObjHashBiMap<>();
    }

    /**
     * Returns a new, empty {@link Double2ObjHashBiMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <V> Double2ObjBiMap<V> create(int expectedSize) {
        return new Double2ObjHashBiMap<>(expectedSize);
    }

    /**
     * Returns the inverse view, which maps each value to its key. Writes through either view reach both, and
     * {@code inverse().inverse()} returns this map.
     *
     * @return the inverse view
     */
    Obj2DoubleBiMap<V> inverse();

    /**
     * Maps {@code key} to {@code value}, first removing any other key that maps to {@code value}.
     *
     * @param key the key
     * @param value the value
     * @return the previous value of {@code key}, or {@code null} if there was none
     */
    V forcePut(double key, V value);

    /**
     * Collects entries for an unmodifiable bimap. Each builder builds once.
     *
     * @param <V> the value type
     */
    final class Builder<V> {

        private Double2ObjHashBiMap<V> target;

        private Builder(Double2ObjHashBiMap<V> target) {
            this.target = target;
        }

        /**
         * Puts one entry.
         *
         * @param key the key
         * @param value the value
         * @return this builder
         * @throws IllegalArgumentException if {@code key} was already put
         * @throws IllegalArgumentException if {@code value} is already mapped from another key
         * @throws IllegalStateException if this builder already built
         * @throws NullPointerException if {@code value} is {@code null}
         */
        public Builder<V> put(double key, V value) {
            Double2ObjHashBiMap<V> target = target();
            int size = target.size();
            target.putIfAbsent(key, value);
            if (target.size() == size) {
                throw new IllegalArgumentException("Duplicate key: " + key);
            }
            return this;
        }

        /**
         * Puts every entry of {@code entries}.
         *
         * @param entries the entries
         * @return this builder
         * @throws IllegalArgumentException if a key was already put
         * @throws IllegalStateException if this builder already built
         */
        public Builder<V> putAll(Double2ObjMap<? extends V> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable bimap.
         *
         * @return the bimap
         * @throws IllegalStateException if this builder already built
         */
        public Double2ObjBiMap<V> build() {
            Double2ObjBiMap<V> built = ImmutableDouble2ObjBiMap.wrap(target());
            target = null;
            return built;
        }

        private Double2ObjHashBiMap<V> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
