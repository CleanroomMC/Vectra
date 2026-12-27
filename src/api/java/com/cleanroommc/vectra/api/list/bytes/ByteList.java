/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.list.bytes;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.bytes.ImmutableByteList;
import com.cleanroommc.vectra.list.bytes.ByteArrayList;
import com.cleanroommc.vectra.list.bytes.StampedByteList;
import com.cleanroommc.vectra.view.bytes.ReversedByteList;

import java.util.List;
import java.util.RandomAccess;

/**
 * Ordered, index-addressed {@link ByteCollection}.
 *
 * <p>Use {@link #create()} for indexed access and appends, or {@link #concurrent()} for shared access.
 * For frequent additions and removals at both ends, use
 * {@link com.cleanroommc.vectra.queue.bytes.ByteArrayDeque} to avoid shifting elements.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link List}, so a list and its {@link #asList()} view hash alike.
 * Equality holds between Vectra lists only. Compare against a JDK list through {@code asList().equals(other)}.
 */
public interface ByteList extends ByteCollection, Reversible<ByteList>, RandomAccess {

    /**
     * Returns an unmodifiable list of {@code values}, as {@link List#of(Object[])} does.
     *
     * @param values the elements
     * @return an unmodifiable list containing {@code values}
     */
    static ByteList of(byte... values) {
        return ImmutableByteList.of(values);
    }

