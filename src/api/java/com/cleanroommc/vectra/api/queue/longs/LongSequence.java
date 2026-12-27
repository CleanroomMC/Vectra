/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.queue.longs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.immutable.longs.ImmutableLongSequence;
import com.cleanroommc.vectra.queue.longs.LongArrayDeque;

import java.util.Deque;

/**
 * An ordered {@code long} collection with both ends exposed but no index access, like
 * {@link com.cleanroommc.vectra.api.queue.objs.ObjSequence}. {@link #add} appends to the end.
 */
public interface LongSequence extends LongCollection {

    /**
     * Returns an unmodifiable sequence of {@code values}.
     *
     * @param values the elements
     * @return an unmodifiable sequence containing {@code values}
     */
    static LongSequence of(long... values) {
        LongArrayDeque copy = new LongArrayDeque(values.length);
        copy.addAll(values);
        return ImmutableLongSequence.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable sequence.
     *
     * @param values the elements
     * @return an unmodifiable sequence containing the elements of {@code values}
     */
    static LongSequence copyOf(LongCollection values) {
        return ImmutableLongSequence.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable sequence.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new LongArrayDeque());
    }

    /**
     * Returns a builder for an unmodifiable sequence, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static Builder builder(int expectedSize) {
        return new Builder(new LongArrayDeque(expectedSize));
    }

    /**
     * Returns a new, empty {@link LongArrayDeque}.
     *
     * @return a new sequence
     */
    static LongSequence create() {
        return new LongArrayDeque();
    }

    /**
     * Returns a new, empty {@link LongArrayDeque} with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @return a new sequence
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    static LongSequence create(int capacity) {
        return new LongArrayDeque(capacity);
    }

    /**
     * Returns the first element.
     *
     * @return the first element
     * @throws java.util.NoSuchElementException if this sequence is empty
     */
    long firstLong();

    /**
     * Returns the last element.
     *
     * @return the last element
     * @throws java.util.NoSuchElementException if this sequence is empty
     */
    long lastLong();

    /**
     * Inserts {@code value} at the front.
     *
     * @param value the element to insert
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    void addFirst(long value);

    /**
     * Appends {@code value} at the end, as {@link #add} does.
     *
     * @param value the element to append
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    default void addLast(long value) {
        add(value);
    }

    /**
     * Removes and returns the first element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this sequence is empty
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    long removeFirstLong();

    /**
     * Removes and returns the last element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this sequence is empty
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    long removeLastLong();

    @Override
    default VectraKind kind() {
        return VectraKind.SEQUENCE;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Deque.class, void.class, void.class, long.class);
    }

    /**
     * Collects elements for an unmodifiable sequence. Each builder builds once.
     */
    final class Builder {

        private LongArrayDeque target;

        private Builder(LongArrayDeque target) {
            this.target = target;
        }

        /**
         * Adds {@code value}.
         *
         * @param value the element
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder add(long value) {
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
        public Builder addAll(long... values) {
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
        public Builder addAll(LongCollection values) {
            target().addAll(values);
            return this;
        }

        /**
         * Returns the unmodifiable sequence.
         *
         * @return the sequence
         * @throws IllegalStateException if this builder already built
         */
        public LongSequence build() {
            LongSequence built = ImmutableLongSequence.wrap(target());
            target = null;
            return built;
        }

        private LongArrayDeque target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
