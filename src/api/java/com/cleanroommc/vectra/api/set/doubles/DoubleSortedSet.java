/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.doubles;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDoubleSortedSet;
import com.cleanroommc.vectra.set.doubles.DoubleTreeSet;

import java.util.NavigableSet;

/**
 * A {@link DoubleOrderedSet} whose encounter order is the ascending order of its elements, like
 * {@link java.util.NavigableSet}. The order is the natural order of the elements, or the order of
 * {@link #comparator()}.
 */
@VectraMetadata(kind = VectraKind.SET, genericArity = 0, jdkEquivalent = NavigableSet.class, valueType = double.class)
public interface DoubleSortedSet extends DoubleOrderedSet, ComparatorOrdered<DoubleComparator> {

    /**
     * Returns an unmodifiable set of {@code values} in natural order.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if two elements are equal
     */
    static DoubleSortedSet of(double... values) {
        DoubleTreeSet copy = new DoubleTreeSet();
        for (double value : values) {
            if (!copy.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return ImmutableDoubleSortedSet.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable set. A sorted source keeps its comparator.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static DoubleSortedSet copyOf(DoubleCollection values) {
        return ImmutableDoubleSortedSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set in natural order.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new DoubleTreeSet());
    }

    /**
     * Returns a builder for an unmodifiable set ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new builder
     */
    static Builder builder(DoubleComparator comparator) {
        return new Builder(new DoubleTreeSet(comparator));
    }

    /**
     * Returns a new, empty {@link DoubleTreeSet}.
     *
     * @return a new set
     */
    static DoubleSortedSet create() {
        return new DoubleTreeSet();
    }

    /**
     * Returns a new, empty {@link DoubleTreeSet} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new set
     */
    static DoubleSortedSet create(DoubleComparator comparator) {
        return new DoubleTreeSet(comparator);
    }

    /**
     * Returns the greatest element less than or equal to {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    double floor(double value, double fallback);

    /**
     * Returns the least element greater than or equal to {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    double ceiling(double value, double fallback);

    /**
     * Returns the greatest element strictly less than {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    double lower(double value, double fallback);

    /**
     * Returns the least element strictly greater than {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    double higher(double value, double fallback);

    /**
     * Returns the comparator that orders the elements, or {@code null} if they use their natural order.
     *
     * @return the comparator, or {@code null}
     */
    @Override
    DoubleComparator comparator();

    /**
     * Returns a live view in descending order. Its navigation methods search in that order too, so its
     * {@code floor} is this set's {@code ceiling}.
     *
     * @return a reversed view of this set
     */
    @Override
    DoubleSortedSet reversed();

    /**
     * Collects elements for an unmodifiable set. Each builder builds once.
     */
    final class Builder {

        private DoubleTreeSet target;

        private Builder(DoubleTreeSet target) {
            this.target = target;
        }

        /**
         * Adds {@code value}. Duplicates are ignored.
         *
         * @param value the element
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder add(double value) {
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
        public Builder addAll(double... values) {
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
        public Builder addAll(DoubleCollection values) {
            target().addAll(values);
            return this;
        }

        /**
         * Returns the unmodifiable set.
         *
         * @return the set
         * @throws IllegalStateException if this builder already built
         */
        public DoubleSortedSet build() {
            DoubleSortedSet built = ImmutableDoubleSortedSet.wrap(target());
            target = null;
            return built;
        }

        private DoubleTreeSet target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
