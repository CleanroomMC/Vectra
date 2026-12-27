/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.longs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.function.LongComparator;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.longs.ImmutableLongOrderedSet;
import com.cleanroommc.vectra.set.longs.LongLinkedSet;
import com.cleanroommc.vectra.set.longs.LongTreeSet;

import java.util.SequencedSet;

/**
 * A {@link LongSet} with a defined encounter order, like {@link java.util.SequencedSet}. Iteration, streams and
 * {@code forEach} run in that order.
 */
@VectraMetadata(kind = VectraKind.SET, genericArity = 0, jdkEquivalent = SequencedSet.class,
        valueType = long.class)
public interface LongOrderedSet extends LongSet, Reversible<LongOrderedSet> {

    /**
     * Returns an unmodifiable set of {@code values}.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if two elements are equal
     */
    static LongOrderedSet of(long... values) {
        LongLinkedSet copy = new LongLinkedSet(values.length);
        for (long value : values) {
            if (!copy.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return ImmutableLongOrderedSet.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable set.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static LongOrderedSet copyOf(LongCollection values) {
        return ImmutableLongOrderedSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new LongLinkedSet());
    }

    /**
     * Returns a builder for an unmodifiable set, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static Builder builder(int expectedSize) {
        return new Builder(new LongLinkedSet(expectedSize));
    }

    /**
     * Returns a new, empty {@link LongLinkedSet}.
     *
     * @return a new set
     */
    static LongOrderedSet create() {
        return new LongLinkedSet();
    }

    /**
     * Returns a new, empty {@link LongLinkedSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static LongOrderedSet create(int expectedSize) {
        return new LongLinkedSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link LongTreeSet}.
     *
     * @return a new set
     */
    static LongSortedSet tree() {
        return new LongTreeSet();
    }

    /**
     * Returns a new, empty {@link LongTreeSet} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new set
     */
    static LongSortedSet tree(LongComparator comparator) {
        return new LongTreeSet(comparator);
    }

    /**
     * Returns the first element in encounter order.
     *
     * @return the first element
     * @throws java.util.NoSuchElementException if this set is empty
     */
    long firstLong();

    /**
     * Returns the last element in encounter order.
     *
     * @return the last element
     * @throws java.util.NoSuchElementException if this set is empty
     */
    long lastLong();

    /**
     * Removes and returns the first element in encounter order.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this set is empty
     * @throws UnsupportedOperationException if this set is unmodifiable
     */
    long removeFirstLong();

    /**
     * Removes and returns the last element in encounter order.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this set is empty
     * @throws UnsupportedOperationException if this set is unmodifiable
     */
    long removeLastLong();

    /**
     * Collects elements for an unmodifiable set. Each builder builds once.
     */
    final class Builder {

        private LongLinkedSet target;

        private Builder(LongLinkedSet target) {
            this.target = target;
        }

        /**
         * Adds {@code value}. Duplicates are ignored.
         *
         * @param value the element
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder add(long value) {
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
        public Builder addAll(long... values) {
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
        public Builder addAll(LongCollection values) {
            target().addAll(values);
            return this;
        }

        /**
         * Returns the unmodifiable set.
         *
         * @return the set
         * @throws IllegalStateException if this builder already built
         */
        public LongOrderedSet build() {
            LongOrderedSet built = ImmutableLongOrderedSet.wrap(target());
            target = null;
            return built;
        }

        private LongLinkedSet target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
