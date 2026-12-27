/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.longs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.function.LongComparator;
import com.cleanroommc.vectra.concurrent.longs.ConcurrentLongHashSet;
import com.cleanroommc.vectra.immutable.longs.ImmutableLongSet;
import com.cleanroommc.vectra.set.longs.LongHashSet;
import com.cleanroommc.vectra.set.longs.LongLinkedSet;
import com.cleanroommc.vectra.set.longs.LongTreeSet;

import java.util.Set;

/**
 * {@link LongCollection} without duplicates.
 *
 * <p>Use {@link #create()} for unordered membership tests, {@link #linked()} for insertion order,
 * {@link #tree()} for sorted scans and neighbor searches, or {@link #concurrent()} for shared updates.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link Set}, so a set and its {@link #asSet()} view hash alike.
 * Equality holds between Vectra sets only. Compare against a JDK set through {@code asSet().equals(other)}.
 */
public interface LongSet extends LongCollection {

    /**
     * Returns an unmodifiable set of {@code values}, as {@link Set#of(Object[])} does.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if {@code values} holds a duplicate
     */
    static LongSet of(long... values) {
        return ImmutableLongSet.of(values);
    }

    /**
     * Returns an unmodifiable set of the distinct {@code values}, as {@link Set#copyOf} does. Returns {@code values}
     * itself if it is already an unmodifiable set.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static LongSet copyOf(LongCollection values) {
        return ImmutableLongSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new LongHashSet());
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
        return new Builder(new LongHashSet(expectedSize));
    }

    /**
     * Returns a new, empty {@link ConcurrentLongHashSet}.
     *
     * @return a new set
     */
    static LongSet concurrent() {
        return new ConcurrentLongHashSet();
    }

    /**
     * Returns a new, empty {@link ConcurrentLongHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static LongSet concurrent(int expectedSize) {
        return new ConcurrentLongHashSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link LongHashSet}.
     *
     * @return a new set
     */
    static LongSet create() {
        return new LongHashSet();
    }

    /**
     * Returns a new, empty {@link LongHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static LongSet create(int expectedSize) {
        return new LongHashSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link LongLinkedSet}.
     *
     * @return a new set
     */
    static LongOrderedSet linked() {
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
    static LongOrderedSet linked(int expectedSize) {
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
     * Returns a live, boxing {@link Set} view. Each call creates a new view.
     *
     * @return a boxing view of this set
     */
    Set<Long> asSet();

    @Override
    default VectraKind kind() {
        return VectraKind.SET;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Set.class, void.class, void.class, long.class);
    }

    /**
     * Collects elements for an unmodifiable set. {@link #build()} hands the elements over without copying, so each
     * builder builds once.
     */
    final class Builder {

        private LongHashSet set;

        private Builder(LongHashSet set) {
            this.set = set;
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
        public LongSet build() {
            LongSet built = ImmutableLongSet.wrap(target());
            set = null;
            return built;
        }

        private LongHashSet target() {
            if (set == null) {
                throw new IllegalStateException("Builder already built");
            }
            return set;
        }

    }

}
