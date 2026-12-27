/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.objs;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjBooleanPredicate;
import com.cleanroommc.vectra.api.function.ObjBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.ToBooleanFunction;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObj2BooleanHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentWeakObj2BooleanHashMap;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentRef2BooleanHashMap;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentWeakRef2BooleanHashMap;
import com.cleanroommc.vectra.enums.Enum2BooleanMap;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2BooleanMap;
import com.cleanroommc.vectra.map.objs.Obj2BooleanCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2BooleanHashMap;
import com.cleanroommc.vectra.map.objs.Obj2BooleanLinkedMap;
import com.cleanroommc.vectra.map.objs.Obj2BooleanTreeMap;
import com.cleanroommc.vectra.map.refs.Ref2BooleanHashMap;
import com.cleanroommc.vectra.weak.objs.WeakObj2BooleanHashMap;
import com.cleanroommc.vectra.weak.refs.WeakRef2BooleanHashMap;

import java.util.Comparator;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Map from non-null object keys to {@code boolean} values.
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
 * <p>Lookups that miss return {@code false}. Use {@link #containsKey(Object)} or {@link #getOrDefault(Object, boolean)}
 * when {@code false} is a meaningful value.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link Map}, so a map and its {@link #asMap()} view hash alike.
 * Equality holds between Vectra maps only. Compare against a JDK map through {@code asMap().equals(other)}.
 *
 * @param <K> the key type
 */
public interface Obj2BooleanMap<K> extends Vectra {

    /**
     * Returns an unmodifiable empty map, as {@link Map#of()} does.
     *
     * @param <K> the key type
     * @return an empty unmodifiable map
     */
    static <K> Obj2BooleanMap<K> of() {
        return ImmutableObj2BooleanMap.empty();
    }

    /**
     * Returns an unmodifiable map of the given entries, as {@link Map#of(Object, Object)} and its overloads do.
     * Overloads go up to five entries. Use {@link #builder()} for more.
     *
     * @param <K> the key type
     * @param k1 the first key
     * @param v1 the first value
     * @return an unmodifiable map containing the given entries
     * @throws IllegalArgumentException if two keys are equal
     * @throws NullPointerException if any key is {@code null}
     */
    static <K> Obj2BooleanMap<K> of(K k1, boolean v1) {
        return ImmutableObj2BooleanMap.of(new Object[] { k1 }, new boolean[] { v1 });
    }

    /**
     * Returns an unmodifiable map containing two entries. See {@link #of(Object, boolean)} for details.
     *
     * @param <K> the key type
     * @param k1 the first key
     * @param v1 the first value
     * @param k2 the second key
     * @param v2 the second value
     * @return a map containing the given entries
     * @throws IllegalArgumentException if any two keys are equal
     * @throws NullPointerException if any key is {@code null}
     */
    static <K> Obj2BooleanMap<K> of(K k1, boolean v1, K k2, boolean v2) {
        return ImmutableObj2BooleanMap.of(new Object[] { k1, k2 }, new boolean[] { v1, v2 });
    }

    /**
     * Returns an unmodifiable map containing three entries. See {@link #of(Object, boolean)} for details.
     *
     * @param <K> the key type
     * @param k1 the first key
     * @param v1 the first value
     * @param k2 the second key
     * @param v2 the second value
     * @param k3 the third key
     * @param v3 the third value
     * @return a map containing the given entries
     * @throws IllegalArgumentException if any two keys are equal
     * @throws NullPointerException if any key is {@code null}
     */
    static <K> Obj2BooleanMap<K> of(K k1, boolean v1, K k2, boolean v2, K k3, boolean v3) {
        return ImmutableObj2BooleanMap.of(new Object[] { k1, k2, k3 }, new boolean[] { v1, v2, v3 });
    }

    /**
     * Returns an unmodifiable map containing four entries. See {@link #of(Object, boolean)} for details.
     *
     * @param <K> the key type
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
     * @throws NullPointerException if any key is {@code null}
     */
    static <K> Obj2BooleanMap<K> of(K k1, boolean v1, K k2, boolean v2, K k3, boolean v3, K k4, boolean v4) {
        return ImmutableObj2BooleanMap.of(new Object[] { k1, k2, k3, k4 }, new boolean[] { v1, v2, v3, v4 });
    }

    /**
     * Returns an unmodifiable map containing five entries. See {@link #of(Object, boolean)} for details.
     *
     * @param <K> the key type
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
     * @throws NullPointerException if any key is {@code null}
     */
    static <K> Obj2BooleanMap<K> of(K k1, boolean v1, K k2, boolean v2, K k3, boolean v3, K k4, boolean v4, K k5,
            boolean v5) {
        return ImmutableObj2BooleanMap.of(new Object[] { k1, k2, k3, k4, k5 }, new boolean[] { v1, v2, v3, v4, v5 });
    }

    /**
     * Returns an unmodifiable map. An existing {@code ImmutableObj2BooleanMap} is reused.
     *
     * <p>Use this for repeated lookups once updates stop. The copy reserves empty slots to shorten probe
     * sequences, especially for missing keys.
     *
     * <p>A copy of an identity or custom strategy map compares keys as {@code map} does. A copy of an
     * enum map iterates in ordinal order.
     *
     * @param <K> the key type
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static <K> Obj2BooleanMap<K> copyOf(Obj2BooleanMap<K> map) {
        return ImmutableObj2BooleanMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @param <K> the key type
     * @return a new builder
     */
    static <K> Builder<K> builder() {
        return new Builder<>(new Obj2BooleanHashMap<>());
    }

    /**
     * Returns a builder for an unmodifiable map, sized for {@code expectedSize} entries.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Builder<K> builder(int expectedSize) {
        return new Builder<>(new Obj2BooleanHashMap<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link ConcurrentObj2BooleanHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2BooleanMap<K> concurrent() {
        return new ConcurrentObj2BooleanHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentObj2BooleanHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2BooleanMap<K> concurrent(int expectedSize) {
        return new ConcurrentObj2BooleanHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link WeakObj2BooleanHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2BooleanMap<K> weak() {
        return new WeakObj2BooleanHashMap<>();
    }

    /**
     * Returns a new, empty {@link WeakObj2BooleanHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2BooleanMap<K> weak(int expectedSize) {
        return new WeakObj2BooleanHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakObj2BooleanHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2BooleanMap<K> concurrentWeak() {
        return new ConcurrentWeakObj2BooleanHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakObj2BooleanHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2BooleanMap<K> concurrentWeak(int expectedSize) {
        return new ConcurrentWeakObj2BooleanHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Ref2BooleanHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2BooleanMap<K> identity() {
        return new Ref2BooleanHashMap<>();
    }

    /**
     * Returns a new, empty {@link Ref2BooleanHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2BooleanMap<K> identity(int expectedSize) {
        return new Ref2BooleanHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ConcurrentRef2BooleanHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2BooleanMap<K> concurrentIdentity() {
        return new ConcurrentRef2BooleanHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentRef2BooleanHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2BooleanMap<K> concurrentIdentity(int expectedSize) {
        return new ConcurrentRef2BooleanHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link WeakRef2BooleanHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2BooleanMap<K> weakIdentity() {
        return new WeakRef2BooleanHashMap<>();
    }

    /**
     * Returns a new, empty {@link WeakRef2BooleanHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2BooleanMap<K> weakIdentity(int expectedSize) {
        return new WeakRef2BooleanHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakRef2BooleanHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2BooleanMap<K> concurrentWeakIdentity() {
        return new ConcurrentWeakRef2BooleanHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakRef2BooleanHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2BooleanMap<K> concurrentWeakIdentity(int expectedSize) {
        return new ConcurrentWeakRef2BooleanHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Obj2BooleanHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2BooleanMap<K> create() {
        return new Obj2BooleanHashMap<>();
    }

    /**
     * Returns a new, empty {@link Obj2BooleanHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K> Obj2BooleanMap<K> create(int expectedSize) {
        return new Obj2BooleanHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Obj2BooleanLinkedMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2BooleanOrderedMap<K> linked() {
        return new Obj2BooleanLinkedMap<>();
    }

    /**
     * Returns a new, empty {@link Obj2BooleanLinkedMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K> Obj2BooleanOrderedMap<K> linked(int expectedSize) {
        return new Obj2BooleanLinkedMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Obj2BooleanTreeMap} in natural key order.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2BooleanSortedMap<K> tree() {
        return new Obj2BooleanTreeMap<>();
    }

    /**
     * Returns a new, empty {@link Obj2BooleanTreeMap} ordered by {@code comparator}.
     *
     * @param <K> the key type
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static <K> Obj2BooleanSortedMap<K> tree(Comparator<? super K> comparator) {
        return new Obj2BooleanTreeMap<>(comparator);
    }

    /**
     * Returns a new, empty {@link Obj2BooleanCustomHashMap} that hashes and compares keys with {@code strategy}.
     *
     * @param <K> the key type
     * @param strategy hashes and compares the keys
     * @return a new map
     */
    static <K> Obj2BooleanMap<K> custom(HashStrategy<? super K> strategy) {
        return new Obj2BooleanCustomHashMap<>(strategy);
    }

    /**
     * Returns a new, empty {@link Obj2BooleanCustomHashMap} that hashes and compares keys with {@code strategy}.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @param strategy hashes and compares the keys
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K> Obj2BooleanMap<K> custom(int expectedSize, HashStrategy<? super K> strategy) {
        return new Obj2BooleanCustomHashMap<>(expectedSize, strategy);
    }

    /**
     * Returns a new, empty {@link Enum2BooleanMap} for the constants of {@code keyType}.
     *
     * @param <K> the key type
     * @param keyType the enum class of the keys
     * @return a new map
     */
    static <K extends Enum<K>> Obj2BooleanMap<K> forEnum(Class<K> keyType) {
        return new Enum2BooleanMap<>(keyType);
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
     * Returns the value for {@code key}, or {@code 0} if this map does not contain the key.
     *
     * @param key the key
     * @return the value for {@code key}, or {@code 0} if absent
     * @throws NullPointerException if {@code key} is {@code null}
     */
    boolean get(K key);

    /**
     * Returns the value for {@code key}, or {@code fallback} if this map does not contain the key.
     *
     * <p>Prefer this over {@link #get(Object)} when {@code 0} is a valid value.
     *
     * @param key the key to look up
     * @param fallback the value to return if {@code key} is absent
     * @return the value for {@code key}, or {@code fallback} if absent
     * @throws NullPointerException if {@code key} is {@code null}
     */
    boolean getOrDefault(K key, boolean fallback);

    /**
     * Returns the value for {@code key}, or an empty optional if this map does not contain the key.
     *
     * <p>Unlike {@link #get}, this tells absence apart from {@code 0}. Prefer {@link #getOrDefault(Object, boolean)} on
     * hot paths.
     *
     * @param key the key
     * @return the value for {@code key}, or an empty optional if absent
     * @throws NullPointerException if {@code key} is {@code null}
     */
    OptionalInt getOptional(K key);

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
     * <p>This scans every entry, so it takes O(n) time in the size of the map.
     *
     * @param value the value to look for
     * @return {@code true} if one or more keys map to {@code value}
     */
    boolean containsValue(boolean value);

    /**
     * Associates {@code value} with {@code key} in this map. If this map already contains the key, the old value is
     * replaced.
     *
     * @param key the key
     * @param value the value
     * @return the previous value, or {@code 0} if absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    boolean put(K key, boolean value);

    /**
     * Associates {@code value} with {@code key} if this map does not contain the key.
     *
     * @param key the key
     * @param value the value
     * @return the current value, or {@code 0} if {@code value} was inserted
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    boolean putIfAbsent(K key, boolean value);

    /**
     * Copies every entry of {@code map} into this map, replacing existing values.
     *
     * @param map the entries to copy
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    default void putAll(Obj2BooleanMap<? extends K> map) {
        map.forEach(this::put);
    }

    /**
     * Removes the entry for {@code key} from this map if it is present.
     *
     * @param key the key
     * @return the removed value, or {@code 0} if absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    boolean remove(K key);

    /**
     * Removes every entry from this map.
     *
     * <p>On a concurrent map, entries that other threads put during the call may remain.
     *
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    void clear();

    /**
     * Replaces the value of {@code key} with {@code update.applyAsBoolean(value)} and returns the new value.
     *
     * <p>An absent key counts as {@code false} and is inserted.
     *
     * @param key the key
     * @param update computes the new value
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    boolean updateAndGet(K key, BooleanUnaryOperator update);

    /**
     * Replaces the value of {@code key} with {@code update.applyAsBoolean(value)} and returns the previous value.
     *
     * <p>An absent key counts as {@code false} and is inserted.
     *
     * @param key the key
     * @param update computes the new value
     * @return the previous value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    boolean getAndUpdate(K key, BooleanUnaryOperator update);

    /**
     * Inverts the value of {@code key} and returns the new value.
     *
     * <p>An absent key counts as {@code false} and is inserted as {@code true}.
     *
     * @param key the key
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    default boolean flip(K key) {
        return updateAndGet(key, value -> !value);
    }

    /**
     * Replaces the value of {@code key} with {@code accumulator.applyAsBoolean(value, x)} and returns the new value.
     *
     * <p>An absent key counts as {@code false} and is inserted.
     *
     * @param key the key
     * @param x the second operand
     * @param accumulator computes the new value
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    default boolean accumulateAndGet(K key, boolean x, BooleanBinaryOperator accumulator) {
        return updateAndGet(key, v -> accumulator.applyAsBoolean(v, x));
    }

    /**
     * Replaces the value of {@code key} with {@code accumulator.applyAsBoolean(value, x)} and returns the previous value.
     *
     * <p>An absent key counts as {@code false} and is inserted.
     *
     * @param key the key
     * @param x the second operand
     * @param accumulator computes the new value
     * @return the previous value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    default boolean getAndAccumulate(K key, boolean x, BooleanBinaryOperator accumulator) {
        return getAndUpdate(key, v -> accumulator.applyAsBoolean(v, x));
    }

    /**
     * Returns the value of {@code key}, first inserting {@code mapping.applyAsBoolean(key)} if absent.
     *
     * @param key the key
     * @param mapping computes the value for an absent key
     * @return the current value, or the computed value if {@code key} was absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    boolean computeIfAbsent(K key, ToBooleanFunction<? super K> mapping);

    /**
     * Replaces the value of {@code key} with {@code remapping.applyAsBoolean(key, value)} if present.
     *
     * @param key the key
     * @param remapping computes the new value
     * @return the new value, or {@code 0} if absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    boolean computeIfPresent(K key, ObjBooleanToBooleanFunction<? super K> remapping);

    /**
     * Inserts {@code value} if {@code key} is absent, otherwise replaces the value with
     * {@code remapping.applyAsBoolean(oldValue, value)}.
     *
     * @param key the key
     * @param value the value
     * @param remapping computes the new value
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    boolean merge(K key, boolean value, BooleanBinaryOperator remapping);

    /**
     * Performs {@code action} on every entry of this map, until all entries are processed or {@code action} throws.
     * Exceptions thrown by {@code action} reach the caller.
     *
     * <p>The order is unspecified. {@code action} must not modify this map, except on a concurrent map, where the
     * traversal is weakly consistent and may or may not reflect updates made while it runs.
     *
     * @param action the action to perform on each entry
     */
    void forEach(ObjBooleanConsumer<? super K> action);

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
    boolean forEachWhile(ObjBooleanPredicate<? super K> action);

    /**
     * Removes every entry of this map that matches {@code filter}.
     *
     * @param filter selects the entries to remove
     * @return {@code true} if any entry was removed
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    boolean removeIf(ObjBooleanPredicate<? super K> filter);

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
    IntStream valueStream();

    /**
     * Returns a new cursor over the entries of this map, positioned before the first entry.
     *
     * <p>The order is unspecified. Modifying this map other than through the cursor while it is in use gives undefined
     * results. On a concurrent map the cursor walks a snapshot taken when it is created, so it never fails because of
     * concurrent updates and may not see them.
     *
     * @return a new cursor over the entries of this map
     */
    Obj2BooleanCursor<K> cursor();

    /**
     * Returns a live, boxing {@link Map} view. Each call creates a new view.
     *
     * @return a boxing view of this map
     */
    Map<K, Boolean> asMap();

    @Override
    default VectraKind kind() {
        return VectraKind.MAP;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Map.class, Object.class, void.class, boolean.class);
    }

    /**
     * Collects entries for an unmodifiable map. {@link #build()} hands the entries over without copying, so each
     * builder builds once.
     *
     * @param <K> the key type
     */
    final class Builder<K> {

        private Obj2BooleanHashMap<K> map;

        private Builder(Obj2BooleanHashMap<K> map) {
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
         * @throws NullPointerException if {@code key} is {@code null}
         */
        public Builder<K> put(K key, boolean value) {
            Obj2BooleanHashMap<K> map = target();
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
        public Builder<K> putAll(Obj2BooleanMap<? extends K> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Obj2BooleanMap<K> build() {
            Obj2BooleanMap<K> built = ImmutableObj2BooleanMap.wrap(target());
            map = null;
            return built;
        }

        private Obj2BooleanHashMap<K> target() {
            if (map == null) {
                throw new IllegalStateException("Builder already built");
            }
            return map;
        }

    }

}
