/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.floats;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.function.FloatComparator;
import com.cleanroommc.vectra.api.function.FloatFunction;
import com.cleanroommc.vectra.api.function.FloatObjConsumer;
import com.cleanroommc.vectra.api.function.FloatObjFunction;
import com.cleanroommc.vectra.api.function.FloatObjPredicate;
import com.cleanroommc.vectra.concurrent.floats.ConcurrentFloat2ObjHashMap;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloat2ObjMap;
import com.cleanroommc.vectra.map.floats.Float2ObjHashMap;
import com.cleanroommc.vectra.map.floats.Float2ObjLinkedMap;
import com.cleanroommc.vectra.map.floats.Float2ObjTreeMap;

import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

/**
 * Map from {@code float} keys to non-null object values.
 *
 * <p>Use {@link #create()} for exact lookups, {@link #linked()} for insertion order, {@link #tree()} for
 * sorted scans and neighbor searches, or {@link #concurrent()} for atomic updates to individual keys.
 *
 * <p>Lookups that miss return {@code null}. Mapping functions that return {@code null} leave the key absent.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link Map}, so a map and its {@link #asMap()} view hash alike.
 * Equality holds between Vectra maps only. Compare against a JDK map through {@code asMap().equals(other)}.
 *
 * @param <V> the value type
 */
public interface Float2ObjMap<V> extends Vectra {

    /**
     * Returns an unmodifiable empty map, as {@link Map#of()} does.
     *
     * @param <V> the value type
     * @return an empty unmodifiable map
     */
    static <V> Float2ObjMap<V> of() {
        return ImmutableFloat2ObjMap.empty();
    }

    /**
     * Returns an unmodifiable map of the given entries, as {@link Map#of(Object, Object)} and its overloads do.
     * Overloads go up to five entries. Use {@link #builder()} for more.
     *
     * @param <V> the value type
     * @param k1 the first key
     * @param v1 the first value
     * @return an unmodifiable map containing the given entries
     * @throws IllegalArgumentException if two keys are equal
     * @throws NullPointerException if any value is {@code null}
     */
    static <V> Float2ObjMap<V> of(float k1, V v1) {
        return ImmutableFloat2ObjMap.of(new float[] { k1 }, new Object[] { v1 });
    }

    /**
     * Returns an unmodifiable map containing two entries. See {@link #of(float, Object)} for details.
     *
     * @param <V> the value type
     * @param k1 the first key
     * @param v1 the first value
     * @param k2 the second key
     * @param v2 the second value
     * @return a map containing the given entries
     * @throws IllegalArgumentException if any two keys are equal
     * @throws NullPointerException if any value is {@code null}
     */
    static <V> Float2ObjMap<V> of(float k1, V v1, float k2, V v2) {
        return ImmutableFloat2ObjMap.of(new float[] { k1, k2 }, new Object[] { v1, v2 });
    }

    /**
     * Returns an unmodifiable map containing three entries. See {@link #of(float, Object)} for details.
     *
     * @param <V> the value type
     * @param k1 the first key
     * @param v1 the first value
     * @param k2 the second key
     * @param v2 the second value
     * @param k3 the third key
     * @param v3 the third value
     * @return a map containing the given entries
     * @throws IllegalArgumentException if any two keys are equal
     * @throws NullPointerException if any value is {@code null}
     */
    static <V> Float2ObjMap<V> of(float k1, V v1, float k2, V v2, float k3, V v3) {
        return ImmutableFloat2ObjMap.of(new float[] { k1, k2, k3 }, new Object[] { v1, v2, v3 });
    }

    /**
     * Returns an unmodifiable map containing four entries. See {@link #of(float, Object)} for details.
     *
     * @param <V> the value type
     * @param k1 the first key
     * @param v1 the first value
     * @param k2 the second key
     * @param v2 the second value
     * @param k3 the third key
     * @param v3 the third value
     * @param k4 the fourth key
     * @param v4 the fourth value
     * @return a map containing the given entries
     * @throws IllegalArgumentException if any two keys are equal
     * @throws NullPointerException if any value is {@code null}
     */
    static <V> Float2ObjMap<V> of(float k1, V v1, float k2, V v2, float k3, V v3, float k4, V v4) {
        return ImmutableFloat2ObjMap.of(new float[] { k1, k2, k3, k4 }, new Object[] { v1, v2, v3, v4 });
    }

    /**
     * Returns an unmodifiable map containing five entries. See {@link #of(float, Object)} for details.
     *
     * @param <V> the value type
     * @param k1 the first key
     * @param v1 the first value
     * @param k2 the second key
     * @param v2 the second value
     * @param k3 the third key
     * @param v3 the third value
     * @param k4 the fourth key
     * @param v4 the fourth value
     * @param k5 the fifth key
     * @param v5 the fifth value
     * @return a map containing the given entries
     * @throws IllegalArgumentException if any two keys are equal
     * @throws NullPointerException if any value is {@code null}
     */
    static <V> Float2ObjMap<V> of(float k1, V v1, float k2, V v2, float k3, V v3, float k4, V v4, float k5, V v5) {
        return ImmutableFloat2ObjMap.of(new float[] { k1, k2, k3, k4, k5 }, new Object[] { v1, v2, v3, v4, v5 });
    }

