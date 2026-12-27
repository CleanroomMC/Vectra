/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.multimap.longs;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.function.LongObjConsumer;
import com.cleanroommc.vectra.api.function.LongObjPredicate;
import com.cleanroommc.vectra.immutable.longs.ImmutableLong2ObjMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2ObjListMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2ObjSetMultimap;

import java.util.Map;
import java.util.stream.LongStream;

/**
 * Map from {@code long} keys to groups of {@code V} values. A key is present while it has at least one value, and
 * {@link #size()} counts key and value pairs.
 *
 * <p>Values are compared with {@code equals} and must not be {@code null}.
 *
 * <p>Use {@link #list()} to preserve duplicates and insertion order within each group. Use {@link #set()} for
 * distinct pairs and frequent {@code containsEntry} calls. Each group uses a hash set, so membership tests
 * avoid scanning a list of values.
 *
 * <p>Two multimaps are equal when they are the same kind, list or set, and map the same keys to equal groups.
 *
 * @param <V> the value type
 */
public interface Long2ObjMultimap<V> extends Vectra {

    /**
     * Returns an empty unmodifiable multimap.
     *
     * @param <V> the value type
     * @return an empty unmodifiable multimap
     */
    static <V> Long2ObjMultimap<V> of() {
        return ImmutableLong2ObjMultimap.of();
    }

    /**
     * Returns an unmodifiable copy of {@code multimap}. Returns {@code multimap} itself if it is already
     * unmodifiable. A set multimap copies into a set multimap, any other into a list multimap.
     *
     * @param <V> the value type
     * @param multimap the entries to copy
     * @return an unmodifiable multimap containing the entries of {@code multimap}
     */
    static <V> Long2ObjMultimap<V> copyOf(Long2ObjMultimap<V> multimap) {
        return ImmutableLong2ObjMultimap.copyOf(multimap);
    }

    /**
     * Returns a builder for an unmodifiable multimap that keeps every value of a key in insertion order,
     * duplicates included.
     *
     * @param <V> the value type
     * @return a new builder
     */
    static <V> Builder<V> builder() {
        return new Builder<>(new Long2ObjListMultimap<>());
    }

    /**
     * Returns a builder for an unmodifiable multimap, sized for {@code expectedKeys} keys.
     *
     * @param <V> the value type
     * @param expectedKeys the number of keys to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <V> Builder<V> builder(int expectedKeys) {
        return new Builder<>(new Long2ObjListMultimap<>(expectedKeys));
    }

    /**
     * Returns a new, empty {@link Long2ObjListMultimap}, which keeps every value of a key in insertion order, duplicates included.
     *
     * @param <V> the value type
     * @return a new multimap
     */
    static <V> Long2ObjMultimap<V> list() {
        return new Long2ObjListMultimap<>();
    }

    /**
     * Returns a new, empty {@link Long2ObjListMultimap} sized for {@code expectedKeys} keys.
     *
     * @param <V> the value type
     * @param expectedKeys the number of keys to expect
     * @return a new multimap
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <V> Long2ObjMultimap<V> list(int expectedKeys) {
        return new Long2ObjListMultimap<>(expectedKeys);
    }

    /**
     * Returns a new, empty {@link Long2ObjSetMultimap}, which keeps each value of a key at most once.
     *
     * @param <V> the value type
     * @return a new multimap
     */
    static <V> Long2ObjMultimap<V> set() {
        return new Long2ObjSetMultimap<>();
    }

    /**
     * Returns a new, empty {@link Long2ObjSetMultimap} sized for {@code expectedKeys} keys.
     *
     * @param <V> the value type
     * @param expectedKeys the number of keys to expect
     * @return a new multimap
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <V> Long2ObjMultimap<V> set(int expectedKeys) {
        return new Long2ObjSetMultimap<>(expectedKeys);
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
    boolean containsKey(long key);

    /**
     * Returns {@code true} if {@code key} maps to {@code value}.
     *
     * @param key the key
     * @param value the value
     * @return {@code true} if the pair is present
     */
    boolean containsEntry(long key, V value);

    /**
     * Returns the number of values of {@code key}.
     *
     * @param key the key
     * @return the number of values, or {@code 0} if the key is missing
     */
    int count(long key);

    /**
     * Returns a read-only live view of the values of {@code key}. The view is empty while the key is missing.
     *
     * @param key the key
     * @return a view of the values
     */
    ObjCollection<V> get(long key);

    /**
     * Adds {@code value} to the values of {@code key}.
     *
     * @param key the key
     * @param value the value
     * @return {@code true} if this multimap changed
     */
    boolean put(long key, V value);

    /**
     * Removes one occurrence of {@code value} from the values of {@code key}.
     *
     * @param key the key
     * @param value the value
     * @return {@code true} if this multimap changed
     */
    boolean remove(long key, V value);

    /**
     * Removes {@code key} and all of its values.
     *
     * @param key the key
     * @return the number of values removed
     */
    int removeAll(long key);

    /**
     * Calls {@code action} for each key and value pair, grouped by key.
     *
     * @param action the action to perform
     */
    void forEach(LongObjConsumer<? super V> action);

    /**
     * Calls {@code action} for each key and value pair, grouped by key, until it returns {@code false}.
     *
     * @param action the action to perform
     * @return {@code true} if every call returned {@code true}
     */
    boolean forEachWhile(LongObjPredicate<? super V> action);

    /**
     * Removes every key and value pair that {@code filter} accepts.
     *
     * @param filter returns {@code true} for pairs to remove
     * @return {@code true} if any pair was removed
     */
    boolean removeIf(LongObjPredicate<? super V> filter);

    /**
     * Returns a stream of the distinct keys.
     *
     * @return a stream of keys
     */
    LongStream keyStream();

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
        return new Type(Map.class, long.class, void.class, Object.class);
    }

    /**
     * Collects entries for an unmodifiable multimap. Each builder builds once.
     *
     * @param <V> the value type
     */
    final class Builder<V> {

        private Long2ObjListMultimap<V> target;

        private Builder(Long2ObjListMultimap<V> target) {
            this.target = target;
        }

        /**
         * Puts one entry.
         *
         * @param key the key
         * @param value the value
         * @return this builder
         * @throws IllegalStateException if this builder already built
         * @throws NullPointerException if {@code key} or {@code value} is {@code null}
         */
        public Builder<V> put(long key, V value) {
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
        public Builder<V> putAll(Long2ObjMultimap<V> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable multimap.
         *
         * @return the multimap
         * @throws IllegalStateException if this builder already built
         */
        public Long2ObjMultimap<V> build() {
            Long2ObjMultimap<V> built = ImmutableLong2ObjMultimap.wrap(target());
            target = null;
            return built;
        }

        private Long2ObjListMultimap<V> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