    /**
     * Returns an unmodifiable list of {@code values} in iteration order, as {@link List#copyOf} does. Returns
     * {@code values} itself if it is already unmodifiable.
     *
     * @param values the elements
     * @return an unmodifiable list containing the elements of {@code values}
     */
    static ByteList copyOf(ByteCollection values) {
        return ImmutableByteList.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable list.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new ByteArrayList());
    }

    /**
     * Returns a builder for an unmodifiable list, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static Builder builder(int expectedSize) {
        return new Builder(new ByteArrayList(expectedSize));
    }

    /**
     * Returns a new, empty {@link StampedByteList}.
     *
     * @return a new list
     */
    static ByteList concurrent() {
        return new StampedByteList();
    }

    /**
     * Returns a new, empty {@link StampedByteList} with room for {@code expectedSize} elements before it grows.
     *
     * @param expectedSize the number of elements to expect
     * @return a new list
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static ByteList concurrent(int expectedSize) {
        return new StampedByteList(expectedSize);
    }

    /**
     * Returns a new, empty {@link ByteArrayList}.
     *
     * @return a new list
     */
    static ByteList create() {
        return new ByteArrayList();
    }

    /**
     * Returns a new, empty {@link ByteArrayList} with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @return a new list
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    static ByteList create(int capacity) {
        return new ByteArrayList(capacity);
    }

    /**
     * Returns the element at {@code index}.
     *
     * @param index the index of the element
     * @return the element at {@code index}
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    byte get(int index);

    /**
     * Replaces the element at {@code index} with {@code value}.
     *
     * @param index the index of the element
     * @param value the element to store
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    byte set(int index, byte value);

    /**
     * Appends {@code value} to the end of this list.
     *
     * @param value the element to append
     * @return {@code true}
     * @throws UnsupportedOperationException if this list is unmodifiable
     */
    @Override
    boolean add(byte value);

    /**
     * Inserts {@code value} at {@code index}. The element at that index and every later element shift up by one.
     *
     * @param index the index to insert at
     * @param value the element to insert
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index > size()}
     */
    void add(int index, byte value);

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
    default byte addAndGet(int index, byte delta) {
        byte value = (byte) (get(index) + delta);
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
    default byte getAndAdd(int index, byte delta) {
        return set(index, (byte) (get(index) + delta));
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
    default byte incrementAndGet(int index) {
        return addAndGet(index, (byte) 1);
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
    default byte getAndIncrement(int index) {
        return getAndAdd(index, (byte) 1);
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
    default byte decrementAndGet(int index) {
        return addAndGet(index, (byte) -1);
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
    default byte getAndDecrement(int index) {
        return getAndAdd(index, (byte) -1);
    }

    /**
     * Replaces the element at {@code index} with {@code update.applyAsByte(element)} and returns the new element.
     *
     * @param index the index of the element
     * @param update computes the new element
     * @return the new element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default byte updateAndGet(int index, ByteUnaryOperator update) {
        byte value = update.applyAsByte(get(index));
        set(index, value);
        return value;
    }

    /**
     * Replaces the element at {@code index} with {@code update.applyAsByte(element)} and returns the previous element.
     *
     * @param index the index of the element
     * @param update computes the new element
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default byte getAndUpdate(int index, ByteUnaryOperator update) {
        return set(index, update.applyAsByte(get(index)));
    }

    /**
     * Replaces the element at {@code index} with {@code accumulator.applyAsByte(element, x)} and returns the new
     * element.
     *
     * @param index the index of the element
     * @param x the second operand
     * @param accumulator computes the new element
     * @return the new element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default byte accumulateAndGet(int index, byte x, ByteBinaryOperator accumulator) {
        byte value = accumulator.applyAsByte(get(index), x);
        set(index, value);
        return value;
    }

    /**
     * Replaces the element at {@code index} with {@code accumulator.applyAsByte(element, x)} and returns the previous
     * element.
     *
     * @param index the index of the element
     * @param x the second operand
     * @param accumulator computes the new element
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default byte getAndAccumulate(int index, byte x, ByteBinaryOperator accumulator) {
        return set(index, accumulator.applyAsByte(get(index), x));
    }

    /**
     * Removes the element at {@code index}. Every later element shifts down by one.
     *
     * @param index the position in the list
     * @return the removed element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    byte removeAt(int index);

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
    boolean removeValue(byte value);

    /**
     * Returns the index of the first occurrence of {@code value} in this list, or {@code -1} if the list does not
     * contain it.
     *
     * <p>This scans the list, so it takes O(n) time.
     *
     * @param value the element to look for
     * @return the index of the first occurrence of {@code value}, or {@code -1} if absent
     */
    int indexOf(byte value);

    /**
     * Returns the index of the last occurrence of {@code value} in this list, or {@code -1} if the list does not
     * contain it.
     *
     * <p>This scans the list, so it takes O(n) time.
     *
     * @param value the element to look for
     * @return the index of the last occurrence of {@code value}, or {@code -1} if absent
     */
    int lastIndexOf(byte value);

    /**
     * Returns the first element.
     *
     * @return the first element
     * @throws java.util.NoSuchElementException if the list is empty
     */
    byte firstByte();

    /**
     * Returns the last element.
     *
     * @return the last element
     * @throws java.util.NoSuchElementException if the list is empty
     */
    byte lastByte();

    /**
     * Returns a live, boxing {@link List} view. Each call creates a new view.
     *
     * @return a boxing view of this list
     */
    List<Byte> asList();

    @Override
    default ByteList reversed() {
        return new ReversedByteList(this);
    }

    @Override
    default VectraKind kind() {
        return VectraKind.LIST;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(List.class, void.class, void.class, byte.class);
    }

    /**
     * Collects elements for an unmodifiable list. Each builder builds once.
     */
    final class Builder {

        private ByteArrayList list;

        private Builder(ByteArrayList list) {
            this.list = list;
        }

        /**
         * Appends {@code value}.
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
         * Appends every value in {@code values}.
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
         * Appends every value in {@code values}.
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
         * Returns the unmodifiable list.
         *
         * @return the list
         * @throws IllegalStateException if this builder already built
         */
        public ByteList build() {
            ByteList built = ImmutableByteList.copyOf(target());
            list = null;
            return built;
        }

        private ByteArrayList target() {
            if (list == null) {
                throw new IllegalStateException("Builder already built");
            }
            return list;
        }

    }

}
