/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.objs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjSortedSet;
import com.cleanroommc.vectra.set.objs.ObjTreeSet;

import java.util.Comparator;
import java.util.NavigableSet;

/**
 * A {@link ObjOrderedSet} whose encounter order is the ascending order of its elements, like
 * {@link java.util.NavigableSet}. The order is the natural order of the elements, or the order of
 * {@link #comparator()}.
 *
 * @param <E> the element type
 */
@VectraMetadata(kind = VectraKind.SET, genericArity = 1, jdkEquivalent = NavigableSet.class, valueType = Object.class)
public interface ObjSortedSet<E> extends ObjOrderedSet<E>, ComparatorOrdered<Comparator<? super E>> {

    /**
     * Returns an unmodifiable set of {@code values} in natural order.
     *
     * @param <E> the element type
     * @param values the elements
     * @return an unmodifiable set containing {@code values}
     * @throws IllegalArgumentException if two elements are equal
     * @throws NullPointerException if any element is {@code null}
     */
    @SafeVarargs
    static <E> ObjSortedSet<E> of(E... values) {
        ObjTreeSet<E> copy = new ObjTreeSet<>();
        for (E value : values) {
            if (!copy.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return ImmutableObjSortedSet.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable set. A sorted source keeps its comparator.
     *
     * @param <E> the element type
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static <E> ObjSortedSet<E> copyOf(ObjCollection<? extends E> values) {
        return ImmutableObjSortedSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set in natural order.
     *
     * @param <E> the element type
     * @return a new builder
     */
    static <E> Builder<E> builder() {
        return new Builder<>(new ObjTreeSet<>());
    }

    /**
     * Returns a builder for an unmodifiable set ordered by {@code comparator}.
     *
     * @param <E> the element type
     * @param comparator the order, or {@code null} for natural order
     * @return a new builder
     */
    static <E> Builder<E> builder(Comparator<? super E> comparator) {
        return new Builder<>(new ObjTreeSet<>(comparator));
    }

    /**
     * Returns a new, empty {@link ObjTreeSet}.
     *
     * @param <E> the element type
     * @return a new set
     */
    static <E> ObjSortedSet<E> create() {
        return new ObjTreeSet<>();
    }

    /**
     * Returns a new, empty {@link ObjTreeSet} ordered by {@code comparator}.
     *
     * @param <E> the element type
     * @param comparator the order, or {@code null} for natural order
     * @return a new set
     */
    static <E> ObjSortedSet<E> create(Comparator<? super E> comparator) {
        return new ObjTreeSet<>(comparator);
    }

    /**
     * Returns the greatest element less than or equal to {@code value}, or {@code null} if there is none.
     *
     * @param value the value to search from
     * @return the matching element, or {@code null}
     */
    E floor(E value);

    /**
     * Returns the least element greater than or equal to {@code value}, or {@code null} if there is none.
     *
     * @param value the value to search from
     * @return the matching element, or {@code null}
     */
    E ceiling(E value);

    /**
     * Returns the greatest element strictly less than {@code value}, or {@code null} if there is none.
     *
     * @param value the value to search from
     * @return the matching element, or {@code null}
     */
    E lower(E value);

    /**
     * Returns the least element strictly greater than {@code value}, or {@code null} if there is none.
     *
     * @param value the value to search from
     * @return the matching element, or {@code null}
     */
    E higher(E value);

    /**
     * Returns the comparator that orders the elements, or {@code null} if they use their natural order.
     *
     * @return the comparator, or {@code null}
     */
    @Override
    Comparator<? super E> comparator();

    /**
     * Returns a live view in descending order. Its navigation methods search in that order too, so its
     * {@code floor} is this set's {@code ceiling}.
     *
     * @return a reversed view of this set
     */
    @Override
    ObjSortedSet<E> reversed();

    /**
     * Collects elements for an unmodifiable set. Each builder builds once.
     *
     * @param <E> the element type
     */
    final class Builder<E> {

        private ObjTreeSet<E> target;

        private Builder(ObjTreeSet<E> target) {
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
        public ObjSortedSet<E> build() {
            ObjSortedSet<E> built = ImmutableObjSortedSet.wrap(target());
            target = null;
            return built;
        }

        private ObjTreeSet<E> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
