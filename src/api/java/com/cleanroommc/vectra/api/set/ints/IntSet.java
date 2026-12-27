/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.ints;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.concurrent.ints.ConcurrentIntHashSet;
import com.cleanroommc.vectra.immutable.ints.ImmutableIntSet;
import com.cleanroommc.vectra.set.ints.IntBitSet;
import com.cleanroommc.vectra.set.ints.IntHashSet;
import com.cleanroommc.vectra.set.ints.IntLinkedSet;
import com.cleanroommc.vectra.set.ints.IntTreeSet;

import java.util.Set;

/**
 * {@link IntCollection} without duplicates.
 *
 * <p>Use {@link #create()} for unordered membership tests, {@link #linked()} for insertion order,
 * {@link #tree()} for sorted scans and neighbor searches, or {@link #concurrent()} for shared updates.
 * Use {@link #bits()} for dense, non-negative IDs.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link Set}, so a set and its {@link #asSet()} view hash alike.
 * Equality holds between Vectra sets only. Compare against a JDK set through {@code asSet().equals(other)}.
 */
public interface IntSet extends IntCollection {

    /**
     * Returns an unmodifiable set of {@code values}, as {@link Set#of(Object[])} does.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if {@code values} holds a duplicate
     */
    static IntSet of(int... values) {
        return ImmutableIntSet.of(values);
    }

    /**
     * Returns an unmodifiable set of the distinct {@code values}, as {@link Set#copyOf} does. Returns {@code values}
     * itself if it is already an unmodifiable set.
     *
     * <p>A copy of a bit set is also a bit set.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static IntSet copyOf(IntCollection values) {
        return ImmutableIntSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new IntHashSet());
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
        return new Builder(new IntHashSet(expectedSize));
    }

    /**
     * Returns a new, empty {@link ConcurrentIntHashSet}.
     *
     * @return a new set
     */
    static IntSet concurrent() {
        return new ConcurrentIntHashSet();
    }

    /**
     * Returns a new, empty {@link ConcurrentIntHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static IntSet concurrent(int expectedSize) {
        return new ConcurrentIntHashSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link IntHashSet}.
     *
     * @return a new set
     */
    static IntSet create() {
        return new IntHashSet();
    }

    /**
     * Returns a new, empty {@link IntHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static IntSet create(int expectedSize) {
        return new IntHashSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link IntLinkedSet}.
     *
     * @return a new set
     */
    static IntOrderedSet linked() {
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
    static IntOrderedSet linked(int expectedSize) {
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
     * Returns a new, empty {@link IntBitSet}.
     *
     * @return a new set
     */
    static IntSet bits() {
        return new IntBitSet();
    }

    /**
     * Returns a new, empty {@link IntBitSet} with room for values below {@code bits}.
     *
     * @param bits the number of bits to reserve
     * @return a new set
     * @throws IllegalArgumentException if {@code bits} is negative
     */
    static IntSet bits(int bits) {
        return new IntBitSet(bits);
    }

    /**
     * Returns a live, boxing {@link Set} view. Each call creates a new view.
     *
     * @return a boxing view of this set
     */
    Set<Integer> asSet();

    @Override
    default VectraKind kind() {
        return VectraKind.SET;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Set.class, void.class, void.class, int.class);
    }

    /**
     * Collects elements for an unmodifiable set. {@link #build()} hands the elements over without copying, so each
     * builder builds once.
     */
    final class Builder {

        private IntHashSet set;

        private Builder(IntHashSet set) {
            this.set = set;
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
        public IntSet build() {
            IntSet built = ImmutableIntSet.wrap(target());
            set = null;
            return built;
        }

        private IntHashSet target() {
            if (set == null) {
                throw new IllegalStateException("Builder already built");
            }
            return set;
        }

    }

}
