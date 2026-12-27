/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.queue.objs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjSequence;
import com.cleanroommc.vectra.queue.objs.ObjArrayDeque;
import com.cleanroommc.vectra.weak.objs.StampedWeakObjList;
import com.cleanroommc.vectra.weak.objs.WeakObjArrayList;
import com.cleanroommc.vectra.weak.refs.StampedWeakRefList;
import com.cleanroommc.vectra.weak.refs.WeakRefArrayList;

import java.util.Deque;

/**
 * {@link ObjCollection} with an encounter order and both ends exposed, but no index access. Duplicates are allowed.
 *
 * <p>Fits collections whose positions are not stable between calls, such as weak lists, whose elements drop out when
 * the garbage collector clears them, and queues.
 *
 * @param <E> the element type
 */
public interface ObjSequence<E> extends ObjCollection<E> {

    /**
     * Returns a new, empty {@link WeakObjArrayList}.
     *
     * @param <E> the element type
     * @return a new sequence
     */
    static <E> ObjSequence<E> weak() {
        return new WeakObjArrayList<>();
    }

    /**
     * Returns a new, empty {@link WeakObjArrayList} that holds {@code expectedSize} elements before it grows.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new sequence
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static <E> ObjSequence<E> weak(int expectedSize) {
        return new WeakObjArrayList<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link WeakRefArrayList}.
     *
     * @param <E> the element type
     * @return a new sequence
     */
    static <E> ObjSequence<E> weakIdentity() {
        return new WeakRefArrayList<>();
    }

    /**
     * Returns a new, empty {@link WeakRefArrayList} that holds {@code expectedSize} elements before it grows.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new sequence
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static <E> ObjSequence<E> weakIdentity(int expectedSize) {
        return new WeakRefArrayList<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link StampedWeakObjList}.
     *
     * @param <E> the element type
     * @return a new sequence
     */
    static <E> ObjSequence<E> concurrentWeak() {
        return new StampedWeakObjList<>();
    }

    /**
     * Returns a new, empty {@link StampedWeakObjList} that holds {@code expectedSize} elements before it grows.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new sequence
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static <E> ObjSequence<E> concurrentWeak(int expectedSize) {
        return new StampedWeakObjList<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link StampedWeakRefList}.
     *
     * @param <E> the element type
     * @return a new sequence
     */
    static <E> ObjSequence<E> concurrentWeakIdentity() {
        return new StampedWeakRefList<>();
    }

    /**
     * Returns a new, empty {@link StampedWeakRefList} that holds {@code expectedSize} elements before it grows.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new sequence
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static <E> ObjSequence<E> concurrentWeakIdentity(int expectedSize) {
        return new StampedWeakRefList<>(expectedSize);
    }

    /**
     * Returns an unmodifiable sequence of {@code values}.
     *
     * @param <E> the element type
     * @param values the elements
     * @return an unmodifiable sequence containing {@code values}
     * @throws NullPointerException if any element is {@code null}
     */
    @SafeVarargs
    static <E> ObjSequence<E> of(E... values) {
        ObjArrayDeque<E> copy = new ObjArrayDeque<>(values.length);
        for (E value : values) {
            copy.add(value);
        }
        return ImmutableObjSequence.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable sequence.
     *
     * @param <E> the element type
     * @param values the elements
     * @return an unmodifiable sequence containing the elements of {@code values}
     */
    static <E> ObjSequence<E> copyOf(ObjCollection<? extends E> values) {
        return ImmutableObjSequence.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable sequence.
     *
     * @param <E> the element type
     * @return a new builder
     */
    static <E> Builder<E> builder() {
        return new Builder<>(new ObjArrayDeque<>());
    }

    /**
     * Returns a builder for an unmodifiable sequence, sized for {@code expectedSize} elements.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static <E> Builder<E> builder(int expectedSize) {
        return new Builder<>(new ObjArrayDeque<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link ObjArrayDeque}.
     *
     * @param <E> the element type
     * @return a new sequence
     */
    static <E> ObjSequence<E> create() {
        return new ObjArrayDeque<>();
    }

    /**
     * Returns a new, empty {@link ObjArrayDeque} with room for {@code capacity} elements before it grows.
     *
     * @param <E> the element type
     * @param capacity the initial capacity
     * @return a new sequence
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    static <E> ObjSequence<E> create(int capacity) {
        return new ObjArrayDeque<>(capacity);
    }

    /**
     * Returns the first element.
     *
     * @return the first element
     * @throws java.util.NoSuchElementException if this sequence is empty
     */
    E first();

    /**
     * Returns the last element.
     *
     * @return the last element
     * @throws java.util.NoSuchElementException if this sequence is empty
     */
    E last();

    /**
     * Inserts {@code value} before every other element.
     *
     * @param value the element to insert
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    void addFirst(E value);

    /**
     * Appends {@code value} after every other element, as {@link #add} does.
     *
     * @param value the element to append
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    default void addLast(E value) {
        add(value);
    }

    /**
     * Removes and returns the first element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this sequence is empty
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    E removeFirst();

    /**
     * Removes and returns the last element.
     *
     * @return the removed element
     * @throws java.util.NoSuchElementException if this sequence is empty
     * @throws UnsupportedOperationException if this sequence is unmodifiable
     */
    E removeLast();

    @Override
    default VectraKind kind() {
        return VectraKind.SEQUENCE;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Deque.class, void.class, void.class, Object.class);
    }

    /**
     * Collects elements for an unmodifiable sequence. Each builder builds once.
     *
     * @param <E> the element type
     */
    final class Builder<E> {

        private ObjArrayDeque<E> target;

        private Builder(ObjArrayDeque<E> target) {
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
         * Returns the unmodifiable sequence.
         *
         * @return the sequence
         * @throws IllegalStateException if this builder already built
         */
        public ObjSequence<E> build() {
            ObjSequence<E> built = ImmutableObjSequence.wrap(target());
            target = null;
            return built;
        }

        private ObjArrayDeque<E> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
