/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.text;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.ObjBooleanConsumer;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanMap;
import com.cleanroommc.vectra.immutable.text.ImmutableSuffix2BooleanMap;
import com.cleanroommc.vectra.text.Suffix2BooleanGramMap;

import java.util.Map;
import java.util.stream.Stream;

/**
 * Map with string keys supporting substring searches. Matches follow {@link String#contains(CharSequence)}
 * and may appear in any order.
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 0, jdkEquivalent = Map.class, keyType = String.class,
        valueType = boolean.class)
public interface Suffix2BooleanMap extends Obj2BooleanMap<String> {

    /**
     * Returns an empty unmodifiable map.
     *
     * @return an empty unmodifiable map
     */
    static Suffix2BooleanMap of() {
        return ImmutableSuffix2BooleanMap.of();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable map.
     *
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static Suffix2BooleanMap copyOf(Obj2BooleanMap<? extends String> map) {
        return ImmutableSuffix2BooleanMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new Suffix2BooleanGramMap());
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
        return new Builder(new Suffix2BooleanGramMap(expectedSize));
    }

    /**
     * Returns a new, empty {@link Suffix2BooleanGramMap}.
     *
     * @return a new map
     */
    static Suffix2BooleanMap create() {
        return new Suffix2BooleanGramMap();
    }

    /**
     * Returns a new, empty {@link Suffix2BooleanGramMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Suffix2BooleanMap create(int expectedSize) {
        return new Suffix2BooleanGramMap(expectedSize);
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
    void forEachContaining(String part, ObjBooleanConsumer<? super String> action);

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

        private Suffix2BooleanGramMap target;

        private Builder(Suffix2BooleanGramMap target) {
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
        public Builder put(String key, boolean value) {
            Suffix2BooleanGramMap target = target();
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
        public Builder putAll(Obj2BooleanMap<? extends String> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Suffix2BooleanMap build() {
            Suffix2BooleanMap built = ImmutableSuffix2BooleanMap.wrap(target());
            target = null;
            return built;
        }

        private Suffix2BooleanGramMap target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
