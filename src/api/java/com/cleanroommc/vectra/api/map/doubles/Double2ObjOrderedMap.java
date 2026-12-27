/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.doubles;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDouble2ObjOrderedMap;
import com.cleanroommc.vectra.map.doubles.Double2ObjLinkedMap;
import com.cleanroommc.vectra.map.doubles.Double2ObjTreeMap;

import java.util.SequencedMap;

/**
 * A {@link Double2ObjMap} with a defined encounter order, like {@link java.util.SequencedMap}. Cursors, streams and
 * {@code forEach} run in that order.
 *
 * @param <V> the value type
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 1, jdkEquivalent = SequencedMap.class, keyType = double.class,
        valueType = Object.class)
public interface Double2ObjOrderedMap<V> extends Double2ObjMap<V>, Reversible<Double2ObjOrderedMap<V>> {

    /**
     * Returns an empty unmodifiable map.
     *
     * @param <V> the value type
     * @return an unmodifiable map
     */
    static <V> Double2ObjOrderedMap<V> of() {
        return ImmutableDouble2ObjOrderedMap.of();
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
    static <V> Double2ObjOrderedMap<V> of(double k1, V v1) {
        return Double2ObjOrderedMap.<V>builder(1).put(k1, v1).build();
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
    static <V> Double2ObjOrderedMap<V> of(double k1, V v1, double k2, V v2) {
        return Double2ObjOrderedMap.<V>builder(2).put(k1, v1).put(k2, v2).build();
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
    static <V> Double2ObjOrderedMap<V> of(double k1, V v1, double k2, V v2, double k3, V v3) {
        return Double2ObjOrderedMap.<V>builder(3).put(k1, v1).put(k2, v2).put(k3, v3).build();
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
    static <V> Double2ObjOrderedMap<V> of(double k1, V v1, double k2, V v2, double k3, V v3, double k4, V v4) {
        return Double2ObjOrderedMap.<V>builder(4).put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).build();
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
    static <V> Double2ObjOrderedMap<V> of(double k1, V v1, double k2, V v2, double k3, V v3, double k4, V v4, double k5,
            V v5) {
        return Double2ObjOrderedMap.<V>builder(5).put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).put(k5, v5).build();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable map.
     *
     * @param <V> the value type
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static <V> Double2ObjOrderedMap<V> copyOf(Double2ObjMap<V> map) {
        return ImmutableDouble2ObjOrderedMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @param <V> the value type
     * @return a new builder
     */
    static <V> Builder<V> builder() {
        return new Builder<>(new Double2ObjLinkedMap<>());
    }

    /**
     * Returns a builder for an unmodifiable map, sized for {@code expectedSize} entries.
     *
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <V> Builder<V> builder(int expectedSize) {
        return new Builder<>(new Double2ObjLinkedMap<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link Double2ObjLinkedMap}.
     *
     * @param <V> the value type
     * @return a new map
     */
    static <V> Double2ObjOrderedMap<V> create() {
        return new Double2ObjLinkedMap<>();
    }

    /**
     * Returns a new, empty {@link Double2ObjLinkedMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <V> Double2ObjOrderedMap<V> create(int expectedSize) {
        return new Double2ObjLinkedMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Double2ObjTreeMap} in natural key order.
     *
     * @param <V> the value type
     * @return a new map
     */
    static <V> Double2ObjSortedMap<V> tree() {
        return new Double2ObjTreeMap<>();
    }

    /**
     * Returns a new, empty {@link Double2ObjTreeMap} ordered by {@code comparator}.
     *
     * @param <V> the value type
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static <V> Double2ObjSortedMap<V> tree(DoubleComparator comparator) {
        return new Double2ObjTreeMap<>(comparator);
    }

    /**
     * Returns the first key in encounter order.
     *
     * @return the first key
     * @throws java.util.NoSuchElementException if this map is empty
     */
    double firstKey();

    /**
     * Returns the last key in encounter order.
     *
     * @return the last key
     * @throws java.util.NoSuchElementException if this map is empty
     */
    double lastKey();

    /**
     * Collects entries for an unmodifiable map. Each builder builds once.
     *
     * @param <V> the value type
     */
    final class Builder<V> {

        private Double2ObjLinkedMap<V> target;

        private Builder(Double2ObjLinkedMap<V> target) {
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
        public Builder<V> put(double key, V value) {
            Double2ObjLinkedMap<V> target = target();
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
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Double2ObjOrderedMap<V> build() {
            Double2ObjOrderedMap<V> built = ImmutableDouble2ObjOrderedMap.wrap(target());
            target = null;
            return built;
        }

        private Double2ObjLinkedMap<V> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
