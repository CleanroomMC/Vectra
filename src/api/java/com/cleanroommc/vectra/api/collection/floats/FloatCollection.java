/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.collection.floats;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.function.FloatConsumer;
import com.cleanroommc.vectra.api.function.FloatPredicate;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloatCollection;
import com.cleanroommc.vectra.list.floats.FloatArrayList;
import com.cleanroommc.vectra.set.floats.FloatHashSet;

import java.util.Collection;
import java.util.stream.DoubleStream;

/**
 * Unboxed collection of {@code float} elements.
 *
 * <p>Deliberately unrelated to {@link java.util.Collection} so that no call boxes. Use the {@code asList()} or
 * {@code asSet()} bridges of the subtypes to hand one to JDK APIs.
 */
public interface FloatCollection extends Vectra {

    /**
     * Returns an unmodifiable collection of {@code values}.
     *
     * @param values the elements
     * @return an unmodifiable collection containing {@code values}
     */
    static FloatCollection of(float... values) {
        FloatArrayList copy = new FloatArrayList(values.length);
        copy.addAll(values);
        return ImmutableFloatCollection.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable collection.
     *
     * @param values the elements
     * @return an unmodifiable collection containing the elements of {@code values}
     */
    static FloatCollection copyOf(FloatCollection values) {
        return ImmutableFloatCollection.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable collection.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new FloatArrayList());
    }

    /**
     * Returns a builder for an unmodifiable collection, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static Builder builder(int expectedSize) {
        return new Builder(new FloatArrayList(expectedSize));
    }

    /**
     * Returns the number of elements in this collection.
     *
     * @return the number of elements in this collection
     */
    int size();

    /**
     * Returns {@code true} if this collection contains no elements.
     *
     * @return {@code true} if this collection contains no elements
     */
    default boolean isEmpty() {
        return size() == 0;
    }

    /**
     * Returns {@code true} if this collection contains {@code value}.
     *
     * <p>A list scans its elements, so this takes O(n) time. A hash set takes O(1) time on average.
     *
     * @param value the element to look for
     * @return {@code true} if this collection contains {@code value}
     */
    boolean contains(float value);

    /**
     * Returns {@code true} if this collection contains every element of {@code values}. Returns {@code true} if
     * {@code values} is empty.
     *
     * @param values the elements to look for
     * @return {@code true} if this collection contains every element of {@code values}
     */
    default boolean containsAll(FloatCollection values) {
        return values.forEachWhile(this::contains);
    }

