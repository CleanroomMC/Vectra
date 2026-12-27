/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.list.doubles;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDoubleList;
import com.cleanroommc.vectra.list.doubles.DoubleArrayList;
import com.cleanroommc.vectra.list.doubles.StampedDoubleList;
import com.cleanroommc.vectra.view.doubles.ReversedDoubleList;

import java.util.List;
import java.util.RandomAccess;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;

/**
 * Ordered, index-addressed {@link DoubleCollection}.
 *
 * <p>Use {@link #create()} for indexed access and appends, or {@link #concurrent()} for shared access.
 * For frequent additions and removals at both ends, use
 * {@link com.cleanroommc.vectra.queue.doubles.DoubleArrayDeque} to avoid shifting elements.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link List}, so a list and its {@link #asList()} view hash alike.
 * Equality holds between Vectra lists only. Compare against a JDK list through {@code asList().equals(other)}.
 */
public interface DoubleList extends DoubleCollection, Reversible<DoubleList>, RandomAccess {

    /**
     * Returns an unmodifiable list of {@code values}, as {@link List#of(Object[])} does.
     *
     * @param values the elements
     * @return an unmodifiable list containing {@code values}
     */
    static DoubleList of(double... values) {
        return ImmutableDoubleList.of(values);
    }

    /**
     * Returns an unmodifiable list of {@code values} in iteration order, as {@link List#copyOf} does. Returns
     * {@code values} itself if it is already unmodifiable.
     *
     * @param values the elements
     * @return an unmodifiable list containing the elements of {@code values}
     */
    static DoubleList copyOf(DoubleCollection values) {
        return ImmutableDoubleList.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable list.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new DoubleArrayList());
    }

    /**
     * Returns a builder for an unmodifiable list, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static Builder builder(int expectedSize) {
        return new Builder(new DoubleArrayList(expectedSize));
    }

    /**
     * Returns a new, empty {@link StampedDoubleList}.
     *
     * @return a new list
     */
    static DoubleList concurrent() {
        return new StampedDoubleList();
    }

    /**
     * Returns a new, empty {@link StampedDoubleList} with room for {@code expectedSize} elements before it grows.
     *
     * @param expectedSize the number of elements to expect
     * @return a new list
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static DoubleList concurrent(int expectedSize) {
        return new StampedDoubleList(expectedSize);
    }

    /**
     * Returns a new, empty {@link DoubleArrayList}.
     *
     * @return a new list
     */
    static DoubleList create() {
        return new DoubleArrayList();
    }

    /**
     * Returns a new, empty {@link DoubleArrayList} with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @return a new list
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    static DoubleList create(int capacity) {
        return new DoubleArrayList(capacity);
    }

    /**
     * Returns the element at {@code index}.
     *
     * @param index the index of the element
     * @return the element at {@code index}
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    double get(int index);

    /**
     * Replaces the element at {@code index} with {@code value}.
     *
     * @param index the index of the element
     * @param value the element to store
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    double set(int index, double value);

    /**
     * Appends {@code value} to the end of this list.
     *
     * @param value the element to append
     * @return {@code true}
     * @throws UnsupportedOperationException if this list is unmodifiable
     */
    @Override
    boolean add(double value);

    /**
     * Inserts {@code value} at {@code index}. The element at that index and every later element shift up by one.
     *
     * @param index the index to insert at
     * @param value the element to insert
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index > size()}
     */
    void add(int index, double value);

    /**
     * Adds {@code delta} to the element at {@code index} and returns the new element.
     *
     * <p>The element wraps on overflow.
     *
     * @param index the index of the element
     * @param delta the amount to add
     * @return the new element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default double addAndGet(int index, double delta) {
        double value = get(index) + delta;
        set(index, value);
        return value;
    }

    /**
     * Adds {@code delta} to the element at {@code index} and returns the previous element.
     *
     * <p>The element wraps on overflow.
     *
     * @param index the index of the element
     * @param delta the amount to add
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default double getAndAdd(int index, double delta) {
        return set(index, get(index) + delta);
    }

    /**
     * Adds 1 to the element at {@code index} and returns the new element.
     *
     * <p>The element wraps on overflow.
     *
     * @param index the index of the element
     * @return the new element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default double incrementAndGet(int index) {
        return addAndGet(index, 1);
    }

    /**
     * Adds 1 to the element at {@code index} and returns the previous element.
     *
     * <p>The element wraps on overflow.
     *
     * @param index the index of the element
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default double getAndIncrement(int index) {
        return getAndAdd(index, 1);
    }

    /**
     * Subtracts 1 from the element at {@code index} and returns the new element.
     *
     * <p>The element wraps on overflow.
     *
     * @param index the index of the element
     * @return the new element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default double decrementAndGet(int index) {
        return addAndGet(index, -1);
    }

    /**
     * Subtracts 1 from the element at {@code index} and returns the previous element.
     *
     * <p>The element wraps on overflow.
     *
     * @param index the index of the element
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default double getAndDecrement(int index) {
        return getAndAdd(index, -1);
    }

    /**
     * Replaces the element at {@code index} with {@code update.applyAsDouble(element)} and returns the new element.
     *
     * @param index the index of the element
     * @param update computes the new element
     * @return the new element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default double updateAndGet(int index, DoubleUnaryOperator update) {
        double value = update.applyAsDouble(get(index));
        set(index, value);
        return value;
    }

    /**
     * Replaces the element at {@code index} with {@code update.applyAsDouble(element)} and returns the previous element.
     *
     * @param index the index of the element
     * @param update computes the new element
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default double getAndUpdate(int index, DoubleUnaryOperator update) {
        return set(index, update.applyAsDouble(get(index)));
    }

    /**
     * Replaces the element at {@code index} with {@code accumulator.applyAsDouble(element, x)} and returns the new
     * element.
     *
     * @param index the index of the element
     * @param x the second operand
     * @param accumulator computes the new element
     * @return the new element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default double accumulateAndGet(int index, double x, DoubleBinaryOperator accumulator) {
        double value = accumulator.applyAsDouble(get(index), x);
        set(index, value);
        return value;
    }

    /**
     * Replaces the element at {@code index} with {@code accumulator.applyAsDouble(element, x)} and returns the previous
     * element.
     *
     * @param index the index of the element
     * @param x the second operand
     * @param accumulator computes the new element
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default double getAndAccumulate(int index, double x, DoubleBinaryOperator accumulator) {
        return set(index, accumulator.applyAsDouble(get(index), x));
    }

    /**
     * Removes the element at {@code index}. Every later element shifts down by one.
     *
     * @param index the position in the list
     * @return the removed element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    double removeAt(int index);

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
    boolean removeValue(double value);

    /**
     * Returns the index of the first occurrence of {@code value} in this list, or {@code -1} if the list does not
     * contain it.
     *
     * <p>This scans the list, so it takes O(n) time.
     *
     * @param value the element to look for
     * @return the index of the first occurrence of {@code value}, or {@code -1} if absent
     */
    int indexOf(double value);

    /**
     * Returns the index of the last occurrence of {@code value} in this list, or {@code -1} if the list does not
     * contain it.
     *
     * <p>This scans the list, so it takes O(n) time.
     *
     * @param value the element to look for
     * @return the index of the last occurrence of {@code value}, or {@code -1} if absent
     */
    int lastIndexOf(double value);

    /**
     * Returns the first element.
     *
     * @return the first element
     * @throws java.util.NoSuchElementException if the list is empty
     */
    double firstDouble();

    /**
     * Returns the last element.
     *
     * @return the last element
     * @throws java.util.NoSuchElementException if the list is empty
     */
    double lastDouble();

    /**
     * Returns a live, boxing {@link List} view. Each call creates a new view.
     *
     * @return a boxing view of this list
     */
    List<Double> asList();

    @Override
    default DoubleList reversed() {
        return new ReversedDoubleList(this);
    }

    @Override
    default VectraKind kind() {
        return VectraKind.LIST;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(List.class, void.class, void.class, double.class);
    }

    /**
     * Collects elements for an unmodifiable list. Each builder builds once.
     */
    final class Builder {

        private DoubleArrayList list;

        private Builder(DoubleArrayList list) {
            this.list = list;
        }

        /**
         * Appends {@code value}.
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
         * Appends every value in {@code values}.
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
         * Appends every value in {@code values}.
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
         * Returns the unmodifiable list.
         *
         * @return the list
         * @throws IllegalStateException if this builder already built
         */
        public DoubleList build() {
            DoubleList built = ImmutableDoubleList.copyOf(target());
            list = null;
            return built;
        }

        private DoubleArrayList target() {
            if (list == null) {
                throw new IllegalStateException("Builder already built");
            }
            return list;
        }

    }

}
