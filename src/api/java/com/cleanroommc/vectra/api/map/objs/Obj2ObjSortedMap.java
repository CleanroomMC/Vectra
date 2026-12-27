/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.objs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2ObjSortedMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjTreeMap;

import java.util.Comparator;
import java.util.NavigableMap;

/**
 * A {@link Obj2ObjOrderedMap} whose encounter order is the ascending order of its keys, like
 * {@link java.util.NavigableMap}. The order is the natural order of the keys, or the order of {@link #comparator()}.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 2, jdkEquivalent = NavigableMap.class, keyType = Object.class,
        valueType = Object.class)
public interface Obj2ObjSortedMap<K, V> extends Obj2ObjOrderedMap<K, V>, ComparatorOrdered<Comparator<? super K>> {

    /**
     * Returns an empty unmodifiable map.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return an unmodifiable map
     */
    static <K, V> Obj2ObjSortedMap<K, V> of() {
        return ImmutableObj2ObjSortedMap.of();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static <K, V> Obj2ObjSortedMap<K, V> of(K k1, V v1) {
        return Obj2ObjSortedMap.<K, V>builder().put(k1, v1).build();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @param k2 the key of entry 2
     * @param v2 the value of entry 2
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static <K, V> Obj2ObjSortedMap<K, V> of(K k1, V v1, K k2, V v2) {
        return Obj2ObjSortedMap.<K, V>builder().put(k1, v1).put(k2, v2).build();
    }

    /**
     * Returns an unmodifiable map of the given entries.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param k1 the key of entry 1
     * @param v1 the value of entry 1
     * @param k2 the key of entry 2
     * @param v2 the value of entry 2
     * @param k3 the key of entry 3
     * @param v3 the value of entry 3
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static <K, V> Obj2ObjSortedMap<K, V> of(K k1, V v1, K k2, V v2, K k3, V v3) {
        return Obj2ObjSortedMap.<K, V>builder().put(k1, v1).put(k2, v2).put(k3, v3).build();
    }

    /**
     * Returns an unmodifiable map of the given entries.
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
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static <K, V> Obj2ObjSortedMap<K, V> of(K k1, V v1, K k2, V v2, K k3, V v3, K k4, V v4) {
        return Obj2ObjSortedMap.<K, V>builder().put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).build();
    }

    /**
     * Returns an unmodifiable map of the given entries.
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
     * @return an unmodifiable map
     * @throws IllegalArgumentException if two keys are equal
     */
    static <K, V> Obj2ObjSortedMap<K, V> of(K k1, V v1, K k2, V v2, K k3, V v3, K k4, V v4, K k5, V v5) {
        return Obj2ObjSortedMap.<K, V>builder().put(k1, v1).put(k2, v2).put(k3, v3).put(k4, v4).put(k5, v5).build();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable map. A sorted source keeps its comparator.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static <K, V> Obj2ObjSortedMap<K, V> copyOf(Obj2ObjMap<K, V> map) {
        return ImmutableObj2ObjSortedMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map in natural key order.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new builder
     */
    static <K, V> Builder<K, V> builder() {
        return new Builder<>(new Obj2ObjTreeMap<>());
    }

    /**
     * Returns a builder for an unmodifiable map ordered by {@code comparator}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param comparator the key order, or {@code null} for natural order
     * @return a new builder
     */
    static <K, V> Builder<K, V> builder(Comparator<? super K> comparator) {
        return new Builder<>(new Obj2ObjTreeMap<>(comparator));
    }

    /**
     * Returns a new, empty {@link Obj2ObjTreeMap} in natural key order.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new map
     */
    static <K, V> Obj2ObjSortedMap<K, V> create() {
        return new Obj2ObjTreeMap<>();
    }

    /**
     * Returns a new, empty {@link Obj2ObjTreeMap} ordered by {@code comparator}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static <K, V> Obj2ObjSortedMap<K, V> create(Comparator<? super K> comparator) {
        return new Obj2ObjTreeMap<>(comparator);
    }

    /**
     * Returns the greatest key less than or equal to {@code key}, or {@code null} if there is none.
     *
     * @param key the key to search from
     * @return the matching key, or {@code null}
     */
    K floorKey(K key);

    /**
     * Returns the least key greater than or equal to {@code key}, or {@code null} if there is none.
     *
     * @param key the key to search from
     * @return the matching key, or {@code null}
     */
    K ceilingKey(K key);

    /**
     * Returns the greatest key strictly less than {@code key}, or {@code null} if there is none.
     *
     * @param key the key to search from
     * @return the matching key, or {@code null}
     */
    K lowerKey(K key);

    /**
     * Returns the least key strictly greater than {@code key}, or {@code null} if there is none.
     *
     * @param key the key to search from
     * @return the matching key, or {@code null}
     */
    K higherKey(K key);

    /**
     * Returns the comparator that orders the keys, or {@code null} if they use their natural order.
     *
     * @return the comparator, or {@code null}
     */
    @Override
    Comparator<? super K> comparator();

    /**
     * Returns a live view in descending key order. Its navigation methods search in that order too, so its
     * {@code floorKey} is this map's {@code ceilingKey}.
     *
     * @return a reversed view of this map
     */
    @Override
    Obj2ObjSortedMap<K, V> reversed();

    /**
     * Collects entries for an unmodifiable map. Each builder builds once.
     *
     * @param <K> the key type
     * @param <V> the value type
     */
    final class Builder<K, V> {

        private Obj2ObjTreeMap<K, V> target;

        private Builder(Obj2ObjTreeMap<K, V> target) {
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
         * @throws NullPointerException if {@code value} is {@code null}
         */
        public Builder<K, V> put(K key, V value) {
            Obj2ObjTreeMap<K, V> target = target();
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
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Obj2ObjSortedMap<K, V> build() {
            Obj2ObjSortedMap<K, V> built = ImmutableObj2ObjSortedMap.wrap(target());
            target = null;
            return built;
        }

        private Obj2ObjTreeMap<K, V> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
