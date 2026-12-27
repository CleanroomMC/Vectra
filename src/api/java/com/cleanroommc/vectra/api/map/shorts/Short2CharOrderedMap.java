/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.shorts;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.ShortComparator;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.shorts.ImmutableShort2CharOrderedMap;
import com.cleanroommc.vectra.map.shorts.Short2CharLinkedMap;
import com.cleanroommc.vectra.map.shorts.Short2CharTreeMap;

import java.util.SequencedMap;

/**
 * A {@link Short2CharMap} with a defined encounter order, like {@link java.util.SequencedMap}. Cursors, streams and
 * {@code forEach} run in that order.
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 0, jdkEquivalent = SequencedMap.class, keyType = short.class,
        valueType = char.class)
public interface Short2CharOrderedMap extends Short2CharMap, Reversible<Short2CharOrderedMap> {

    /**
     * Returns an empty unmodifiable map.
     *
     * @return an unmodifiable map
     */
    static Short2CharOrderedMap of() {
        return ImmutableShort2CharOrderedMap.of();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static Short2CharOrderedMap of(short k1, char v1) {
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
    static Short2CharOrderedMap of(short k1, char v1, short k2, char v2) {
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
    static Short2CharOrderedMap of(short k1, char v1, short k2, char v2, short k3, char v3) {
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
    static Short2CharOrderedMap of(short k1, char v1, short k2, char v2, short k3, char v3, short k4, char v4) {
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
    static Short2CharOrderedMap of(short k1, char v1, short k2, char v2, short k3, char v3, short k4, char v4, short k5,
            char v5) {
        return builder(5).put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).put(k5, v5).build();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable map.
     *
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static Short2CharOrderedMap copyOf(Short2CharMap map) {
        return ImmutableShort2CharOrderedMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new Short2CharLinkedMap());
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
        return new Builder(new Short2CharLinkedMap(expectedSize));
    }

    /**
     * Returns a new, empty {@link Short2CharLinkedMap}.
     *
     * @return a new map
     */
    static Short2CharOrderedMap create() {
        return new Short2CharLinkedMap();
    }

    /**
     * Returns a new, empty {@link Short2CharLinkedMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Short2CharOrderedMap create(int expectedSize) {
        return new Short2CharLinkedMap(expectedSize);
    }

    /**
     * Returns a new, empty {@link Short2CharTreeMap} in natural key order.
     *
     * @return a new map
     */
    static Short2CharSortedMap tree() {
        return new Short2CharTreeMap();
    }

    /**
     * Returns a new, empty {@link Short2CharTreeMap} ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static Short2CharSortedMap tree(ShortComparator comparator) {
        return new Short2CharTreeMap(comparator);
    }

    /**
     * Returns the first key in encounter order.
     *
     * @return the first key
     * @throws java.util.NoSuchElementException if this map is empty
     */
    short firstKey();

    /**
     * Returns the last key in encounter order.
     *
     * @return the last key
     * @throws java.util.NoSuchElementException if this map is empty
     */
    short lastKey();

    /**
     * Collects entries for an unmodifiable map. Each builder builds once.
     */
    final class Builder {

        private Short2CharLinkedMap target;

        private Builder(Short2CharLinkedMap target) {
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
        public Builder put(short key, char value) {
            Short2CharLinkedMap target = target();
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
        public Builder putAll(Short2CharMap entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Short2CharOrderedMap build() {
            Short2CharOrderedMap built = ImmutableShort2CharOrderedMap.wrap(target());
            target = null;
            return built;
        }

        private Short2CharLinkedMap target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
