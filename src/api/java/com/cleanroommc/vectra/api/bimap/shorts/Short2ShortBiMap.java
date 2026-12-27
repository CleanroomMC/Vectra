/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.bimap.shorts;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.map.shorts.Short2ShortMap;
import com.cleanroommc.vectra.bimap.shorts.Short2ShortHashBiMap;
import com.cleanroommc.vectra.immutable.shorts.ImmutableShort2ShortBiMap;

import java.util.Map;

/**
 * Use this {@link Short2ShortMap} for one-to-one mappings that need lookups in both directions.
 * Values must be unique. The live {@link #inverse()} view looks up a key by value without scanning the map.
 *
 * <p>{@code put} and every other write throw {@link IllegalArgumentException} if the new value is already bound to
 * another key, and leave the map unchanged. {@link #forcePut} removes that other key instead.
 */
@VectraMetadata(kind = VectraKind.BIMAP, genericArity = 0, jdkEquivalent = Map.class,
        keyType = short.class, valueType = short.class)
public interface Short2ShortBiMap extends Short2ShortMap {

    /**
     * Returns an unmodifiable bimap of alternating keys and values.
     *
     * @param keysAndValues {@code k1, v1, k2, v2, ...}
     * @return an unmodifiable bimap containing the given entries
     * @throws IllegalArgumentException if the argument count is odd or two keys are equal
     */
    static Short2ShortBiMap of(short... keysAndValues) {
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
     * unmodifiable bimap.
     *
     * @param map the entries to copy
     * @return an unmodifiable bimap containing the entries of {@code map}
     * @throws IllegalArgumentException if two keys map to the same value
     */
    static Short2ShortBiMap copyOf(Short2ShortMap map) {
        return ImmutableShort2ShortBiMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable bimap.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new Short2ShortHashBiMap());
    }

    /**
     * Returns a builder for an unmodifiable bimap, sized for {@code expectedSize} entries.
     *
     * @param expectedSize the number of entries to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Builder builder(int expectedSize) {
        return new Builder(new Short2ShortHashBiMap(expectedSize));
    }

    /**
     * Returns a new, empty {@link Short2ShortHashBiMap}.
     *
     * @return a new map
     */
    static Short2ShortBiMap create() {
        return new Short2ShortHashBiMap();
    }

    /**
     * Returns a new, empty {@link Short2ShortHashBiMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Short2ShortBiMap create(int expectedSize) {
        return new Short2ShortHashBiMap(expectedSize);
    }

    /**
     * Returns the inverse view, which maps each value to its key. Writes through either view reach both, and
     * {@code inverse().inverse()} returns this map.
     *
     * @return the inverse view
     */
    Short2ShortBiMap inverse();

    /**
     * Maps {@code key} to {@code value}, first removing any other key that maps to {@code value}.
     *
     * @param key the key
     * @param value the value
     * @return the previous value of {@code key}, or {@code 0} if there was none
     */
    short forcePut(short key, short value);

    /**
     * Collects entries for an unmodifiable bimap. Each builder builds once.
     */
    final class Builder {

        private Short2ShortHashBiMap target;

        private Builder(Short2ShortHashBiMap target) {
            this.target = target;
        }

        /**
         * Puts one entry.
         *
         * @param key the key
         * @param value the value
         * @return this builder
         * @throws IllegalArgumentException if {@code key} was already put
         * @throws IllegalArgumentException if {@code value} is already mapped from another key
         * @throws IllegalStateException if this builder already built
         */
        public Builder put(short key, short value) {
            Short2ShortHashBiMap target = target();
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
        public Builder putAll(Short2ShortMap entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable bimap.
         *
         * @return the bimap
         * @throws IllegalStateException if this builder already built
         */
        public Short2ShortBiMap build() {
            Short2ShortBiMap built = ImmutableShort2ShortBiMap.wrap(target());
            target = null;
            return built;
        }

        private Short2ShortHashBiMap target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
