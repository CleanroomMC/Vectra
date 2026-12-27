/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.floats;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.function.FloatComparator;
import com.cleanroommc.vectra.concurrent.floats.ConcurrentFloatHashSet;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloatSet;
import com.cleanroommc.vectra.set.floats.FloatHashSet;
import com.cleanroommc.vectra.set.floats.FloatLinkedSet;
import com.cleanroommc.vectra.set.floats.FloatTreeSet;

import java.util.Set;

/**
 * {@link FloatCollection} without duplicates.
 *
 * <p>Use {@link #create()} for unordered membership tests, {@link #linked()} for insertion order,
 * {@link #tree()} for sorted scans and neighbor searches, or {@link #concurrent()} for shared updates.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link Set}, so a set and its {@link #asSet()} view hash alike.
 * Equality holds between Vectra sets only. Compare against a JDK set through {@code asSet().equals(other)}.
 */
public interface FloatSet extends FloatCollection {

    /**
     * Returns an unmodifiable set of {@code values}, as {@link Set#of(Object[])} does.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if {@code values} holds a duplicate
     */
    static FloatSet of(float... values) {
        return ImmutableFloatSet.of(values);
    }

    /**
     * Returns an unmodifiable set of the distinct {@code values}, as {@link Set#copyOf} does. Returns {@code values}
     * itself if it is already an unmodifiable set.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static FloatSet copyOf(FloatCollection values) {
        return ImmutableFloatSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new FloatHashSet());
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
        return new Builder(new FloatHashSet(expectedSize));
    }

    /**
     * Returns a new, empty {@link ConcurrentFloatHashSet}.
     *
     * @return a new set
     */
    static FloatSet concurrent() {
        return new ConcurrentFloatHashSet();
    }

    /**
     * Returns a new, empty {@link ConcurrentFloatHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static FloatSet concurrent(int expectedSize) {
        return new ConcurrentFloatHashSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link FloatHashSet}.
     *
     * @return a new set
     */
    static FloatSet create() {
        return new FloatHashSet();
    }

    /**
     * Returns a new, empty {@link FloatHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static FloatSet create(int expectedSize) {
        return new FloatHashSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link FloatLinkedSet}.
     *
     * @return a new set
     */
    static FloatOrderedSet linked() {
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
    static FloatOrderedSet linked(int expectedSize) {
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
     * Returns a live, boxing {@link Set} view. Each call creates a new view.
     *
     * @return a boxing view of this set
     */
    Set<Float> asSet();

    @Override
    default VectraKind kind() {
        return VectraKind.SET;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Set.class, void.class, void.class, float.class);
    }

    /**
     * Collects elements for an unmodifiable set. {@link #build()} hands the elements over without copying, so each
     * builder builds once.
     */
    final class Builder {

        private FloatHashSet set;

        private Builder(FloatHashSet set) {
            this.set = set;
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
        public FloatSet build() {
            FloatSet built = ImmutableFloatSet.wrap(target());
            set = null;
            return built;
        }

        private FloatHashSet target() {
            if (set == null) {
                throw new IllegalStateException("Builder already built");
            }
            return set;
        }

    }

}
