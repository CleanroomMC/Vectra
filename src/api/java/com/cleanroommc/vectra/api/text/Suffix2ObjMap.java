/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.text;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.immutable.text.ImmutableSuffix2ObjMap;
import com.cleanroommc.vectra.text.Suffix2ObjGramMap;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

/**
 * Map with string keys supporting substring searches. Matches follow {@link String#contains(CharSequence)}
 * and may appear in any order.
 *
 * @param <V> the value type
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 1, jdkEquivalent = Map.class, keyType = String.class,
        valueType = Object.class)
public interface Suffix2ObjMap<V> extends Obj2ObjMap<String, V> {

    /**
     * Returns an empty unmodifiable map.
     *
     * @param <V> the value type
     * @return an empty unmodifiable map
     */
    static <V> Suffix2ObjMap<V> of() {
        return ImmutableSuffix2ObjMap.of();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable map.
     *
     * @param <V> the value type
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static <V> Suffix2ObjMap<V> copyOf(Obj2ObjMap<? extends String, ? extends V> map) {
        return ImmutableSuffix2ObjMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @param <V> the value type
     * @return a new builder
     */
    static <V> Builder<V> builder() {
        return new Builder<>(new Suffix2ObjGramMap<>());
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
        return new Builder<>(new Suffix2ObjGramMap<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link Suffix2ObjGramMap}.
     *
     * @param <V> the value type
     * @return a new map
     */
    static <V> Suffix2ObjMap<V> create() {
        return new Suffix2ObjGramMap<>();
    }

    /**
     * Returns a new, empty {@link Suffix2ObjGramMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param <V> the value type
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <V> Suffix2ObjMap<V> create(int expectedSize) {
        return new Suffix2ObjGramMap<>(expectedSize);
    }

    /**
     * Returns {@code true} if any key contains {@code part}.
     *
     * @param part the part to search for
     * @return {@code true} if a key matches
     */
    boolean anyContains(String part);

    /**
     * Returns the number of keys that contain {@code part}.
     *
     * @param part the part to search for
     * @return the number of matching keys
     */
    int countContaining(String part);

    /**
     * Calls {@code action} for each entry whose key contains {@code part}.
     *
     * @param part the part to search for
     * @param action the action to perform
     */
    void forEachContaining(String part, BiConsumer<? super String, ? super V> action);

    /**
     * Returns the keys that contain {@code part}, collected when this method is called.
     *
     * @param part the part to search for
     * @return a stream of the matching keys
     */
    default Stream<String> keysContaining(String part) {
        Stream.Builder<String> out = Stream.builder();
        forEachContaining(part, (key, value) -> out.add(key));
        return out.build();
    }

    /**
     * Collects entries for an unmodifiable map. Each builder builds once.
     *
     * @param <V> the value type
     */
    final class Builder<V> {

        private Suffix2ObjGramMap<V> target;

        private Builder(Suffix2ObjGramMap<V> target) {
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
            Suffix2ObjGramMap<V> target = target();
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
        public Suffix2ObjMap<V> build() {
            Suffix2ObjMap<V> built = ImmutableSuffix2ObjMap.wrap(target());
            target = null;
            return built;
        }

        private Suffix2ObjGramMap<V> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
