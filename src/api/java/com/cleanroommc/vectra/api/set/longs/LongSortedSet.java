/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.longs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.function.LongComparator;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.immutable.longs.ImmutableLongSortedSet;
import com.cleanroommc.vectra.set.longs.LongTreeSet;

import java.util.NavigableSet;

/**
 * A {@link LongOrderedSet} whose encounter order is the ascending order of its elements, like
 * {@link java.util.NavigableSet}. The order is the natural order of the elements, or the order of
 * {@link #comparator()}.
 */
@VectraMetadata(kind = VectraKind.SET, genericArity = 0, jdkEquivalent = NavigableSet.class, valueType = long.class)
public interface LongSortedSet extends LongOrderedSet, ComparatorOrdered<LongComparator> {

    /**
     * Returns an unmodifiable set of {@code values} in natural order.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if two elements are equal
     */
    static LongSortedSet of(long... values) {
        LongTreeSet copy = new LongTreeSet();
        for (long value : values) {
            if (!copy.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return ImmutableLongSortedSet.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable set. A sorted source keeps its comparator.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static LongSortedSet copyOf(LongCollection values) {
        return ImmutableLongSortedSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set in natural order.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new LongTreeSet());
    }

    /**
     * Returns a builder for an unmodifiable set ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new builder
     */
    static Builder builder(LongComparator comparator) {
        return new Builder(new LongTreeSet(comparator));
    }

    /**
     * Returns a new, empty {@link LongTreeSet}.
     *
     * @return a new set
     */
    static LongSortedSet create() {
        return new LongTreeSet();
    }

    /**
     * Returns a new, empty {@link LongTreeSet} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new set
     */
    static LongSortedSet create(LongComparator comparator) {
        return new LongTreeSet(comparator);
    }

    /**
     * Returns the greatest element less than or equal to {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    long floor(long value, long fallback);

    /**
     * Returns the least element greater than or equal to {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    long ceiling(long value, long fallback);

    /**
     * Returns the greatest element strictly less than {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    long lower(long value, long fallback);

    /**
     * Returns the least element strictly greater than {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    long higher(long value, long fallback);

    /**
     * Returns the comparator that orders the elements, or {@code null} if they use their natural order.
     *
     * @return the comparator, or {@code null}
     */
    @Override
    LongComparator comparator();

    /**
     * Returns a live view in descending order. Its navigation methods search in that order too, so its
     * {@code floor} is this set's {@code ceiling}.
     *
     * @return a reversed view of this set
     */
    @Override
    LongSortedSet reversed();

    /**
     * Collects elements for an unmodifiable set. Each builder builds once.
     */
    final class Builder {

        private LongTreeSet target;

        private Builder(LongTreeSet target) {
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
        public LongSortedSet build() {
            LongSortedSet built = ImmutableLongSortedSet.wrap(target());
            target = null;
            return built;
        }

        private LongTreeSet target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
