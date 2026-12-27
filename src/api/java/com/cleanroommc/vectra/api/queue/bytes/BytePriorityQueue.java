/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.queue.bytes;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.function.ByteComparator;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.immutable.bytes.ImmutableBytePriorityQueue;
import com.cleanroommc.vectra.queue.bytes.ByteHeapPriorityQueue;

import java.util.PriorityQueue;

/**
 * A {@code byte} queue that hands out its smallest element first, like {@link java.util.PriorityQueue}. The order is
 * the natural order of {@code byte}, or the order of {@link #comparator()}. {@link #add} enqueues. Iteration, streams
 * and {@code forEach} visit elements in no particular order.
 */
@VectraMetadata(kind = VectraKind.PRIORITY_QUEUE, genericArity = 0, jdkEquivalent = PriorityQueue.class,
        valueType = byte.class)
public interface BytePriorityQueue extends ByteCollection, ComparatorOrdered<ByteComparator> {

    /**
     * Returns an unmodifiable queue of {@code values} in natural order.
     *
     * @param values the elements
     * @return an unmodifiable queue containing {@code values}
     */
    static BytePriorityQueue of(byte... values) {
        ByteHeapPriorityQueue copy = new ByteHeapPriorityQueue();
        copy.addAll(values);
        return ImmutableBytePriorityQueue.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable queue. A priority queue source keeps its comparator.
     *
     * @param values the elements
     * @return an unmodifiable queue containing the elements of {@code values}
     */
    static BytePriorityQueue copyOf(ByteCollection values) {
        return ImmutableBytePriorityQueue.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable queue in natural order.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new ByteHeapPriorityQueue());
    }

    /**
     * Returns a builder for an unmodifiable queue ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new builder
     */
    static Builder builder(ByteComparator comparator) {
        return new Builder(new ByteHeapPriorityQueue(comparator));
    }

    /**
     * Returns a new, empty {@link ByteHeapPriorityQueue} in natural order.
     *
     * @return a new queue
     */
    static BytePriorityQueue create() {
        return new ByteHeapPriorityQueue();
    }

    /**
     * Returns a new, empty {@link ByteHeapPriorityQueue} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new queue
     */
    static BytePriorityQueue create(ByteComparator comparator) {
        return new ByteHeapPriorityQueue(comparator);
    }

    /**
     * Returns the smallest element without removing it.
     *
     * @return the smallest element
     * @throws java.util.NoSuchElementException if this queue is empty
     */
    byte firstByte();

    /**
     * Removes and returns the smallest element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this queue is empty
     */
    byte removeFirstByte();

    /**
     * Returns the comparator that orders this queue, or {@code null} if it uses the natural order of {@code byte}.
     *
     * @return the comparator, or {@code null}
     */
    @Override
    ByteComparator comparator();

    /**
     * Collects elements for an unmodifiable queue. Each builder builds once.
     */
    final class Builder {

        private ByteHeapPriorityQueue target;

        private Builder(ByteHeapPriorityQueue target) {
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
         * Returns the unmodifiable queue.
         *
         * @return the queue
         * @throws IllegalStateException if this builder already built
         */
        public BytePriorityQueue build() {
            BytePriorityQueue built = ImmutableBytePriorityQueue.wrap(target());
            target = null;
            return built;
        }

        private ByteHeapPriorityQueue target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
