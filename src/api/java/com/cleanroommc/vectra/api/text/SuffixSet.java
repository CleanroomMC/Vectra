/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.text;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.immutable.text.ImmutableSuffixSet;
import com.cleanroommc.vectra.text.SuffixGramSet;

import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * String set supporting substring searches. Matches follow {@link String#contains(CharSequence)}
 * and may appear in any order.
 */
@VectraMetadata(kind = VectraKind.SET, genericArity = 0, jdkEquivalent = Set.class,
        valueType = String.class)
public interface SuffixSet extends ObjSet<String> {

    /**
     * Returns an unmodifiable set of {@code values}.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if two elements are equal
     * @throws NullPointerException if any element is {@code null}
     */
    static SuffixSet of(String... values) {
        SuffixGramSet copy = new SuffixGramSet(values.length);
        for (String value : values) {
            if (!copy.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return ImmutableSuffixSet.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable set.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static SuffixSet copyOf(ObjCollection<? extends String> values) {
        return ImmutableSuffixSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new SuffixGramSet());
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
        return new Builder(new SuffixGramSet(expectedSize));
    }

    /**
     * Returns a new, empty {@link SuffixGramSet}.
     *
     * @return a new set
     */
    static SuffixSet create() {
        return new SuffixGramSet();
    }

    /**
     * Returns a new, empty {@link SuffixGramSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static SuffixSet create(int expectedSize) {
        return new SuffixGramSet(expectedSize);
    }

    /**
     * Returns {@code true} if any element contains {@code part}.
     *
     * @param part the part to search for
     * @return {@code true} if an element matches
     */
    boolean anyContains(String part);

    /**
     * Returns the number of elements that contain {@code part}.
     *
     * @param part the part to search for
     * @return the number of matching elements
     */
    int countContaining(String part);

    /**
     * Calls {@code action} for each element that contains {@code part}.
     *
     * @param part the part to search for
     * @param action the action to perform
     */
    void forEachContaining(String part, Consumer<? super String> action);

    /**
     * Returns the elements that contain {@code part}, collected when this method is called.
     *
     * @param part the part to search for
     * @return a stream of the matching elements
     */
    default Stream<String> streamContaining(String part) {
        Stream.Builder<String> out = Stream.builder();
        forEachContaining(part, out);
        return out.build();
    }

    /**
     * Collects elements for an unmodifiable set. Each builder builds once.
     */
    final class Builder {

        private SuffixGramSet target;

        private Builder(SuffixGramSet target) {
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
        public SuffixSet build() {
            SuffixSet built = ImmutableSuffixSet.wrap(target());
            target = null;
            return built;
        }

        private SuffixGramSet target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
