/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.text;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.function.ObjByteConsumer;
import com.cleanroommc.vectra.api.map.objs.Obj2ByteMap;
import com.cleanroommc.vectra.immutable.text.ImmutablePrefix2ByteMap;
import com.cleanroommc.vectra.text.Prefix2ByteArrayMap;

import java.util.Map;
import java.util.stream.Stream;

/**
 * Map with string keys supporting prefix searches. Matches follow {@link String#startsWith(String)}
 * and may appear in any order.
 */
@VectraMetadata(kind = VectraKind.MAP, genericArity = 0, jdkEquivalent = Map.class,
        keyType = String.class, valueType = byte.class)
public interface Prefix2ByteMap extends Obj2ByteMap<String> {

    /**
     * Returns an empty unmodifiable map.
     *
     * @return an empty unmodifiable map
     */
    static Prefix2ByteMap of() {
        return ImmutablePrefix2ByteMap.of();
    }

    /**
     * Returns an unmodifiable copy of {@code map}. Returns {@code map} itself if it is already an
     * unmodifiable map.
     *
     * @param map the entries to copy
     * @return an unmodifiable map containing the entries of {@code map}
     */
    static Prefix2ByteMap copyOf(Obj2ByteMap<? extends String> map) {
        return ImmutablePrefix2ByteMap.copyOf(map);
    }

    /**
     * Returns a builder for an unmodifiable map.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new Prefix2ByteArrayMap());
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
        return new Builder(new Prefix2ByteArrayMap(expectedSize));
    }

    /**
     * Returns a new, empty {@link Prefix2ByteArrayMap}.
     *
     * @return a new map
     */
    static Prefix2ByteMap create() {
        return new Prefix2ByteArrayMap();
    }

    /**
     * Returns a new, empty {@link Prefix2ByteArrayMap} that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @return a new map
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Prefix2ByteMap create(int expectedSize) {
        return new Prefix2ByteArrayMap(expectedSize);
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
    void forEachStartingWith(String prefix, ObjByteConsumer<? super String> action);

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
     */
    final class Builder {

        private Prefix2ByteArrayMap target;

        private Builder(Prefix2ByteArrayMap target) {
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
        public Builder put(String key, byte value) {
            Prefix2ByteArrayMap target = target();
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
        public Builder putAll(Obj2ByteMap<? extends String> entries) {
            entries.forEach(this::put);
            return this;
        }

        /**
         * Returns the unmodifiable map.
         *
         * @return the map
         * @throws IllegalStateException if this builder already built
         */
        public Prefix2ByteMap build() {
            Prefix2ByteMap built = ImmutablePrefix2ByteMap.wrap(target());
            target = null;
            return built;
        }

        private Prefix2ByteArrayMap target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
