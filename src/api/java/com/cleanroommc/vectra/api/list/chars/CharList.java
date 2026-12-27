/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.list.chars;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.chars.ImmutableCharList;
import com.cleanroommc.vectra.list.chars.CharArrayList;
import com.cleanroommc.vectra.list.chars.StampedCharList;
import com.cleanroommc.vectra.view.chars.ReversedCharList;

import java.util.List;
import java.util.RandomAccess;

/**
 * Ordered, index-addressed {@link CharCollection}.
 *
 * <p>Use {@link #create()} for indexed access and appends, or {@link #concurrent()} for shared access.
 * For frequent additions and removals at both ends, use
 * {@link com.cleanroommc.vectra.queue.chars.CharArrayDeque} to avoid shifting elements.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link List}, so a list and its {@link #asList()} view hash alike.
 * Equality holds between Vectra lists only. Compare against a JDK list through {@code asList().equals(other)}.
 */
public interface CharList extends CharCollection, Reversible<CharList>, RandomAccess {

    /**
     * Returns an unmodifiable list of {@code values}, as {@link List#of(Object[])} does.
     *
     * @param values the elements
     * @return an unmodifiable list containing {@code values}
     */
    static CharList of(char... values) {
        return ImmutableCharList.of(values);
    }

    /**
     * Returns an unmodifiable list of {@code values} in iteration order, as {@link List#copyOf} does. Returns
     * {@code values} itself if it is already unmodifiable.
     *
     * @param values the elements
     * @return an unmodifiable list containing the elements of {@code values}
     */
    static CharList copyOf(CharCollection values) {
        return ImmutableCharList.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable list.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new CharArrayList());
    }

    /**
     * Returns a builder for an unmodifiable list, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static Builder builder(int expectedSize) {
        return new Builder(new CharArrayList(expectedSize));
    }

    /**
     * Returns a new, empty {@link StampedCharList}.
     *
     * @return a new list
     */
    static CharList concurrent() {
        return new StampedCharList();
    }

    /**
     * Returns a new, empty {@link StampedCharList} with room for {@code expectedSize} elements before it grows.
     *
     * @param expectedSize the number of elements to expect
     * @return a new list
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static CharList concurrent(int expectedSize) {
        return new StampedCharList(expectedSize);
    }

    /**
     * Returns a new, empty {@link CharArrayList}.
     *
     * @return a new list
     */
    static CharList create() {
        return new CharArrayList();
    }

    /**
     * Returns a new, empty {@link CharArrayList} with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @return a new list
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    static CharList create(int capacity) {
        return new CharArrayList(capacity);
    }

    /**
     * Returns the element at {@code index}.
     *
     * @param index the index of the element
     * @return the element at {@code index}
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    char get(int index);

    /**
     * Replaces the element at {@code index} with {@code value}.
     *
     * @param index the index of the element
     * @param value the element to store
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    char set(int index, char value);

    /**
     * Appends {@code value} to the end of this list.
     *
     * @param value the element to append
     * @return {@code true}
     * @throws UnsupportedOperationException if this list is unmodifiable
     */
    @Override
    boolean add(char value);

    /**
     * Inserts {@code value} at {@code index}. The element at that index and every later element shift up by one.
     *
     * @param index the index to insert at
     * @param value the element to insert
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index > size()}
     */
    void add(int index, char value);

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
    default char addAndGet(int index, char delta) {
        char value = (char) (get(index) + delta);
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
    default char getAndAdd(int index, char delta) {
        return set(index, (char) (get(index) + delta));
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
    default char incrementAndGet(int index) {
        return addAndGet(index, (char) 1);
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
    default char getAndIncrement(int index) {
        return getAndAdd(index, (char) 1);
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
    default char decrementAndGet(int index) {
        return addAndGet(index, (char) -1);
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
    default char getAndDecrement(int index) {
        return getAndAdd(index, (char) -1);
    }

    /**
     * Replaces the element at {@code index} with {@code update.applyAsChar(element)} and returns the new element.
     *
     * @param index the index of the element
     * @param update computes the new element
     * @return the new element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default char updateAndGet(int index, CharUnaryOperator update) {
        char value = update.applyAsChar(get(index));
        set(index, value);
        return value;
    }

    /**
     * Replaces the element at {@code index} with {@code update.applyAsChar(element)} and returns the previous element.
     *
     * @param index the index of the element
     * @param update computes the new element
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default char getAndUpdate(int index, CharUnaryOperator update) {
        return set(index, update.applyAsChar(get(index)));
    }

    /**
     * Replaces the element at {@code index} with {@code accumulator.applyAsChar(element, x)} and returns the new
     * element.
     *
     * @param index the index of the element
     * @param x the second operand
     * @param accumulator computes the new element
     * @return the new element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default char accumulateAndGet(int index, char x, CharBinaryOperator accumulator) {
        char value = accumulator.applyAsChar(get(index), x);
        set(index, value);
        return value;
    }

    /**
     * Replaces the element at {@code index} with {@code accumulator.applyAsChar(element, x)} and returns the previous
     * element.
     *
     * @param index the index of the element
     * @param x the second operand
     * @param accumulator computes the new element
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default char getAndAccumulate(int index, char x, CharBinaryOperator accumulator) {
        return set(index, accumulator.applyAsChar(get(index), x));
    }

    /**
     * Removes the element at {@code index}. Every later element shifts down by one.
     *
     * @param index the position in the list
     * @return the removed element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    char removeAt(int index);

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
    boolean removeValue(char value);

    /**
     * Returns the index of the first occurrence of {@code value} in this list, or {@code -1} if the list does not
     * contain it.
     *
     * <p>This scans the list, so it takes O(n) time.
     *
     * @param value the element to look for
     * @return the index of the first occurrence of {@code value}, or {@code -1} if absent
     */
    int indexOf(char value);

    /**
     * Returns the index of the last occurrence of {@code value} in this list, or {@code -1} if the list does not
     * contain it.
     *
     * <p>This scans the list, so it takes O(n) time.
     *
     * @param value the element to look for
     * @return the index of the last occurrence of {@code value}, or {@code -1} if absent
     */
    int lastIndexOf(char value);

    /**
     * Returns the first element.
     *
     * @return the first element
     * @throws java.util.NoSuchElementException if the list is empty
     */
    char firstChar();

    /**
     * Returns the last element.
     *
     * @return the last element
     * @throws java.util.NoSuchElementException if the list is empty
     */
    char lastChar();

    /**
     * Returns a live, boxing {@link List} view. Each call creates a new view.
     *
     * @return a boxing view of this list
     */
    List<Character> asList();

    @Override
    default CharList reversed() {
        return new ReversedCharList(this);
    }

    @Override
    default VectraKind kind() {
        return VectraKind.LIST;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(List.class, void.class, void.class, char.class);
    }

    /**
     * Collects elements for an unmodifiable list. Each builder builds once.
     */
    final class Builder {

        private CharArrayList list;

        private Builder(CharArrayList list) {
            this.list = list;
        }

        /**
         * Appends {@code value}.
         *
         * @param value the element
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder add(char value) {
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
        public Builder addAll(char... values) {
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
        public Builder addAll(CharCollection values) {
            target().addAll(values);
            return this;
        }

        /**
         * Returns the unmodifiable list.
         *
         * @return the list
         * @throws IllegalStateException if this builder already built
         */
        public CharList build() {
            CharList built = ImmutableCharList.copyOf(target());
            list = null;
            return built;
        }

        private CharArrayList target() {
            if (list == null) {
                throw new IllegalStateException("Builder already built");
            }
            return list;
        }

    }

}
