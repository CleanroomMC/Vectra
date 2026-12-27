/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.ints;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.ints.ImmutableInt2ByteOrderedMap;
import com.cleanroommc.vectra.map.ints.Int2ByteLinkedMap;
import com.cleanroommc.vectra.map.ints.Int2ByteTreeMap;

import java.util.SequencedMap;

/**
 * A {@link Int2ByteMap} with a defined encounter order, like {@link java.util.SequencedMap}. Cursors, streams and
 * {@code forEach} run in that order.
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 0, jdkEquivalent = SequencedMap.class, keyType = int.class,
        valueType = byte.class)
public interface Int2ByteOrderedMap extends Int2ByteMap, Reversible<Int2ByteOrderedMap> {

    /**
     * Returns an empty unmodifiable map.
     *
     * @return an unmodifiable map
     */
    static Int2ByteOrderedMap of() {
        return ImmutableInt2ByteOrderedMap.of();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static Int2ByteOrderedMap of(int k1, byte v1) {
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
    static Int2ByteOrderedMap of(int k1, byte v1, int k2, byte v2) {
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
    static Int2ByteOrderedMap of(int k1, byte v1, int k2, byte v2, int k3, byte v3) {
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
    static Int2ByteOrderedMap of(int k1, byte v1, int k2, byte v2, int k3, byte v3, int k4, byte v4) {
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
    static Int2ByteOrderedMap of(int k1, byte v1, int k2, byte v2, int k3, byte v3, int k4, byte v4, int k5, byte v5) {
        return builder(5).put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).put(k5, v5).build();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable map.
     *
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static Int2ByteOrderedMap copyOf(Int2ByteMap map) {
        return ImmutableInt2ByteOrderedMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new Int2ByteLinkedMap());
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
        return new Builder(new Int2ByteLinkedMap(expectedSize));
    }

    /**
     * Returns a new, empty {@link Int2ByteLinkedMap}.
     *
     * @return a new map
     */
    static Int2ByteOrderedMap create() {
        return new Int2ByteLinkedMap();
    }

    /**
     * Returns a new, empty {@link Int2ByteLinkedMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Int2ByteOrderedMap create(int expectedSize) {
        return new Int2ByteLinkedMap(expectedSize);
    }

    /**
     * Returns a new, empty {@link Int2ByteTreeMap} in natural key order.
     *
     * @return a new map
     */
    static Int2ByteSortedMap tree() {
        return new Int2ByteTreeMap();
    }

    /**
     * Returns a new, empty {@link Int2ByteTreeMap} ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static Int2ByteSortedMap tree(IntComparator comparator) {
        return new Int2ByteTreeMap(comparator);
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

        private Int2ByteLinkedMap target;

        private Builder(Int2ByteLinkedMap target) {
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
        public Builder put(int key, byte value) {
            Int2ByteLinkedMap target = target();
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
        public Builder putAll(Int2ByteMap entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Int2ByteOrderedMap build() {
            Int2ByteOrderedMap built = ImmutableInt2ByteOrderedMap.wrap(target());
            target = null;
            return built;
        }

        private Int2ByteLinkedMap target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
