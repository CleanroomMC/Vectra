/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.text;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.immutable.text.ImmutablePrefix2ObjMap;
import com.cleanroommc.vectra.text.Prefix2ObjArrayMap;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

/**
 * Map with string keys supporting prefix searches. Matches follow {@link String#startsWith(String)}
 * and may appear in any order.
 *
 * @param <V> the value type
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 1, jdkEquivalent = Map.class, keyType = String.class,
        valueType = Object.class)
public interface Prefix2ObjMap<V> extends Obj2ObjMap<String, V> {

    /**
     * Returns an empty unmodifiable map.
     *
     * @param <V> the value type
     * @return an empty unmodifiable map
     */
    static <V> Prefix2ObjMap<V> of() {
        return ImmutablePrefix2ObjMap.of();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable map.
     *
     * @param <V> the value type
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static <V> Prefix2ObjMap<V> copyOf(Obj2ObjMap<? extends String, ? extends V> map) {
        return ImmutablePrefix2ObjMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @param <V> the value type
     * @return a new builder
     */
    static <V> Builder<V> builder() {
        return new Builder<>(new Prefix2ObjArrayMap<>());
    }

    /**
     * Returns a builder for an unmodifiable map, sized for {@code expectedSize} entries.
     *
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <V> Builder<V> builder(int expectedSize) {
        return new Builder<>(new Prefix2ObjArrayMap<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link Prefix2ObjArrayMap}.
     *
     * @param <V> the value type
     * @return a new map
     */
    static <V> Prefix2ObjMap<V> create() {
        return new Prefix2ObjArrayMap<>();
    }

    /**
     * Returns a new, empty {@link Prefix2ObjArrayMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <V> Prefix2ObjMap<V> create(int expectedSize) {
        return new Prefix2ObjArrayMap<>(expectedSize);
    }

    /**
     * Returns {@code true} if any key starts with {@code prefix}.
     *
     * @param prefix the prefix to search for
     * @return {@code true} if a key matches
     */
    boolean anyStartsWith(String prefix);

    /**
     * Returns the number of keys that start with {@code prefix}.
     *
     * @param prefix the prefix to search for
     * @return the number of matching keys
     */
    int countStartingWith(String prefix);

    /**
     * Calls {@code action} for each entry whose key starts with {@code prefix}.
     *
     * @param prefix the prefix to search for
     * @param action the action to perform
     */
    void forEachStartingWith(String prefix, BiConsumer<? super String, ? super V> action);

    /**
     * Returns the keys that start with {@code prefix}, collected when this method is called.
     *
     * @param prefix the prefix to search for
     * @return a stream of the matching keys
     */
    default Stream<String> keysStartingWith(String prefix) {
        Stream.Builder<String> out = Stream.builder();
        forEachStartingWith(prefix, (key, value) -> out.add(key));
        return out.build();
    }

    /**
     * Returns the longest key that is a prefix of {@code text}, or {@code null} if none is.
     *
     * @param text the text to match against
     * @return the longest matching key, or {@code null}
     */
    default String longestPrefixOf(CharSequence text) {
        for (int i = text.length(); i >= 0; i--) {
            String candidate = text.subSequence(0, i).toString();
            if (containsKey(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * Collects entries for an unmodifiable map. Each builder builds once.
     *
     * @param <V> the value type
     */
    final class Builder<V> {

        private Prefix2ObjArrayMap<V> target;

        private Builder(Prefix2ObjArrayMap<V> target) {
            this.target = target;
        }

        /**
         * Puts one entry.
         *
         * @param key the key
         * @param value the value
         * @return this builder
         * @throws IllegalArgumentException if {@code key} was already put
         * @throws IllegalStateException if this builder already built
         * @throws NullPointerException if {@code value} is {@code null}
         */
        public Builder<V> put(String key, V value) {
            Prefix2ObjArrayMap<V> target = target();
            int size = target.size();
            target.putIfAbsent(key, value);
            if (target.size() == size) {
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
        public Builder<V> putAll(Obj2ObjMap<? extends String, ? extends V> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Prefix2ObjMap<V> build() {
            Prefix2ObjMap<V> built = ImmutablePrefix2ObjMap.wrap(target());
            target = null;
            return built;
        }

        private Prefix2ObjArrayMap<V> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
