/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.objs;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjCharConsumer;
import com.cleanroommc.vectra.api.function.ObjCharPredicate;
import com.cleanroommc.vectra.api.function.ObjCharToCharFunction;
import com.cleanroommc.vectra.api.function.ToCharFunction;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObj2CharHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentWeakObj2CharHashMap;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentRef2CharHashMap;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentWeakRef2CharHashMap;
import com.cleanroommc.vectra.enums.Enum2CharMap;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2CharMap;
import com.cleanroommc.vectra.map.objs.Obj2CharCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2CharHashMap;
import com.cleanroommc.vectra.map.objs.Obj2CharLinkedMap;
import com.cleanroommc.vectra.map.objs.Obj2CharTreeMap;
import com.cleanroommc.vectra.map.refs.Ref2CharHashMap;
import com.cleanroommc.vectra.weak.objs.WeakObj2CharHashMap;
import com.cleanroommc.vectra.weak.refs.WeakRef2CharHashMap;

import java.util.Comparator;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Map from non-null object keys to {@code char} values.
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
 * <p>Lookups that miss return {@code 0}. Use {@link #containsKey(Object)} or {@link #getOrDefault(Object, char)} when
 * {@code 0} is a meaningful value.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link Map}, so a map and its {@link #asMap()} view hash alike.
 * Equality holds between Vectra maps only. Compare against a JDK map through {@code asMap().equals(other)}.
 *
 * @param <K> the key type
 */
public interface Obj2CharMap<K> extends Vectra {

    /**
     * Returns an unmodifiable empty map, as {@link Map#of()} does.
     *
     * @param <K> the key type
     * @return an empty unmodifiable map
     */
    static <K> Obj2CharMap<K> of() {
        return ImmutableObj2CharMap.empty();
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
    static <K> Obj2CharMap<K> of(K k1, char v1) {
        return ImmutableObj2CharMap.of(new Object[] { k1 }, new char[] { v1 });
    }

    /**
     * Returns an unmodifiable map containing two entries. See {@link #of(Object, char)} for details.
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
    static <K> Obj2CharMap<K> of(K k1, char v1, K k2, char v2) {
        return ImmutableObj2CharMap.of(new Object[] { k1, k2 }, new char[] { v1, v2 });
    }

    /**
     * Returns an unmodifiable map containing three entries. See {@link #of(Object, char)} for details.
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
    static <K> Obj2CharMap<K> of(K k1, char v1, K k2, char v2, K k3, char v3) {
        return ImmutableObj2CharMap.of(new Object[] { k1, k2, k3 }, new char[] { v1, v2, v3 });
    }

    /**
     * Returns an unmodifiable map containing four entries. See {@link #of(Object, char)} for details.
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
    static <K> Obj2CharMap<K> of(K k1, char v1, K k2, char v2, K k3, char v3, K k4, char v4) {
        return ImmutableObj2CharMap.of(new Object[] { k1, k2, k3, k4 }, new char[] { v1, v2, v3, v4 });
    }

    /**
     * Returns an unmodifiable map containing five entries. See {@link #of(Object, char)} for details.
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
    static <K> Obj2CharMap<K> of(K k1, char v1, K k2, char v2, K k3, char v3, K k4, char v4, K k5, char v5) {
        return ImmutableObj2CharMap.of(new Object[] { k1, k2, k3, k4, k5 }, new char[] { v1, v2, v3, v4, v5 });
    }

    /**
     * Returns an unmodifiable map. An existing {@code ImmutableObj2CharMap} is reused.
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
    static <K> Obj2CharMap<K> copyOf(Obj2CharMap<K> map) {
        return ImmutableObj2CharMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @param <K> the key type
     * @return a new builder
     */
    static <K> Builder<K> builder() {
        return new Builder<>(new Obj2CharHashMap<>());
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
        return new Builder<>(new Obj2CharHashMap<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link ConcurrentObj2CharHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2CharMap<K> concurrent() {
        return new ConcurrentObj2CharHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentObj2CharHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2CharMap<K> concurrent(int expectedSize) {
        return new ConcurrentObj2CharHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link WeakObj2CharHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2CharMap<K> weak() {
        return new WeakObj2CharHashMap<>();
    }

    /**
     * Returns a new, empty {@link WeakObj2CharHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2CharMap<K> weak(int expectedSize) {
        return new WeakObj2CharHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakObj2CharHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2CharMap<K> concurrentWeak() {
        return new ConcurrentWeakObj2CharHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakObj2CharHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2CharMap<K> concurrentWeak(int expectedSize) {
        return new ConcurrentWeakObj2CharHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Ref2CharHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2CharMap<K> identity() {
        return new Ref2CharHashMap<>();
    }

    /**
     * Returns a new, empty {@link Ref2CharHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2CharMap<K> identity(int expectedSize) {
        return new Ref2CharHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ConcurrentRef2CharHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2CharMap<K> concurrentIdentity() {
        return new ConcurrentRef2CharHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentRef2CharHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2CharMap<K> concurrentIdentity(int expectedSize) {
        return new ConcurrentRef2CharHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link WeakRef2CharHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2CharMap<K> weakIdentity() {
        return new WeakRef2CharHashMap<>();
    }

    /**
     * Returns a new, empty {@link WeakRef2CharHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2CharMap<K> weakIdentity(int expectedSize) {
        return new WeakRef2CharHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakRef2CharHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2CharMap<K> concurrentWeakIdentity() {
        return new ConcurrentWeakRef2CharHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakRef2CharHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2CharMap<K> concurrentWeakIdentity(int expectedSize) {
        return new ConcurrentWeakRef2CharHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Obj2CharHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2CharMap<K> create() {
        return new Obj2CharHashMap<>();
    }

    /**
     * Returns a new, empty {@link Obj2CharHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K> Obj2CharMap<K> create(int expectedSize) {
        return new Obj2CharHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Obj2CharLinkedMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2CharOrderedMap<K> linked() {
        return new Obj2CharLinkedMap<>();
    }

    /**
     * Returns a new, empty {@link Obj2CharLinkedMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K> Obj2CharOrderedMap<K> linked(int expectedSize) {
        return new Obj2CharLinkedMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Obj2CharTreeMap} in natural key order.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2CharSortedMap<K> tree() {
        return new Obj2CharTreeMap<>();
    }

    /**
     * Returns a new, empty {@link Obj2CharTreeMap} ordered by {@code comparator}.
     *
     * @param <K> the key type
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static <K> Obj2CharSortedMap<K> tree(Comparator<? super K> comparator) {
        return new Obj2CharTreeMap<>(comparator);
    }

    /**
     * Returns a new, empty {@link Obj2CharCustomHashMap} that hashes and compares keys with {@code strategy}.
     *
     * @param <K> the key type
     * @param strategy hashes and compares the keys
     * @return a new map
     */
    static <K> Obj2CharMap<K> custom(HashStrategy<? super K> strategy) {
        return new Obj2CharCustomHashMap<>(strategy);
    }

    /**
     * Returns a new, empty {@link Obj2CharCustomHashMap} that hashes and compares keys with {@code strategy}.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @param strategy hashes and compares the keys
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K> Obj2CharMap<K> custom(int expectedSize, HashStrategy<? super K> strategy) {
        return new Obj2CharCustomHashMap<>(expectedSize, strategy);
    }

    /**
     * Returns a new, empty {@link Enum2CharMap} for the constants of {@code keyType}.
     *
     * @param <K> the key type
     * @param keyType the enum class of the keys
     * @return a new map
     */
    static <K extends Enum<K>> Obj2CharMap<K> forEnum(Class<K> keyType) {
        return new Enum2CharMap<>(keyType);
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
    char get(K key);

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
    char getOrDefault(K key, char fallback);

    /**
     * Returns the value for {@code key}, or an empty optional if this map does not contain the key.
     *
     * <p>Unlike {@link #get}, this tells absence apart from {@code 0}. Prefer {@link #getOrDefault(Object, char)} on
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
    boolean containsValue(char value);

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
    char put(K key, char value);

    /**
     * Associates {@code value} with {@code key} if this map does not contain the key.
     *
     * @param key the key
     * @param value the value
     * @return the current value, or {@code 0} if {@code value} was inserted
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    char putIfAbsent(K key, char value);

    /**
     * Copies every entry of {@code map} into this map, replacing existing values.
     *
     * @param map the entries to copy
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    default void putAll(Obj2CharMap<? extends K> map) {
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
    char remove(K key);

    /**
     * Removes every entry from this map.
     *
     * <p>On a concurrent map, entries that other threads put during the call may remain.
     *
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    void clear();

    /**
     * Adds {@code delta} to the value of {@code key} and returns the new value.
     *
     * <p>An absent key counts as {@code 0} and is inserted. The value wraps on overflow. On a concurrent map this is
     * atomic.
     *
     * @param key the key
     * @param delta the amount to add
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    char addAndGet(K key, char delta);

    /**
     * Adds {@code delta} to the value of {@code key} and returns the previous value.
     *
     * <p>An absent key counts as {@code 0} and is inserted. The value wraps on overflow. On a concurrent map this is
     * atomic.
     *
     * @param key the key
     * @param delta the amount to add
     * @return the previous value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    char getAndAdd(K key, char delta);

    /**
     * Replaces the value of {@code key} with {@code update.applyAsChar(value)} and returns the new value.
     *
     * <p>An absent key counts as {@code 0} and is inserted.
     *
     * @param key the key
     * @param update computes the new value
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    char updateAndGet(K key, CharUnaryOperator update);

    /**
     * Replaces the value of {@code key} with {@code update.applyAsChar(value)} and returns the previous value.
     *
     * <p>An absent key counts as {@code 0} and is inserted.
     *
     * @param key the key
     * @param update computes the new value
     * @return the previous value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    char getAndUpdate(K key, CharUnaryOperator update);

    /**
     * Adds 1 to the value of {@code key} and returns the new value.
     *
     * <p>An absent key counts as {@code 0} and is inserted. The value wraps on overflow. On a concurrent map this is
     * atomic.
     *
     * @param key the key
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    default char incrementAndGet(K key) {
        return addAndGet(key, (char) 1);
    }

    /**
     * Adds 1 to the value of {@code key} and returns the previous value.
     *
     * <p>An absent key counts as {@code 0} and is inserted. The value wraps on overflow. On a concurrent map this is
     * atomic.
     *
     * @param key the key
     * @return the previous value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    default char getAndIncrement(K key) {
        return getAndAdd(key, (char) 1);
    }

    /**
     * Subtracts 1 from the value of {@code key} and returns the new value.
     *
     * <p>An absent key counts as {@code 0} and is inserted. The value wraps on overflow. On a concurrent map this is
     * atomic.
     *
     * @param key the key
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    default char decrementAndGet(K key) {
        return addAndGet(key, (char) -1);
    }

    /**
     * Subtracts 1 from the value of {@code key} and returns the previous value.
     *
     * <p>An absent key counts as {@code 0} and is inserted. The value wraps on overflow. On a concurrent map this is
     * atomic.
     *
     * @param key the key
     * @return the previous value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    default char getAndDecrement(K key) {
        return getAndAdd(key, (char) -1);
    }

    /**
     * Replaces the value of {@code key} with {@code accumulator.applyAsChar(value, x)} and returns the new value.
     *
     * <p>An absent key counts as {@code 0} and is inserted.
     *
     * @param key the key
     * @param x the second operand
     * @param accumulator computes the new value
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    default char accumulateAndGet(K key, char x, CharBinaryOperator accumulator) {
        return updateAndGet(key, v -> accumulator.applyAsChar(v, x));
    }

    /**
     * Replaces the value of {@code key} with {@code accumulator.applyAsChar(value, x)} and returns the previous value.
     *
     * <p>An absent key counts as {@code 0} and is inserted.
     *
     * @param key the key
     * @param x the second operand
     * @param accumulator computes the new value
     * @return the previous value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    default char getAndAccumulate(K key, char x, CharBinaryOperator accumulator) {
        return getAndUpdate(key, v -> accumulator.applyAsChar(v, x));
    }

    /**
     * Returns the value of {@code key}, first inserting {@code mapping.applyAsChar(key)} if absent.
     *
     * @param key the key
     * @param mapping computes the value for an absent key
     * @return the current value, or the computed value if {@code key} was absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    char computeIfAbsent(K key, ToCharFunction<? super K> mapping);

    /**
     * Replaces the value of {@code key} with {@code remapping.applyAsChar(key, value)} if present.
     *
     * @param key the key
     * @param remapping computes the new value
     * @return the new value, or {@code 0} if absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    char computeIfPresent(K key, ObjCharToCharFunction<? super K> remapping);

    /**
     * Inserts {@code value} if {@code key} is absent, otherwise replaces the value with
     * {@code remapping.applyAsChar(oldValue, value)}.
     *
     * @param key the key
     * @param value the value
     * @param remapping computes the new value
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    char merge(K key, char value, CharBinaryOperator remapping);

    /**
     * Performs {@code action} on every entry of this map, until all entries are processed or {@code action} throws.
     * Exceptions thrown by {@code action} reach the caller.
     *
     * <p>The order is unspecified. {@code action} must not modify this map, except on a concurrent map, where the
     * traversal is weakly consistent and may or may not reflect updates made while it runs.
     *
     * @param action the action to perform on each entry
     */
    void forEach(ObjCharConsumer<? super K> action);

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
    boolean forEachWhile(ObjCharPredicate<? super K> action);

    /**
     * Removes every entry of this map that matches {@code filter}.
     *
     * @param filter selects the entries to remove
     * @return {@code true} if any entry was removed
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    boolean removeIf(ObjCharPredicate<? super K> filter);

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
    Obj2CharCursor<K> cursor();

    /**
     * Returns a live, boxing {@link Map} view. Each call creates a new view.
     *
     * @return a boxing view of this map
     */
    Map<K, Character> asMap();

    @Override
    default VectraKind kind() {
        return VectraKind.MAP;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Map.class, Object.class, void.class, char.class);
    }

    /**
     * Collects entries for an unmodifiable map. {@link #build()} hands the entries over without copying, so each
     * builder builds once.
     *
     * @param <K> the key type
     */
    final class Builder<K> {

        private Obj2CharHashMap<K> map;

        private Builder(Obj2CharHashMap<K> map) {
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
        public Builder<K> put(K key, char value) {
            Obj2CharHashMap<K> map = target();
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
        public Builder<K> putAll(Obj2CharMap<? extends K> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Obj2CharMap<K> build() {
            Obj2CharMap<K> built = ImmutableObj2CharMap.wrap(target());
            map = null;
            return built;
        }

        private Obj2CharHashMap<K> target() {
            if (map == null) {
                throw new IllegalStateException("Builder already built");
            }
            return map;
        }

    }

}
