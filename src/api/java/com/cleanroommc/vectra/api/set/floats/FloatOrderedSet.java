/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.floats;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.function.FloatComparator;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloatOrderedSet;
import com.cleanroommc.vectra.set.floats.FloatLinkedSet;
import com.cleanroommc.vectra.set.floats.FloatTreeSet;

import java.util.SequencedSet;

/**
 * A {@link FloatSet} with a defined encounter order, like {@link java.util.SequencedSet}. Iteration, streams and
 * {@code forEach} run in that order.
 */
@VectraMetadata(kind = VectraKind.SET, genericArity = 0, jdkEquivalent = SequencedSet.class,
        valueType = float.class)
public interface FloatOrderedSet extends FloatSet, Reversible<FloatOrderedSet> {

    /**
     * Returns an unmodifiable set of {@code values}.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if two elements are equal
     */
    static FloatOrderedSet of(float... values) {
        FloatLinkedSet copy = new FloatLinkedSet(values.length);
        for (float value : values) {
            if (!copy.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return ImmutableFloatOrderedSet.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable set.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static FloatOrderedSet copyOf(FloatCollection values) {
        return ImmutableFloatOrderedSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new FloatLinkedSet());
    }

    /**
     * Returns a builder for an unmodifiable set, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static Builder builder(int expectedSize) {
        return new Builder(new FloatLinkedSet(expectedSize));
    }

    /**
     * Returns a new, empty {@link FloatLinkedSet}.
     *
     * @return a new set
     */
    static FloatOrderedSet create() {
        return new FloatLinkedSet();
    }

    /**
     * Returns a new, empty {@link FloatLinkedSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static FloatOrderedSet create(int expectedSize) {
        return new FloatLinkedSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link FloatTreeSet}.
     *
     * @return a new set
     */
    static FloatSortedSet tree() {
        return new FloatTreeSet();
    }

    /**
     * Returns a new, empty {@link FloatTreeSet} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new set
     */
    static FloatSortedSet tree(FloatComparator comparator) {
        return new FloatTreeSet(comparator);
    }

    /**
     * Returns the first element in encounter order.
     *
     * @return the first element
     * @throws java.util.NoSuchElementException if this set is empty
     */
    float firstFloat();

    /**
     * Returns the last element in encounter order.
     *
     * @return the last element
     * @throws java.util.NoSuchElementException if this set is empty
     */
    float lastFloat();

    /**
     * Removes and returns the first element in encounter order.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this set is empty
     * @throws UnsupportedOperationException if this set is unmodifiable
     */
    float removeFirstFloat();

    /**
     * Removes and returns the last element in encounter order.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this set is empty
     * @throws UnsupportedOperationException if this set is unmodifiable
     */
    float removeLastFloat();

    /**
     * Collects elements for an unmodifiable set. Each builder builds once.
     */
    final class Builder {

        private FloatLinkedSet target;

        private Builder(FloatLinkedSet target) {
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
        public FloatOrderedSet build() {
            FloatOrderedSet built = ImmutableFloatOrderedSet.wrap(target());
            target = null;
            return built;
        }

        private FloatLinkedSet target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
