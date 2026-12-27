/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.queue.longs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.function.LongComparator;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.immutable.longs.ImmutableLongPriorityQueue;
import com.cleanroommc.vectra.queue.longs.LongHeapPriorityQueue;

import java.util.PriorityQueue;

/**
 * A {@code long} queue that hands out its smallest element first, like {@link java.util.PriorityQueue}. The order is
 * the natural order of {@code long}, or the order of {@link #comparator()}. {@link #add} enqueues. Iteration, streams
 * and {@code forEach} visit elements in no particular order.
 */
@VectraMetadata(kind = VectraKind.PRIORITY_QUEUE, genericArity = 0, jdkEquivalent = PriorityQueue.class,
        valueType = long.class)
public interface LongPriorityQueue extends LongCollection, ComparatorOrdered<LongComparator> {

    /**
     * Returns an unmodifiable queue of {@code values} in natural order.
     *
     * @param values the elements
     * @return an unmodifiable queue containing {@code values}
     */
    static LongPriorityQueue of(long... values) {
        LongHeapPriorityQueue copy = new LongHeapPriorityQueue();
        copy.addAll(values);
        return ImmutableLongPriorityQueue.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable queue. A priority queue source keeps its comparator.
     *
     * @param values the elements
     * @return an unmodifiable queue containing the elements of {@code values}
     */
    static LongPriorityQueue copyOf(LongCollection values) {
        return ImmutableLongPriorityQueue.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable queue in natural order.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new LongHeapPriorityQueue());
    }

    /**
     * Returns a builder for an unmodifiable queue ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new builder
     */
    static Builder builder(LongComparator comparator) {
        return new Builder(new LongHeapPriorityQueue(comparator));
    }

    /**
     * Returns a new, empty {@link LongHeapPriorityQueue} in natural order.
     *
     * @return a new queue
     */
    static LongPriorityQueue create() {
        return new LongHeapPriorityQueue();
    }

    /**
     * Returns a new, empty {@link LongHeapPriorityQueue} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new queue
     */
    static LongPriorityQueue create(LongComparator comparator) {
        return new LongHeapPriorityQueue(comparator);
    }

    /**
     * Returns the smallest element without removing it.
     *
     * @return the smallest element
     * @throws java.util.NoSuchElementException if this queue is empty
     */
    long firstLong();

    /**
     * Removes and returns the smallest element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this queue is empty
     */
    long removeFirstLong();

    /**
     * Returns the comparator that orders this queue, or {@code null} if it uses the natural order of {@code long}.
     *
     * @return the comparator, or {@code null}
     */
    @Override
    LongComparator comparator();

    /**
     * Collects elements for an unmodifiable queue. Each builder builds once.
     */
    final class Builder {

        private LongHeapPriorityQueue target;

        private Builder(LongHeapPriorityQueue target) {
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
         * Returns the unmodifiable queue.
         *
         * @return the queue
         * @throws IllegalStateException if this builder already built
         */
        public LongPriorityQueue build() {
            LongPriorityQueue built = ImmutableLongPriorityQueue.wrap(target());
            target = null;
            return built;
        }

        private LongHeapPriorityQueue target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
