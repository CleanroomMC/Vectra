/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.queue.chars;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.function.CharComparator;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.immutable.chars.ImmutableCharPriorityQueue;
import com.cleanroommc.vectra.queue.chars.CharHeapPriorityQueue;

import java.util.PriorityQueue;

/**
 * A {@code char} queue that hands out its smallest element first, like {@link java.util.PriorityQueue}. The order is
 * the natural order of {@code char}, or the order of {@link #comparator()}. {@link #add} enqueues. Iteration, streams
 * and {@code forEach} visit elements in no particular order.
 */
@VectraMetadata(kind = VectraKind.PRIORITY_QUEUE, genericArity = 0, jdkEquivalent = PriorityQueue.class,
        valueType = char.class)
public interface CharPriorityQueue extends CharCollection, ComparatorOrdered<CharComparator> {

    /**
     * Returns an unmodifiable queue of {@code values} in natural order.
     *
     * @param values the elements
     * @return an unmodifiable queue containing {@code values}
     */
    static CharPriorityQueue of(char... values) {
        CharHeapPriorityQueue copy = new CharHeapPriorityQueue();
        copy.addAll(values);
        return ImmutableCharPriorityQueue.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable queue. A priority queue source keeps its comparator.
     *
     * @param values the elements
     * @return an unmodifiable queue containing the elements of {@code values}
     */
    static CharPriorityQueue copyOf(CharCollection values) {
        return ImmutableCharPriorityQueue.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable queue in natural order.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder(new CharHeapPriorityQueue());
    }

    /**
     * Returns a builder for an unmodifiable queue ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new builder
     */
    static Builder builder(CharComparator comparator) {
        return new Builder(new CharHeapPriorityQueue(comparator));
    }

    /**
     * Returns a new, empty {@link CharHeapPriorityQueue} in natural order.
     *
     * @return a new queue
     */
    static CharPriorityQueue create() {
        return new CharHeapPriorityQueue();
    }

    /**
     * Returns a new, empty {@link CharHeapPriorityQueue} ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for natural order
     * @return a new queue
     */
    static CharPriorityQueue create(CharComparator comparator) {
        return new CharHeapPriorityQueue(comparator);
    }

    /**
     * Returns the smallest element without removing it.
     *
     * @return the smallest element
     * @throws java.util.NoSuchElementException if this queue is empty
     */
    char firstChar();

    /**
     * Removes and returns the smallest element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this queue is empty
     */
    char removeFirstChar();

    /**
     * Returns the comparator that orders this queue, or {@code null} if it uses the natural order of {@code char}.
     *
     * @return the comparator, or {@code null}
     */
    @Override
    CharComparator comparator();

    /**
     * Collects elements for an unmodifiable queue. Each builder builds once.
     */
    final class Builder {

        private CharHeapPriorityQueue target;

        private Builder(CharHeapPriorityQueue target) {
            this.target = target;
        }

        /**
         * Adds {@code value}.
         *
         * @param value the element
         * @return this builder
         * @throws IllegalStateException if this builder already built
         */
        public Builder add(char value) {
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
        public Builder addAll(char... values) {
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
        public Builder addAll(CharCollection values) {
            target().addAll(values);
            return this;
        }

        /**
         * Returns the unmodifiable queue.
         *
         * @return the queue
         * @throws IllegalStateException if this builder already built
         */
        public CharPriorityQueue build() {
            CharPriorityQueue built = ImmutableCharPriorityQueue.wrap(target());
            target = null;
            return built;
        }

        private CharHeapPriorityQueue target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
