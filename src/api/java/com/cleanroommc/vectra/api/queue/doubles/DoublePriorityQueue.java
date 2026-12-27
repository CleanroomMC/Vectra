/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.queue.doubles;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDoublePriorityQueue;
import com.cleanroommc.vectra.queue.doubles.DoubleHeapPriorityQueue;

import java.util.PriorityQueue;

/**
 * A {@code double} queue that hands out its smallest element first, like {@link java.util.PriorityQueue}. The order is
 * the natural order of {@code double}, or the order of {@link #comparator()}. {@link #add} enqueues. Iteration, streams
 * and {@code forEach} visit elements in no particular order.
 */
@VectraMetadata(kind = VectraKind.PRIORITY_QUEUE, genericArity = 0, jdkEquivalent = PriorityQueue.class,
        valueType = double.class)
public interface DoublePriorityQueue extends DoubleCollection, ComparatorOrdered<DoubleComparator> {

    /**
     * Returns an unmodifiable queue of {@code values} in natural order.
     *
     * @param values the elements
     * @return an unmodifiable queue containing {@code values}
     */
    static DoublePriorityQueue of(double... values) {
        DoubleHeapPriorityQueue copy = new DoubleHeapPriorityQueue();
        copy.addAll(values);
        return ImmutableDoublePriorityQueue.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable queue. A priority queue source keeps its comparator.
     *
     * @param values the elements
     * @return an unmodifiable queue containing the elements of {@code values}
     */
    static DoublePriorityQueue copyOf(DoubleCollection values) {
        return ImmutableDoublePriorityQueue.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable queue in natural order.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new DoubleHeapPriorityQueue());
    }

    /**
     * Returns a builder for an unmodifiable queue ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new builder
     */
    static Builder builder(DoubleComparator comparator) {
        return new Builder(new DoubleHeapPriorityQueue(comparator));
    }

    /**
     * Returns a new, empty {@link DoubleHeapPriorityQueue} in natural order.
     *
     * @return a new queue
     */
    static DoublePriorityQueue create() {
        return new DoubleHeapPriorityQueue();
    }

    /**
     * Returns a new, empty {@link DoubleHeapPriorityQueue} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new queue
     */
    static DoublePriorityQueue create(DoubleComparator comparator) {
        return new DoubleHeapPriorityQueue(comparator);
    }

    /**
     * Returns the smallest element without removing it.
     *
     * @return the smallest element
     * @throws java.util.NoSuchElementException if this queue is empty
     */
    double firstDouble();

    /**
     * Removes and returns the smallest element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this queue is empty
     */
    double removeFirstDouble();

    /**
     * Returns the comparator that orders this queue, or {@code null} if it uses the natural order of {@code double}.
     *
     * @return the comparator, or {@code null}
     */
    @Override
    DoubleComparator comparator();

    /**
     * Collects elements for an unmodifiable queue. Each builder builds once.
     */
    final class Builder {

        private DoubleHeapPriorityQueue target;

        private Builder(DoubleHeapPriorityQueue target) {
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
         * Returns the unmodifiable queue.
         *
         * @return the queue
         * @throws IllegalStateException if this builder already built
         */
        public DoublePriorityQueue build() {
            DoublePriorityQueue built = ImmutableDoublePriorityQueue.wrap(target());
            target = null;
            return built;
        }

        private DoubleHeapPriorityQueue target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
