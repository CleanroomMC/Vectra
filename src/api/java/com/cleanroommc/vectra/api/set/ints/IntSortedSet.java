/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.ints;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.immutable.ints.ImmutableIntSortedSet;
import com.cleanroommc.vectra.set.ints.IntTreeSet;

import java.util.NavigableSet;

/**
 * A {@link IntOrderedSet} whose encounter order is the ascending order of its elements, like
 * {@link java.util.NavigableSet}. The order is the natural order of the elements, or the order of
 * {@link #comparator()}.
 */
@VectraMetadata(kind = VectraKind.SET, genericArity = 0, jdkEquivalent = NavigableSet.class, valueType = int.class)
public interface IntSortedSet extends IntOrderedSet, ComparatorOrdered<IntComparator> {

    /**
     * Returns an unmodifiable set of {@code values} in natural order.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if two elements are equal
     */
    static IntSortedSet of(int... values) {
        IntTreeSet copy = new IntTreeSet();
        for (int value : values) {
            if (!copy.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return ImmutableIntSortedSet.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable set. A sorted source keeps its comparator.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static IntSortedSet copyOf(IntCollection values) {
        return ImmutableIntSortedSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set in natural order.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new IntTreeSet());
    }

    /**
     * Returns a builder for an unmodifiable set ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new builder
     */
    static Builder builder(IntComparator comparator) {
        return new Builder(new IntTreeSet(comparator));
    }

    /**
     * Returns a new, empty {@link IntTreeSet}.
     *
     * @return a new set
     */
    static IntSortedSet create() {
        return new IntTreeSet();
    }

    /**
     * Returns a new, empty {@link IntTreeSet} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new set
     */
    static IntSortedSet create(IntComparator comparator) {
        return new IntTreeSet(comparator);
    }

    /**
     * Returns the greatest element less than or equal to {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    int floor(int value, int fallback);

    /**
     * Returns the least element greater than or equal to {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    int ceiling(int value, int fallback);

    /**
     * Returns the greatest element strictly less than {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    int lower(int value, int fallback);

    /**
     * Returns the least element strictly greater than {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    int higher(int value, int fallback);

    /**
     * Returns the comparator that orders the elements, or {@code null} if they use their natural order.
     *
     * @return the comparator, or {@code null}
     */
    @Override
    IntComparator comparator();

    /**
     * Returns a live view in descending order. Its navigation methods search in that order too, so its
     * {@code floor} is this set's {@code ceiling}.
     *
     * @return a reversed view of this set
     */
    @Override
    IntSortedSet reversed();

    /**
     * Collects elements for an unmodifiable set. Each builder builds once.
     */
    final class Builder {

        private IntTreeSet target;

        private Builder(IntTreeSet target) {
            this.target = target;
        }

        /**
         * Adds {@code value}. Duplicates are ignored.
         *
         * @param value the element
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder add(int value) {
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
        public Builder addAll(int... values) {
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
        public Builder addAll(IntCollection values) {
            target().addAll(values);
            return this;
        }

        /**
         * Returns the unmodifiable set.
         *
         * @return the set
         * @throws IllegalStateException if this builder already built
         */
        public IntSortedSet build() {
            IntSortedSet built = ImmutableIntSortedSet.wrap(target());
            target = null;
            return built;
        }

        private IntTreeSet target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
