/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.objs;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjByteConsumer;
import com.cleanroommc.vectra.api.function.ObjBytePredicate;
import com.cleanroommc.vectra.api.function.ObjByteToByteFunction;
import com.cleanroommc.vectra.api.function.ToByteFunction;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObj2ByteHashMap;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentWeakObj2ByteHashMap;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentRef2ByteHashMap;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentWeakRef2ByteHashMap;
import com.cleanroommc.vectra.enums.Enum2ByteMap;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2ByteMap;
import com.cleanroommc.vectra.map.objs.Obj2ByteCustomHashMap;
import com.cleanroommc.vectra.map.objs.Obj2ByteHashMap;
import com.cleanroommc.vectra.map.objs.Obj2ByteLinkedMap;
import com.cleanroommc.vectra.map.objs.Obj2ByteTreeMap;
import com.cleanroommc.vectra.map.refs.Ref2ByteHashMap;
import com.cleanroommc.vectra.weak.objs.WeakObj2ByteHashMap;
import com.cleanroommc.vectra.weak.refs.WeakRef2ByteHashMap;

import java.util.Comparator;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Map from non-null object keys to {@code byte} values.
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
 * <p>Lookups that miss return {@code 0}. Use {@link #containsKey(Object)} or {@link #getOrDefault(Object, byte)} when
 * {@code 0} is a meaningful value.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link Map}, so a map and its {@link #asMap()} view hash alike.
 * Equality holds between Vectra maps only. Compare against a JDK map through {@code asMap().equals(other)}.
 *
 * @param <K> the key type
 */
public interface Obj2ByteMap<K> extends Vectra {

    /**
     * Returns an unmodifiable empty map, as {@link Map#of()} does.
     *
     * @param <K> the key type
     * @return an empty unmodifiable map
     */
    static <K> Obj2ByteMap<K> of() {
        return ImmutableObj2ByteMap.empty();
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
    static <K> Obj2ByteMap<K> of(K k1, byte v1) {
        return ImmutableObj2ByteMap.of(new Object[] { k1 }, new byte[] { v1 });
    }

    /**
     * Returns an unmodifiable map containing two entries. See {@link #of(Object, byte)} for details.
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
    static <K> Obj2ByteMap<K> of(K k1, byte v1, K k2, byte v2) {
        return ImmutableObj2ByteMap.of(new Object[] { k1, k2 }, new byte[] { v1, v2 });
    }

    /**
     * Returns an unmodifiable map containing three entries. See {@link #of(Object, byte)} for details.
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
    static <K> Obj2ByteMap<K> of(K k1, byte v1, K k2, byte v2, K k3, byte v3) {
        return ImmutableObj2ByteMap.of(new Object[] { k1, k2, k3 }, new byte[] { v1, v2, v3 });
    }

    /**
     * Returns an unmodifiable map containing four entries. See {@link #of(Object, byte)} for details.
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
    static <K> Obj2ByteMap<K> of(K k1, byte v1, K k2, byte v2, K k3, byte v3, K k4, byte v4) {
        return ImmutableObj2ByteMap.of(new Object[] { k1, k2, k3, k4 }, new byte[] { v1, v2, v3, v4 });
    }

    /**
     * Returns an unmodifiable map containing five entries. See {@link #of(Object, byte)} for details.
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
    static <K> Obj2ByteMap<K> of(K k1, byte v1, K k2, byte v2, K k3, byte v3, K k4, byte v4, K k5, byte v5) {
        return ImmutableObj2ByteMap.of(new Object[] { k1, k2, k3, k4, k5 }, new byte[] { v1, v2, v3, v4, v5 });
    }

    /**
     * Returns an unmodifiable map. An existing {@code ImmutableObj2ByteMap} is reused.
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
    static <K> Obj2ByteMap<K> copyOf(Obj2ByteMap<K> map) {
        return ImmutableObj2ByteMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @param <K> the key type
     * @return a new builder
     */
    static <K> Builder<K> builder() {
        return new Builder<>(new Obj2ByteHashMap<>());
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
        return new Builder<>(new Obj2ByteHashMap<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link ConcurrentObj2ByteHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2ByteMap<K> concurrent() {
        return new ConcurrentObj2ByteHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentObj2ByteHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2ByteMap<K> concurrent(int expectedSize) {
        return new ConcurrentObj2ByteHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link WeakObj2ByteHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2ByteMap<K> weak() {
        return new WeakObj2ByteHashMap<>();
    }

    /**
     * Returns a new, empty {@link WeakObj2ByteHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2ByteMap<K> weak(int expectedSize) {
        return new WeakObj2ByteHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakObj2ByteHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2ByteMap<K> concurrentWeak() {
        return new ConcurrentWeakObj2ByteHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakObj2ByteHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2ByteMap<K> concurrentWeak(int expectedSize) {
        return new ConcurrentWeakObj2ByteHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Ref2ByteHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2ByteMap<K> identity() {
        return new Ref2ByteHashMap<>();
    }

    /**
     * Returns a new, empty {@link Ref2ByteHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2ByteMap<K> identity(int expectedSize) {
        return new Ref2ByteHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ConcurrentRef2ByteHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2ByteMap<K> concurrentIdentity() {
        return new ConcurrentRef2ByteHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentRef2ByteHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2ByteMap<K> concurrentIdentity(int expectedSize) {
        return new ConcurrentRef2ByteHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link WeakRef2ByteHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2ByteMap<K> weakIdentity() {
        return new WeakRef2ByteHashMap<>();
    }

    /**
     * Returns a new, empty {@link WeakRef2ByteHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2ByteMap<K> weakIdentity(int expectedSize) {
        return new WeakRef2ByteHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakRef2ByteHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2ByteMap<K> concurrentWeakIdentity() {
        return new ConcurrentWeakRef2ByteHashMap<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakRef2ByteHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <K> Obj2ByteMap<K> concurrentWeakIdentity(int expectedSize) {
        return new ConcurrentWeakRef2ByteHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Obj2ByteHashMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2ByteMap<K> create() {
        return new Obj2ByteHashMap<>();
    }

    /**
     * Returns a new, empty {@link Obj2ByteHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K> Obj2ByteMap<K> create(int expectedSize) {
        return new Obj2ByteHashMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Obj2ByteLinkedMap}.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2ByteOrderedMap<K> linked() {
        return new Obj2ByteLinkedMap<>();
    }

    /**
     * Returns a new, empty {@link Obj2ByteLinkedMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K> Obj2ByteOrderedMap<K> linked(int expectedSize) {
        return new Obj2ByteLinkedMap<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link Obj2ByteTreeMap} in natural key order.
     *
     * @param <K> the key type
     * @return a new map
     */
    static <K> Obj2ByteSortedMap<K> tree() {
        return new Obj2ByteTreeMap<>();
    }

    /**
     * Returns a new, empty {@link Obj2ByteTreeMap} ordered by {@code comparator}.
     *
     * @param <K> the key type
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static <K> Obj2ByteSortedMap<K> tree(Comparator<? super K> comparator) {
        return new Obj2ByteTreeMap<>(comparator);
    }

    /**
     * Returns a new, empty {@link Obj2ByteCustomHashMap} that hashes and compares keys with {@code strategy}.
     *
     * @param <K> the key type
     * @param strategy hashes and compares the keys
     * @return a new map
     */
    static <K> Obj2ByteMap<K> custom(HashStrategy<? super K> strategy) {
        return new Obj2ByteCustomHashMap<>(strategy);
    }

    /**
     * Returns a new, empty {@link Obj2ByteCustomHashMap} that hashes and compares keys with {@code strategy}.
     *
     * @param <K> the key type
     * @param expectedSize the number of entries to expect
     * @param strategy hashes and compares the keys
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K> Obj2ByteMap<K> custom(int expectedSize, HashStrategy<? super K> strategy) {
        return new Obj2ByteCustomHashMap<>(expectedSize, strategy);
    }

    /**
     * Returns a new, empty {@link Enum2ByteMap} for the constants of {@code keyType}.
     *
     * @param <K> the key type
     * @param keyType the enum class of the keys
     * @return a new map
     */
    static <K extends Enum<K>> Obj2ByteMap<K> forEnum(Class<K> keyType) {
        return new Enum2ByteMap<>(keyType);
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
    byte get(K key);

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
    byte getOrDefault(K key, byte fallback);

    /**
     * Returns the value for {@code key}, or an empty optional if this map does not contain the key.
     *
     * <p>Unlike {@link #get}, this tells absence apart from {@code 0}. Prefer {@link #getOrDefault(Object, byte)} on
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
    boolean containsValue(byte value);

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
    byte put(K key, byte value);

    /**
     * Associates {@code value} with {@code key} if this map does not contain the key.
     *
     * @param key the key
     * @param value the value
     * @return the current value, or {@code 0} if {@code value} was inserted
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    byte putIfAbsent(K key, byte value);

    /**
     * Copies every entry of {@code map} into this map, replacing existing values.
     *
     * @param map the entries to copy
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    default void putAll(Obj2ByteMap<? extends K> map) {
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
    byte remove(K key);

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
    byte addAndGet(K key, byte delta);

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
    byte getAndAdd(K key, byte delta);

    /**
     * Replaces the value of {@code key} with {@code update.applyAsByte(value)} and returns the new value.
     *
     * <p>An absent key counts as {@code 0} and is inserted.
     *
     * @param key the key
     * @param update computes the new value
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    byte updateAndGet(K key, ByteUnaryOperator update);

    /**
     * Replaces the value of {@code key} with {@code update.applyAsByte(value)} and returns the previous value.
     *
     * <p>An absent key counts as {@code 0} and is inserted.
     *
     * @param key the key
     * @param update computes the new value
     * @return the previous value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    byte getAndUpdate(K key, ByteUnaryOperator update);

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
    default byte incrementAndGet(K key) {
        return addAndGet(key, (byte) 1);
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
    default byte getAndIncrement(K key) {
        return getAndAdd(key, (byte) 1);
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
    default byte decrementAndGet(K key) {
        return addAndGet(key, (byte) -1);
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
    default byte getAndDecrement(K key) {
        return getAndAdd(key, (byte) -1);
    }

    /**
     * Replaces the value of {@code key} with {@code accumulator.applyAsByte(value, x)} and returns the new value.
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
    default byte accumulateAndGet(K key, byte x, ByteBinaryOperator accumulator) {
        return updateAndGet(key, v -> accumulator.applyAsByte(v, x));
    }

    /**
     * Replaces the value of {@code key} with {@code accumulator.applyAsByte(value, x)} and returns the previous value.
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
    default byte getAndAccumulate(K key, byte x, ByteBinaryOperator accumulator) {
        return getAndUpdate(key, v -> accumulator.applyAsByte(v, x));
    }

    /**
     * Returns the value of {@code key}, first inserting {@code mapping.applyAsByte(key)} if absent.
     *
     * @param key the key
     * @param mapping computes the value for an absent key
     * @return the current value, or the computed value if {@code key} was absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    byte computeIfAbsent(K key, ToByteFunction<? super K> mapping);

    /**
     * Replaces the value of {@code key} with {@code remapping.applyAsByte(key, value)} if present.
     *
     * @param key the key
     * @param remapping computes the new value
     * @return the new value, or {@code 0} if absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    byte computeIfPresent(K key, ObjByteToByteFunction<? super K> remapping);

    /**
     * Inserts {@code value} if {@code key} is absent, otherwise replaces the value with
     * {@code remapping.applyAsByte(oldValue, value)}.
     *
     * @param key the key
     * @param value the value
     * @param remapping computes the new value
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     * @throws NullPointerException if {@code key} is {@code null}
     */
    byte merge(K key, byte value, ByteBinaryOperator remapping);

    /**
     * Performs {@code action} on every entry of this map, until all entries are processed or {@code action} throws.
     * Exceptions thrown by {@code action} reach the caller.
     *
     * <p>The order is unspecified. {@code action} must not modify this map, except on a concurrent map, where the
     * traversal is weakly consistent and may or may not reflect updates made while it runs.
     *
     * @param action the action to perform on each entry
     */
    void forEach(ObjByteConsumer<? super K> action);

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
    boolean forEachWhile(ObjBytePredicate<? super K> action);

    /**
     * Removes every entry of this map that matches {@code filter}.
     *
     * @param filter selects the entries to remove
     * @return {@code true} if any entry was removed
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    boolean removeIf(ObjBytePredicate<? super K> filter);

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
    Obj2ByteCursor<K> cursor();

    /**
     * Returns a live, boxing {@link Map} view. Each call creates a new view.
     *
     * @return a boxing view of this map
     */
    Map<K, Byte> asMap();

    @Override
    default VectraKind kind() {
        return VectraKind.MAP;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Map.class, Object.class, void.class, byte.class);
    }

    /**
     * Collects entries for an unmodifiable map. {@link #build()} hands the entries over without copying, so each
     * builder builds once.
     *
     * @param <K> the key type
     */
    final class Builder<K> {

        private Obj2ByteHashMap<K> map;

        private Builder(Obj2ByteHashMap<K> map) {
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
        public Builder<K> put(K key, byte value) {
            Obj2ByteHashMap<K> map = target();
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
        public Builder<K> putAll(Obj2ByteMap<? extends K> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Obj2ByteMap<K> build() {
            Obj2ByteMap<K> built = ImmutableObj2ByteMap.wrap(target());
            map = null;
            return built;
        }

        private Obj2ByteHashMap<K> target() {
            if (map == null) {
                throw new IllegalStateException("Builder already built");
            }
            return map;
        }

    }

}