    /**
     * Returns an unmodifiable hash map. An existing {@code ImmutableFloat2ObjMap} is reused.
     *
     * <p>Use this for repeated lookups once updates stop. The copy reserves empty slots to shorten probe
     * sequences, especially for missing keys.
     *
     * @param <V> the value type
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static <V> Float2ObjMap<V> copyOf(Float2ObjMap<? extends V> map) {
        return ImmutableFloat2ObjMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @param <V> the value type
     * @return a new builder
     */
    static <V> Builder<V> builder() {
        return new Builder<>(new Float2ObjHashMap<>());
    }

    /**
     * Returns a builder for an unmodifiable map, sized for {@code expectedSize} entries.
     *
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <V> Builder<V> builder(int expectedSize) {
        return new Builder<>(new Float2ObjHashMap<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link ConcurrentFloat2ObjHashMap}.
     *
     * @param <V> the value type
     * @return a new map
     */
    static <V> Float2ObjMap<V> concurrent() {
        return new ConcurrentFloat2ObjHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentFloat2ObjHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <V> Float2ObjMap<V> concurrent(int expectedSize) {
        return new ConcurrentFloat2ObjHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Float2ObjHashMap}.
     *
     * @param <V> the value type
     * @return a new map
     */
    static <V> Float2ObjMap<V> create() {
        return new Float2ObjHashMap<>();
    }

    /**
     * Returns a new, empty {@link Float2ObjHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <V> Float2ObjMap<V> create(int expectedSize) {
        return new Float2ObjHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Float2ObjLinkedMap}.
     *
     * @param <V> the value type
     * @return a new map
     */
    static <V> Float2ObjOrderedMap<V> linked() {
        return new Float2ObjLinkedMap<>();
    }

    /**
     * Returns a new, empty {@link Float2ObjLinkedMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <V> Float2ObjOrderedMap<V> linked(int expectedSize) {
        return new Float2ObjLinkedMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Float2ObjTreeMap} in natural key order.
     *
     * @param <V> the value type
     * @return a new map
     */
    static <V> Float2ObjSortedMap<V> tree() {
        return new Float2ObjTreeMap<>();
    }

    /**
     * Returns a new, empty {@link Float2ObjTreeMap} ordered by {@code comparator}.
     *
     * @param <V> the value type
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static <V> Float2ObjSortedMap<V> tree(FloatComparator comparator) {
        return new Float2ObjTreeMap<>(comparator);
    }

    /**
     * Returns the number of entries in this map.
     *
     * <p>On a concurrent map this is an estimate while other threads are updating it.
     *
     * @return the number of entries in this map
     */
    int size();

    /**
     * Returns {@code true} if this map contains no entries.
     *
     * @return {@code true} if this map contains no entries
     */
    default boolean isEmpty() {
        return size() == 0;
    }

    /**
     * Returns the value for {@code key}, or {@code null} if this map does not contain the key.
     *
     * @param key the key
     * @return the value for {@code key}, or {@code null} if absent
     */
    V get(float key);

    /**
     * Returns the value for {@code key}, or {@code fallback} if this map does not contain the key.
     *
     * @param key the key to look up
     * @param fallback the value to return if {@code key} is absent
     * @return the value for {@code key}, or {@code fallback} if absent
     */
    V getOrDefault(float key, V fallback);

    /**
     * Returns {@code true} if this map contains an entry for {@code key}.
     *
     * @param key the key to look up
     * @return {@code true} if this map contains {@code key}
     */
    boolean containsKey(float key);

    /**
     * Returns {@code true} if this map maps one or more keys to {@code value}.
     *
     * <p>This scans every entry, so it takes O(n) time in the size of the map. Values are compared with
     * {@code equals}, and a {@code null} argument returns {@code false}.
     *
     * @param value the value to look for
     * @return {@code true} if one or more keys map to {@code value}
     */
    boolean containsValue(V value);

    /**
     * Associates {@code value} with {@code key} in this map. If this map already contains the key, the old value is
     * replaced.
     *
     * @param key the key
     * @param value the value
     * @return the previous value, or {@code null} if absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code value} is {@code null}
     */
    V put(float key, V value);

    /**
     * Associates {@code value} with {@code key} if this map does not contain the key.
     *
     * @param key the key
     * @param value the value
     * @return the current value, or {@code null} if {@code value} was inserted
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code value} is {@code null}
     */
    V putIfAbsent(float key, V value);

    /**
     * Copies every entry of {@code map} into this map, replacing existing values.
     *
     * @param map the entries to copy
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    default void putAll(Float2ObjMap<? extends V> map) {
        map.forEach(this::put);
    }

    /**
     * Removes the entry for {@code key} from this map if it is present.
     *
     * @param key the key
     * @return the removed value, or {@code null} if absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    V remove(float key);

    /**
     * Removes every entry from this map.
     *
     * <p>On a concurrent map, entries that other threads put during the call may remain.
     *
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    void clear();

    /**
     * Returns the value of {@code key}, first inserting {@code mapping.apply(key)} if absent and non-null.
     *
     * @param key the key
     * @param mapping computes the value for an absent key
     * @return the current value, or the computed value if {@code key} was absent, or {@code null} if the computed value
     * is {@code null}
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    V computeIfAbsent(float key, FloatFunction<? extends V> mapping);

    /**
     * Replaces the value of {@code key} with {@code remapping.apply(key, value)} if present. A {@code null} result
     * removes the key.
     *
     * @param key the key
     * @param remapping computes the new value
     * @return the new value, or {@code null} if absent or removed
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    V computeIfPresent(float key, FloatObjFunction<? super V, ? extends V> remapping);

    /**
     * Replaces the value of {@code key} with {@code remapping.apply(key, valueOrNull)}. A {@code null} result removes
     * the key.
     *
     * @param key the key
     * @param remapping computes the new value
     * @return the new value, or {@code null} if absent or removed
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    V compute(float key, FloatObjFunction<? super V, ? extends V> remapping);

    /**
     * Inserts {@code value} if {@code key} is absent, otherwise replaces the value with
     * {@code remapping.apply(oldValue, value)}. A {@code null} result removes the key.
     *
     * @param key the key
     * @param value the value
     * @param remapping computes the new value
     * @return the new value, or {@code null} if removed
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code value} is {@code null}
     */
    V merge(float key, V value, BiFunction<? super V, ? super V, ? extends V> remapping);

    /**
     * Performs {@code action} on every entry of this map, until all entries are processed or {@code action} throws.
     * Exceptions thrown by {@code action} reach the caller.
     *
     * <p>The order is unspecified. {@code action} must not modify this map, except on a concurrent map, where the
     * traversal is weakly consistent and may or may not reflect updates made while it runs.
     *
     * @param action the action to perform on each entry
     */
    void forEach(FloatObjConsumer<? super V> action);

    /**
     * Performs {@code action} on entries of this map until {@code action} returns {@code false} or every entry is
     * processed.
     *
     * <p>The order is unspecified. {@code action} must not modify this map, except on a concurrent map, where the
     * traversal is weakly consistent.
     *
     * @param action receives each entry
     * @return {@code true} if every entry was visited
     */
    boolean forEachWhile(FloatObjPredicate<? super V> action);

    /**
     * Removes every entry of this map that matches {@code filter}.
     *
     * @param filter selects the entries to remove
     * @return {@code true} if any entry was removed
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    boolean removeIf(FloatObjPredicate<? super V> filter);

    /**
     * Returns a sequential stream over the keys, backed directly by the table.
     *
     * @return a sequential stream over the keys of this map
     */
    DoubleStream keyStream();

    /**
     * Returns a sequential stream over the values, backed directly by the table.
     *
     * @return a sequential stream over the values of this map
     */
    Stream<V> valueStream();

    /**
     * Returns a new cursor over the entries of this map, positioned before the first entry.
     *
     * <p>The order is unspecified. Modifying this map other than through the cursor while it is in use gives undefined
     * results. On a concurrent map the cursor walks a snapshot taken when it is created, so it never fails because of
     * concurrent updates and may not see them.
     *
     * @return a new cursor over the entries of this map
     */
    Float2ObjCursor<V> cursor();

    /**
     * Returns a live, boxing {@link Map} view. Each call creates a new view.
     *
     * @return a boxing view of this map
     */
    Map<Float, V> asMap();

    @Override
    default VectraKind kind() {
        return VectraKind.MAP;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Map.class, float.class, void.class, Object.class);
    }

    /**
     * Collects entries for an unmodifiable map. {@link #build()} hands the entries over without copying, so each
     * builder builds once.
     *
     * @param <V> the value type
     */
    final class Builder<V> {

        private Float2ObjHashMap<V> map;

        private Builder(Float2ObjHashMap<V> map) {
            this.map = map;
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
        public Builder<V> put(float key, V value) {
            Float2ObjHashMap<V> map = target();
            int size = map.size();
            map.putIfAbsent(key, value);
            if (map.size() == size) {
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
        public Builder<V> putAll(Float2ObjMap<? extends V> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Float2ObjMap<V> build() {
            Float2ObjMap<V> built = ImmutableFloat2ObjMap.wrap(target());
            map = null;
            return built;
        }

        private Float2ObjHashMap<V> target() {
            if (map == null) {
                throw new IllegalStateException("Builder already built");
            }
            return map;
        }

    }

}
