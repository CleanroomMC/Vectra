/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.bimap.floats;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.bimap.objs.Obj2FloatBiMap;
import com.cleanroommc.vectra.api.map.floats.Float2ObjMap;
import com.cleanroommc.vectra.bimap.floats.Float2ObjHashBiMap;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloat2ObjBiMap;

import java.util.Map;

/**
 * Use this {@link Float2ObjMap} for one-to-one mappings that need lookups in both directions.
 * Values must be unique. The live {@link #inverse()} view looks up a key by value without scanning the map.
 *
 * <p>{@code put} and every other write throw {@link IllegalArgumentException} if the new value is already bound to
 * another key, and leave the map unchanged. {@link #forcePut} removes that other key instead.
 *
 * @param <V> the value type
 */
@VectraMetadata(kind = VectraKind.BIMAP, genericArity = 1, jdkEquivalent = Map.class, keyType = float.class,
        valueType = Object.class)
public interface Float2ObjBiMap<V> extends Float2ObjMap<V> {

    /**
     * Returns an empty unmodifiable bimap.
     *
     * @param <V> the value type
     * @return an unmodifiable bimap
     */
    static <V> Float2ObjBiMap<V> of() {
        return ImmutableFloat2ObjBiMap.of();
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
    static <V> Float2ObjBiMap<V> of(float k1, V v1) {
        return Float2ObjBiMap.<V>builder(1).put(k1, v1).build();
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
    static <V> Float2ObjBiMap<V> of(float k1, V v1, float k2, V v2) {
        return Float2ObjBiMap.<V>builder(2).put(k1, v1).put(k2, v2).build();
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
    static <V> Float2ObjBiMap<V> of(float k1, V v1, float k2, V v2, float k3, V v3) {
        return Float2ObjBiMap.<V>builder(3).put(k1, v1).put(k2, v2).put(k3, v3).build();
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
    static <V> Float2ObjBiMap<V> of(float k1, V v1, float k2, V v2, float k3, V v3, float k4, V v4) {
        return Float2ObjBiMap.<V>builder(4).put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).build();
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
    static <V> Float2ObjBiMap<V> of(float k1, V v1, float k2, V v2, float k3, V v3, float k4, V v4, float k5, V v5) {
        return Float2ObjBiMap.<V>builder(5).put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).put(k5, v5).build();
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
    static <V> Float2ObjBiMap<V> copyOf(Float2ObjMap<V> map) {
        return ImmutableFloat2ObjBiMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable bimap.
     *
     * @param <V> the value type
     * @return a new builder
     */
    static <V> Builder<V> builder() {
        return new Builder<>(new Float2ObjHashBiMap<>());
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
        return new Builder<>(new Float2ObjHashBiMap<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link Float2ObjHashBiMap}.
     *
     * @param <V> the value type
     * @return a new map
     */
    static <V> Float2ObjBiMap<V> create() {
        return new Float2ObjHashBiMap<>();
    }

    /**
     * Returns a new, empty {@link Float2ObjHashBiMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <V> Float2ObjBiMap<V> create(int expectedSize) {
        return new Float2ObjHashBiMap<>(expectedSize);
    }

    /**
     * Returns the inverse view, which maps each value to its key. Writes through either view reach both, and
     * {@code inverse().inverse()} returns this map.
     *
     * @return the inverse view
     */
    Obj2FloatBiMap<V> inverse();

    /**
     * Maps {@code key} to {@code value}, first removing any other key that maps to {@code value}.
     *
     * @param key the key
     * @param value the value
     * @return the previous value of {@code key}, or {@code null} if there was none
     */
    V forcePut(float key, V value);

    /**
     * Collects entries for an unmodifiable bimap. Each builder builds once.
     *
     * @param <V> the value type
     */
    final class Builder<V> {

        private Float2ObjHashBiMap<V> target;

        private Builder(Float2ObjHashBiMap<V> target) {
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
        public Builder<V> put(float key, V value) {
            Float2ObjHashBiMap<V> target = target();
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
        public Builder<V> putAll(Float2ObjMap<? extends V> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable bimap.
         *
         * @return the bimap
         * @throws IllegalStateException if this builder already built
         */
        public Float2ObjBiMap<V> build() {
            Float2ObjBiMap<V> built = ImmutableFloat2ObjBiMap.wrap(target());
            target = null;
            return built;
        }

        private Float2ObjHashBiMap<V> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
