/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.doubles;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.concurrent.doubles.ConcurrentDoubleHashSet;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDoubleSet;
import com.cleanroommc.vectra.set.doubles.DoubleHashSet;
import com.cleanroommc.vectra.set.doubles.DoubleLinkedSet;
import com.cleanroommc.vectra.set.doubles.DoubleTreeSet;

import java.util.Set;

/**
 * {@link DoubleCollection} without duplicates.
 *
 * <p>Use {@link #create()} for unordered membership tests, {@link #linked()} for insertion order,
 * {@link #tree()} for sorted scans and neighbor searches, or {@link #concurrent()} for shared updates.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link Set}, so a set and its {@link #asSet()} view hash alike.
 * Equality holds between Vectra sets only. Compare against a JDK set through {@code asSet().equals(other)}.
 */
public interface DoubleSet extends DoubleCollection {

    /**
     * Returns an unmodifiable set of {@code values}, as {@link Set#of(Object[])} does.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if {@code values} holds a duplicate
     */
    static DoubleSet of(double... values) {
        return ImmutableDoubleSet.of(values);
    }

    /**
     * Returns an unmodifiable set of the distinct {@code values}, as {@link Set#copyOf} does. Returns {@code values}
     * itself if it is already an unmodifiable set.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static DoubleSet copyOf(DoubleCollection values) {
        return ImmutableDoubleSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new DoubleHashSet());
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
        return new Builder(new DoubleHashSet(expectedSize));
    }

    /**
     * Returns a new, empty {@link ConcurrentDoubleHashSet}.
     *
     * @return a new set
     */
    static DoubleSet concurrent() {
        return new ConcurrentDoubleHashSet();
    }

    /**
     * Returns a new, empty {@link ConcurrentDoubleHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static DoubleSet concurrent(int expectedSize) {
        return new ConcurrentDoubleHashSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link DoubleHashSet}.
     *
     * @return a new set
     */
    static DoubleSet create() {
        return new DoubleHashSet();
    }

    /**
     * Returns a new, empty {@link DoubleHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static DoubleSet create(int expectedSize) {
        return new DoubleHashSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link DoubleLinkedSet}.
     *
     * @return a new set
     */
    static DoubleOrderedSet linked() {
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
    static DoubleOrderedSet linked(int expectedSize) {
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
     * Returns a live, boxing {@link Set} view. Each call creates a new view.
     *
     * @return a boxing view of this set
     */
    Set<Double> asSet();

    @Override
    default VectraKind kind() {
        return VectraKind.SET;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Set.class, void.class, void.class, double.class);
    }

    /**
     * Collects elements for an unmodifiable set. {@link #build()} hands the elements over without copying, so each
     * builder builds once.
     */
    final class Builder {

        private DoubleHashSet set;

        private Builder(DoubleHashSet set) {
            this.set = set;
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
        public DoubleSet build() {
            DoubleSet built = ImmutableDoubleSet.wrap(target());
            set = null;
            return built;
        }

        private DoubleHashSet target() {
            if (set == null) {
                throw new IllegalStateException("Builder already built");
            }
            return set;
        }

    }

}