    /**
     * Returns {@code true} if this collection contains every element of {@code values}. Returns {@code true} if
     * {@code values} is empty.
     *
     * @param values the elements to look for
     * @return {@code true} if this collection contains every element of {@code values}
     */
    default boolean containsAll(float... values) {
        for (float value : values) {
            if (!contains(value)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Adds {@code value} to this collection.
     *
     * @param value the element to add
     * @return {@code true} if this collection changed as a result of the call
     * @throws UnsupportedOperationException if this collection is unmodifiable
     */
    boolean add(float value);

    /**
     * Adds every element of {@code values} to this collection, in order.
     *
     * @param values the elements to add
     * @return {@code true} if this collection changed as a result of the call
     * @throws UnsupportedOperationException if this collection is unmodifiable
     */
    default boolean addAll(float... values) {
        boolean changed = false;
        for (float value : values) {
            changed |= add(value);
        }
        return changed;
    }

    /**
     * Adds every element of {@code values} to this collection. {@code values} may be this collection.
     *
     * @param values the elements to add
     * @return {@code true} if this collection changed as a result of the call
     * @throws UnsupportedOperationException if this collection is unmodifiable
     */
    default boolean addAll(FloatCollection values) {
        return addAll(values.toFloatArray());
    }

    /**
     * Removes one occurrence of {@code value} from this collection, if present.
     *
     * @param value the element to remove
     * @return {@code true} if this collection changed as a result of the call
     * @throws UnsupportedOperationException if this collection is unmodifiable
     */
    boolean removeValue(float value);

    /**
     * Removes every element from this collection.
     *
     * @throws UnsupportedOperationException if this collection is unmodifiable
     */
    void clear();

    /**
     * Returns a new iterator over the elements of this collection.
     *
     * <p>A list iterates in index order and a set in an unspecified order. Modifying this collection other than through
     * the iterator while it is in use gives undefined results.
     *
     * @return a new iterator over the elements of this collection
     */
    FloatIterator iterator();

    /**
     * Performs {@code action} on every element of this collection, in iteration order, until all elements are processed
     * or {@code action} throws. Exceptions thrown by {@code action} reach the caller.
     *
     * <p>{@code action} must not modify this collection.
     *
     * @param action the action to perform on each element
     */
    void forEach(FloatConsumer action);

    /**
     * Performs {@code action} on elements of this collection, in iteration order, until {@code action} returns
     * {@code false} or every element is processed.
     *
     * <p>{@code action} must not modify this collection.
     *
     * @param action receives each element
     * @return {@code true} if every element was visited
     */
    boolean forEachWhile(FloatPredicate action);

    /**
     * Removes every element matching {@code filter}.
     *
     * @param filter selects the elements to remove
     * @return {@code true} if any element was removed
     * @throws UnsupportedOperationException if this collection is unmodifiable
     */
    boolean removeIf(FloatPredicate filter);

    /**
     * Removes every element contained in {@code values}.
     *
     * @param values the values to remove
     * @return {@code true} if any element was removed
     * @throws UnsupportedOperationException if this collection is unmodifiable
     */
    default boolean removeAll(FloatCollection values) {
        return removeIf(values::contains);
    }

    /**
     * Removes every element contained in {@code values}.
     *
     * @param values the values to remove
     * @return {@code true} if any element was removed
     * @throws UnsupportedOperationException if this collection is unmodifiable
     */
    default boolean removeAll(float... values) {
        FloatHashSet set = new FloatHashSet(values.length);
        set.addAll(values);
        return removeAll(set);
    }

    /**
     * Removes every element not contained in {@code values}.
     *
     * @param values the values to keep
     * @return {@code true} if any element was removed
     * @throws UnsupportedOperationException if this collection is unmodifiable
     */
    default boolean retainAll(FloatCollection values) {
        return removeIf(v -> !values.contains(v));
    }

    /**
     * Removes every element not contained in {@code values}.
     *
     * @param values the values to keep
     * @return {@code true} if any element was removed
     * @throws UnsupportedOperationException if this collection is unmodifiable
     */
    default boolean retainAll(float... values) {
        FloatHashSet set = new FloatHashSet(values.length);
        set.addAll(values);
        return retainAll(set);
    }

    /**
     * Returns a sequential stream over the elements, backed directly by the collection's storage.
     *
     * @return a sequential stream over the elements of this collection
     */
    DoubleStream doubleStream();

    /**
     * Returns a new array containing the elements of this collection, in iteration order.
     *
     * <p>This collection keeps no reference to the array, so the caller may modify it.
     *
     * @return a new array containing the elements of this collection
     */
    float[] toFloatArray();

    @Override
    default VectraKind kind() {
        return VectraKind.COLLECTION;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Collection.class, void.class, void.class, float.class);
    }

    /**
     * Collects elements for an unmodifiable collection. Each builder builds once.
     */
    final class Builder {

        private FloatArrayList target;

        private Builder(FloatArrayList target) {
            this.target = target;
        }

        /**
         * Adds {@code value}.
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
         * Adds every value in {@code values}.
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
         * Adds every value in {@code values}.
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
         * Returns the unmodifiable collection.
         *
         * @return the collection
         * @throws IllegalStateException if this builder already built
         */
        public FloatCollection build() {
            FloatCollection built = ImmutableFloatCollection.wrap(target());
            target = null;
            return built;
        }

        private FloatArrayList target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
