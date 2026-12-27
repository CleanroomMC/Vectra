/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.text;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.immutable.text.ImmutableSuffix2IntMap;
import com.cleanroommc.vectra.text.Suffix2IntGramMap;

import java.util.Map;
import java.util.function.ObjIntConsumer;
import java.util.stream.Stream;

/**
 * Map with string keys supporting substring searches. Matches follow {@link String#contains(CharSequence)}
 * and may appear in any order.
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 0, jdkEquivalent = Map.class, keyType = String.class,
        valueType = int.class)
public interface Suffix2IntMap extends Obj2IntMap<String> {

    /**
     * Returns an empty unmodifiable map.
     *
     * @return an empty unmodifiable map
     */
    static Suffix2IntMap of() {
        return ImmutableSuffix2IntMap.of();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable map.
     *
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static Suffix2IntMap copyOf(Obj2IntMap<? extends String> map) {
        return ImmutableSuffix2IntMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new Suffix2IntGramMap());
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
        return new Builder(new Suffix2IntGramMap(expectedSize));
    }

    /**
     * Returns a new, empty {@link Suffix2IntGramMap}.
     *
     * @return a new map
     */
    static Suffix2IntMap create() {
        return new Suffix2IntGramMap();
    }

    /**
     * Returns a new, empty {@link Suffix2IntGramMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Suffix2IntMap create(int expectedSize) {
        return new Suffix2IntGramMap(expectedSize);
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
    void forEachContaining(String part, ObjIntConsumer<? super String> action);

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

        private Suffix2IntGramMap target;

        private Builder(Suffix2IntGramMap target) {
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
        public Builder put(String key, int value) {
            Suffix2IntGramMap target = target();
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
        public Builder putAll(Obj2IntMap<? extends String> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Suffix2IntMap build() {
            Suffix2IntMap built = ImmutableSuffix2IntMap.wrap(target());
            target = null;
            return built;
        }

        private Suffix2IntGramMap target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
