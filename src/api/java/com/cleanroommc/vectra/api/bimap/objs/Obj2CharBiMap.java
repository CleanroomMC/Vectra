/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.bimap.objs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.bimap.chars.Char2ObjBiMap;
import com.cleanroommc.vectra.api.map.objs.Obj2CharMap;
import com.cleanroommc.vectra.bimap.objs.Obj2CharHashBiMap;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2CharBiMap;

import java.util.Map;

/**
 * Use this {@link Obj2CharMap} for one-to-one mappings that need lookups in both directions.
 * Values must be unique. The live {@link #inverse()} view looks up a key by value without scanning the map.
 *
 * <p>{@code put} and every other write throw {@link IllegalArgumentException} if the new value is already bound to
 * another key, and leave the map unchanged. {@link #forcePut} removes that other key instead.
 *
 * @param <K> the key type
 */
@VectraMetadata(kind = VectraKind.BIMAP, genericArity = 1, jdkEquivalent = Map.class,
        keyType = Object.class, valueType = char.class)
public interface Obj2CharBiMap<K> extends Obj2CharMap<K> {

    /**
     * Returns an empty unmodifiable bimap.
     *
     * @param <K> the key type
     * @return an unmodifiable bimap
     */
    static <K> Obj2CharBiMap<K> of() {
        return ImmutableObj2CharBiMap.of();
    }

    /**
     * Returns an unmodifiable bimap of the given entries.
     *
     * @param <K> the key type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @return an unmodifiable bimap
     * @throws IllegalArgumentException if two keys are equal
     */
    static <K> Obj2CharBiMap<K> of(K k1, char v1) {
        return Obj2CharBiMap.<K>builder(1).put(k1, v1).build();
    }

    /**
     * Returns an unmodifiable bimap of the given entries.
     *
     * @param <K> the key type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @param k2 the key of entry 2
     * @param v2 the value of entry 2
     * @return an unmodifiable bimap
     * @throws IllegalArgumentException if two keys are equal
     */
    static <K> Obj2CharBiMap<K> of(K k1, char v1, K k2, char v2) {
        return Obj2CharBiMap.<K>builder(2).put(k1, v1).put(k2, v2).build();
    }

    /**
     * Returns an unmodifiable bimap of the given entries.
     *
     * @param <K> the key type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @param k2 the key of entry 2
     * @param v2 the value of entry 2
     * @param k3 the key of entry 3
     * @param v3 the value of entry 3
     * @return an unmodifiable bimap
     * @throws IllegalArgumentException if two keys are equal
     */
    static <K> Obj2CharBiMap<K> of(K k1, char v1, K k2, char v2, K k3, char v3) {
        return Obj2CharBiMap.<K>builder(3).put(k1, v1).put(k2, v2).put(k3, v3).build();
    }

    /**
     * Returns an unmodifiable bimap of the given entries.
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
     * @return an unmodifiable bimap
     * @throws IllegalArgumentException if two keys are equal
     */
    static <K> Obj2CharBiMap<K> of(K k1, char v1, K k2, char v2, K k3, char v3, K k4, char v4) {
        return Obj2CharBiMap.<K>builder(4).put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).build();
    }

    /**
     * Returns an unmodifiable bimap of the given entries.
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
     * @return an unmodifiable bimap
     * @throws IllegalArgumentException if two keys are equal
     */
    static <K> Obj2CharBiMap<K> of(K k1, char v1, K k2, char v2, K k3, char v3, K k4, char v4, K k5, char v5) {
        return Obj2CharBiMap.<K>builder(5).put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).put(k5, v5).build();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable bimap.
     *
     * <p>A copy of an identity or custom strategy map compares keys as {@code map} does.
     *
     * @param <K> the key type
     * @param map the entries to copy
     * @return an unmodifiable bimap containing the entries of {@code map}
     * @throws IllegalArgumentException if two keys map to the same value
     */
    static <K> Obj2CharBiMap<K> copyOf(Obj2CharMap<K> map) {
        return ImmutableObj2CharBiMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable bimap.
     *
     * @param <K> the key type
     * @return a new builder
     */
    static <K> Builder<K> builder() {
        return new Builder<>(new Obj2CharHashBiMap<>());
    }

    /**
     * Returns a builder for an unmodifiable bimap, sized for {@code expectedSize} entries.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K> Builder<K> builder(int expectedSize) {
        return new Builder<>(new Obj2CharHashBiMap<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link Obj2CharHashBiMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2CharBiMap<K> create() {
        return new Obj2CharHashBiMap<>();
    }

    /**
     * Returns a new, empty {@link Obj2CharHashBiMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K> Obj2CharBiMap<K> create(int expectedSize) {
        return new Obj2CharHashBiMap<>(expectedSize);
    }

    /**
     * Returns the inverse view, which maps each value to its key. Writes through either view reach both, and
     * {@code inverse().inverse()} returns this map.
     *
     * @return the inverse view
     */
    Char2ObjBiMap<K> inverse();

    /**
     * Maps {@code key} to {@code value}, first removing any other key that maps to {@code value}.
     *
     * @param key the key
     * @param value the value
     * @return the previous value of {@code key}, or {@code 0} if there was none
     */
    char forcePut(K key, char value);

    /**
     * Collects entries for an unmodifiable bimap. Each builder builds once.
     *
     * @param <K> the key type
     */
    final class Builder<K> {

        private Obj2CharHashBiMap<K> target;

        private Builder(Obj2CharHashBiMap<K> target) {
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
        public Builder<K> put(K key, char value) {
            Obj2CharHashBiMap<K> target = target();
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
        public Builder<K> putAll(Obj2CharMap<? extends K> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable bimap.
         *
         * @return the bimap
         * @throws IllegalStateException if this builder already built
         */
        public Obj2CharBiMap<K> build() {
            Obj2CharBiMap<K> built = ImmutableObj2CharBiMap.wrap(target());
            target = null;
            return built;
        }

        private Obj2CharHashBiMap<K> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
