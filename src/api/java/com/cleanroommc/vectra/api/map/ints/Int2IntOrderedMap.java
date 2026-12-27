/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.ints;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.ints.ImmutableInt2IntOrderedMap;
import com.cleanroommc.vectra.map.ints.Int2IntLinkedMap;
import com.cleanroommc.vectra.map.ints.Int2IntTreeMap;

import java.util.SequencedMap;

/**
 * A {@link Int2IntMap} with a defined encounter order, like {@link java.util.SequencedMap}. Cursors, streams and
 * {@code forEach} run in that order.
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 0, jdkEquivalent = SequencedMap.class,
        keyType = int.class, valueType = int.class)
public interface Int2IntOrderedMap extends Int2IntMap, Reversible<Int2IntOrderedMap> {

    /**
     * Returns an unmodifiable map of alternating keys and values.
     *
     * @param keysAndValues {@code k1, v1, k2, v2, ...}
     * @return an unmodifiable map containing the given entries
     * @throws IllegalArgumentException if the argument count is odd or two keys are equal
     */
    static Int2IntOrderedMap of(int... keysAndValues) {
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
    static Int2IntOrderedMap copyOf(Int2IntMap map) {
        return ImmutableInt2IntOrderedMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new Int2IntLinkedMap());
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
        return new Builder(new Int2IntLinkedMap(expectedSize));
    }

    /**
     * Returns a new, empty {@link Int2IntLinkedMap}.
     *
     * @return a new map
     */
    static Int2IntOrderedMap create() {
        return new Int2IntLinkedMap();
    }

    /**
     * Returns a new, empty {@link Int2IntLinkedMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Int2IntOrderedMap create(int expectedSize) {
        return new Int2IntLinkedMap(expectedSize);
    }

    /**
     * Returns a new, empty {@link Int2IntTreeMap} in natural key order.
     *
     * @return a new map
     */
    static Int2IntSortedMap tree() {
        return new Int2IntTreeMap();
    }

    /**
     * Returns a new, empty {@link Int2IntTreeMap} ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static Int2IntSortedMap tree(IntComparator comparator) {
        return new Int2IntTreeMap(comparator);
    }

    /**
     * Returns the first key in encounter order.
     *
     * @return the first key
     * @throws java.util.NoSuchElementException if this map is empty
     */
    int firstKey();

    /**
     * Returns the last key in encounter order.
     *
     * @return the last key
     * @throws java.util.NoSuchElementException if this map is empty
     */
    int lastKey();

    /**
     * Collects entries for an unmodifiable map. Each builder builds once.
     */
    final class Builder {

        private Int2IntLinkedMap target;

        private Builder(Int2IntLinkedMap target) {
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
        public Builder put(int key, int value) {
            Int2IntLinkedMap target = target();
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
        public Builder putAll(Int2IntMap entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Int2IntOrderedMap build() {
            Int2IntOrderedMap built = ImmutableInt2IntOrderedMap.wrap(target());
            target = null;
            return built;
        }

        private Int2IntLinkedMap target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
