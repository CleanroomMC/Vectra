/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.bytes;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.function.ByteComparator;
import com.cleanroommc.vectra.concurrent.bytes.ConcurrentByteHashSet;
import com.cleanroommc.vectra.immutable.bytes.ImmutableByteSet;
import com.cleanroommc.vectra.set.bytes.ByteHashSet;
import com.cleanroommc.vectra.set.bytes.ByteLinkedSet;
import com.cleanroommc.vectra.set.bytes.ByteTreeSet;

import java.util.Set;

/**
 * {@link ByteCollection} without duplicates.
 *
 * <p>Use {@link #create()} for unordered membership tests, {@link #linked()} for insertion order,
 * {@link #tree()} for sorted scans and neighbor searches, or {@link #concurrent()} for shared updates.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link Set}, so a set and its {@link #asSet()} view hash alike.
 * Equality holds between Vectra sets only. Compare against a JDK set through {@code asSet().equals(other)}.
 */
public interface ByteSet extends ByteCollection {

    /**
     * Returns an unmodifiable set of {@code values}, as {@link Set#of(Object[])} does.
     *
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if {@code values} holds a duplicate
     */
    static ByteSet of(byte... values) {
        return ImmutableByteSet.of(values);
    }

    /**
     * Returns an unmodifiable set of the distinct {@code values}, as {@link Set#copyOf} does. Returns {@code values}
     * itself if it is already an unmodifiable set.
     *
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static ByteSet copyOf(ByteCollection values) {
        return ImmutableByteSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new ByteHashSet());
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
        return new Builder(new ByteHashSet(expectedSize));
    }

    /**
     * Returns a new, empty {@link ConcurrentByteHashSet}.
     *
     * @return a new set
     */
    static ByteSet concurrent() {
        return new ConcurrentByteHashSet();
    }

    /**
     * Returns a new, empty {@link ConcurrentByteHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static ByteSet concurrent(int expectedSize) {
        return new ConcurrentByteHashSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link ByteHashSet}.
     *
     * @return a new set
     */
    static ByteSet create() {
        return new ByteHashSet();
    }

    /**
     * Returns a new, empty {@link ByteHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static ByteSet create(int expectedSize) {
        return new ByteHashSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link ByteLinkedSet}.
     *
     * @return a new set
     */
    static ByteOrderedSet linked() {
        return new ByteLinkedSet();
    }

    /**
     * Returns a new, empty {@link ByteLinkedSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static ByteOrderedSet linked(int expectedSize) {
        return new ByteLinkedSet(expectedSize);
    }

    /**
     * Returns a new, empty {@link ByteTreeSet}.
     *
     * @return a new set
     */
    static ByteSortedSet tree() {
        return new ByteTreeSet();
    }

    /**
     * Returns a new, empty {@link ByteTreeSet} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new set
     */
    static ByteSortedSet tree(ByteComparator comparator) {
        return new ByteTreeSet(comparator);
    }

    /**
     * Returns a live, boxing {@link Set} view. Each call creates a new view.
     *
     * @return a boxing view of this set
     */
    Set<Byte> asSet();

    @Override
    default VectraKind kind() {
        return VectraKind.SET;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Set.class, void.class, void.class, byte.class);
    }

    /**
     * Collects elements for an unmodifiable set. {@link #build()} hands the elements over without copying, so each
     * builder builds once.
     */
    final class Builder {

        private ByteHashSet set;

        private Builder(ByteHashSet set) {
            this.set = set;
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
        public ByteSet build() {
            ByteSet built = ImmutableByteSet.wrap(target());
            set = null;
            return built;
        }

        private ByteHashSet target() {
            if (set == null) {
                throw new IllegalStateException("Builder already built");
            }
            return set;
        }

    }

}
