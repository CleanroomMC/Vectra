/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.map.doubles;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.DoubleCharConsumer;
import com.cleanroommc.vectra.api.function.DoubleCharPredicate;
import com.cleanroommc.vectra.api.function.DoubleCharToCharFunction;
import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.function.DoubleToCharFunction;
import com.cleanroommc.vectra.concurrent.doubles.ConcurrentDouble2CharHashMap;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDouble2CharMap;
import com.cleanroommc.vectra.map.doubles.Double2CharHashMap;
import com.cleanroommc.vectra.map.doubles.Double2CharLinkedMap;
import com.cleanroommc.vectra.map.doubles.Double2CharTreeMap;

import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

/**
 * Map from {@code double} keys to {@code char} values.
 *
 * <p>Use {@link #create()} for exact lookups, {@link #linked()} for insertion order, {@link #tree()} for
 * sorted scans and neighbor searches, or {@link #concurrent()} for atomic updates to individual keys.
 *
 * <p>Lookups that miss return {@code 0}. Use {@link #containsKey(double)} or {@link #getOrDefault(double, char)} when
 * {@code 0} is a meaningful value.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link Map}, so a map and its {@link #asMap()} view hash alike.
 * Equality holds between Vectra maps only. Compare against a JDK map through {@code asMap().equals(other)}.
 */
public interface Double2CharMap extends Vectra {

