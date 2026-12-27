/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.queue.floats;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.function.FloatComparator;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloatPriorityQueue;
import com.cleanroommc.vectra.queue.floats.FloatHeapPriorityQueue;

import java.util.PriorityQueue;

/**
 * A {@code float} queue that hands out its smallest element first, like {@link java.util.PriorityQueue}. The order is
 * the natural order of {@code float}, or the order of {@link #comparator()}. {@link #add} enqueues. Iteration, streams
 * and {@code forEach} visit elements in no particular order.
 */
@VectraMetadata(kind = VectraKind.PRIORITY_QUEUE, genericArity = 0, jdkEquivalent = PriorityQueue.class,
        valueType = float.class)
public interface FloatPriorityQueue extends FloatCollection, ComparatorOrdered<FloatComparator> {

    /**
     * Returns an unmodifiable queue of {@code values} in natural order.
     *
     * @param values the elements
     * @return an unmodifiable queue containing {@code values}
     */
    static FloatPriorityQueue of(float... values) {
        FloatHeapPriorityQueue copy = new FloatHeapPriorityQueue();
        copy.addAll(values);
        return ImmutableFloatPriorityQueue.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable queue. A priority queue source keeps its comparator.
     *
     * @param values the elements
     * @return an unmodifiable queue containing the elements of {@code values}
     */
    static FloatPriorityQueue copyOf(FloatCollection values) {
        return ImmutableFloatPriorityQueue.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable queue in natural order.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new FloatHeapPriorityQueue());
    }

    /**
     * Returns a builder for an unmodifiable queue ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new builder
     */
    static Builder builder(FloatComparator comparator) {
        return new Builder(new FloatHeapPriorityQueue(comparator));
    }

    /**
     * Returns a new, empty {@link FloatHeapPriorityQueue} in natural order.
     *
     * @return a new queue
     */
    static FloatPriorityQueue create() {
        return new FloatHeapPriorityQueue();
    }

    /**
     * Returns a new, empty {@link FloatHeapPriorityQueue} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new queue
     */
    static FloatPriorityQueue create(FloatComparator comparator) {
        return new FloatHeapPriorityQueue(comparator);
    }

    /**
     * Returns the smallest element without removing it.
     *
     * @return the smallest element
     * @throws java.util.NoSuchElementException if this queue is empty
     */
    float firstFloat();

    /**
     * Removes and returns the smallest element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this queue is empty
     */
    float removeFirstFloat();

    /**
     * Returns the comparator that orders this queue, or {@code null} if it uses the natural order of {@code float}.
     *
     * @return the comparator, or {@code null}
     */
    @Override
    FloatComparator comparator();

    /**
     * Collects elements for an unmodifiable queue. Each builder builds once.
     */
    final class Builder {

        private FloatHeapPriorityQueue target;

        private Builder(FloatHeapPriorityQueue target) {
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
         * Returns the unmodifiable queue.
         *
         * @return the queue
         * @throws IllegalStateException if this builder already built
         */
        public FloatPriorityQueue build() {
            FloatPriorityQueue built = ImmutableFloatPriorityQueue.wrap(target());
            target = null;
            return built;
        }

        private FloatHeapPriorityQueue target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
