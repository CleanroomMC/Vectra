/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.objs;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObj2ObjHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentWeakObj2ObjHashMap;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentRef2ObjHashMap;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentWeakRef2ObjHashMap;
import com.cleanroommc.vectra.enums.Enum2ObjMap;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2ObjMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjHashMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjLinkedMap;
import com.cleanroommc.vectra.map.objs.Obj2ObjTreeMap;
import com.cleanroommc.vectra.map.refs.Ref2ObjHashMap;
import com.cleanroommc.vectra.weak.objs.WeakObj2ObjHashMap;
import com.cleanroommc.vectra.weak.refs.WeakRef2ObjHashMap;

import java.util.Comparator;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Map from non-null object keys to non-null object values.
 *
 * <p>Use {@link #create()} for exact lookups, {@link #linked()} for insertion order, {@link #tree()} for
 * sorted scans and neighbor searches, or {@link #concurrent()} for atomic updates to individual keys.
 *
 * <p>Hash maps use {@code equals} by default. Use {@link #identity()} for distinct instances,
 * {@link #custom(HashStrategy)} for custom equality, or {@link #forEnum} for ordinal lookups.
 * Use {@link #weak()} or {@link #weakIdentity()} when the map should let unused keys be collected.
 *
 * <p>Every method throws {@link NullPointerException} for a {@code null} key.
 *
 * <p>Lookups that miss return {@code null}. Mapping functions that return {@code null} leave the key absent.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link Map}, so a map and its {@link #asMap()} view hash alike.
 * Equality holds between Vectra maps only. Compare against a JDK map through {@code asMap().equals(other)}.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
public interface Obj2ObjMap<K, V> extends Vectra {

    /**
     * Returns an unmodifiable empty map, as {@link Map#of()} does.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return an empty unmodifiable map
     */
    static <K, V> Obj2ObjMap<K, V> of() {
        return ImmutableObj2ObjMap.empty();
    }

    /**
     * Returns an unmodifiable map of the given entries, as {@link Map#of(Object, Object)} and its overloads do.
     * Overloads go up to five entries. Use {@link #builder()} for more.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param k1 the first key
     * @param v1 the first value
     * @return an unmodifiable map containing the given entries
     * @throws IllegalArgumentException if two keys are equal
     * @throws NullPointerException if any key or value is {@code null}
     */
    static <K, V> Obj2ObjMap<K, V> of(K k1, V v1) {
        return ImmutableObj2ObjMap.of(new Object[] { k1 }, new Object[] { v1 });
    }

    /**
     * Returns an unmodifiable map containing two entries. See {@link #of(Object, Object)} for details.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param k1 the first key
     * @param v1 the first value
     * @param k2 the second key
     * @param v2 the second value
     * @return a map containing the given entries
     * @throws IllegalArgumentException if any two keys are equal
     * @throws NullPointerException if any key or value is {@code null}
     */
    static <K, V> Obj2ObjMap<K, V> of(K k1, V v1, K k2, V v2) {
        return ImmutableObj2ObjMap.of(new Object[] { k1, k2 }, new Object[] { v1, v2 });
    }

    /**
     * Returns an unmodifiable map containing three entries. See {@link #of(Object, Object)} for details.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param k1 the first key
     * @param v1 the first value
     * @param k2 the second key
     * @param v2 the second value
     * @param k3 the third key
     * @param v3 the third value
     * @return a map containing the given entries
     * @throws IllegalArgumentException if any two keys are equal
     * @throws NullPointerException if any key or value is {@code null}
     */
    static <K, V> Obj2ObjMap<K, V> of(K k1, V v1, K k2, V v2, K k3, V v3) {
        return ImmutableObj2ObjMap.of(new Object[] { k1, k2, k3 }, new Object[] { v1, v2, v3 });
    }

    /**
     * Returns an unmodifiable map containing four entries. See {@link #of(Object, Object)} for details.
     *
     * @param <K> the key type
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
     * @throws NullPointerException if any key or value is {@code null}
     */
    static <K, V> Obj2ObjMap<K, V> of(K k1, V v1, K k2, V v2, K k3, V v3, K k4, V v4) {
        return ImmutableObj2ObjMap.of(new Object[] { k1, k2, k3, k4 }, new Object[] { v1, v2, v3, v4 });
    }

    /**
     * Returns an unmodifiable map containing five entries. See {@link #of(Object, Object)} for details.
     *
     * @param <K> the key type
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
     * @throws NullPointerException if any key or value is {@code null}
     */
    static <K, V> Obj2ObjMap<K, V> of(K k1, V v1, K k2, V v2, K k3, V v3, K k4, V v4, K k5, V v5) {
        return ImmutableObj2ObjMap.of(new Object[] { k1, k2, k3, k4, k5 }, new Object[] { v1, v2, v3, v4, v5 });
    }

    /**
     * Returns an unmodifiable map. An existing {@code ImmutableObj2ObjMap} is reused.
     *
     * <p>Use this for repeated lookups once updates stop. The copy reserves empty slots to shorten probe
     * sequences, especially for missing keys.
     *
     * <p>A copy of an identity or custom strategy map compares keys as {@code map} does. A copy of an
     * enum map iterates in ordinal order.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static <K, V> Obj2ObjMap<K, V> copyOf(Obj2ObjMap<K, ? extends V> map) {
        return ImmutableObj2ObjMap.copyOf(map);
    }

    /**
     * Returns an unmodifiable map containing the entries of the JDK {@code map}, as {@link Map#copyOf} does. Later
     * changes to {@code map} do not show in the returned map.
     *
     * <p>A copy of an {@link java.util.IdentityHashMap}, or of the {@link #asMap()} view of an identity or custom
     * strategy map, compares keys as that map does. A wrapper such as {@link java.util.Collections#unmodifiableMap}
     * hides this, so its copy compares keys with {@code equals}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param map the map whose entries to copy
     * @return an unmodifiable copy of {@code map}
     * @throws NullPointerException if {@code map}, or any key or value in it, is {@code null}
     */
    static <K, V> Obj2ObjMap<K, V> copyOf(Map<K, ? extends V> map) {
        return ImmutableObj2ObjMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new builder
     */
    static <K, V> Builder<K, V> builder() {
        return new Builder<>(new Obj2ObjHashMap<>());
    }

    /**
     * Returns a builder for an unmodifiable map, sized for {@code expectedSize} entries.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K, V> Builder<K, V> builder(int expectedSize) {
        return new Builder<>(new Obj2ObjHashMap<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link ConcurrentObj2ObjHashMap}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new map
     */
    static <K, V> Obj2ObjMap<K, V> concurrent() {
        return new ConcurrentObj2ObjHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentObj2ObjHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K, V> Obj2ObjMap<K, V> concurrent(int expectedSize) {
        return new ConcurrentObj2ObjHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link WeakObj2ObjHashMap}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new map
     */
    static <K, V> Obj2ObjMap<K, V> weak() {
        return new WeakObj2ObjHashMap<>();
    }

    /**
     * Returns a new, empty {@link WeakObj2ObjHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K, V> Obj2ObjMap<K, V> weak(int expectedSize) {
        return new WeakObj2ObjHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakObj2ObjHashMap}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new map
     */
    static <K, V> Obj2ObjMap<K, V> concurrentWeak() {
        return new ConcurrentWeakObj2ObjHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakObj2ObjHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K, V> Obj2ObjMap<K, V> concurrentWeak(int expectedSize) {
        return new ConcurrentWeakObj2ObjHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Ref2ObjHashMap}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new map
     */
    static <K, V> Obj2ObjMap<K, V> identity() {
        return new Ref2ObjHashMap<>();
    }

    /**
     * Returns a new, empty {@link Ref2ObjHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K, V> Obj2ObjMap<K, V> identity(int expectedSize) {
        return new Ref2ObjHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ConcurrentRef2ObjHashMap}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new map
     */
    static <K, V> Obj2ObjMap<K, V> concurrentIdentity() {
        return new ConcurrentRef2ObjHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentRef2ObjHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K, V> Obj2ObjMap<K, V> concurrentIdentity(int expectedSize) {
        return new ConcurrentRef2ObjHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link WeakRef2ObjHashMap}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new map
     */
    static <K, V> Obj2ObjMap<K, V> weakIdentity() {
        return new WeakRef2ObjHashMap<>();
    }

    /**
     * Returns a new, empty {@link WeakRef2ObjHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K, V> Obj2ObjMap<K, V> weakIdentity(int expectedSize) {
        return new WeakRef2ObjHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakRef2ObjHashMap}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new map
     */
    static <K, V> Obj2ObjMap<K, V> concurrentWeakIdentity() {
        return new ConcurrentWeakRef2ObjHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakRef2ObjHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K, V> Obj2ObjMap<K, V> concurrentWeakIdentity(int expectedSize) {
        return new ConcurrentWeakRef2ObjHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Obj2ObjHashMap}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new map
     */
    static <K, V> Obj2ObjMap<K, V> create() {
        return new Obj2ObjHashMap<>();
    }

    /**
     * Returns a new, empty {@link Obj2ObjHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K, V> Obj2ObjMap<K, V> create(int expectedSize) {
        return new Obj2ObjHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Obj2ObjLinkedMap}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new map
     */
    static <K, V> Obj2ObjOrderedMap<K, V> linked() {
        return new Obj2ObjLinkedMap<>();
    }

    /**
     * Returns a new, empty {@link Obj2ObjLinkedMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K, V> Obj2ObjOrderedMap<K, V> linked(int expectedSize) {
        return new Obj2ObjLinkedMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Obj2ObjTreeMap} in natural key order.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new map
     */
    static <K, V> Obj2ObjSortedMap<K, V> tree() {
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
    static <K, V> Obj2ObjSortedMap<K, V> tree(Comparator<? super K> comparator) {
        return new Obj2ObjTreeMap<>(comparator);
    }

    /**
     * Returns a new, empty {@link Obj2ObjCustomHashMap} that hashes and compares keys with {@code strategy}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param strategy hashes and compares the keys
     * @return a new map
     */
    static <K, V> Obj2ObjMap<K, V> custom(HashStrategy<? super K> strategy) {
        return new Obj2ObjCustomHashMap<>(strategy);
    }

    /**
     * Returns a new, empty {@link Obj2ObjCustomHashMap} that hashes and compares keys with {@code strategy}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @param strategy hashes and compares the keys
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K, V> Obj2ObjMap<K, V> custom(int expectedSize, HashStrategy<? super K> strategy) {
        return new Obj2ObjCustomHashMap<>(expectedSize, strategy);
    }

    /**
     * Returns a new, empty {@link Enum2ObjMap} for the constants of {@code keyType}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param keyType the enum class of the keys
     * @return a new map
     */
    static <K extends Enum<K>, V> Obj2ObjMap<K, V> forEnum(Class<K> keyType) {
        return new Enum2ObjMap<>(keyType);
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
     * @throws NullPointerException if {@code key} is {@code null}
     */
    V get(K key);

    /**
     * Returns the value for {@code key}, or {@code fallback} if this map does not contain the key.
     *
     * @param key the key to look up
     * @param fallback the value to return if {@code key} is absent
     * @return the value for {@code key}, or {@code fallback} if absent
     * @throws NullPointerException if {@code key} is {@code null}
     */
    V getOrDefault(K key, V fallback);

    /**
     * Returns {@code true} if this map contains an entry for {@code key}.
     *
     * @param key the key to look up
     * @return {@code true} if this map contains {@code key}
     * @throws NullPointerException if {@code key} is {@code null}
     */
    boolean containsKey(K key);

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
     * @throws NullPointerException if {@code key} or {@code value} is {@code null}
     */
    V put(K key, V value);

    /**
     * Associates {@code value} with {@code key} if this map does not contain the key.
     *
     * @param key the key
     * @param value the value
     * @return the current value, or {@code null} if {@code value} was inserted
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} or {@code value} is {@code null}
     */
    V putIfAbsent(K key, V value);

    /**
     * Copies every entry of {@code map} into this map, replacing existing values.
     *
     * @param map the entries to copy
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    default void putAll(Obj2ObjMap<? extends K, ? extends V> map) {
        map.forEach(this::put);
    }

    /**
     * Copies every entry of {@code map} into this map, replacing existing values.
     *
     * @param map the entries to copy
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code map} contains a {@code null} key or value
     */
    default void putAll(Map<? extends K, ? extends V> map) {
        map.forEach(this::put);
    }

    /**
     * Removes the entry for {@code key} from this map if it is present.
     *
     * @param key the key
     * @return the removed value, or {@code null} if absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    V remove(K key);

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
     * @throws NullPointerException if {@code key} is {@code null}
     */
    V computeIfAbsent(K key, Function<? super K, ? extends V> mapping);

    /**
     * Replaces the value of {@code key} with {@code remapping.apply(key, value)} if present. A {@code null} result
     * removes the key.
     *
     * @param key the key
     * @param remapping computes the new value
     * @return the new value, or {@code null} if absent or removed
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remapping);

    /**
     * Replaces the value of {@code key} with {@code remapping.apply(key, valueOrNull)}. A {@code null} result removes
     * the key.
     *
     * @param key the key
     * @param remapping computes the new value
     * @return the new value, or {@code null} if absent or removed
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    V compute(K key, BiFunction<? super K, ? super V, ? extends V> remapping);

    /**
     * Inserts {@code value} if {@code key} is absent, otherwise replaces the value with
     * {@code remapping.apply(oldValue, value)}. A {@code null} result removes the key.
     *
     * @param key the key
     * @param value the value
     * @param remapping computes the new value
     * @return the new value, or {@code null} if removed
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} or {@code value} is {@code null}
     */
    V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remapping);

    /**
     * Performs {@code action} on every entry of this map, until all entries are processed or {@code action} throws.
     * Exceptions thrown by {@code action} reach the caller.
     *
     * <p>The order is unspecified. {@code action} must not modify this map, except on a concurrent map, where the
     * traversal is weakly consistent and may or may not reflect updates made while it runs.
     *
     * @param action the action to perform on each entry
     */
    void forEach(BiConsumer<? super K, ? super V> action);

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
    boolean forEachWhile(BiPredicate<? super K, ? super V> action);

    /**
     * Removes every entry of this map that matches {@code filter}.
     *
     * @param filter selects the entries to remove
     * @return {@code true} if any entry was removed
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    boolean removeIf(BiPredicate<? super K, ? super V> filter);

    /**
     * Returns a sequential stream over the keys, backed directly by the table.
     *
     * @return a sequential stream over the keys of this map
     */
    Stream<K> keyStream();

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
    Obj2ObjCursor<K, V> cursor();

    /**
     * Returns a live, boxing {@link Map} view. Each call creates a new view.
     *
     * @return a boxing view of this map
     */
    Map<K, V> asMap();

    @Override
    default VectraKind kind() {
        return VectraKind.MAP;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Map.class, Object.class, void.class, Object.class);
    }

    /**
     * Collects entries for an unmodifiable map. {@link #build()} hands the entries over without copying, so each
     * builder builds once.
     *
     * @param <K> the key type
     * @param <V> the value type
     */
    final class Builder<K, V> {

        private Obj2ObjHashMap<K, V> map;

        private Builder(Obj2ObjHashMap<K, V> map) {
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
         * @throws NullPointerException if {@code key} or {@code value} is {@code null}
         */
        public Builder<K, V> put(K key, V value) {
            Obj2ObjHashMap<K, V> map = target();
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
        public Builder<K, V> putAll(Obj2ObjMap<? extends K, ? extends V> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Puts every entry of {@code entries}.
         *
         * @param entries the entries
         * @return this builder
         * @throws IllegalArgumentException if a key was already put
         * @throws IllegalStateException if this builder already built
         * @throws NullPointerException if {@code entries} contains a {@code null} key or value
         */
        public Builder<K, V> putAll(Map<? extends K, ? extends V> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Obj2ObjMap<K, V> build() {
            Obj2ObjMap<K, V> built = ImmutableObj2ObjMap.wrap(target());
            map = null;
            return built;
        }

        private Obj2ObjHashMap<K, V> target() {
            if (map == null) {
                throw new IllegalStateException("Builder already built");
            }
            return map;
        }

    }

}
