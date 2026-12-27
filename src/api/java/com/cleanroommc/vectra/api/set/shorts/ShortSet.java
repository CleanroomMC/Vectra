/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.shorts;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.function.ShortComparator;
import com.cleanroommc.vectra.concurrent.shorts.ConcurrentShortHashSet;
import com.cleanroommc.vectra.immutable.shorts.ImmutableShortSet;
import com.cleanroommc.vectra.set.shorts.ShortHashSet;
import com.cleanroommc.vectra.set.shorts.ShortLinkedSet;
import com.cleanroommc.vectra.set.shorts.ShortTreeSet;

import java.util.Set;

/**
 * {@link ShortCollection} without duplicates.
 *
 * <p>Use {@link #create()} for unordered membership tests, {@link #linked()} for insertion order,
 * {@link #tree()} for sorted scans and neighbor searches, or {@link #concurrent()} for shared updates.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link Set}, so a set and its {@link #asSet()} view hash alike.
 * Equality holds between Vectra sets only. Compare against a JDK set through {@code asSet().equals(other)}.
 */
public interface ShortSet extends ShortCollection {

    /**
     * Returns an unmodifiable set of {@code values}, as {@link Set#of(Object[])} does.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if {@code values} holds a duplicate
     */
    static ShortSet of(short... values) {
        return ImmutableShortSet.of(values);
    }

    /**
     * Returns an unmodifiable set of the distinct {@code values}, as {@link Set#copyOf} does. Returns {@code values}
     * itself if it is already an unmodifiable set.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static ShortSet copyOf(ShortCollection values) {
        return ImmutableShortSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new ShortHashSet());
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
        return new Builder(new ShortHashSet(expectedSize));
    }

    /**
     * Returns a new, empty {@link ConcurrentShortHashSet}.
     *
     * @return a new set
     */
    static ShortSet concurrent() {
        return new ConcurrentShortHashSet();
    }

    /**
     * Returns a new, empty {@link ConcurrentShortHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static ShortSet concurrent(int expectedSize) {
        return new ConcurrentShortHashSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link ShortHashSet}.
     *
     * @return a new set
     */
    static ShortSet create() {
        return new ShortHashSet();
    }

    /**
     * Returns a new, empty {@link ShortHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static ShortSet create(int expectedSize) {
        return new ShortHashSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link ShortLinkedSet}.
     *
     * @return a new set
     */
    static ShortOrderedSet linked() {
        return new ShortLinkedSet();
    }

    /**
     * Returns a new, empty {@link ShortLinkedSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static ShortOrderedSet linked(int expectedSize) {
        return new ShortLinkedSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link ShortTreeSet}.
     *
     * @return a new set
     */
    static ShortSortedSet tree() {
        return new ShortTreeSet();
    }

    /**
     * Returns a new, empty {@link ShortTreeSet} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new set
     */
    static ShortSortedSet tree(ShortComparator comparator) {
        return new ShortTreeSet(comparator);
    }

    /**
     * Returns a live, boxing {@link Set} view. Each call creates a new view.
     *
     * @return a boxing view of this set
     */
    Set<Short> asSet();

    @Override
    default VectraKind kind() {
        return VectraKind.SET;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Set.class, void.class, void.class, short.class);
    }

    /**
     * Collects elements for an unmodifiable set. {@link #build()} hands the elements over without copying, so each
     * builder builds once.
     */
    final class Builder {

        private ShortHashSet set;

        private Builder(ShortHashSet set) {
            this.set = set;
        }

        /**
         * Adds {@code value}. Duplicates are ignored.
         *
         * @param value the element
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder add(short value) {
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
        public Builder addAll(short... values) {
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
        public Builder addAll(ShortCollection values) {
            target().addAll(values);
            return this;
        }

        /**
         * Returns the unmodifiable set.
         *
         * @return the set
         * @throws IllegalStateException if this builder already built
         */
        public ShortSet build() {
            ShortSet built = ImmutableShortSet.wrap(target());
            set = null;
            return built;
        }

        private ShortHashSet target() {
            if (set == null) {
                throw new IllegalStateException("Builder already built");
            }
            return set;
        }

    }

}
