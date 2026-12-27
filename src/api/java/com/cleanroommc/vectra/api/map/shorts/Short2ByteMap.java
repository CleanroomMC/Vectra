/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.shorts;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.ShortByteConsumer;
import com.cleanroommc.vectra.api.function.ShortBytePredicate;
import com.cleanroommc.vectra.api.function.ShortByteToByteFunction;
import com.cleanroommc.vectra.api.function.ShortComparator;
import com.cleanroommc.vectra.api.function.ShortToByteFunction;
import com.cleanroommc.vectra.concurrent.shorts.ConcurrentShort2ByteHashMap;
import com.cleanroommc.vectra.immutable.shorts.ImmutableShort2ByteMap;
import com.cleanroommc.vectra.map.shorts.Short2ByteHashMap;
import com.cleanroommc.vectra.map.shorts.Short2ByteLinkedMap;
import com.cleanroommc.vectra.map.shorts.Short2ByteTreeMap;

import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/**
 * Map from {@code short} keys to {@code byte} values.
 *
 * <p>Use {@link #create()} for exact lookups, {@link #linked()} for insertion order, {@link #tree()} for
 * sorted scans and neighbor searches, or {@link #concurrent()} for atomic updates to individual keys.
 *
 * <p>Lookups that miss return {@code 0}. Use {@link #containsKey(short)} or {@link #getOrDefault(short, byte)} when
 * {@code 0} is a meaningful value.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link Map}, so a map and its {@link #asMap()} view hash alike.
 * Equality holds between Vectra maps only. Compare against a JDK map through {@code asMap().equals(other)}.
 */
public interface Short2ByteMap extends Vectra {

    /**
     * Returns an unmodifiable empty map, as {@link Map#of()} does.
     *
     * @return an empty unmodifiable map
     */
    static Short2ByteMap of() {
        return ImmutableShort2ByteMap.empty();
    }

    /**
     * Returns an unmodifiable map of the given entries, as {@link Map#of(Object, Object)} and its overloads do.
     * Overloads go up to five entries. Use {@link #builder()} for more.
     *
     * @param k1 the first key
     * @param v1 the first value
     * @return an unmodifiable map containing the given entries
     * @throws IllegalArgumentException if two keys are equal
     */
    static Short2ByteMap of(short k1, byte v1) {
        return ImmutableShort2ByteMap.of(new short[] { k1 }, new byte[] { v1 });
    }

    /**
     * Returns an unmodifiable map containing two entries. See {@link #of(short, byte)} for details.
     *
     * @param k1 the first key
     * @param v1 the first value
     * @param k2 the second key
     * @param v2 the second value
     * @return a map containing the given entries
     * @throws IllegalArgumentException if any two keys are equal
     */
    static Short2ByteMap of(short k1, byte v1, short k2, byte v2) {
        return ImmutableShort2ByteMap.of(new short[] { k1, k2 }, new byte[] { v1, v2 });
    }

    /**
     * Returns an unmodifiable map containing three entries. See {@link #of(short, byte)} for details.
     *
     * @param k1 the first key
     * @param v1 the first value
     * @param k2 the second key
     * @param v2 the second value
     * @param k3 the third key
     * @param v3 the third value
     * @return a map containing the given entries
     * @throws IllegalArgumentException if any two keys are equal
     */
    static Short2ByteMap of(short k1, byte v1, short k2, byte v2, short k3, byte v3) {
        return ImmutableShort2ByteMap.of(new short[] { k1, k2, k3 }, new byte[] { v1, v2, v3 });
    }

    /**
     * Returns an unmodifiable map containing four entries. See {@link #of(short, byte)} for details.
     *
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
     */
    static Short2ByteMap of(short k1, byte v1, short k2, byte v2, short k3, byte v3, short k4, byte v4) {
        return ImmutableShort2ByteMap.of(new short[] { k1, k2, k3, k4 }, new byte[] { v1, v2, v3, v4 });
    }

    /**
     * Returns an unmodifiable map containing five entries. See {@link #of(short, byte)} for details.
     *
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
     */
    static Short2ByteMap of(short k1, byte v1, short k2, byte v2, short k3, byte v3, short k4, byte v4, short k5,
            byte v5) {
        return ImmutableShort2ByteMap.of(new short[] { k1, k2, k3, k4, k5 }, new byte[] { v1, v2, v3, v4, v5 });
    }

