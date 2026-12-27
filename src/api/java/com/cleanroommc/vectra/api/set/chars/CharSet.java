/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.chars;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.function.CharComparator;
import com.cleanroommc.vectra.concurrent.chars.ConcurrentCharHashSet;
import com.cleanroommc.vectra.immutable.chars.ImmutableCharSet;
import com.cleanroommc.vectra.set.chars.CharHashSet;
import com.cleanroommc.vectra.set.chars.CharLinkedSet;
import com.cleanroommc.vectra.set.chars.CharTreeSet;

import java.util.Set;

/**
 * {@link CharCollection} without duplicates.
 *
 * <p>Use {@link #create()} for unordered membership tests, {@link #linked()} for insertion order,
 * {@link #tree()} for sorted scans and neighbor searches, or {@link #concurrent()} for shared updates.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link Set}, so a set and its {@link #asSet()} view hash alike.
 * Equality holds between Vectra sets only. Compare against a JDK set through {@code asSet().equals(other)}.
 */
public interface CharSet extends CharCollection {

    /**
     * Returns an unmodifiable set of {@code values}, as {@link Set#of(Object[])} does.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if {@code values} holds a duplicate
     */
    static CharSet of(char... values) {
        return ImmutableCharSet.of(values);
    }

    /**
     * Returns an unmodifiable set of the distinct {@code values}, as {@link Set#copyOf} does. Returns {@code values}
     * itself if it is already an unmodifiable set.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static CharSet copyOf(CharCollection values) {
        return ImmutableCharSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new CharHashSet());
    }

    /**
     * Returns a builder for an unmodifiable set, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static Builder builder(int expectedSize) {
        return new Builder(new CharHashSet(expectedSize));
    }

    /**
     * Returns a new, empty {@link ConcurrentCharHashSet}.
     *
     * @return a new set
     */
    static CharSet concurrent() {
        return new ConcurrentCharHashSet();
    }

    /**
     * Returns a new, empty {@link ConcurrentCharHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static CharSet concurrent(int expectedSize) {
        return new ConcurrentCharHashSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link CharHashSet}.
     *
     * @return a new set
     */
    static CharSet create() {
        return new CharHashSet();
    }

    /**
     * Returns a new, empty {@link CharHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static CharSet create(int expectedSize) {
        return new CharHashSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link CharLinkedSet}.
     *
     * @return a new set
     */
    static CharOrderedSet linked() {
        return new CharLinkedSet();
    }

    /**
     * Returns a new, empty {@link CharLinkedSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static CharOrderedSet linked(int expectedSize) {
        return new CharLinkedSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link CharTreeSet}.
     *
     * @return a new set
     */
    static CharSortedSet tree() {
        return new CharTreeSet();
    }

    /**
     * Returns a new, empty {@link CharTreeSet} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new set
     */
    static CharSortedSet tree(CharComparator comparator) {
        return new CharTreeSet(comparator);
    }

    /**
     * Returns a live, boxing {@link Set} view. Each call creates a new view.
     *
     * @return a boxing view of this set
     */
    Set<Character> asSet();

    @Override
    default VectraKind kind() {
        return VectraKind.SET;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Set.class, void.class, void.class, char.class);
    }

    /**
     * Collects elements for an unmodifiable set. {@link #build()} hands the elements over without copying, so each
     * builder builds once.
     */
    final class Builder {

        private CharHashSet set;

        private Builder(CharHashSet set) {
            this.set = set;
        }

        /**
         * Adds {@code value}. Duplicates are ignored.
         *
         * @param value the element
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder add(char value) {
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
        public Builder addAll(char... values) {
            target().addAll(values);
            return this;
        }

        /**
         * Adds every value in {@code values}. Duplicates are ignored.
         *
         * @param values the elements
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder addAll(CharCollection values) {
            target().addAll(values);
            return this;
        }

        /**
         * Returns the unmodifiable set.
         *
         * @return the set
         * @throws IllegalStateException if this builder already built
         */
        public CharSet build() {
            CharSet built = ImmutableCharSet.wrap(target());
            set = null;
            return built;
        }

        private CharHashSet target() {
            if (set == null) {
                throw new IllegalStateException("Builder already built");
            }
            return set;
        }

    }

}
