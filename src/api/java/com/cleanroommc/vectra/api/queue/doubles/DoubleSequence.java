/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.queue.doubles;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDoubleSequence;
import com.cleanroommc.vectra.queue.doubles.DoubleArrayDeque;

import java.util.Deque;

/**
 * An ordered {@code double} collection with both ends exposed but no index access, like
 * {@link com.cleanroommc.vectra.api.queue.objs.ObjSequence}. {@link #add} appends to the end.
 */
public interface DoubleSequence extends DoubleCollection {

    /**
     * Returns an unmodifiable sequence of {@code values}.
     *
     * @param values the elements
     * @return an unmodifiable sequence containing {@code values}
     */
    static DoubleSequence of(double... values) {
        DoubleArrayDeque copy = new DoubleArrayDeque(values.length);
        copy.addAll(values);
        return ImmutableDoubleSequence.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable sequence.
     *
     * @param values the elements
     * @return an unmodifiable sequence containing the elements of {@code values}
     */
    static DoubleSequence copyOf(DoubleCollection values) {
        return ImmutableDoubleSequence.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable sequence.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new DoubleArrayDeque());
    }

    /**
     * Returns a builder for an unmodifiable sequence, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static Builder builder(int expectedSize) {
        return new Builder(new DoubleArrayDeque(expectedSize));
    }

    /**
     * Returns a new, empty {@link DoubleArrayDeque}.
     *
     * @return a new sequence
     */
    static DoubleSequence create() {
        return new DoubleArrayDeque();
    }

    /**
     * Returns a new, empty {@link DoubleArrayDeque} with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @return a new sequence
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    static DoubleSequence create(int capacity) {
        return new DoubleArrayDeque(capacity);
    }

    /**
     * Returns the first element.
     *
     * @return the first element
     * @throws java.util.NoSuchElementException if this sequence is empty
     */
    double firstDouble();

    /**
     * Returns the last element.
     *
     * @return the last element
     * @throws java.util.NoSuchElementException if this sequence is empty
     */
    double lastDouble();

    /**
     * Inserts {@code value} at the front.
     *
     * @param value the element to insert
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    void addFirst(double value);

    /**
     * Appends {@code value} at the end, as {@link #add} does.
     *
     * @param value the element to append
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    default void addLast(double value) {
        add(value);
    }

    /**
     * Removes and returns the first element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this sequence is empty
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    double removeFirstDouble();

    /**
     * Removes and returns the last element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this sequence is empty
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    double removeLastDouble();

    @Override
    default VectraKind kind() {
        return VectraKind.SEQUENCE;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Deque.class, void.class, void.class, double.class);
    }

    /**
     * Collects elements for an unmodifiable sequence. Each builder builds once.
     */
    final class Builder {

        private DoubleArrayDeque target;

        private Builder(DoubleArrayDeque target) {
            this.target = target;
        }

        /**
         * Adds {@code value}.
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
         * Adds every value in {@code values}.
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
         * Adds every value in {@code values}.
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
         * Returns the unmodifiable sequence.
         *
         * @return the sequence
         * @throws IllegalStateException if this builder already built
         */
        public DoubleSequence build() {
            DoubleSequence built = ImmutableDoubleSequence.wrap(target());
            target = null;
            return built;
        }

        private DoubleArrayDeque target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
