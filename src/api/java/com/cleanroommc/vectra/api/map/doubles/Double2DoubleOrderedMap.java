/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.doubles;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDouble2DoubleOrderedMap;
import com.cleanroommc.vectra.map.doubles.Double2DoubleLinkedMap;
import com.cleanroommc.vectra.map.doubles.Double2DoubleTreeMap;

import java.util.SequencedMap;

/**
 * A {@link Double2DoubleMap} with a defined encounter order, like {@link java.util.SequencedMap}. Cursors, streams and
 * {@code forEach} run in that order.
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 0, jdkEquivalent = SequencedMap.class, keyType = double.class,
        valueType = double.class)
public interface Double2DoubleOrderedMap extends Double2DoubleMap, Reversible<Double2DoubleOrderedMap> {

    /**
     * Returns an unmodifiable map of alternating keys and values.
     *
     * @param keysAndValues {@code k1, v1, k2, v2, ...}
     * @return an unmodifiable map containing the given entries
     * @throws IllegalArgumentException if the argument count is odd or two keys are equal
     */
    static Double2DoubleOrderedMap of(double... keysAndValues) {
        if ((keysAndValues.length & 1) != 0) {
            throw new IllegalArgumentException("Odd number of keys and values: " + keysAndValues.length);
        }
        Builder builder = builder(keysAndValues.length >> 1);
        for (int i = 0; i < keysAndValues.length; i += 2) {
            builder.put(keysAndValues[i], keysAndValues[i + 1]);
        }
        return builder.build();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable map.
     *
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static Double2DoubleOrderedMap copyOf(Double2DoubleMap map) {
        return ImmutableDouble2DoubleOrderedMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new Double2DoubleLinkedMap());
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
        return new Builder(new Double2DoubleLinkedMap(expectedSize));
    }

    /**
     * Returns a new, empty {@link Double2DoubleLinkedMap}.
     *
     * @return a new map
     */
    static Double2DoubleOrderedMap create() {
        return new Double2DoubleLinkedMap();
    }

    /**
     * Returns a new, empty {@link Double2DoubleLinkedMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Double2DoubleOrderedMap create(int expectedSize) {
        return new Double2DoubleLinkedMap(expectedSize);
    }

    /**
     * Returns a new, empty {@link Double2DoubleTreeMap} in natural key order.
     *
     * @return a new map
     */
    static Double2DoubleSortedMap tree() {
        return new Double2DoubleTreeMap();
    }

    /**
     * Returns a new, empty {@link Double2DoubleTreeMap} ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static Double2DoubleSortedMap tree(DoubleComparator comparator) {
        return new Double2DoubleTreeMap(comparator);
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
     */
    final class Builder {

        private Double2DoubleLinkedMap target;

        private Builder(Double2DoubleLinkedMap target) {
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
        public Builder put(double key, double value) {
            Double2DoubleLinkedMap target = target();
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
        public Builder putAll(Double2DoubleMap entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Double2DoubleOrderedMap build() {
            Double2DoubleOrderedMap built = ImmutableDouble2DoubleOrderedMap.wrap(target());
            target = null;
            return built;
        }

        private Double2DoubleLinkedMap target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
