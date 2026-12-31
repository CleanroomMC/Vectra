/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.set.objs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentObjHashSet;
import com.cleanroommc.vectra.concurrent.objs.ConcurrentWeakObjHashSet;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentRefHashSet;
import com.cleanroommc.vectra.concurrent.refs.ConcurrentWeakRefHashSet;
import com.cleanroommc.vectra.enums.EnumBitSet;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjSet;
import com.cleanroommc.vectra.set.objs.ObjHashSet;
import com.cleanroommc.vectra.set.objs.ObjLinkedSet;
import com.cleanroommc.vectra.set.objs.ObjTreeSet;
import com.cleanroommc.vectra.set.refs.RefHashSet;
import com.cleanroommc.vectra.weak.objs.WeakObjHashSet;
import com.cleanroommc.vectra.weak.refs.WeakRefHashSet;

import java.util.Comparator;
import java.util.Set;

/**
 * Set of non-null objects.
 *
 * <p>Use {@link #create()} for unordered membership tests, {@link #linked()} for insertion order,
 * {@link #tree()} for sorted scans and neighbor searches, or {@link #concurrent()} for shared updates.
 *
 * <p>Use {@link #identity()} to distinguish equal instances, or {@link ObjOrderedSet#identity()} to also keep
 * insertion order. Choose {@link #weak()} or {@link #weakIdentity()} when the set should let unused elements be
 * collected.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link Set}, so a set and its {@link #asSet()} view hash alike.
 * Equality holds between Vectra sets only. Compare against a JDK set through {@code asSet().equals(other)}.
 *
 * @param <E> the element type
 */
@VectraMetadata(kind = VectraKind.SET, genericArity = 1, jdkEquivalent = Set.class, valueType = Object.class)
public interface ObjSet<E> extends ObjCollection<E> {

    /**
     * Returns a new, empty {@link ConcurrentObjHashSet}.
     *
     * @param <E> the element type
     * @return a new set
     */
    static <E> ObjSet<E> concurrent() {
        return new ConcurrentObjHashSet<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentObjHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <E> ObjSet<E> concurrent(int expectedSize) {
        return new ConcurrentObjHashSet<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link WeakObjHashSet}.
     *
     * @param <E> the element type
     * @return a new set
     */
    static <E> ObjSet<E> weak() {
        return new WeakObjHashSet<>();
    }

    /**
     * Returns a new, empty {@link WeakObjHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <E> ObjSet<E> weak(int expectedSize) {
        return new WeakObjHashSet<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakObjHashSet}.
     *
     * @param <E> the element type
     * @return a new set
     */
    static <E> ObjSet<E> concurrentWeak() {
        return new ConcurrentWeakObjHashSet<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakObjHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <E> ObjSet<E> concurrentWeak(int expectedSize) {
        return new ConcurrentWeakObjHashSet<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link RefHashSet}.
     *
     * @param <E> the element type
     * @return a new set
     */
    static <E> ObjSet<E> identity() {
        return new RefHashSet<>();
    }

    /**
     * Returns a new, empty {@link RefHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <E> ObjSet<E> identity(int expectedSize) {
        return new RefHashSet<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ConcurrentRefHashSet}.
     *
     * @param <E> the element type
     * @return a new set
     */
    static <E> ObjSet<E> concurrentIdentity() {
        return new ConcurrentRefHashSet<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentRefHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <E> ObjSet<E> concurrentIdentity(int expectedSize) {
        return new ConcurrentRefHashSet<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link WeakRefHashSet}.
     *
     * @param <E> the element type
     * @return a new set
     */
    static <E> ObjSet<E> weakIdentity() {
        return new WeakRefHashSet<>();
    }

    /**
     * Returns a new, empty {@link WeakRefHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <E> ObjSet<E> weakIdentity(int expectedSize) {
        return new WeakRefHashSet<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakRefHashSet}.
     *
     * @param <E> the element type
     * @return a new set
     */
    static <E> ObjSet<E> concurrentWeakIdentity() {
        return new ConcurrentWeakRefHashSet<>();
    }

    /**
     * Returns a new, empty {@link ConcurrentWeakRefHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    static <E> ObjSet<E> concurrentWeakIdentity(int expectedSize) {
        return new ConcurrentWeakRefHashSet<>(expectedSize);
    }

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
    static <E> ObjSet<E> of(E... values) {
        ObjHashSet<E> copy = new ObjHashSet<>(values.length);
        for (E value : values) {
            if (!copy.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return ImmutableObjSet.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable set.
     *
     * <p>A copy of an identity set also compares elements by identity. A copy of an enum set iterates in ordinal
     * order.
     *
     * @param <E> the element type
     * @param values the elements
     * @return an unmodifiable set containing the elements of {@code values}
     */
    static <E> ObjSet<E> copyOf(ObjCollection<? extends E> values) {
        return ImmutableObjSet.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable set.
     *
     * @param <E> the element type
     * @return a new builder
     */
    static <E> Builder<E> builder() {
        return new Builder<>(new ObjHashSet<>());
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
        return new Builder<>(new ObjHashSet<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link ObjHashSet}.
     *
     * @param <E> the element type
     * @return a new set
     */
    static <E> ObjSet<E> create() {
        return new ObjHashSet<>();
    }

    /**
     * Returns a new, empty {@link ObjHashSet} that holds {@code expectedSize} elements before it resizes.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new set
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
2<sup>30</sup> slots
     */
    static <E> ObjSet<E> create(int expectedSize) {
        return new ObjHashSet<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ObjLinkedSet}.
     *
     * @param <E> the element type
     * @return a new set
     */
    static <E> ObjOrderedSet<E> linked() {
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
    static <E> ObjOrderedSet<E> linked(int expectedSize) {
        return new ObjLinkedSet<>(expectedSize);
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
     * Returns a new, empty {@link EnumBitSet} for the constants of {@code type}.
     *
     * @param <E> the element type
     * @param type the enum class of the elements
     * @return a new set
     */
    static <E extends Enum<E>> ObjSet<E> forEnum(Class<E> type) {
        return new EnumBitSet<>(type);
    }

    /**
     * Adds {@code value} unless an equal element is present, and returns the element this set holds for it. That is
     * {@code value} itself, or the equal element added before it, so a set interns its elements. Concurrent sets add
     * or find in one step, so racing threads with equal elements all get the same instance.
     *
     * @param value the element to add
     * @return the element equal to {@code value} that this set holds
     * @throws UnsupportedOperationException if this set is unmodifiable
     * @throws NullPointerException if {@code value} is {@code null}
     */
    E addOrGet(E value);

    /**
     * Returns a live {@link Set} view. Each call creates a new view.
     *
     * @return a view of this set
     */
    Set<E> asSet();

    /**
     * Collects elements for an unmodifiable set. Each builder builds once.
     *
     * @param <E> the element type
     */
    final class Builder<E> {

        private ObjHashSet<E> target;

        private Builder(ObjHashSet<E> target) {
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
        public ObjSet<E> build() {
            ObjSet<E> built = ImmutableObjSet.wrap(target());
            target = null;
            return built;
        }

        private ObjHashSet<E> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
