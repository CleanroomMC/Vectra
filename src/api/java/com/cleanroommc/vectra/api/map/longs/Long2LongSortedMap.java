/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.longs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.LongComparator;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.immutable.longs.ImmutableLong2LongSortedMap;
import com.cleanroommc.vectra.map.longs.Long2LongTreeMap;

import java.util.NavigableMap;

/**
 * A {@link Long2LongOrderedMap} whose encounter order is the ascending order of its keys, like
 * {@link java.util.NavigableMap}. The order is the natural order of the keys, or the order of {@link #comparator()}.
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 0, jdkEquivalent = NavigableMap.class, keyType = long.class,
        valueType = long.class)
public interface Long2LongSortedMap extends Long2LongOrderedMap, ComparatorOrdered<LongComparator> {

    /**
     * Returns an unmodifiable map of alternating keys and values.
     *
     * @param keysAndValues {@code k1, v1, k2, v2, ...}
     * @return an unmodifiable map containing the given entries
     * @throws IllegalArgumentException if the argument count is odd or two keys are equal
     */
    static Long2LongSortedMap of(long... keysAndValues) {
        if ((keysAndValues.length & 1) != 0) {
            throw new IllegalArgumentException("Odd number of keys and values: " + keysAndValues.length);
        }
        Builder builder = builder();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            builder.put(keysAndValues[i], keysAndValues[i + 1]);
        }
        return builder.build();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable map. A sorted source keeps its comparator.
     *
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static Long2LongSortedMap copyOf(Long2LongMap map) {
        return ImmutableLong2LongSortedMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map in natural key order.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new Long2LongTreeMap());
    }

    /**
     * Returns a builder for an unmodifiable map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for natural order
     * @return a new builder
     */
    static Builder builder(LongComparator comparator) {
        return new Builder(new Long2LongTreeMap(comparator));
    }

    /**
     * Returns a new, empty {@link Long2LongTreeMap} in natural key order.
     *
     * @return a new map
     */
    static Long2LongSortedMap create() {
        return new Long2LongTreeMap();
    }

    /**
     * Returns a new, empty {@link Long2LongTreeMap} ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static Long2LongSortedMap create(LongComparator comparator) {
        return new Long2LongTreeMap(comparator);
    }

    /**
     * Returns the greatest key less than or equal to {@code key}, or {@code fallback} if there is none.
     *
     * @param key the key to search from
     * @param fallback the value to return if no key matches
     * @return the matching key, or {@code fallback}
     */
    long floorKey(long key, long fallback);

    /**
     * Returns the least key greater than or equal to {@code key}, or {@code fallback} if there is none.
     *
     * @param key the key to search from
     * @param fallback the value to return if no key matches
     * @return the matching key, or {@code fallback}
     */
    long ceilingKey(long key, long fallback);

    /**
     * Returns the greatest key strictly less than {@code key}, or {@code fallback} if there is none.
     *
     * @param key the key to search from
     * @param fallback the value to return if no key matches
     * @return the matching key, or {@code fallback}
     */
    long lowerKey(long key, long fallback);

    /**
     * Returns the least key strictly greater than {@code key}, or {@code fallback} if there is none.
     *
     * @param key the key to search from
     * @param fallback the value to return if no key matches
     * @return the matching key, or {@code fallback}
     */
    long higherKey(long key, long fallback);

    /**
     * Returns the comparator that orders the keys, or {@code null} if they use their natural order.
     *
     * @return the comparator, or {@code null}
     */
    @Override
    LongComparator comparator();

    /**
     * Returns a live view in descending key order. Its navigation methods search in that order too, so its
     * {@code floorKey} is this map's {@code ceilingKey}.
     *
     * @return a reversed view of this map
     */
    @Override
    Long2LongSortedMap reversed();

    /**
     * Collects entries for an unmodifiable map. Each builder builds once.
     */
    final class Builder {

        private Long2LongTreeMap target;

        private Builder(Long2LongTreeMap target) {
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
            Long2LongTreeMap target = target();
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
        public Long2LongSortedMap build() {
            Long2LongSortedMap built = ImmutableLong2LongSortedMap.wrap(target());
            target = null;
            return built;
        }

        private Long2LongTreeMap target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
