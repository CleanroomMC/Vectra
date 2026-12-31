/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.objs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjOrderedSet;
import com.cleanroommc.vectra.set.objs.ObjLinkedSet;
import com.cleanroommc.vectra.set.objs.ObjTreeSet;
import com.cleanroommc.vectra.set.refs.RefLinkedSet;

import java.util.Comparator;
import java.util.SequencedSet;

/**
 * A {@link ObjSet} with a defined encounter order, like {@link java.util.SequencedSet}. Iteration, streams and
 * {@code forEach} run in that order.
 *
 * @param <E> the element type
 */
@VectraMetadata(kind = VectraKind.SET, genericArity = 1, jdkEquivalent = SequencedSet.class, valueType = Object.class)
public interface ObjOrderedSet<E> extends ObjSet<E>, Reversible<ObjOrderedSet<E>> {

    /**
     * Returns an unmodifiable set of {@code values}.
     *
     * @param <E> the element type
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if two elements are equal
     * @throws NullPointerException if any element is {@code null}
     */
    @SafeVarargs
    static <E> ObjOrderedSet<E> of(E... values) {
        ObjLinkedSet<E> copy = new ObjLinkedSet<>(values.length);
        for (E value : values) {
            if (!copy.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return ImmutableObjOrderedSet.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable set.
     *
     * <p>A copy of an identity set also compares elements by identity.
     *
     * @param <E> the element type
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static <E> ObjOrderedSet<E> copyOf(ObjCollection<? extends E> values) {
        return ImmutableObjOrderedSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set.
     *
     * @param <E> the element type
     * @return a new builder
     */
    static <E> Builder<E> builder() {
        return new Builder<>(new ObjLinkedSet<>());
    }

    /**
     * Returns a builder for an unmodifiable set, sized for {@code expectedSize} elements.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static <E> Builder<E> builder(int expectedSize) {
        return new Builder<>(new ObjLinkedSet<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link ObjLinkedSet}.
     *
     * @param <E> the element type
     * @return a new set
     */
    static <E> ObjOrderedSet<E> create() {
        return new ObjLinkedSet<>();
    }

    /**
     * Returns a new, empty {@link ObjLinkedSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <E> ObjOrderedSet<E> create(int expectedSize) {
        return new ObjLinkedSet<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link RefLinkedSet}, which keeps insertion order and compares elements by identity.
     *
     * @param <E> the element type
     * @return a new set
     */
    static <E> ObjOrderedSet<E> identity() {
        return new RefLinkedSet<>();
    }

    /**
     * Returns a new, empty {@link RefLinkedSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <E> ObjOrderedSet<E> identity(int expectedSize) {
        return new RefLinkedSet<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ObjTreeSet}.
     *
     * @param <E> the element type
     * @return a new set
     */
    static <E> ObjSortedSet<E> tree() {
        return new ObjTreeSet<>();
    }

    /**
     * Returns a new, empty {@link ObjTreeSet} ordered by {@code comparator}.
     *
     * @param <E> the element type
     * @param comparator the order, or {@code null} for natural order
     * @return a new set
     */
    static <E> ObjSortedSet<E> tree(Comparator<? super E> comparator) {
        return new ObjTreeSet<>(comparator);
    }

    /**
     * Returns the first element in encounter order.
     *
     * @return the first element
     * @throws java.util.NoSuchElementException if this set is empty
     */
    E first();

    /**
     * Returns the last element in encounter order.
     *
     * @return the last element
     * @throws java.util.NoSuchElementException if this set is empty
     */
    E last();

    /**
     * Removes and returns the first element in encounter order.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this set is empty
     * @throws UnsupportedOperationException if this set is unmodifiable
     */
    E removeFirst();

    /**
     * Removes and returns the last element in encounter order.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this set is empty
     * @throws UnsupportedOperationException if this set is unmodifiable
     */
    E removeLast();

    /**
     * Collects elements for an unmodifiable set. Each builder builds once.
     *
     * @param <E> the element type
     */
    final class Builder<E> {

        private ObjLinkedSet<E> target;

        private Builder(ObjLinkedSet<E> target) {
            this.target = target;
        }

        /**
         * Adds {@code value}. Duplicates are ignored.
         *
         * @param value the element
         * @return this builder
         * @throws IllegalStateException if this builder already built
         * @throws NullPointerException if {@code value} is {@code null}
         */
        public Builder<E> add(E value) {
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
        public Builder<E> addAll(ObjCollection<? extends E> values) {
            target().addAll(values);
            return this;
        }

        /**
         * Returns the unmodifiable set.
         *
         * @return the set
         * @throws IllegalStateException if this builder already built
         */
        public ObjOrderedSet<E> build() {
            ObjOrderedSet<E> built = ImmutableObjOrderedSet.wrap(target());
            target = null;
            return built;
        }

        private ObjLinkedSet<E> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
