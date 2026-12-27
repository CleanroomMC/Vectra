/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.ints;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.ints.ImmutableIntOrderedSet;
import com.cleanroommc.vectra.set.ints.IntLinkedSet;
import com.cleanroommc.vectra.set.ints.IntTreeSet;

import java.util.SequencedSet;

/**
 * A {@link IntSet} with a defined encounter order, like {@link java.util.SequencedSet}. Iteration, streams and
 * {@code forEach} run in that order.
 */
@VectraMetadata(kind = VectraKind.SET, genericArity = 0, jdkEquivalent = SequencedSet.class,
        valueType = int.class)
public interface IntOrderedSet extends IntSet, Reversible<IntOrderedSet> {

    /**
     * Returns an unmodifiable set of {@code values}.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if two elements are equal
     */
    static IntOrderedSet of(int... values) {
        IntLinkedSet copy = new IntLinkedSet(values.length);
        for (int value : values) {
            if (!copy.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return ImmutableIntOrderedSet.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable set.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static IntOrderedSet copyOf(IntCollection values) {
        return ImmutableIntOrderedSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new IntLinkedSet());
    }

    /**
     * Returns a builder for an unmodifiable set, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static Builder builder(int expectedSize) {
        return new Builder(new IntLinkedSet(expectedSize));
    }

    /**
     * Returns a new, empty {@link IntLinkedSet}.
     *
     * @return a new set
     */
    static IntOrderedSet create() {
        return new IntLinkedSet();
    }

    /**
     * Returns a new, empty {@link IntLinkedSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static IntOrderedSet create(int expectedSize) {
        return new IntLinkedSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link IntTreeSet}.
     *
     * @return a new set
     */
    static IntSortedSet tree() {
        return new IntTreeSet();
    }

    /**
     * Returns a new, empty {@link IntTreeSet} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new set
     */
    static IntSortedSet tree(IntComparator comparator) {
        return new IntTreeSet(comparator);
    }

    /**
     * Returns the first element in encounter order.
     *
     * @return the first element
     * @throws java.util.NoSuchElementException if this set is empty
     */
    int firstInt();

    /**
     * Returns the last element in encounter order.
     *
     * @return the last element
     * @throws java.util.NoSuchElementException if this set is empty
     */
    int lastInt();

    /**
     * Removes and returns the first element in encounter order.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this set is empty
     * @throws UnsupportedOperationException if this set is unmodifiable
     */
    int removeFirstInt();

    /**
     * Removes and returns the last element in encounter order.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this set is empty
     * @throws UnsupportedOperationException if this set is unmodifiable
     */
    int removeLastInt();

    /**
     * Collects elements for an unmodifiable set. Each builder builds once.
     */
    final class Builder {

        private IntLinkedSet target;

        private Builder(IntLinkedSet target) {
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
        public IntOrderedSet build() {
            IntOrderedSet built = ImmutableIntOrderedSet.wrap(target());
            target = null;
            return built;
        }

        private IntLinkedSet target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