    /**
     * Returns an unmodifiable hash map. An existing {@code ImmutableShort2ByteMap} is reused.
     *
     * <p>Use this for repeated lookups once updates stop. The copy reserves empty slots to shorten probe
     * sequences, especially for missing keys.
     *
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static Short2ByteMap copyOf(Short2ByteMap map) {
        return ImmutableShort2ByteMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new Short2ByteHashMap());
    }

    /**
     * Returns a builder for an unmodifiable map, sized for {@code expectedSize} entries.
     *
     * @param expectedSize the number of entries to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static Builder builder(int expectedSize) {
        return new Builder(new Short2ByteHashMap(expectedSize));
    }

    /**
     * Returns a new, empty {@link ConcurrentShort2ByteHashMap}.
     *
     * @return a new map
     */
    static Short2ByteMap concurrent() {
        return new ConcurrentShort2ByteHashMap();
    }

    /**
     * Returns a new, empty {@link ConcurrentShort2ByteHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static Short2ByteMap concurrent(int expectedSize) {
        return new ConcurrentShort2ByteHashMap(expectedSize);
    }

    /**
     * Returns a new, empty {@link Short2ByteHashMap}.
     *
     * @return a new map
     */
    static Short2ByteMap create() {
        return new Short2ByteHashMap();
    }

    /**
     * Returns a new, empty {@link Short2ByteHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Short2ByteMap create(int expectedSize) {
        return new Short2ByteHashMap(expectedSize);
    }

    /**
     * Returns a new, empty {@link Short2ByteLinkedMap}.
     *
     * @return a new map
     */
    static Short2ByteOrderedMap linked() {
        return new Short2ByteLinkedMap();
    }

    /**
     * Returns a new, empty {@link Short2ByteLinkedMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Short2ByteOrderedMap linked(int expectedSize) {
        return new Short2ByteLinkedMap(expectedSize);
    }

    /**
     * Returns a new, empty {@link Short2ByteTreeMap} in natural key order.
     *
     * @return a new map
     */
    static Short2ByteSortedMap tree() {
        return new Short2ByteTreeMap();
    }

    /**
     * Returns a new, empty {@link Short2ByteTreeMap} ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static Short2ByteSortedMap tree(ShortComparator comparator) {
        return new Short2ByteTreeMap(comparator);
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
     */
    byte get(short key);

    /**
     * Returns the value for {@code key}, or {@code fallback} if this map does not contain the key.
     *
     * <p>Prefer this over {@link #get(short)} when {@code 0} is a valid value.
     *
     * @param key the key to look up
     * @param fallback the value to return if {@code key} is absent
     * @return the value for {@code key}, or {@code fallback} if absent
     */
    byte getOrDefault(short key, byte fallback);

    /**
     * Returns the value for {@code key}, or an empty optional if this map does not contain the key.
     *
     * <p>Unlike {@link #get}, this tells absence apart from {@code 0}. Prefer {@link #getOrDefault(short, byte)} on hot
     * paths.
     *
     * @param key the key
     * @return the value for {@code key}, or an empty optional if absent
     */
    OptionalInt getOptional(short key);

    /**
     * Returns {@code true} if this map contains an entry for {@code key}.
     *
     * @param key the key to look up
     * @return {@code true} if this map contains {@code key}
     */
    boolean containsKey(short key);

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
     */
    byte put(short key, byte value);

    /**
     * Associates {@code value} with {@code key} if this map does not contain the key.
     *
     * @param key the key
     * @param value the value
     * @return the current value, or {@code 0} if {@code value} was inserted
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    byte putIfAbsent(short key, byte value);

    /**
     * Copies every entry of {@code map} into this map, replacing existing values.
     *
     * @param map the entries to copy
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    default void putAll(Short2ByteMap map) {
        map.forEach(this::put);
    }

    /**
     * Removes the entry for {@code key} from this map if it is present.
     *
     * @param key the key
     * @return the removed value, or {@code 0} if absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    byte remove(short key);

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
     */
    byte addAndGet(short key, byte delta);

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
     */
    byte getAndAdd(short key, byte delta);

