/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.queue.objs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.VectraMetadata;
import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.trait.ComparatorOrdered;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjPriorityQueue;
import com.cleanroommc.vectra.queue.objs.ObjHeapPriorityQueue;

import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * A queue that hands out its smallest element first, like {@link java.util.PriorityQueue}. The order is the natural
 * order of the elements, or the order of {@link #comparator()}. {@link #add} enqueues. Iteration, streams and
 * {@code forEach} visit elements in no particular order.
 *
 * @param <E> the element type
 */
@VectraMetadata(kind = VectraKind.PRIORITY_QUEUE, genericArity = 1, jdkEquivalent = PriorityQueue.class,
        valueType = Object.class)
public interface ObjPriorityQueue<E> extends ObjCollection<E>, ComparatorOrdered<Comparator<? super E>> {

    /**
     * Returns an unmodifiable queue of {@code values} in natural order.
     *
     * @param <E> the element type
     * @param values the elements
     * @return an unmodifiable queue containing {@code values}
     * @throws NullPointerException if any element is {@code null}
     */
    @SafeVarargs
    static <E> ObjPriorityQueue<E> of(E... values) {
        ObjHeapPriorityQueue<E> copy = new ObjHeapPriorityQueue<>();
        for (E value : values) {
            copy.add(value);
        }
        return ImmutableObjPriorityQueue.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable queue. A priority queue source keeps its comparator.
     *
     * @param <E> the element type
     * @param values the elements
     * @return an unmodifiable queue containing the elements of {@code values}
     */
    static <E> ObjPriorityQueue<E> copyOf(ObjCollection<? extends E> values) {
        return ImmutableObjPriorityQueue.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable queue in natural order.
     *
     * @param <E> the element type
     * @return a new builder
     */
    static <E> Builder<E> builder() {
        return new Builder<>(new ObjHeapPriorityQueue<>());
    }

    /**
     * Returns a builder for an unmodifiable queue ordered by {@code comparator}.
     *
     * @param <E> the element type
     * @param comparator the order, or {@code null} for natural order
     * @return a new builder
     */
    static <E> Builder<E> builder(Comparator<? super E> comparator) {
        return new Builder<>(new ObjHeapPriorityQueue<>(comparator));
    }

    /**
     * Returns a new, empty {@link ObjHeapPriorityQueue} in natural order.
     *
     * @param <E> the element type
     * @return a new queue
     */
    static <E> ObjPriorityQueue<E> create() {
        return new ObjHeapPriorityQueue<>();
    }

    /**
     * Returns a new, empty {@link ObjHeapPriorityQueue} ordered by {@code comparator}.
     *
     * @param <E> the element type
     * @param comparator the order, or {@code null} for natural order
     * @return a new queue
     */
    static <E> ObjPriorityQueue<E> create(Comparator<? super E> comparator) {
        return new ObjHeapPriorityQueue<>(comparator);
    }

    /**
     * Returns the smallest element without removing it.
     *
     * @return the smallest element
     * @throws java.util.NoSuchElementException if this queue is empty
     */
    E first();

    /**
     * Removes and returns the smallest element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this queue is empty
     */
    E removeFirst();

    /**
     * Returns the comparator that orders this queue, or {@code null} if it uses the natural order of the elements.
     *
     * @return the comparator, or {@code null}
     */
    @Override
    Comparator<? super E> comparator();

    /**
     * Collects elements for an unmodifiable queue. Each builder builds once.
     *
     * @param <E> the element type
     */
    final class Builder<E> {

        private ObjHeapPriorityQueue<E> target;

        private Builder(ObjHeapPriorityQueue<E> target) {
            this.target = target;
        }

        /**
         * Adds {@code value}.
         *
         * @param value the element
         * @return this builder
         * @throws IllegalStateException if this builder already built
         * @throws NullPointerException if {@code value} is {@code null}
         */
        public Builder<E> add(E value) {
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
        public Builder<E> addAll(ObjCollection<? extends E> values) {
            target().addAll(values);
            return this;
        }

        /**
         * Returns the unmodifiable queue.
         *
         * @return the queue
         * @throws IllegalStateException if this builder already built
         */
        public ObjPriorityQueue<E> build() {
            ObjPriorityQueue<E> built = ImmutableObjPriorityQueue.wrap(target());
            target = null;
            return built;
        }

        private ObjHeapPriorityQueue<E> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
