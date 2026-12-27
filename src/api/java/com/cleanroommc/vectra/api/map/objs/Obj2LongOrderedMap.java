/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.objs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2LongOrderedMap;
import com.cleanroommc.vectra.map.objs.Obj2LongLinkedMap;
import com.cleanroommc.vectra.map.objs.Obj2LongTreeMap;

import java.util.Comparator;
import java.util.SequencedMap;

/**
 * A {@link Obj2LongMap} with a defined encounter order, like {@link java.util.SequencedMap}. Cursors, streams and
 * {@code forEach} run in that order.
 *
 * @param <K> the key type
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 1, jdkEquivalent = SequencedMap.class, keyType = Object.class,
        valueType = long.class)
public interface Obj2LongOrderedMap<K> extends Obj2LongMap<K>, Reversible<Obj2LongOrderedMap<K>> {

    /**
     * Returns an empty unmodifiable map.
     *
     * @param <K> the key type
     * @return an unmodifiable map
     */
    static <K> Obj2LongOrderedMap<K> of() {
        return ImmutableObj2LongOrderedMap.of();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param <K> the key type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static <K> Obj2LongOrderedMap<K> of(K k1, long v1) {
        return Obj2LongOrderedMap.<K>builder(1).put(k1, v1).build();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param <K> the key type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @param k2 the key of entry 2
     * @param v2 the value of entry 2
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static <K> Obj2LongOrderedMap<K> of(K k1, long v1, K k2, long v2) {
        return Obj2LongOrderedMap.<K>builder(2).put(k1, v1).put(k2, v2).build();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param <K> the key type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @param k2 the key of entry 2
     * @param v2 the value of entry 2
     * @param k3 the key of entry 3
     * @param v3 the value of entry 3
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static <K> Obj2LongOrderedMap<K> of(K k1, long v1, K k2, long v2, K k3, long v3) {
        return Obj2LongOrderedMap.<K>builder(3).put(k1, v1).put(k2, v2).put(k3, v3).build();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param <K> the key type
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
    static <K> Obj2LongOrderedMap<K> of(K k1, long v1, K k2, long v2, K k3, long v3, K k4, long v4) {
        return Obj2LongOrderedMap.<K>builder(4).put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).build();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param <K> the key type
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
    static <K> Obj2LongOrderedMap<K> of(K k1, long v1, K k2, long v2, K k3, long v3, K k4, long v4, K k5, long v5) {
        return Obj2LongOrderedMap.<K>builder(5).put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).put(k5, v5).build();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable map.
     *
     * <p>A copy of an identity or custom strategy map compares keys as {@code map} does.
     *
     * @param <K> the key type
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static <K> Obj2LongOrderedMap<K> copyOf(Obj2LongMap<K> map) {
        return ImmutableObj2LongOrderedMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @param <K> the key type
     * @return a new builder
     */
    static <K> Builder<K> builder() {
        return new Builder<>(new Obj2LongLinkedMap<>());
    }

    /**
     * Returns a builder for an unmodifiable map, sized for {@code expectedSize} entries.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K> Builder<K> builder(int expectedSize) {
        return new Builder<>(new Obj2LongLinkedMap<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link Obj2LongLinkedMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2LongOrderedMap<K> create() {
        return new Obj2LongLinkedMap<>();
    }

    /**
     * Returns a new, empty {@link Obj2LongLinkedMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K> Obj2LongOrderedMap<K> create(int expectedSize) {
        return new Obj2LongLinkedMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Obj2LongTreeMap} in natural key order.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2LongSortedMap<K> tree() {
        return new Obj2LongTreeMap<>();
    }

    /**
     * Returns a new, empty {@link Obj2LongTreeMap} ordered by {@code comparator}.
     *
     * @param <K> the key type
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static <K> Obj2LongSortedMap<K> tree(Comparator<? super K> comparator) {
        return new Obj2LongTreeMap<>(comparator);
    }

    /**
     * Returns the first key in encounter order.
     *
     * @return the first key
     * @throws java.util.NoSuchElementException if this map is empty
     */
    K firstKey();

    /**
     * Returns the last key in encounter order.
     *
     * @return the last key
     * @throws java.util.NoSuchElementException if this map is empty
     */
    K lastKey();

    /**
     * Collects entries for an unmodifiable map. Each builder builds once.
     *
     * @param <K> the key type
     */
    final class Builder<K> {

        private Obj2LongLinkedMap<K> target;

        private Builder(Obj2LongLinkedMap<K> target) {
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
        public Builder<K> put(K key, long value) {
            Obj2LongLinkedMap<K> target = target();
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
        public Builder<K> putAll(Obj2LongMap<? extends K> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Obj2LongOrderedMap<K> build() {
            Obj2LongOrderedMap<K> built = ImmutableObj2LongOrderedMap.wrap(target());
            target = null;
            return built;
        }

        private Obj2LongLinkedMap<K> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
