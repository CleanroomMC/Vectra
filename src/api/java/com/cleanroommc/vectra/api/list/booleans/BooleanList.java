/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.list.booleans;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.booleans.ImmutableBooleanList;
import com.cleanroommc.vectra.list.booleans.BooleanArrayList;
import com.cleanroommc.vectra.list.booleans.StampedBooleanList;
import com.cleanroommc.vectra.view.booleans.ReversedBooleanList;

import java.util.List;
import java.util.RandomAccess;

/**
 * Ordered, index-addressed {@link BooleanCollection}.
 *
 * <p>Use {@link #create()} for indexed access and appends, or {@link #concurrent()} for shared access.
 * For frequent additions and removals at both ends, use
 * {@link com.cleanroommc.vectra.queue.booleans.BooleanArrayDeque} to avoid shifting elements.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link List}, so a list and its {@link #asList()} view hash alike.
 * Equality holds between Vectra lists only. Compare against a JDK list through {@code asList().equals(other)}.
 */
public interface BooleanList extends BooleanCollection, Reversible<BooleanList>, RandomAccess {

    /**
     * Returns an unmodifiable list of {@code values}, as {@link List#of(Object[])} does.
     *
     * @param values the elements
     * @return an unmodifiable list containing {@code values}
     */
    static BooleanList of(boolean... values) {
        return ImmutableBooleanList.of(values);
    }

