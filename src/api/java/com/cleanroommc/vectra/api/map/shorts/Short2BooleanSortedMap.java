/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.shorts;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.ShortComparator;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.immutable.shorts.ImmutableShort2BooleanSortedMap;
import com.cleanroommc.vectra.map.shorts.Short2BooleanTreeMap;

import java.util.NavigableMap;

/**
 * A {@link Short2BooleanOrderedMap} whose encounter order is the ascending order of its keys, like
 * {@link java.util.NavigableMap}. The order is the natural order of the keys, or the order of {@link #comparator()}.
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 0, jdkEquivalent = NavigableMap.class, keyType = short.class,
        valueType = boolean.class)
public interface Short2BooleanSortedMap extends Short2BooleanOrderedMap, ComparatorOrdered<ShortComparator> {

    /**
     * Returns an empty unmodifiable map.
     *
     * @return an unmodifiable map
     */
    static Short2BooleanSortedMap of() {
        return ImmutableShort2BooleanSortedMap.of();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static Short2BooleanSortedMap of(short k1, boolean v1) {
        return builder().put(k1, v1).build();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @param k2 the key of entry 2
     * @param v2 the value of entry 2
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static Short2BooleanSortedMap of(short k1, boolean v1, short k2, boolean v2) {
        return builder().put(k1, v1).put(k2, v2).build();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @param k2 the key of entry 2
     * @param v2 the value of entry 2
     * @param k3 the key of entry 3
     * @param v3 the value of entry 3
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static Short2BooleanSortedMap of(short k1, boolean v1, short k2, boolean v2, short k3, boolean v3) {
        return builder().put(k1, v1).put(k2, v2).put(k3, v3).build();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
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
    static Short2BooleanSortedMap of(short k1, boolean v1, short k2, boolean v2, short k3, boolean v3, short k4,
            boolean v4) {
        return builder().put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).build();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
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
    static Short2BooleanSortedMap of(short k1, boolean v1, short k2, boolean v2, short k3, boolean v3, short k4,
            boolean v4, short k5, boolean v5) {
        return builder().put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).put(k5, v5).build();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable map. A sorted source keeps its comparator.
     *
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static Short2BooleanSortedMap copyOf(Short2BooleanMap map) {
        return ImmutableShort2BooleanSortedMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map in natural key order.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new Short2BooleanTreeMap());
    }

    /**
     * Returns a builder for an unmodifiable map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for natural order
     * @return a new builder
     */
    static Builder builder(ShortComparator comparator) {
        return new Builder(new Short2BooleanTreeMap(comparator));
    }

    /**
     * Returns a new, empty {@link Short2BooleanTreeMap} in natural key order.
     *
     * @return a new map
     */
    static Short2BooleanSortedMap create() {
        return new Short2BooleanTreeMap();
    }

    /**
     * Returns a new, empty {@link Short2BooleanTreeMap} ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static Short2BooleanSortedMap create(ShortComparator comparator) {
        return new Short2BooleanTreeMap(comparator);
    }

    /**
     * Returns the greatest key less than or equal to {@code key}, or {@code fallback} if there is none.
     *
     * @param key the key to search from
     * @param fallback the value to return if no key matches
     * @return the matching key, or {@code fallback}
     */
    short floorKey(short key, short fallback);

    /**
     * Returns the least key greater than or equal to {@code key}, or {@code fallback} if there is none.
     *
     * @param key the key to search from
     * @param fallback the value to return if no key matches
     * @return the matching key, or {@code fallback}
     */
    short ceilingKey(short key, short fallback);

    /**
     * Returns the greatest key strictly less than {@code key}, or {@code fallback} if there is none.
     *
     * @param key the key to search from
     * @param fallback the value to return if no key matches
     * @return the matching key, or {@code fallback}
     */
    short lowerKey(short key, short fallback);

    /**
     * Returns the least key strictly greater than {@code key}, or {@code fallback} if there is none.
     *
     * @param key the key to search from
     * @param fallback the value to return if no key matches
     * @return the matching key, or {@code fallback}
     */
    short higherKey(short key, short fallback);

    /**
     * Returns the comparator that orders the keys, or {@code null} if they use their natural order.
     *
     * @return the comparator, or {@code null}
     */
    @Override
    ShortComparator comparator();

    /**
     * Returns a live view in descending key order. Its navigation methods search in that order too, so its
     * {@code floorKey} is this map's {@code ceilingKey}.
     *
     * @return a reversed view of this map
     */
    @Override
    Short2BooleanSortedMap reversed();

    /**
     * Collects entries for an unmodifiable map. Each builder builds once.
     */
    final class Builder {

        private Short2BooleanTreeMap target;

        private Builder(Short2BooleanTreeMap target) {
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
         */
        public Builder put(short key, boolean value) {
            Short2BooleanTreeMap target = target();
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
        public Builder putAll(Short2BooleanMap entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Short2BooleanSortedMap build() {
            Short2BooleanSortedMap built = ImmutableShort2BooleanSortedMap.wrap(target());
            target = null;
            return built;
        }

        private Short2BooleanTreeMap target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
