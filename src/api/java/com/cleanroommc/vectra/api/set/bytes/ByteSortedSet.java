/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.bytes;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.function.ByteComparator;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.immutable.bytes.ImmutableByteSortedSet;
import com.cleanroommc.vectra.set.bytes.ByteTreeSet;

import java.util.NavigableSet;

/**
 * A {@link ByteOrderedSet} whose encounter order is the ascending order of its elements, like
 * {@link java.util.NavigableSet}. The order is the natural order of the elements, or the order of
 * {@link #comparator()}.
 */
@VectraMetadata(kind = VectraKind.SET, genericArity = 0, jdkEquivalent = NavigableSet.class, valueType = byte.class)
public interface ByteSortedSet extends ByteOrderedSet, ComparatorOrdered<ByteComparator> {

    /**
     * Returns an unmodifiable set of {@code values} in natural order.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if two elements are equal
     */
    static ByteSortedSet of(byte... values) {
        ByteTreeSet copy = new ByteTreeSet();
        for (byte value : values) {
            if (!copy.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return ImmutableByteSortedSet.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable set. A sorted source keeps its comparator.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static ByteSortedSet copyOf(ByteCollection values) {
        return ImmutableByteSortedSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set in natural order.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new ByteTreeSet());
    }

    /**
     * Returns a builder for an unmodifiable set ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new builder
     */
    static Builder builder(ByteComparator comparator) {
        return new Builder(new ByteTreeSet(comparator));
    }

    /**
     * Returns a new, empty {@link ByteTreeSet}.
     *
     * @return a new set
     */
    static ByteSortedSet create() {
        return new ByteTreeSet();
    }

    /**
     * Returns a new, empty {@link ByteTreeSet} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new set
     */
    static ByteSortedSet create(ByteComparator comparator) {
        return new ByteTreeSet(comparator);
    }

    /**
     * Returns the greatest element less than or equal to {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    byte floor(byte value, byte fallback);

    /**
     * Returns the least element greater than or equal to {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    byte ceiling(byte value, byte fallback);

    /**
     * Returns the greatest element strictly less than {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    byte lower(byte value, byte fallback);

    /**
     * Returns the least element strictly greater than {@code value}, or {@code fallback} if there is none.
     *
     * @param value the value to search from
     * @param fallback the value to return if no element matches
     * @return the matching element, or {@code fallback}
     */
    byte higher(byte value, byte fallback);

    /**
     * Returns the comparator that orders the elements, or {@code null} if they use their natural order.
     *
     * @return the comparator, or {@code null}
     */
    @Override
    ByteComparator comparator();

    /**
     * Returns a live view in descending order. Its navigation methods search in that order too, so its
     * {@code floor} is this set's {@code ceiling}.
     *
     * @return a reversed view of this set
     */
    @Override
    ByteSortedSet reversed();

    /**
     * Collects elements for an unmodifiable set. Each builder builds once.
     */
    final class Builder {

        private ByteTreeSet target;

        private Builder(ByteTreeSet target) {
            this.target = target;
        }

        /**
         * Adds {@code value}. Duplicates are ignored.
         *
         * @param value the element
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder add(byte value) {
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
        public Builder addAll(byte... values) {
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
        public Builder addAll(ByteCollection values) {
            target().addAll(values);
            return this;
        }

        /**
         * Returns the unmodifiable set.
         *
         * @return the set
         * @throws IllegalStateException if this builder already built
         */
        public ByteSortedSet build() {
            ByteSortedSet built = ImmutableByteSortedSet.wrap(target());
            target = null;
            return built;
        }

        private ByteTreeSet target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
