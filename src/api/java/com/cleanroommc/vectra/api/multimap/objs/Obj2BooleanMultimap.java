/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.multimap.objs;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.function.ObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjBooleanPredicate;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2BooleanMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2BooleanListMultimap;

import java.util.Map;
import java.util.stream.Stream;

/**
 * Map from {@code K} keys to groups of {@code boolean} values. A key is present while it has at least one value, and
 * {@link #size()} counts key and value pairs.
 *
 * <p>Keys are compared with {@code equals} and must not be {@code null}.
 *
 * <p>Use {@link #list()} to preserve duplicates and insertion order within each group. Two multimaps are
 * equal when they map the same keys to equal lists.
 *
 * @param <K> the key type
 */
public interface Obj2BooleanMultimap<K> extends Vectra {

    /**
     * Returns an empty unmodifiable multimap.
     *
     * @param <K> the key type
     * @return an empty unmodifiable multimap
     */
    static <K> Obj2BooleanMultimap<K> of() {
        return ImmutableObj2BooleanMultimap.of();
    }

    /**
     * Returns an unmodifiable copy of {@code multimap}. Returns {@code multimap} itself if it is already
     * unmodifiable.
     *
     * @param <K> the key type
     * @param multimap the entries to copy
     * @return an unmodifiable multimap containing the entries of {@code multimap}
     */
    static <K> Obj2BooleanMultimap<K> copyOf(Obj2BooleanMultimap<K> multimap) {
        return ImmutableObj2BooleanMultimap.copyOf(multimap);
    }

    /**
     * Returns a builder for an unmodifiable multimap that keeps every value of a key in insertion order,
     * duplicates included.
     *
     * @param <K> the key type
     * @return a new builder
     */
    static <K> Builder<K> builder() {
        return new Builder<>(new Obj2BooleanListMultimap<>());
    }

    /**
     * Returns a builder for an unmodifiable multimap, sized for {@code expectedKeys} keys.
     *
     * @param <K> the key type
     * @param expectedKeys the number of keys to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K> Builder<K> builder(int expectedKeys) {
        return new Builder<>(new Obj2BooleanListMultimap<>(expectedKeys));
    }

    /**
     * Returns a new, empty {@link Obj2BooleanListMultimap}, which keeps every value of a key in insertion order, duplicates included.
     *
     * @param <K> the key type
     * @return a new multimap
     */
    static <K> Obj2BooleanMultimap<K> list() {
        return new Obj2BooleanListMultimap<>();
    }

    /**
     * Returns a new, empty {@link Obj2BooleanListMultimap} sized for {@code expectedKeys} keys.
     *
     * @param <K> the key type
     * @param expectedKeys the number of keys to expect
     * @return a new multimap
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K> Obj2BooleanMultimap<K> list(int expectedKeys) {
        return new Obj2BooleanListMultimap<>(expectedKeys);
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
    boolean containsKey(K key);

    /**
     * Returns {@code true} if {@code key} maps to {@code value}.
     *
     * @param key the key
     * @param value the value
     * @return {@code true} if the pair is present
     */
    boolean containsEntry(K key, boolean value);

    /**
     * Returns the number of values of {@code key}.
     *
     * @param key the key
     * @return the number of values, or {@code 0} if the key is missing
     */
    int count(K key);

    /**
     * Returns a read-only live view of the values of {@code key}. The view is empty while the key is missing.
     *
     * @param key the key
     * @return a view of the values
     */
    BooleanCollection get(K key);

    /**
     * Adds {@code value} to the values of {@code key}.
     *
     * @param key the key
     * @param value the value
     * @return {@code true} if this multimap changed
     */
    boolean put(K key, boolean value);

    /**
     * Removes one occurrence of {@code value} from the values of {@code key}.
     *
     * @param key the key
     * @param value the value
     * @return {@code true} if this multimap changed
     */
    boolean remove(K key, boolean value);

    /**
     * Removes {@code key} and all of its values.
     *
     * @param key the key
     * @return the number of values removed
     */
    int removeAll(K key);

    /**
     * Calls {@code action} for each key and value pair, grouped by key.
     *
     * @param action the action to perform
     */
    void forEach(ObjBooleanConsumer<? super K> action);

    /**
     * Calls {@code action} for each key and value pair, grouped by key, until it returns {@code false}.
     *
     * @param action the action to perform
     * @return {@code true} if every call returned {@code true}
     */
    boolean forEachWhile(ObjBooleanPredicate<? super K> action);

    /**
     * Removes every key and value pair that {@code filter} accepts.
     *
     * @param filter returns {@code true} for pairs to remove
     * @return {@code true} if any pair was removed
     */
    boolean removeIf(ObjBooleanPredicate<? super K> filter);

    /**
     * Returns a stream of the distinct keys.
     *
     * @return a stream of keys
     */
    Stream<K> keyStream();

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
        return new Type(Map.class, Object.class, void.class, boolean.class);
    }

    /**
     * Collects entries for an unmodifiable multimap. Each builder builds once.
     *
     * @param <K> the key type
     */
    final class Builder<K> {

        private Obj2BooleanListMultimap<K> target;

        private Builder(Obj2BooleanListMultimap<K> target) {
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
        public Builder<K> put(K key, boolean value) {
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
        public Builder<K> putAll(Obj2BooleanMultimap<K> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable multimap.
         *
         * @return the multimap
         * @throws IllegalStateException if this builder already built
         */
        public Obj2BooleanMultimap<K> build() {
            Obj2BooleanMultimap<K> built = ImmutableObj2BooleanMultimap.wrap(target());
            target = null;
            return built;
        }

        private Obj2BooleanListMultimap<K> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
