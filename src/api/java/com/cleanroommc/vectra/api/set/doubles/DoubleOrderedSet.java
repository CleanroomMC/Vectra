/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.doubles;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDoubleOrderedSet;
import com.cleanroommc.vectra.set.doubles.DoubleLinkedSet;
import com.cleanroommc.vectra.set.doubles.DoubleTreeSet;

import java.util.SequencedSet;

/**
 * A {@link DoubleSet} with a defined encounter order, like {@link java.util.SequencedSet}. Iteration, streams and
 * {@code forEach} run in that order.
 */
@VectraMetadata(kind = VectraKind.SET, genericArity = 0, jdkEquivalent = SequencedSet.class,
        valueType = double.class)
public interface DoubleOrderedSet extends DoubleSet, Reversible<DoubleOrderedSet> {

    /**
     * Returns an unmodifiable set of {@code values}.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if two elements are equal
     */
    static DoubleOrderedSet of(double... values) {
        DoubleLinkedSet copy = new DoubleLinkedSet(values.length);
        for (double value : values) {
            if (!copy.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return ImmutableDoubleOrderedSet.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable set.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static DoubleOrderedSet copyOf(DoubleCollection values) {
        return ImmutableDoubleOrderedSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new DoubleLinkedSet());
    }

    /**
     * Returns a builder for an unmodifiable set, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static Builder builder(int expectedSize) {
        return new Builder(new DoubleLinkedSet(expectedSize));
    }

    /**
     * Returns a new, empty {@link DoubleLinkedSet}.
     *
     * @return a new set
     */
    static DoubleOrderedSet create() {
        return new DoubleLinkedSet();
    }

    /**
     * Returns a new, empty {@link DoubleLinkedSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static DoubleOrderedSet create(int expectedSize) {
        return new DoubleLinkedSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link DoubleTreeSet}.
     *
     * @return a new set
     */
    static DoubleSortedSet tree() {
        return new DoubleTreeSet();
    }

    /**
     * Returns a new, empty {@link DoubleTreeSet} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new set
     */
    static DoubleSortedSet tree(DoubleComparator comparator) {
        return new DoubleTreeSet(comparator);
    }

    /**
     * Returns the first element in encounter order.
     *
     * @return the first element
     * @throws java.util.NoSuchElementException if this set is empty
     */
    double firstDouble();

    /**
     * Returns the last element in encounter order.
     *
     * @return the last element
     * @throws java.util.NoSuchElementException if this set is empty
     */
    double lastDouble();

    /**
     * Removes and returns the first element in encounter order.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this set is empty
     * @throws UnsupportedOperationException if this set is unmodifiable
     */
    double removeFirstDouble();

    /**
     * Removes and returns the last element in encounter order.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this set is empty
     * @throws UnsupportedOperationException if this set is unmodifiable
     */
    double removeLastDouble();

    /**
     * Collects elements for an unmodifiable set. Each builder builds once.
     */
    final class Builder {

        private DoubleLinkedSet target;

        private Builder(DoubleLinkedSet target) {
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
        public DoubleOrderedSet build() {
            DoubleOrderedSet built = ImmutableDoubleOrderedSet.wrap(target());
            target = null;
            return built;
        }

        private DoubleLinkedSet target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
