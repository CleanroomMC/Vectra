/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.multimap.objs;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.immutable.objs.ImmutableObj2ObjMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2ObjListMultimap;
import com.cleanroommc.vectra.multimap.objs.Obj2ObjSetMultimap;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.stream.Stream;

/**
 * Map from {@code K} keys to groups of {@code V} values. A key is present while it has at least one value, and
 * {@link #size()} counts key and value pairs.
 *
 * <p>Keys and values are compared with {@code equals} and must not be {@code null}.
 *
 * <p>Use {@link #list()} to preserve duplicates and insertion order within each group. Use {@link #set()} for
 * distinct pairs and frequent {@code containsEntry} calls. Each group uses a hash set, so membership tests
 * avoid scanning a list of values.
 *
 * <p>Two multimaps are equal when they are the same kind, list or set, and map the same keys to equal groups.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
public interface Obj2ObjMultimap<K, V> extends Vectra {

    /**
     * Returns an empty unmodifiable multimap.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return an empty unmodifiable multimap
     */
    static <K, V> Obj2ObjMultimap<K, V> of() {
        return ImmutableObj2ObjMultimap.of();
    }

    /**
     * Returns an unmodifiable copy of {@code multimap}. Returns {@code multimap} itself if it is already
     * unmodifiable. A set multimap copies into a set multimap, any other into a list multimap.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param multimap the entries to copy
     * @return an unmodifiable multimap containing the entries of {@code multimap}
     */
    static <K, V> Obj2ObjMultimap<K, V> copyOf(Obj2ObjMultimap<K, V> multimap) {
        return ImmutableObj2ObjMultimap.copyOf(multimap);
    }

    /**
     * Returns a builder for an unmodifiable multimap that keeps every value of a key in insertion order,
     * duplicates included.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new builder
     */
    static <K, V> Builder<K, V> builder() {
        return new Builder<>(new Obj2ObjListMultimap<>());
    }

    /**
     * Returns a builder for an unmodifiable multimap, sized for {@code expectedKeys} keys.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param expectedKeys the number of keys to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K, V> Builder<K, V> builder(int expectedKeys) {
        return new Builder<>(new Obj2ObjListMultimap<>(expectedKeys));
    }

    /**
     * Returns a new, empty {@link Obj2ObjListMultimap}, which keeps every value of a key in insertion order, duplicates included.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new multimap
     */
    static <K, V> Obj2ObjMultimap<K, V> list() {
        return new Obj2ObjListMultimap<>();
    }

    /**
     * Returns a new, empty {@link Obj2ObjListMultimap} sized for {@code expectedKeys} keys.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param expectedKeys the number of keys to expect
     * @return a new multimap
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K, V> Obj2ObjMultimap<K, V> list(int expectedKeys) {
        return new Obj2ObjListMultimap<>(expectedKeys);
    }

    /**
     * Returns a new, empty {@link Obj2ObjSetMultimap}, which keeps each value of a key at most once.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new multimap
     */
    static <K, V> Obj2ObjMultimap<K, V> set() {
        return new Obj2ObjSetMultimap<>();
    }

    /**
     * Returns a new, empty {@link Obj2ObjSetMultimap} sized for {@code expectedKeys} keys.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @param expectedKeys the number of keys to expect
     * @return a new multimap
     * @throws IllegalArgumentException if {@code expectedKeys} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <K, V> Obj2ObjMultimap<K, V> set(int expectedKeys) {
        return new Obj2ObjSetMultimap<>(expectedKeys);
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
    boolean containsEntry(K key, V value);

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
    ObjCollection<V> get(K key);

    /**
     * Adds {@code value} to the values of {@code key}.
     *
     * @param key the key
     * @param value the value
     * @return {@code true} if this multimap changed
     */
    boolean put(K key, V value);

    /**
     * Removes one occurrence of {@code value} from the values of {@code key}.
     *
     * @param key the key
     * @param value the value
     * @return {@code true} if this multimap changed
     */
    boolean remove(K key, V value);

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
    void forEach(BiConsumer<? super K, ? super V> action);

    /**
     * Calls {@code action} for each key and value pair, grouped by key, until it returns {@code false}.
     *
     * @param action the action to perform
     * @return {@code true} if every call returned {@code true}
     */
    boolean forEachWhile(BiPredicate<? super K, ? super V> action);

    /**
     * Removes every key and value pair that {@code filter} accepts.
     *
     * @param filter returns {@code true} for pairs to remove
     * @return {@code true} if any pair was removed
     */
    boolean removeIf(BiPredicate<? super K, ? super V> filter);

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
        return new Type(Map.class, Object.class, void.class, Object.class);
    }

    /**
     * Collects entries for an unmodifiable multimap. Each builder builds once.
     *
     * @param <K> the key type
     * @param <V> the value type
     */
    final class Builder<K, V> {

        private Obj2ObjListMultimap<K, V> target;

        private Builder(Obj2ObjListMultimap<K, V> target) {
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
        public Builder<K, V> put(K key, V value) {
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
        public Builder<K, V> putAll(Obj2ObjMultimap<K, V> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable multimap.
         *
         * @return the multimap
         * @throws IllegalStateException if this builder already built
         */
        public Obj2ObjMultimap<K, V> build() {
            Obj2ObjMultimap<K, V> built = ImmutableObj2ObjMultimap.wrap(target());
            target = null;
            return built;
        }

        private Obj2ObjListMultimap<K, V> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
