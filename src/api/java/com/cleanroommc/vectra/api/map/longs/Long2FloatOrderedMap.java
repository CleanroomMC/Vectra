/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.longs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.LongComparator;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.longs.ImmutableLong2FloatOrderedMap;
import com.cleanroommc.vectra.map.longs.Long2FloatLinkedMap;
import com.cleanroommc.vectra.map.longs.Long2FloatTreeMap;

import java.util.SequencedMap;

/**
 * A {@link Long2FloatMap} with a defined encounter order, like {@link java.util.SequencedMap}. Cursors, streams and
 * {@code forEach} run in that order.
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 0, jdkEquivalent = SequencedMap.class,
        keyType = long.class, valueType = float.class)
public interface Long2FloatOrderedMap extends Long2FloatMap, Reversible<Long2FloatOrderedMap> {

    /**
     * Returns an empty unmodifiable map.
     *
     * @return an unmodifiable map
     */
    static Long2FloatOrderedMap of() {
        return ImmutableLong2FloatOrderedMap.of();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static Long2FloatOrderedMap of(long k1, float v1) {
        return builder(1).put(k1, v1).build();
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
    static Long2FloatOrderedMap of(long k1, float v1, long k2, float v2) {
        return builder(2).put(k1, v1).put(k2, v2).build();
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
    static Long2FloatOrderedMap of(long k1, float v1, long k2, float v2, long k3, float v3) {
        return builder(3).put(k1, v1).put(k2, v2).put(k3, v3).build();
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
    static Long2FloatOrderedMap of(long k1, float v1, long k2, float v2, long k3, float v3, long k4, float v4) {
        return builder(4).put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).build();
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
    static Long2FloatOrderedMap of(long k1, float v1, long k2, float v2, long k3, float v3, long k4, float v4, long k5,
            float v5) {
        return builder(5).put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).put(k5, v5).build();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable map.
     *
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static Long2FloatOrderedMap copyOf(Long2FloatMap map) {
        return ImmutableLong2FloatOrderedMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new Long2FloatLinkedMap());
    }

    /**
     * Returns a builder for an unmodifiable map, sized for {@code expectedSize} entries.
     *
     * @param expectedSize the number of entries to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Builder builder(int expectedSize) {
        return new Builder(new Long2FloatLinkedMap(expectedSize));
    }

    /**
     * Returns a new, empty {@link Long2FloatLinkedMap}.
     *
     * @return a new map
     */
    static Long2FloatOrderedMap create() {
        return new Long2FloatLinkedMap();
    }

    /**
     * Returns a new, empty {@link Long2FloatLinkedMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Long2FloatOrderedMap create(int expectedSize) {
        return new Long2FloatLinkedMap(expectedSize);
    }

    /**
     * Returns a new, empty {@link Long2FloatTreeMap} in natural key order.
     *
     * @return a new map
     */
    static Long2FloatSortedMap tree() {
        return new Long2FloatTreeMap();
    }

    /**
     * Returns a new, empty {@link Long2FloatTreeMap} ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static Long2FloatSortedMap tree(LongComparator comparator) {
        return new Long2FloatTreeMap(comparator);
    }

    /**
     * Returns the first key in encounter order.
     *
     * @return the first key
     * @throws java.util.NoSuchElementException if this map is empty
     */
    long firstKey();

    /**
     * Returns the last key in encounter order.
     *
     * @return the last key
     * @throws java.util.NoSuchElementException if this map is empty
     */
    long lastKey();

    /**
     * Collects entries for an unmodifiable map. Each builder builds once.
     */
    final class Builder {

        private Long2FloatLinkedMap target;

        private Builder(Long2FloatLinkedMap target) {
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
        public Builder put(long key, float value) {
            Long2FloatLinkedMap target = target();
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
        public Builder putAll(Long2FloatMap entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Long2FloatOrderedMap build() {
            Long2FloatOrderedMap built = ImmutableLong2FloatOrderedMap.wrap(target());
            target = null;
            return built;
        }

        private Long2FloatLinkedMap target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
