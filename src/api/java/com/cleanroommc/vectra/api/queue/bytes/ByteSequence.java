/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.queue.bytes;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.immutable.bytes.ImmutableByteSequence;
import com.cleanroommc.vectra.queue.bytes.ByteArrayDeque;

import java.util.Deque;

/**
 * An ordered {@code byte} collection with both ends exposed but no index access, like
 * {@link com.cleanroommc.vectra.api.queue.objs.ObjSequence}. {@link #add} appends to the end.
 */
public interface ByteSequence extends ByteCollection {

    /**
     * Returns an unmodifiable sequence of {@code values}.
     *
     * @param values the elements
     * @return an unmodifiable sequence containing {@code values}
     */
    static ByteSequence of(byte... values) {
        ByteArrayDeque copy = new ByteArrayDeque(values.length);
        copy.addAll(values);
        return ImmutableByteSequence.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable sequence.
     *
     * @param values the elements
     * @return an unmodifiable sequence containing the elements of {@code values}
     */
    static ByteSequence copyOf(ByteCollection values) {
        return ImmutableByteSequence.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable sequence.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new ByteArrayDeque());
    }

    /**
     * Returns a builder for an unmodifiable sequence, sized for {@code expectedSize} elements.
     *
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static Builder builder(int expectedSize) {
        return new Builder(new ByteArrayDeque(expectedSize));
    }

    /**
     * Returns a new, empty {@link ByteArrayDeque}.
     *
     * @return a new sequence
     */
    static ByteSequence create() {
        return new ByteArrayDeque();
    }

    /**
     * Returns a new, empty {@link ByteArrayDeque} with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @return a new sequence
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    static ByteSequence create(int capacity) {
        return new ByteArrayDeque(capacity);
    }

    /**
     * Returns the first element.
     *
     * @return the first element
     * @throws java.util.NoSuchElementException if this sequence is empty
     */
    byte firstByte();

    /**
     * Returns the last element.
     *
     * @return the last element
     * @throws java.util.NoSuchElementException if this sequence is empty
     */
    byte lastByte();

    /**
     * Inserts {@code value} at the front.
     *
     * @param value the element to insert
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    void addFirst(byte value);

    /**
     * Appends {@code value} at the end, as {@link #add} does.
     *
     * @param value the element to append
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    default void addLast(byte value) {
        add(value);
    }

    /**
     * Removes and returns the first element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this sequence is empty
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    byte removeFirstByte();

    /**
     * Removes and returns the last element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this sequence is empty
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    byte removeLastByte();

    @Override
    default VectraKind kind() {
        return VectraKind.SEQUENCE;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Deque.class, void.class, void.class, byte.class);
    }

    /**
     * Collects elements for an unmodifiable sequence. Each builder builds once.
     */
    final class Builder {

        private ByteArrayDeque target;

        private Builder(ByteArrayDeque target) {
            this.target = target;
        }

        /**
         * Adds {@code value}.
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
         * Adds every value in {@code values}.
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
         * Adds every value in {@code values}.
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
         * Returns the unmodifiable sequence.
         *
         * @return the sequence
         * @throws IllegalStateException if this builder already built
         */
        public ByteSequence build() {
            ByteSequence built = ImmutableByteSequence.wrap(target());
            target = null;
            return built;
        }

        private ByteArrayDeque target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
