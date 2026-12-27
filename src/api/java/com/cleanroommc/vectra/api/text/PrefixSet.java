/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.text;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.immutable.text.ImmutablePrefixSet;
import com.cleanroommc.vectra.text.PrefixArraySet;

import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * String set supporting prefix searches. Matches follow {@link String#startsWith(String)}
 * and may appear in any order.
 */
@VectraMetadata(kind = VectraKind.SET, genericArity = 0, jdkEquivalent = Set.class,
        valueType = String.class)
public interface PrefixSet extends ObjSet<String> {

    /**
     * Returns an unmodifiable set of {@code values}.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if two elements are equal
     * @throws NullPointerException if any element is {@code null}
     */
    static PrefixSet of(String... values) {
        PrefixArraySet copy = new PrefixArraySet(values.length);
        for (String value : values) {
            if (!copy.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return ImmutablePrefixSet.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable set.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static PrefixSet copyOf(ObjCollection<? extends String> values) {
        return ImmutablePrefixSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new PrefixArraySet());
    }

    /**
     * Returns a builder for an unmodifiable set, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static Builder builder(int expectedSize) {
        return new Builder(new PrefixArraySet(expectedSize));
    }

    /**
     * Returns a new, empty {@link PrefixArraySet}.
     *
     * @return a new set
     */
    static PrefixSet create() {
        return new PrefixArraySet();
    }

    /**
     * Returns a new, empty {@link PrefixArraySet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static PrefixSet create(int expectedSize) {
        return new PrefixArraySet(expectedSize);
    }

    /**
     * Returns {@code true} if any element starts with {@code prefix}.
     *
     * @param prefix the prefix to search for
     * @return {@code true} if an element matches
     */
    boolean anyStartsWith(String prefix);

    /**
     * Returns the number of elements that start with {@code prefix}.
     *
     * @param prefix the prefix to search for
     * @return the number of matching elements
     */
    int countStartingWith(String prefix);

    /**
     * Calls {@code action} for each element that starts with {@code prefix}.
     *
     * @param prefix the prefix to search for
     * @param action the action to perform
     */
    void forEachStartingWith(String prefix, Consumer<? super String> action);

    /**
     * Returns the elements that start with {@code prefix}, collected when this method is called.
     *
     * @param prefix the prefix to search for
     * @return a stream of the matching elements
     */
    default Stream<String> streamStartingWith(String prefix) {
        Stream.Builder<String> out = Stream.builder();
        forEachStartingWith(prefix, out);
        return out.build();
    }

    /**
     * Returns the longest element that is a prefix of {@code text}, or {@code null} if none is.
     *
     * @param text the text to match against
     * @return the longest matching element, or {@code null}
     */
    default String longestPrefixOf(CharSequence text) {
        for (int i = text.length(); i >= 0; i--) {
            String candidate = text.subSequence(0, i).toString();
            if (contains(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * Collects elements for an unmodifiable set. Each builder builds once.
     */
    final class Builder {

        private PrefixArraySet target;

        private Builder(PrefixArraySet target) {
            this.target = target;
        }

        /**
         * Adds {@code value}. Duplicates are ignored.
         *
         * @param value the element
         * @return this builder
         * @throws IllegalStateException if this builder already built
         * @throws NullPointerException if {@code value} is {@code null}
         */
        public Builder add(String value) {
            target().add(value);
            return this;
        }

        /**
         * Adds every value in {@code values}. Duplicates are ignored.
         *
         * @param values the elements
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder addAll(ObjCollection<? extends String> values) {
            target().addAll(values);
            return this;
        }

        /**
         * Returns the unmodifiable set.
         *
         * @return the set
         * @throws IllegalStateException if this builder already built
         */
        public PrefixSet build() {
            PrefixSet built = ImmutablePrefixSet.wrap(target());
            target = null;
            return built;
        }

        private PrefixArraySet target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
