/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.queue.floats;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloatSequence;
import com.cleanroommc.vectra.queue.floats.FloatArrayDeque;

import java.util.Deque;

/**
 * An ordered {@code float} collection with both ends exposed but no index access, like
 * {@link com.cleanroommc.vectra.api.queue.objs.ObjSequence}. {@link #add} appends to the end.
 */
public interface FloatSequence extends FloatCollection {

    /**
     * Returns an unmodifiable sequence of {@code values}.
     *
     * @param values the elements
     * @return an unmodifiable sequence containing {@code values}
     */
    static FloatSequence of(float... values) {
        FloatArrayDeque copy = new FloatArrayDeque(values.length);
        copy.addAll(values);
        return ImmutableFloatSequence.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable sequence.
     *
     * @param values the elements
     * @return an unmodifiable sequence containing the elements of {@code values}
     */
    static FloatSequence copyOf(FloatCollection values) {
        return ImmutableFloatSequence.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable sequence.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new FloatArrayDeque());
    }

    /**
     * Returns a builder for an unmodifiable sequence, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static Builder builder(int expectedSize) {
        return new Builder(new FloatArrayDeque(expectedSize));
    }

    /**
     * Returns a new, empty {@link FloatArrayDeque}.
     *
     * @return a new sequence
     */
    static FloatSequence create() {
        return new FloatArrayDeque();
    }

    /**
     * Returns a new, empty {@link FloatArrayDeque} with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @return a new sequence
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    static FloatSequence create(int capacity) {
        return new FloatArrayDeque(capacity);
    }

    /**
     * Returns the first element.
     *
     * @return the first element
     * @throws java.util.NoSuchElementException if this sequence is empty
     */
    float firstFloat();

    /**
     * Returns the last element.
     *
     * @return the last element
     * @throws java.util.NoSuchElementException if this sequence is empty
     */
    float lastFloat();

    /**
     * Inserts {@code value} at the front.
     *
     * @param value the element to insert
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    void addFirst(float value);

    /**
     * Appends {@code value} at the end, as {@link #add} does.
     *
     * @param value the element to append
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    default void addLast(float value) {
        add(value);
    }

    /**
     * Removes and returns the first element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this sequence is empty
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    float removeFirstFloat();

    /**
     * Removes and returns the last element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this sequence is empty
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    float removeLastFloat();

    @Override
    default VectraKind kind() {
        return VectraKind.SEQUENCE;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Deque.class, void.class, void.class, float.class);
    }

    /**
     * Collects elements for an unmodifiable sequence. Each builder builds once.
     */
    final class Builder {

        private FloatArrayDeque target;

        private Builder(FloatArrayDeque target) {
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
         * Returns the unmodifiable sequence.
         *
         * @return the sequence
         * @throws IllegalStateException if this builder already built
         */
        public FloatSequence build() {
            FloatSequence built = ImmutableFloatSequence.wrap(target());
            target = null;
            return built;
        }

        private FloatArrayDeque target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
