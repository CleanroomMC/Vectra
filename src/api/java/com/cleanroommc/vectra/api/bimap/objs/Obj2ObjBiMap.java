/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.bimap.objs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.bimap.objs.Obj2ObjHashBiMap;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2ObjBiMap;

import java.util.Map;

/**
 * Use this {@link Obj2ObjMap} for one-to-one mappings that need lookups in both directions.
 * Values must be unique. The live {@link #inverse()} view looks up a key by value without scanning the map.
 *
 * <p>{@code put} and every other write throw {@link IllegalArgumentException} if the new value is already bound to
 * another key, and leave the map unchanged. {@link #forcePut} removes that other key instead.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
@VectraMetadata(kind = VectraKind.BIMAP, genericArity = 2, jdkEquivalent = Map.class, keyType = Object.class,
        valueType = Object.class)
public interface Obj2ObjBiMap<K, V> extends Obj2ObjMap<K, V> {

    /**
     * Returns an empty unmodifiable bimap.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return an unmodifiable bimap
     */
    static <K, V> Obj2ObjBiMap<K, V> of() {
        return ImmutableObj2ObjBiMap.of();
    }

    /**
     * Returns an unmodifiable bimap of the given entries.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @return an unmodifiable bimap
     * @throws IllegalArgumentException if two keys are equal
     */
    static <K, V> Obj2ObjBiMap<K, V> of(K k1, V v1) {
        return Obj2ObjBiMap.<K, V>builder(1).put(k1, v1).build();
    }

    /**
     * Returns an unmodifiable bimap of the given entries.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @param k2 the key of entry 2
     * @param v2 the value of entry 2
     * @return an unmodifiable bimap
     * @throws IllegalArgumentException if two keys are equal
     */
    static <K, V> Obj2ObjBiMap<K, V> of(K k1, V v1, K k2, V v2) {
        return Obj2ObjBiMap.<K, V>builder(2).put(k1, v1).put(k2, v2).build();
    }

    /**
     * Returns an unmodifiable bimap of the given entries.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @param k2 the key of entry 2
     * @param v2 the value of entry 2
     * @param k3 the key of entry 3
     * @param v3 the value of entry 3
     * @return an unmodifiable bimap
     * @throws IllegalArgumentException if two keys are equal
     */
    static <K, V> Obj2ObjBiMap<K, V> of(K k1, V v1, K k2, V v2, K k3, V v3) {
        return Obj2ObjBiMap.<K, V>builder(3).put(k1, v1).put(k2, v2).put(k3, v3).build();
    }

    /**
     * Returns an unmodifiable bimap of the given entries.
     *
     * @param <K> the key type
     * @param <V> the value type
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
    static <K, V> Obj2ObjBiMap<K, V> of(K k1, V v1, K k2, V v2, K k3, V v3, K k4, V v4) {
        return Obj2ObjBiMap.<K, V>builder(4).put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).build();
    }

    /**
     * Returns an unmodifiable bimap of the given entries.
     *
     * @param <K> the key type
     * @param <V> the value type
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
    static <K, V> Obj2ObjBiMap<K, V> of(K k1, V v1, K k2, V v2, K k3, V v3, K k4, V v4, K k5, V v5) {
        return Obj2ObjBiMap.<K, V>builder(5).put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).put(k5, v5).build();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable bimap.
     *
     * <p>A copy of an identity or custom strategy map compares keys as {@code map} does.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param map the entries to copy
     * @return an unmodifiable bimap containing the entries of {@code map}
     * @throws IllegalArgumentException if two keys map to the same value
     */
    static <K, V> Obj2ObjBiMap<K, V> copyOf(Obj2ObjMap<K, V> map) {
        return ImmutableObj2ObjBiMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable bimap.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new builder
     */
    static <K, V> Builder<K, V> builder() {
        return new Builder<>(new Obj2ObjHashBiMap<>());
    }

    /**
     * Returns a builder for an unmodifiable bimap, sized for {@code expectedSize} entries.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K, V> Builder<K, V> builder(int expectedSize) {
        return new Builder<>(new Obj2ObjHashBiMap<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link Obj2ObjHashBiMap}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new map
     */
    static <K, V> Obj2ObjBiMap<K, V> create() {
        return new Obj2ObjHashBiMap<>();
    }

    /**
     * Returns a new, empty {@link Obj2ObjHashBiMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K, V> Obj2ObjBiMap<K, V> create(int expectedSize) {
        return new Obj2ObjHashBiMap<>(expectedSize);
    }

    /**
     * Returns the inverse view, which maps each value to its key. Writes through either view reach both, and
     * {@code inverse().inverse()} returns this map.
     *
     * @return the inverse view
     */
    Obj2ObjBiMap<V, K> inverse();

    /**
     * Maps {@code key} to {@code value}, first removing any other key that maps to {@code value}.
     *
     * @param key the key
     * @param value the value
     * @return the previous value of {@code key}, or {@code null} if there was none
     */
    V forcePut(K key, V value);

    /**
     * Collects entries for an unmodifiable bimap. Each builder builds once.
     *
     * @param <K> the key type
     * @param <V> the value type
     */
    final class Builder<K, V> {

        private Obj2ObjHashBiMap<K, V> target;

        private Builder(Obj2ObjHashBiMap<K, V> target) {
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
         * @throws NullPointerException if {@code value} is {@code null}
         */
        public Builder<K, V> put(K key, V value) {
            Obj2ObjHashBiMap<K, V> target = target();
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
        public Builder<K, V> putAll(Obj2ObjMap<? extends K, ? extends V> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable bimap.
         *
         * @return the bimap
         * @throws IllegalStateException if this builder already built
         */
        public Obj2ObjBiMap<K, V> build() {
            Obj2ObjBiMap<K, V> built = ImmutableObj2ObjBiMap.wrap(target());
            target = null;
            return built;
        }

        private Obj2ObjHashBiMap<K, V> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
