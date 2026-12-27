/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.multimap.doubles;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.function.DoubleShortConsumer;
import com.cleanroommc.vectra.api.function.DoubleShortPredicate;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDouble2ShortMultimap;
import com.cleanroommc.vectra.multimap.doubles.Double2ShortListMultimap;
import com.cleanroommc.vectra.multimap.doubles.Double2ShortSetMultimap;

import java.util.Map;
import java.util.stream.DoubleStream;

/**
 * Map from {@code double} keys to groups of {@code short} values. A key is present while it has at least one value, and
 * {@link #size()} counts key and value pairs.
 *
 * <p>Use {@link #list()} to preserve duplicates and insertion order within each group. Use {@link #set()} for
 * distinct pairs and frequent {@code containsEntry} calls. Each group uses a hash set, so membership tests
 * avoid scanning a list of values.
 *
 * <p>Two multimaps are equal when they are the same kind, list or set, and map the same keys to equal groups.
 */
public interface Double2ShortMultimap extends Vectra {

    /**
     * Returns an empty unmodifiable multimap.
     *
     * @return an empty unmodifiable multimap
     */
    static Double2ShortMultimap of() {
        return ImmutableDouble2ShortMultimap.of();
    }

    /**
     * Returns an unmodifiable copy of {@code multimap}. Returns {@code multimap} itself if it is already
     * unmodifiable. A set multimap copies into a set multimap, any other into a list multimap.
     *
     * @param multimap the entries to copy
     * @return an unmodifiable multimap containing the entries of {@code multimap}
     */
    static Double2ShortMultimap copyOf(Double2ShortMultimap multimap) {
        return ImmutableDouble2ShortMultimap.copyOf(multimap);
    }

    /**
     * Returns a builder for an unmodifiable multimap that keeps every value of a key in insertion order,
     * duplicates included.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new Double2ShortListMultimap());
    }

    /**
     * Returns a builder for an unmodifiable multimap, sized for {@code expectedKeys} keys.
     *
     * @param expectedKeys the number of keys to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Builder builder(int expectedKeys) {
        return new Builder(new Double2ShortListMultimap(expectedKeys));
    }

    /**
     * Returns a new, empty {@link Double2ShortListMultimap}, which keeps every value of a key in insertion order, duplicates included.
     *
     * @return a new multimap
     */
    static Double2ShortMultimap list() {
        return new Double2ShortListMultimap();
    }

    /**
     * Returns a new, empty {@link Double2ShortListMultimap} sized for {@code expectedKeys} keys.
     *
     * @param expectedKeys the number of keys to expect
     * @return a new multimap
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Double2ShortMultimap list(int expectedKeys) {
        return new Double2ShortListMultimap(expectedKeys);
    }

    /**
     * Returns a new, empty {@link Double2ShortSetMultimap}, which keeps each value of a key at most once.
     *
     * @return a new multimap
     */
    static Double2ShortMultimap set() {
        return new Double2ShortSetMultimap();
    }

    /**
     * Returns a new, empty {@link Double2ShortSetMultimap} sized for {@code expectedKeys} keys.
     *
     * @param expectedKeys the number of keys to expect
     * @return a new multimap
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Double2ShortMultimap set(int expectedKeys) {
        return new Double2ShortSetMultimap(expectedKeys);
    }

    /**
     * Returns the number of key and value pairs.
     *
     * @return the number of pairs
     */
    int size();

    /**
     * Returns {@code true} if this multimap holds no pairs.
     *
     * @return {@code true} if empty
     */
    default boolean isEmpty() {
        return size() == 0;
    }

    /**
     * Returns the number of distinct keys.
     *
     * @return the number of keys
     */
    int keyCount();

    /**
     * Returns {@code true} if {@code key} has at least one value.
     *
     * @param key the key
     * @return {@code true} if the key is present
     */
    boolean containsKey(double key);

    /**
     * Returns {@code true} if {@code key} maps to {@code value}.
     *
     * @param key the key
     * @param value the value
     * @return {@code true} if the pair is present
     */
    boolean containsEntry(double key, short value);

    /**
     * Returns the number of values of {@code key}.
     *
     * @param key the key
     * @return the number of values, or {@code 0} if the key is missing
     */
    int count(double key);

    /**
     * Returns a read-only live view of the values of {@code key}. The view is empty while the key is missing.
     *
     * @param key the key
     * @return a view of the values
     */
    ShortCollection get(double key);

    /**
     * Adds {@code value} to the values of {@code key}.
     *
     * @param key the key
     * @param value the value
     * @return {@code true} if this multimap changed
     */
    boolean put(double key, short value);

    /**
     * Removes one occurrence of {@code value} from the values of {@code key}.
     *
     * @param key the key
     * @param value the value
     * @return {@code true} if this multimap changed
     */
    boolean remove(double key, short value);

    /**
     * Removes {@code key} and all of its values.
     *
     * @param key the key
     * @return the number of values removed
     */
    int removeAll(double key);

    /**
     * Calls {@code action} for each key and value pair, grouped by key.
     *
     * @param action the action to perform
     */
    void forEach(DoubleShortConsumer action);

    /**
     * Calls {@code action} for each key and value pair, grouped by key, until it returns {@code false}.
     *
     * @param action the action to perform
     * @return {@code true} if every call returned {@code true}
     */
    boolean forEachWhile(DoubleShortPredicate action);

    /**
     * Removes every key and value pair that {@code filter} accepts.
     *
     * @param filter returns {@code true} for pairs to remove
     * @return {@code true} if any pair was removed
     */
    boolean removeIf(DoubleShortPredicate filter);

    /**
     * Returns a stream of the distinct keys.
     *
     * @return a stream of keys
     */
    DoubleStream keyStream();

    /**
     * Removes every pair.
     */
    void clear();

    @Override
    default VectraKind kind() {
        return VectraKind.MULTIMAP;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Map.class, double.class, void.class, short.class);
    }

    /**
     * Collects entries for an unmodifiable multimap. Each builder builds once.
     */
    final class Builder {

        private Double2ShortListMultimap target;

        private Builder(Double2ShortListMultimap target) {
            this.target = target;
        }

        /**
         * Puts one entry.
         *
         * @param key the key
         * @param value the value
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder put(double key, short value) {
            target().put(key, value);
            return this;
        }

        /**
         * Puts every entry of {@code entries}.
         *
         * @param entries the entries
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder putAll(Double2ShortMultimap entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable multimap.
         *
         * @return the multimap
         * @throws IllegalStateException if this builder already built
         */
        public Double2ShortMultimap build() {
            Double2ShortMultimap built = ImmutableDouble2ShortMultimap.wrap(target());
            target = null;
            return built;
        }

        private Double2ShortListMultimap target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
