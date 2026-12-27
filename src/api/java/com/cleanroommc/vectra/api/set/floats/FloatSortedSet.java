/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.floats;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.function.FloatComparator;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloatSortedSet;
import com.cleanroommc.vectra.set.floats.FloatTreeSet;

import java.util.NavigableSet;

/**
 * A {@link FloatOrderedSet} whose encounter order is the ascending order of its elements, like
 * {@link java.util.NavigableSet}. The order is the natural order of the elements, or the order of
 * {@link #comparator()}.
 */
@VectraMetadata(kind = VectraKind.SET, genericArity = 0, jdkEquivalent = NavigableSet.class, valueType = float.class)
public interface FloatSortedSet extends FloatOrderedSet, ComparatorOrdered<FloatComparator> {

    /**
     * Returns an unmodifiable set of {@code values} in natural order.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if two elements are equal
     */
    static FloatSortedSet of(float... values) {
        FloatTreeSet copy = new FloatTreeSet();
        for (float value : values) {
            if (!copy.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return ImmutableFloatSortedSet.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable set. A sorted source keeps its comparator.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static FloatSortedSet copyOf(FloatCollection values) {
        return ImmutableFloatSortedSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set in natural order.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new FloatTreeSet());
    }

    /**
     * Returns a builder for an unmodifiable set ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new builder
     */
    static Builder builder(FloatComparator comparator) {
        return new Builder(new FloatTreeSet(comparator));
    }

    /**
     * Returns a new, empty {@link FloatTreeSet}.
     *
     * @return a new set
     */
    static FloatSortedSet create() {
        return new FloatTreeSet();
    }

    /**
     * Returns a new, empty {@link FloatTreeSet} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new set
     */
    static FloatSortedSet create(FloatComparator comparator) {
        return new FloatTreeSet(comparator);
    }

    /**
     * Returns the greatest element less than or equal to {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    float floor(float value, float fallback);

    /**
     * Returns the least element greater than or equal to {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    float ceiling(float value, float fallback);

    /**
     * Returns the greatest element strictly less than {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    float lower(float value, float fallback);

    /**
     * Returns the least element strictly greater than {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    float higher(float value, float fallback);

    /**
     * Returns the comparator that orders the elements, or {@code null} if they use their natural order.
     *
     * @return the comparator, or {@code null}
     */
    @Override
    FloatComparator comparator();

    /**
     * Returns a live view in descending order. Its navigation methods search in that order too, so its
     * {@code floor} is this set's {@code ceiling}.
     *
     * @return a reversed view of this set
     */
    @Override
    FloatSortedSet reversed();

    /**
     * Collects elements for an unmodifiable set. Each builder builds once.
     */
    final class Builder {

        private FloatTreeSet target;

        private Builder(FloatTreeSet target) {
            this.target = target;
        }

        /**
         * Adds {@code value}. Duplicates are ignored.
         *
         * @param value the element
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder add(float value) {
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
        public Builder addAll(float... values) {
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
        public Builder addAll(FloatCollection values) {
            target().addAll(values);
            return this;
        }

        /**
         * Returns the unmodifiable set.
         *
         * @return the set
         * @throws IllegalStateException if this builder already built
         */
        public FloatSortedSet build() {
            FloatSortedSet built = ImmutableFloatSortedSet.wrap(target());
            target = null;
            return built;
        }

        private FloatTreeSet target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
