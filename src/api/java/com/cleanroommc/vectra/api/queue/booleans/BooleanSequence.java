/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.queue.booleans;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.immutable.booleans.ImmutableBooleanSequence;
import com.cleanroommc.vectra.queue.booleans.BooleanArrayDeque;

import java.util.Deque;

/**
 * An ordered {@code boolean} collection with both ends exposed but no index access, like
 * {@link com.cleanroommc.vectra.api.queue.objs.ObjSequence}. {@link #add} appends to the end.
 */
public interface BooleanSequence extends BooleanCollection {

    /**
     * Returns an unmodifiable sequence of {@code values}.
     *
     * @param values the elements
     * @return an unmodifiable sequence containing {@code values}
     */
    static BooleanSequence of(boolean... values) {
        BooleanArrayDeque copy = new BooleanArrayDeque(values.length);
        copy.addAll(values);
        return ImmutableBooleanSequence.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable sequence.
     *
     * @param values the elements
     * @return an unmodifiable sequence containing the elements of {@code values}
     */
    static BooleanSequence copyOf(BooleanCollection values) {
        return ImmutableBooleanSequence.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable sequence.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new BooleanArrayDeque());
    }

    /**
     * Returns a builder for an unmodifiable sequence, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static Builder builder(int expectedSize) {
        return new Builder(new BooleanArrayDeque(expectedSize));
    }

    /**
     * Returns a new, empty {@link BooleanArrayDeque}.
     *
     * @return a new sequence
     */
    static BooleanSequence create() {
        return new BooleanArrayDeque();
    }

    /**
     * Returns a new, empty {@link BooleanArrayDeque} with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @return a new sequence
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    static BooleanSequence create(int capacity) {
        return new BooleanArrayDeque(capacity);
    }

    /**
     * Returns the first element.
     *
     * @return the first element
     * @throws java.util.NoSuchElementException if this sequence is empty
     */
    boolean firstBoolean();

    /**
     * Returns the last element.
     *
     * @return the last element
     * @throws java.util.NoSuchElementException if this sequence is empty
     */
    boolean lastBoolean();

    /**
     * Inserts {@code value} at the front.
     *
     * @param value the element to insert
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    void addFirst(boolean value);

    /**
     * Appends {@code value} at the end, as {@link #add} does.
     *
     * @param value the element to append
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    default void addLast(boolean value) {
        add(value);
    }

    /**
     * Removes and returns the first element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this sequence is empty
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    boolean removeFirstBoolean();

    /**
     * Removes and returns the last element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this sequence is empty
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    boolean removeLastBoolean();

    @Override
    default VectraKind kind() {
        return VectraKind.SEQUENCE;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Deque.class, void.class, void.class, boolean.class);
    }

    /**
     * Collects elements for an unmodifiable sequence. Each builder builds once.
     */
    final class Builder {

        private BooleanArrayDeque target;

        private Builder(BooleanArrayDeque target) {
            this.target = target;
        }

        /**
         * Adds {@code value}.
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
         * Adds every value in {@code values}.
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
         * Adds every value in {@code values}.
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
         * Returns the unmodifiable sequence.
         *
         * @return the sequence
         * @throws IllegalStateException if this builder already built
         */
        public BooleanSequence build() {
            BooleanSequence built = ImmutableBooleanSequence.wrap(target());
            target = null;
            return built;
        }

        private BooleanArrayDeque target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
