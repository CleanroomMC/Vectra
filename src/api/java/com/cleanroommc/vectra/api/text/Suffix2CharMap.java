/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.text;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.ObjCharConsumer;
import com.cleanroommc.vectra.api.map.objs.Obj2CharMap;
import com.cleanroommc.vectra.immutable.text.ImmutableSuffix2CharMap;
import com.cleanroommc.vectra.text.Suffix2CharGramMap;

import java.util.Map;
import java.util.stream.Stream;

/**
 * Map with string keys supporting substring searches. Matches follow {@link String#contains(CharSequence)}
 * and may appear in any order.
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 0, jdkEquivalent = Map.class,
        keyType = String.class, valueType = char.class)
public interface Suffix2CharMap extends Obj2CharMap<String> {

    /**
     * Returns an empty unmodifiable map.
     *
     * @return an empty unmodifiable map
     */
    static Suffix2CharMap of() {
        return ImmutableSuffix2CharMap.of();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable map.
     *
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static Suffix2CharMap copyOf(Obj2CharMap<? extends String> map) {
        return ImmutableSuffix2CharMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new Suffix2CharGramMap());
    }

    /**
     * Returns a builder for an unmodifiable map, sized for {@code expectedSize} entries.
     *
     * @param expectedSize the number of entries to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Builder builder(int expectedSize) {
        return new Builder(new Suffix2CharGramMap(expectedSize));
    }

    /**
     * Returns a new, empty {@link Suffix2CharGramMap}.
     *
     * @return a new map
     */
    static Suffix2CharMap create() {
        return new Suffix2CharGramMap();
    }

    /**
     * Returns a new, empty {@link Suffix2CharGramMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Suffix2CharMap create(int expectedSize) {
        return new Suffix2CharGramMap(expectedSize);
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
    void forEachContaining(String part, ObjCharConsumer<? super String> action);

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
     */
    final class Builder {

        private Suffix2CharGramMap target;

        private Builder(Suffix2CharGramMap target) {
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
         */
        public Builder put(String key, char value) {
            Suffix2CharGramMap target = target();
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
        public Builder putAll(Obj2CharMap<? extends String> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Suffix2CharMap build() {
            Suffix2CharMap built = ImmutableSuffix2CharMap.wrap(target());
            target = null;
            return built;
        }

        private Suffix2CharGramMap target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
