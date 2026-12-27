/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.floats;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.FloatComparator;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloat2ObjSortedMap;
import com.cleanroommc.vectra.map.floats.Float2ObjTreeMap;

import java.util.NavigableMap;

/**
 * A {@link Float2ObjOrderedMap} whose encounter order is the ascending order of its keys, like
 * {@link java.util.NavigableMap}. The order is the natural order of the keys, or the order of {@link #comparator()}.
 *
 * @param <V> the value type
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 1, jdkEquivalent = NavigableMap.class, keyType = float.class,
        valueType = Object.class)
public interface Float2ObjSortedMap<V> extends Float2ObjOrderedMap<V>, ComparatorOrdered<FloatComparator> {

    /**
     * Returns an empty unmodifiable map.
     *
     * @param <V> the value type
     * @return an unmodifiable map
     */
    static <V> Float2ObjSortedMap<V> of() {
        return ImmutableFloat2ObjSortedMap.of();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param <V> the value type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static <V> Float2ObjSortedMap<V> of(float k1, V v1) {
        return Float2ObjSortedMap.<V>builder().put(k1, v1).build();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param <V> the value type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @param k2 the key of entry 2
     * @param v2 the value of entry 2
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static <V> Float2ObjSortedMap<V> of(float k1, V v1, float k2, V v2) {
        return Float2ObjSortedMap.<V>builder().put(k1, v1).put(k2, v2).build();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param <V> the value type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @param k2 the key of entry 2
     * @param v2 the value of entry 2
     * @param k3 the key of entry 3
     * @param v3 the value of entry 3
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static <V> Float2ObjSortedMap<V> of(float k1, V v1, float k2, V v2, float k3, V v3) {
        return Float2ObjSortedMap.<V>builder().put(k1, v1).put(k2, v2).put(k3, v3).build();
    }

    /**
     * Returns an unmodifiable map of the given entries.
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
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static <V> Float2ObjSortedMap<V> of(float k1, V v1, float k2, V v2, float k3, V v3, float k4, V v4) {
        return Float2ObjSortedMap.<V>builder().put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).build();
    }

    /**
     * Returns an unmodifiable map of the given entries.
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
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static <V> Float2ObjSortedMap<V> of(float k1, V v1, float k2, V v2, float k3, V v3, float k4, V v4, float k5,
            V v5) {
        return Float2ObjSortedMap.<V>builder().put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).put(k5, v5).build();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable map. A sorted source keeps its comparator.
     *
     * @param <V> the value type
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static <V> Float2ObjSortedMap<V> copyOf(Float2ObjMap<V> map) {
        return ImmutableFloat2ObjSortedMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map in natural key order.
     *
     * @param <V> the value type
     * @return a new builder
     */
    static <V> Builder<V> builder() {
        return new Builder<>(new Float2ObjTreeMap<>());
    }

    /**
     * Returns a builder for an unmodifiable map ordered by {@code comparator}.
     *
     * @param <V> the value type
     * @param comparator the key order, or {@code null} for natural order
     * @return a new builder
     */
    static <V> Builder<V> builder(FloatComparator comparator) {
        return new Builder<>(new Float2ObjTreeMap<>(comparator));
    }

    /**
     * Returns a new, empty {@link Float2ObjTreeMap} in natural key order.
     *
     * @param <V> the value type
     * @return a new map
     */
    static <V> Float2ObjSortedMap<V> create() {
        return new Float2ObjTreeMap<>();
    }

    /**
     * Returns a new, empty {@link Float2ObjTreeMap} ordered by {@code comparator}.
     *
     * @param <V> the value type
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static <V> Float2ObjSortedMap<V> create(FloatComparator comparator) {
        return new Float2ObjTreeMap<>(comparator);
    }

    /**
     * Returns the greatest key less than or equal to {@code key}, or {@code fallback} if there is none.
     *
     * @param key the key to search from
     * @param fallback the value to return if no key matches
     * @return the matching key, or {@code fallback}
     */
    float floorKey(float key, float fallback);

    /**
     * Returns the least key greater than or equal to {@code key}, or {@code fallback} if there is none.
     *
     * @param key the key to search from
     * @param fallback the value to return if no key matches
     * @return the matching key, or {@code fallback}
     */
    float ceilingKey(float key, float fallback);

    /**
     * Returns the greatest key strictly less than {@code key}, or {@code fallback} if there is none.
     *
     * @param key the key to search from
     * @param fallback the value to return if no key matches
     * @return the matching key, or {@code fallback}
     */
    float lowerKey(float key, float fallback);

    /**
     * Returns the least key strictly greater than {@code key}, or {@code fallback} if there is none.
     *
     * @param key the key to search from
     * @param fallback the value to return if no key matches
     * @return the matching key, or {@code fallback}
     */
    float higherKey(float key, float fallback);

    /**
     * Returns the comparator that orders the keys, or {@code null} if they use their natural order.
     *
     * @return the comparator, or {@code null}
     */
    @Override
    FloatComparator comparator();

    /**
     * Returns a live view in descending key order. Its navigation methods search in that order too, so its
     * {@code floorKey} is this map's {@code ceilingKey}.
     *
     * @return a reversed view of this map
     */
    @Override
    Float2ObjSortedMap<V> reversed();

    /**
     * Collects entries for an unmodifiable map. Each builder builds once.
     *
     * @param <V> the value type
     */
    final class Builder<V> {

        private Float2ObjTreeMap<V> target;

        private Builder(Float2ObjTreeMap<V> target) {
            this.target = target;
        }

        /**
         * Puts one entry.
         *
         * @param key the key
         * @param value the value
         * @return this builder
         * @throws IllegalArgumentException if {@code key} was already put
         * @throws IllegalStateException if this builder already built
         * @throws NullPointerException if {@code value} is {@code null}
         */
        public Builder<V> put(float key, V value) {
            Float2ObjTreeMap<V> target = target();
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
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Float2ObjSortedMap<V> build() {
            Float2ObjSortedMap<V> built = ImmutableFloat2ObjSortedMap.wrap(target());
            target = null;
            return built;
        }

        private Float2ObjTreeMap<V> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
