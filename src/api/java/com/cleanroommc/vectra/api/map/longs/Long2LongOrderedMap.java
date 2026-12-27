/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.longs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.LongComparator;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.longs.ImmutableLong2LongOrderedMap;
import com.cleanroommc.vectra.map.longs.Long2LongLinkedMap;
import com.cleanroommc.vectra.map.longs.Long2LongTreeMap;

import java.util.SequencedMap;

/**
 * A {@link Long2LongMap} with a defined encounter order, like {@link java.util.SequencedMap}. Cursors, streams and
 * {@code forEach} run in that order.
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 0, jdkEquivalent = SequencedMap.class,
        keyType = long.class, valueType = long.class)
public interface Long2LongOrderedMap extends Long2LongMap, Reversible<Long2LongOrderedMap> {

    /**
     * Returns an unmodifiable map of alternating keys and values.
     *
     * @param keysAndValues {@code k1, v1, k2, v2, ...}
     * @return an unmodifiable map containing the given entries
     * @throws IllegalArgumentException if the argument count is odd or two keys are equal
     */
    static Long2LongOrderedMap of(long... keysAndValues) {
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
    static Long2LongOrderedMap copyOf(Long2LongMap map) {
        return ImmutableLong2LongOrderedMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new Long2LongLinkedMap());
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
        return new Builder(new Long2LongLinkedMap(expectedSize));
    }

    /**
     * Returns a new, empty {@link Long2LongLinkedMap}.
     *
     * @return a new map
     */
    static Long2LongOrderedMap create() {
        return new Long2LongLinkedMap();
    }

    /**
     * Returns a new, empty {@link Long2LongLinkedMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Long2LongOrderedMap create(int expectedSize) {
        return new Long2LongLinkedMap(expectedSize);
    }

    /**
     * Returns a new, empty {@link Long2LongTreeMap} in natural key order.
     *
     * @return a new map
     */
    static Long2LongSortedMap tree() {
        return new Long2LongTreeMap();
    }

    /**
     * Returns a new, empty {@link Long2LongTreeMap} ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static Long2LongSortedMap tree(LongComparator comparator) {
        return new Long2LongTreeMap(comparator);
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

        private Long2LongLinkedMap target;

        private Builder(Long2LongLinkedMap target) {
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
        public Builder put(long key, long value) {
            Long2LongLinkedMap target = target();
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
        public Builder putAll(Long2LongMap entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Long2LongOrderedMap build() {
            Long2LongOrderedMap built = ImmutableLong2LongOrderedMap.wrap(target());
            target = null;
            return built;
        }

        private Long2LongLinkedMap target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