    /**
     * Returns an unmodifiable list of {@code values} in iteration order, as {@link List#copyOf} does. Returns
     * {@code values} itself if it is already unmodifiable.
     *
     * @param values the elements
     * @return an unmodifiable list containing the elements of {@code values}
     */
    static BooleanList copyOf(BooleanCollection values) {
        return ImmutableBooleanList.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable list.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new BooleanArrayList());
    }

    /**
     * Returns a builder for an unmodifiable list, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static Builder builder(int expectedSize) {
        return new Builder(new BooleanArrayList(expectedSize));
    }

    /**
     * Returns a new, empty {@link StampedBooleanList}.
     *
     * @return a new list
     */
    static BooleanList concurrent() {
        return new StampedBooleanList();
    }

    /**
     * Returns a new, empty {@link StampedBooleanList} with room for {@code expectedSize} elements before it grows.
     *
     * @param expectedSize the number of elements to expect
     * @return a new list
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static BooleanList concurrent(int expectedSize) {
        return new StampedBooleanList(expectedSize);
    }

    /**
     * Returns a new, empty {@link BooleanArrayList}.
     *
     * @return a new list
     */
    static BooleanList create() {
        return new BooleanArrayList();
    }

    /**
     * Returns a new, empty {@link BooleanArrayList} with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @return a new list
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    static BooleanList create(int capacity) {
        return new BooleanArrayList(capacity);
    }

    /**
     * Returns the element at {@code index}.
     *
     * @param index the index of the element
     * @return the element at {@code index}
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    boolean get(int index);

    /**
     * Replaces the element at {@code index} with {@code value}.
     *
     * @param index the index of the element
     * @param value the element to store
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    boolean set(int index, boolean value);

    /**
     * Appends {@code value} to the end of this list.
     *
     * @param value the element to append
     * @return {@code true}
     * @throws UnsupportedOperationException if this list is unmodifiable
     */
    @Override
    boolean add(boolean value);

    /**
     * Inserts {@code value} at {@code index}. The element at that index and every later element shift up by one.
     *
     * @param index the index to insert at
     * @param value the element to insert
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index > size()}
     */
    void add(int index, boolean value);

    /**
     * Replaces the element at {@code index} with {@code update.applyAsBoolean(element)} and returns the new element.
     *
     * @param index the index of the element
     * @param update computes the new element
     * @return the new element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default boolean updateAndGet(int index, BooleanUnaryOperator update) {
        boolean value = update.applyAsBoolean(get(index));
        set(index, value);
        return value;
    }

    /**
     * Replaces the element at {@code index} with {@code update.applyAsBoolean(element)} and returns the previous element.
     *
     * @param index the index of the element
     * @param update computes the new element
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default boolean getAndUpdate(int index, BooleanUnaryOperator update) {
        return set(index, update.applyAsBoolean(get(index)));
    }

    /**
     * Inverts the element at {@code index} and returns the new element.
     *
     * @param index the index of the element
     * @return the new element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default boolean flip(int index) {
        return updateAndGet(index, value -> !value);
    }

    /**
     * Replaces the element at {@code index} with {@code accumulator.applyAsBoolean(element, x)} and returns the new
     * element.
     *
     * @param index the index of the element
     * @param x the second operand
     * @param accumulator computes the new element
     * @return the new element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default boolean accumulateAndGet(int index, boolean x, BooleanBinaryOperator accumulator) {
        boolean value = accumulator.applyAsBoolean(get(index), x);
        set(index, value);
        return value;
    }

    /**
     * Replaces the element at {@code index} with {@code accumulator.applyAsBoolean(element, x)} and returns the previous
     * element.
     *
     * @param index the index of the element
     * @param x the second operand
     * @param accumulator computes the new element
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default boolean getAndAccumulate(int index, boolean x, BooleanBinaryOperator accumulator) {
        return set(index, accumulator.applyAsBoolean(get(index), x));
    }

    /**
     * Removes the element at {@code index}. Every later element shifts down by one.
     *
     * @param index the position in the list
     * @return the removed element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    boolean removeAt(int index);

    /**
     * Removes the first occurrence of {@code value} from this list, if present.
     *
     * <p>This scans the list, so it takes O(n) time.
     *
     * @param value the element to remove
     * @return {@code true} if this list changed as a result of the call
     * @throws UnsupportedOperationException if this list is unmodifiable
     */
    @Override
    boolean removeValue(boolean value);

    /**
     * Returns the index of the first occurrence of {@code value} in this list, or {@code -1} if the list does not
     * contain it.
     *
     * <p>This scans the list, so it takes O(n) time.
     *
     * @param value the element to look for
     * @return the index of the first occurrence of {@code value}, or {@code -1} if absent
     */
    int indexOf(boolean value);

    /**
     * Returns the index of the last occurrence of {@code value} in this list, or {@code -1} if the list does not
     * contain it.
     *
     * <p>This scans the list, so it takes O(n) time.
     *
     * @param value the element to look for
     * @return the index of the last occurrence of {@code value}, or {@code -1} if absent
     */
    int lastIndexOf(boolean value);

    /**
     * Returns the first element.
     *
     * @return the first element
     * @throws java.util.NoSuchElementException if the list is empty
     */
    boolean firstBoolean();

    /**
     * Returns the last element.
     *
     * @return the last element
     * @throws java.util.NoSuchElementException if the list is empty
     */
    boolean lastBoolean();

    /**
     * Returns a live, boxing {@link List} view. Each call creates a new view.
     *
     * @return a boxing view of this list
     */
    List<Boolean> asList();

    @Override
    default BooleanList reversed() {
        return new ReversedBooleanList(this);
    }

    @Override
    default VectraKind kind() {
        return VectraKind.LIST;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(List.class, void.class, void.class, boolean.class);
    }

    /**
     * Collects elements for an unmodifiable list. Each builder builds once.
     */
    final class Builder {

        private BooleanArrayList list;

        private Builder(BooleanArrayList list) {
            this.list = list;
        }

        /**
         * Appends {@code value}.
         *
         * @param value the element
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder add(boolean value) {
            target().add(value);
            return this;
        }

        /**
         * Appends every value in {@code values}.
         *
         * @param values the elements
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder addAll(boolean... values) {
            target().addAll(values);
            return this;
        }

        /**
         * Appends every value in {@code values}.
         *
         * @param values the elements
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder addAll(BooleanCollection values) {
            target().addAll(values);
            return this;
        }

        /**
         * Returns the unmodifiable list.
         *
         * @return the list
         * @throws IllegalStateException if this builder already built
         */
        public BooleanList build() {
            BooleanList built = ImmutableBooleanList.copyOf(target());
            list = null;
            return built;
        }

        private BooleanArrayList target() {
            if (list == null) {
                throw new IllegalStateException("Builder already built");
            }
            return list;
        }

    }

}
