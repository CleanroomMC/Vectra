/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.list.shorts;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.shorts.ImmutableShortList;
import com.cleanroommc.vectra.list.shorts.ShortArrayList;
import com.cleanroommc.vectra.list.shorts.StampedShortList;
import com.cleanroommc.vectra.view.shorts.ReversedShortList;

import java.util.List;
import java.util.RandomAccess;

/**
 * Ordered, index-addressed {@link ShortCollection}.
 *
 * <p>Use {@link #create()} for indexed access and appends, or {@link #concurrent()} for shared access.
 * For frequent additions and removals at both ends, use
 * {@link com.cleanroommc.vectra.queue.shorts.ShortArrayDeque} to avoid shifting elements.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link List}, so a list and its {@link #asList()} view hash alike.
 * Equality holds between Vectra lists only. Compare against a JDK list through {@code asList().equals(other)}.
 */
public interface ShortList extends ShortCollection, Reversible<ShortList>, RandomAccess {

    /**
     * Returns an unmodifiable list of {@code values}, as {@link List#of(Object[])} does.
     *
     * @param values the elements
     * @return an unmodifiable list containing {@code values}
     */
    static ShortList of(short... values) {
        return ImmutableShortList.of(values);
    }

    /**
     * Returns an unmodifiable list of {@code values} in iteration order, as {@link List#copyOf} does. Returns
     * {@code values} itself if it is already unmodifiable.
     *
     * @param values the elements
     * @return an unmodifiable list containing the elements of {@code values}
     */
    static ShortList copyOf(ShortCollection values) {
        return ImmutableShortList.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable list.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new ShortArrayList());
    }

    /**
     * Returns a builder for an unmodifiable list, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static Builder builder(int expectedSize) {
        return new Builder(new ShortArrayList(expectedSize));
    }

    /**
     * Returns a new, empty {@link StampedShortList}.
     *
     * @return a new list
     */
    static ShortList concurrent() {
        return new StampedShortList();
    }

    /**
     * Returns a new, empty {@link StampedShortList} with room for {@code expectedSize} elements before it grows.
     *
     * @param expectedSize the number of elements to expect
     * @return a new list
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static ShortList concurrent(int expectedSize) {
        return new StampedShortList(expectedSize);
    }

    /**
     * Returns a new, empty {@link ShortArrayList}.
     *
     * @return a new list
     */
    static ShortList create() {
        return new ShortArrayList();
    }

    /**
     * Returns a new, empty {@link ShortArrayList} with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @return a new list
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    static ShortList create(int capacity) {
        return new ShortArrayList(capacity);
    }

    /**
     * Returns the element at {@code index}.
     *
     * @param index the index of the element
     * @return the element at {@code index}
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    short get(int index);

    /**
     * Replaces the element at {@code index} with {@code value}.
     *
     * @param index the index of the element
     * @param value the element to store
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    short set(int index, short value);

    /**
     * Appends {@code value} to the end of this list.
     *
     * @param value the element to append
     * @return {@code true}
     * @throws UnsupportedOperationException if this list is unmodifiable
     */
    @Override
    boolean add(short value);

    /**
     * Inserts {@code value} at {@code index}. The element at that index and every later element shift up by one.
     *
     * @param index the index to insert at
     * @param value the element to insert
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index > size()}
     */
    void add(int index, short value);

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
    default short addAndGet(int index, short delta) {
        short value = (short) (get(index) + delta);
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
    default short getAndAdd(int index, short delta) {
        return set(index, (short) (get(index) + delta));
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
    default short incrementAndGet(int index) {
        return addAndGet(index, (short) 1);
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
    default short getAndIncrement(int index) {
        return getAndAdd(index, (short) 1);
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
    default short decrementAndGet(int index) {
        return addAndGet(index, (short) -1);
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
    default short getAndDecrement(int index) {
        return getAndAdd(index, (short) -1);
    }

    /**
     * Replaces the element at {@code index} with {@code update.applyAsShort(element)} and returns the new element.
     *
     * @param index the index of the element
     * @param update computes the new element
     * @return the new element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default short updateAndGet(int index, ShortUnaryOperator update) {
        short value = update.applyAsShort(get(index));
        set(index, value);
        return value;
    }

    /**
     * Replaces the element at {@code index} with {@code update.applyAsShort(element)} and returns the previous element.
     *
     * @param index the index of the element
     * @param update computes the new element
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default short getAndUpdate(int index, ShortUnaryOperator update) {
        return set(index, update.applyAsShort(get(index)));
    }

    /**
     * Replaces the element at {@code index} with {@code accumulator.applyAsShort(element, x)} and returns the new
     * element.
     *
     * @param index the index of the element
     * @param x the second operand
     * @param accumulator computes the new element
     * @return the new element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default short accumulateAndGet(int index, short x, ShortBinaryOperator accumulator) {
        short value = accumulator.applyAsShort(get(index), x);
        set(index, value);
        return value;
    }

    /**
     * Replaces the element at {@code index} with {@code accumulator.applyAsShort(element, x)} and returns the previous
     * element.
     *
     * @param index the index of the element
     * @param x the second operand
     * @param accumulator computes the new element
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default short getAndAccumulate(int index, short x, ShortBinaryOperator accumulator) {
        return set(index, accumulator.applyAsShort(get(index), x));
    }

    /**
     * Removes the element at {@code index}. Every later element shifts down by one.
     *
     * @param index the position in the list
     * @return the removed element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    short removeAt(int index);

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
    boolean removeValue(short value);

    /**
     * Returns the index of the first occurrence of {@code value} in this list, or {@code -1} if the list does not
     * contain it.
     *
     * <p>This scans the list, so it takes O(n) time.
     *
     * @param value the element to look for
     * @return the index of the first occurrence of {@code value}, or {@code -1} if absent
     */
    int indexOf(short value);

    /**
     * Returns the index of the last occurrence of {@code value} in this list, or {@code -1} if the list does not
     * contain it.
     *
     * <p>This scans the list, so it takes O(n) time.
     *
     * @param value the element to look for
     * @return the index of the last occurrence of {@code value}, or {@code -1} if absent
     */
    int lastIndexOf(short value);

    /**
     * Returns the first element.
     *
     * @return the first element
     * @throws java.util.NoSuchElementException if the list is empty
     */
    short firstShort();

    /**
     * Returns the last element.
     *
     * @return the last element
     * @throws java.util.NoSuchElementException if the list is empty
     */
    short lastShort();

    /**
     * Returns a live, boxing {@link List} view. Each call creates a new view.
     *
     * @return a boxing view of this list
     */
    List<Short> asList();

    @Override
    default ShortList reversed() {
        return new ReversedShortList(this);
    }

    @Override
    default VectraKind kind() {
        return VectraKind.LIST;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(List.class, void.class, void.class, short.class);
    }

    /**
     * Collects elements for an unmodifiable list. Each builder builds once.
     */
    final class Builder {

        private ShortArrayList list;

        private Builder(ShortArrayList list) {
            this.list = list;
        }

        /**
         * Appends {@code value}.
         *
         * @param value the element
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder add(short value) {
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
        public Builder addAll(short... values) {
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
        public Builder addAll(ShortCollection values) {
            target().addAll(values);
            return this;
        }

        /**
         * Returns the unmodifiable list.
         *
         * @return the list
         * @throws IllegalStateException if this builder already built
         */
        public ShortList build() {
            ShortList built = ImmutableShortList.copyOf(target());
            list = null;
            return built;
        }

        private ShortArrayList target() {
            if (list == null) {
                throw new IllegalStateException("Builder already built");
            }
            return list;
        }

    }

}