    /**
     * Returns an unmodifiable empty map, as {@link Map#of()} does.
     *
     * @return an empty unmodifiable map
     */
    static Double2CharMap of() {
        return ImmutableDouble2CharMap.empty();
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
    static Double2CharMap of(double k1, char v1) {
        return ImmutableDouble2CharMap.of(new double[] { k1 }, new char[] { v1 });
    }

    /**
     * Returns an unmodifiable map containing two entries. See {@link #of(double, char)} for details.
     *
     * @param k1 the first key
     * @param v1 the first value
     * @param k2 the second key
     * @param v2 the second value
     * @return a map containing the given entries
     * @throws IllegalArgumentException if any two keys are equal
     */
    static Double2CharMap of(double k1, char v1, double k2, char v2) {
        return ImmutableDouble2CharMap.of(new double[] { k1, k2 }, new char[] { v1, v2 });
    }

    /**
     * Returns an unmodifiable map containing three entries. See {@link #of(double, char)} for details.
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
    static Double2CharMap of(double k1, char v1, double k2, char v2, double k3, char v3) {
        return ImmutableDouble2CharMap.of(new double[] { k1, k2, k3 }, new char[] { v1, v2, v3 });
    }

    /**
     * Returns an unmodifiable map containing four entries. See {@link #of(double, char)} for details.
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
    static Double2CharMap of(double k1, char v1, double k2, char v2, double k3, char v3, double k4, char v4) {
        return ImmutableDouble2CharMap.of(new double[] { k1, k2, k3, k4 }, new char[] { v1, v2, v3, v4 });
    }

    /**
     * Returns an unmodifiable map containing five entries. See {@link #of(double, char)} for details.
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
    static Double2CharMap of(double k1, char v1, double k2, char v2, double k3, char v3, double k4, char v4, double k5,
            char v5) {
        return ImmutableDouble2CharMap.of(new double[] { k1, k2, k3, k4, k5 }, new char[] { v1, v2, v3, v4, v5 });
    }

    /**
     * Returns an unmodifiable hash map. An existing {@code ImmutableDouble2CharMap} is reused.
     *
     * <p>Use this for repeated lookups once updates stop. The copy reserves empty slots to shorten probe
     * sequences, especially for missing keys.
     *
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static Double2CharMap copyOf(Double2CharMap map) {
        return ImmutableDouble2CharMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new Double2CharHashMap());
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
        return new Builder(new Double2CharHashMap(expectedSize));
    }

    /**
     * Returns a new, empty {@link ConcurrentDouble2CharHashMap}.
     *
     * @return a new map
     */
    static Double2CharMap concurrent() {
        return new ConcurrentDouble2CharHashMap();
    }

    /**
     * Returns a new, empty {@link ConcurrentDouble2CharHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static Double2CharMap concurrent(int expectedSize) {
        return new ConcurrentDouble2CharHashMap(expectedSize);
    }

    /**
     * Returns a new, empty {@link Double2CharHashMap}.
     *
     * @return a new map
     */
    static Double2CharMap create() {
        return new Double2CharHashMap();
    }

    /**
     * Returns a new, empty {@link Double2CharHashMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Double2CharMap create(int expectedSize) {
        return new Double2CharHashMap(expectedSize);
    }

    /**
     * Returns a new, empty {@link Double2CharLinkedMap}.
     *
     * @return a new map
     */
    static Double2CharOrderedMap linked() {
        return new Double2CharLinkedMap();
    }

    /**
     * Returns a new, empty {@link Double2CharLinkedMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Double2CharOrderedMap linked(int expectedSize) {
        return new Double2CharLinkedMap(expectedSize);
    }

    /**
     * Returns a new, empty {@link Double2CharTreeMap} in natural key order.
     *
     * @return a new map
     */
    static Double2CharSortedMap tree() {
        return new Double2CharTreeMap();
    }

    /**
     * Returns a new, empty {@link Double2CharTreeMap} ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for natural order
     * @return a new map
     */
    static Double2CharSortedMap tree(DoubleComparator comparator) {
        return new Double2CharTreeMap(comparator);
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
    char get(double key);

    /**
     * Returns the value for {@code key}, or {@code fallback} if this map does not contain the key.
     *
     * <p>Prefer this over {@link #get(double)} when {@code 0} is a valid value.
     *
     * @param key the key to look up
     * @param fallback the value to return if {@code key} is absent
     * @return the value for {@code key}, or {@code fallback} if absent
     */
    char getOrDefault(double key, char fallback);

    /**
     * Returns the value for {@code key}, or an empty optional if this map does not contain the key.
     *
     * <p>Unlike {@link #get}, this tells absence apart from {@code 0}. Prefer {@link #getOrDefault(double, char)} on hot
     * paths.
     *
     * @param key the key
     * @return the value for {@code key}, or an empty optional if absent
     */
    OptionalInt getOptional(double key);

    /**
     * Returns {@code true} if this map contains an entry for {@code key}.
     *
     * @param key the key to look up
     * @return {@code true} if this map contains {@code key}
     */
    boolean containsKey(double key);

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
     */
    char put(double key, char value);

    /**
     * Associates {@code value} with {@code key} if this map does not contain the key.
     *
     * @param key the key
     * @param value the value
     * @return the current value, or {@code 0} if {@code value} was inserted
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    char putIfAbsent(double key, char value);

    /**
     * Copies every entry of {@code map} into this map, replacing existing values.
     *
     * @param map the entries to copy
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    default void putAll(Double2CharMap map) {
        map.forEach(this::put);
    }

    /**
     * Removes the entry for {@code key} from this map if it is present.
     *
     * @param key the key
     * @return the removed value, or {@code 0} if absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    char remove(double key);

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
    char addAndGet(double key, char delta);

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
    char getAndAdd(double key, char delta);

    /**
     * Replaces the value of {@code key} with {@code update.applyAsChar(value)} and returns the new value.
     *
     * <p>An absent key counts as {@code 0} and is inserted.
     *
     * @param key the key
     * @param update computes the new value
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    char updateAndGet(double key, CharUnaryOperator update);

    /**
     * Replaces the value of {@code key} with {@code update.applyAsChar(value)} and returns the previous value.
     *
     * <p>An absent key counts as {@code 0} and is inserted.
     *
     * @param key the key
     * @param update computes the new value
     * @return the previous value
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    char getAndUpdate(double key, CharUnaryOperator update);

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
    default char incrementAndGet(double key) {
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
     */
    default char getAndIncrement(double key) {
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
     */
    default char decrementAndGet(double key) {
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
     */
    default char getAndDecrement(double key) {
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
     */
    default char accumulateAndGet(double key, char x, CharBinaryOperator accumulator) {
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
     */
    default char getAndAccumulate(double key, char x, CharBinaryOperator accumulator) {
        return getAndUpdate(key, v -> accumulator.applyAsChar(v, x));
    }

    /**
     * Returns the value of {@code key}, first inserting {@code mapping.applyAsChar(key)} if absent.
     *
     * @param key the key
     * @param mapping computes the value for an absent key
     * @return the current value, or the computed value if {@code key} was absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    char computeIfAbsent(double key, DoubleToCharFunction mapping);

    /**
     * Replaces the value of {@code key} with {@code remapping.applyAsChar(key, value)} if present.
     *
     * @param key the key
     * @param remapping computes the new value
     * @return the new value, or {@code 0} if absent
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    char computeIfPresent(double key, DoubleCharToCharFunction remapping);

    /**
     * Inserts {@code value} if {@code key} is absent, otherwise replaces the value with
     * {@code remapping.applyAsChar(oldValue, value)}.
     *
     * @param key the key
     * @param value the value
     * @param remapping computes the new value
     * @return the new value
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    char merge(double key, char value, CharBinaryOperator remapping);

    /**
     * Performs {@code action} on every entry of this map, until all entries are processed or {@code action} throws.
     * Exceptions thrown by {@code action} reach the caller.
     *
     * <p>The order is unspecified. {@code action} must not modify this map, except on a concurrent map, where the
     * traversal is weakly consistent and may or may not reflect updates made while it runs.
     *
     * @param action the action to perform on each entry
     */
    void forEach(DoubleCharConsumer action);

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
    boolean forEachWhile(DoubleCharPredicate action);

    /**
     * Removes every entry of this map that matches {@code filter}.
     *
     * @param filter selects the entries to remove
     * @return {@code true} if any entry was removed
     * @throws UnsupportedOperationException if this map is unmodifiable
     */
    boolean removeIf(DoubleCharPredicate filter);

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
    Double2CharCursor cursor();

    /**
     * Returns a live, boxing {@link Map} view. Each call creates a new view.
     *
     * @return a boxing view of this map
     */
    Map<Double, Character> asMap();

    @Override
    default VectraKind kind() {
        return VectraKind.MAP;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Map.class, double.class, void.class, char.class);
    }

    /**
     * Collects entries for an unmodifiable map. {@link #build()} hands the entries over without copying, so each
     * builder builds once.
     */
    final class Builder {

        private Double2CharHashMap map;

        private Builder(Double2CharHashMap map) {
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
        public Builder put(double key, char value) {
            Double2CharHashMap map = target();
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
        public Builder putAll(Double2CharMap entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Double2CharMap build() {
            Double2CharMap built = ImmutableDouble2CharMap.wrap(target());
            map = null;
            return built;
        }

        private Double2CharHashMap target() {
            if (map == null) {
                throw new IllegalStateException("Builder already built");
            }
            return map;
        }

    }

}