    /**
     * Replaces the value of {@code key} with {@code update.applyAsByte(value)} and returns the new value.
     *
     * <p>An absent key counts as {@code 0} and is inserted.
     *
     * @param key the key
     * @param update computes the new value
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    byte updateAndGet(short key, ByteUnaryOperator update);

    /**
     * Replaces the value of {@code key} with {@code update.applyAsByte(value)} and returns the previous value.
     *
     * <p>An absent key counts as {@code 0} and is inserted.
     *
     * @param key the key
     * @param update computes the new value
     * @return the previous value
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    byte getAndUpdate(short key, ByteUnaryOperator update);

    /**
     * Adds 1 to the value of {@code key} and returns the new value.
     *
     * <p>An absent key counts as {@code 0} and is inserted. The value wraps on overflow. On a concurrent map this is
     * atomic.
     *
     * @param key the key
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    default byte incrementAndGet(short key) {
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
     */
    default byte getAndIncrement(short key) {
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
     */
    default byte decrementAndGet(short key) {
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
     */
    default byte getAndDecrement(short key) {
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
     */
    default byte accumulateAndGet(short key, byte x, ByteBinaryOperator accumulator) {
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
     */
    default byte getAndAccumulate(short key, byte x, ByteBinaryOperator accumulator) {
        return getAndUpdate(key, v -> accumulator.applyAsByte(v, x));
    }

    /**
     * Returns the value of {@code key}, first inserting {@code mapping.applyAsByte(key)} if absent.
     *
     * @param key the key
     * @param mapping computes the value for an absent key
     * @return the current value, or the computed value if {@code key} was absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    byte computeIfAbsent(short key, ShortToByteFunction mapping);

    /**
     * Replaces the value of {@code key} with {@code remapping.applyAsByte(key, value)} if present.
     *
     * @param key the key
     * @param remapping computes the new value
     * @return the new value, or {@code 0} if absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    byte computeIfPresent(short key, ShortByteToByteFunction remapping);

    /**
     * Inserts {@code value} if {@code key} is absent, otherwise replaces the value with
     * {@code remapping.applyAsByte(oldValue, value)}.
     *
     * @param key the key
     * @param value the value
     * @param remapping computes the new value
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    byte merge(short key, byte value, ByteBinaryOperator remapping);

    /**
     * Performs {@code action} on every entry of this map, until all entries are processed or {@code action} throws.
     * Exceptions thrown by {@code action} reach the caller.
     *
     * <p>The order is unspecified. {@code action} must not modify this map, except on a concurrent map, where the
     * traversal is weakly consistent and may or may not reflect updates made while it runs.
     *
     * @param action the action to perform on each entry
     */
    void forEach(ShortByteConsumer action);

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
    boolean forEachWhile(ShortBytePredicate action);

    /**
     * Removes every entry of this map that matches {@code filter}.
     *
     * @param filter selects the entries to remove
     * @return {@code true} if any entry was removed
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    boolean removeIf(ShortBytePredicate filter);

    /**
     * Returns a sequential stream over the keys, backed directly by the table.
     *
     * @return a sequential stream over the keys of this map
     */
    IntStream keyStream();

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
    Short2ByteCursor cursor();

    /**
     * Returns a live, boxing {@link Map} view. Each call creates a new view.
     *
     * @return a boxing view of this map
     */
    Map<Short, Byte> asMap();

    @Override
    default VectraKind kind() {
        return VectraKind.MAP;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Map.class, short.class, void.class, byte.class);
    }

    /**
     * Collects entries for an unmodifiable map. {@link #build()} hands the entries over without copying, so each
     * builder builds once.
     */
    final class Builder {

        private Short2ByteHashMap map;

        private Builder(Short2ByteHashMap map) {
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
         */
        public Builder put(short key, byte value) {
            Short2ByteHashMap map = target();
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
        public Builder putAll(Short2ByteMap entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Short2ByteMap build() {
            Short2ByteMap built = ImmutableShort2ByteMap.wrap(target());
            map = null;
            return built;
        }

        private Short2ByteHashMap target() {
            if (map == null) {
                throw new IllegalStateException("Builder already built");
            }
            return map;
        }

    }

}
