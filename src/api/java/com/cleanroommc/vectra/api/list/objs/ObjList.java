/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.list.objs;

import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.queue.objs.ObjSequence;
import com.cleanroommc.vectra.api.trait.Reversible;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjList;
import com.cleanroommc.vectra.list.objs.ObjArrayList;
import com.cleanroommc.vectra.list.objs.StampedObjList;
import com.cleanroommc.vectra.view.objs.ReversedObjList;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.RandomAccess;
import java.util.function.UnaryOperator;

/**
 * Ordered, index-addressed {@link ObjSequence}.
 *
 * <p>Use {@link #create()} for indexed access and appends, or {@link #concurrent()} for shared access.
 * For frequent additions and removals at both ends, use
 * {@link com.cleanroommc.vectra.queue.objs.ObjArrayDeque} to avoid shifting elements.
 *
 * <p>{@code equals} and {@code hashCode} follow {@link List}, so a list and its {@link #asList()} view hash alike.
 * Equality holds between Vectra lists only. Compare against a JDK list through {@code asList().equals(other)}.
 *
 * @param <E> the element type
 */
public interface ObjList<E> extends ObjSequence<E>, Reversible<ObjList<E>>, RandomAccess {

    /**
     * Returns an unmodifiable list of {@code values}, as {@link List#of(Object[])} does.
     *
     * @param <E> the element type
     * @param values the elements
     * @return an unmodifiable list containing {@code values}
     * @throws NullPointerException if any element is {@code null}
     */
    @SafeVarargs
    static <E> ObjList<E> of(E... values) {
        return ImmutableObjList.of(values);
    }

    /**
     * Returns an unmodifiable list of {@code values} in iteration order, as {@link List#copyOf} does. Returns
     * {@code values} itself if it is already unmodifiable.
     *
     * @param <E> the element type
     * @param values the elements
     * @return an unmodifiable list containing the elements of {@code values}
     */
    static <E> ObjList<E> copyOf(ObjCollection<? extends E> values) {
        return ImmutableObjList.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable list.
     *
     * @param <E> the element type
     * @return a new builder
     */
    static <E> Builder<E> builder() {
        return new Builder<>(new ObjArrayList<>());
    }

    /**
     * Returns a builder for an unmodifiable list, sized for {@code expectedSize} elements.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new builder
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static <E> Builder<E> builder(int expectedSize) {
        return new Builder<>(new ObjArrayList<>(expectedSize));
    }

    /**
     * Returns a new, empty {@link StampedObjList}.
     *
     * @param <E> the element type
     * @return a new list
     */
    static <E> ObjList<E> concurrent() {
        return new StampedObjList<>();
    }

    /**
     * Returns a new, empty {@link StampedObjList} with room for {@code expectedSize} elements before it grows.
     *
     * @param <E> the element type
     * @param expectedSize the number of elements to expect
     * @return a new list
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    static <E> ObjList<E> concurrent(int expectedSize) {
        return new StampedObjList<>(expectedSize);
    }

    /**
     * Returns a new, empty {@link ObjArrayList}.
     *
     * @param <E> the element type
     * @return a new list
     */
    static <E> ObjList<E> create() {
        return new ObjArrayList<>();
    }

    /**
     * Returns a new, empty {@link ObjArrayList} with room for {@code capacity} elements before it grows.
     *
     * @param <E> the element type
     * @param capacity the initial capacity
     * @return a new list
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    static <E> ObjList<E> create(int capacity) {
        return new ObjArrayList<>(capacity);
    }

    /**
     * Returns the element at {@code index}.
     *
     * @param index the index of the element
     * @return the element at {@code index}
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    E get(int index);

    /**
     * Replaces the element at {@code index}.
     *
     * @param index the index of the element
     * @param value the new element
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    E set(int index, E value);

    /**
     * Inserts {@code value} at {@code index}. Every later element shifts up by one.
     *
     * @param index the position to insert at
     * @param value the element to insert
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index > size()}
     */
    void add(int index, E value);

    /**
     * Replaces the element at {@code index} with {@code update.apply(element)} and returns the new element.
     *
     * @param index the index of the element
     * @param update the function that computes the new element
     * @return the new element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default E updateAndGet(int index, UnaryOperator<E> update) {
        E value = update.apply(get(index));
        set(index, value);
        return value;
    }

    /**
     * Replaces the element at {@code index} with {@code update.apply(element)} and returns the previous element.
     *
     * @param index the index of the element
     * @param update the function that computes the new element
     * @return the previous element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    default E getAndUpdate(int index, UnaryOperator<E> update) {
        return set(index, update.apply(get(index)));
    }

    /**
     * Removes the element at {@code index}. Every later element shifts down by one.
     *
     * @param index the position in the list
     * @return the removed element
     * @throws UnsupportedOperationException if this list is unmodifiable
     * @throws IndexOutOfBoundsException if {@code index < 0 || index >= size()}
     */
    E removeAt(int index);

    /**
     * Removes the first occurrence of {@code value} from this list, if present.
     *
     * <p>This scans the list, so it takes O(n) time.
     *
     * @param value the element to remove
     * @return {@code true} if this list changed as a result of the call
     * @throws UnsupportedOperationException if this list is unmodifiable
     */
    @Override
    boolean remove(E value);

    /**
     * Returns the index of the first occurrence of {@code value} in this list, or {@code -1} if the list does not
     * contain it.
     *
     * <p>This scans the list, so it takes O(n) time.
     *
     * @param value the element to look for
     * @return the index of the first occurrence of {@code value}, or {@code -1} if absent
     */
    int indexOf(E value);

    /**
     * Returns the index of the last occurrence of {@code value} in this list, or {@code -1} if the list does not
     * contain it.
     *
     * <p>This scans the list, so it takes O(n) time.
     *
     * @param value the element to look for
     * @return the index of the last occurrence of {@code value}, or {@code -1} if absent
     */
    int lastIndexOf(E value);

    @Override
    default E first() {
        if (isEmpty()) {
            throw new NoSuchElementException();
        }
        return get(0);
    }

    @Override
    default E last() {
        if (isEmpty()) {
            throw new NoSuchElementException();
        }
        return get(size() - 1);
    }

    @Override
    default void addFirst(E value) {
        add(0, value);
    }

    @Override
    default E removeFirst() {
        if (isEmpty()) {
            throw new NoSuchElementException();
        }
        return removeAt(0);
    }

    @Override
    default E removeLast() {
        if (isEmpty()) {
            throw new NoSuchElementException();
        }
        return removeAt(size() - 1);
    }

    /**
     * Returns a live {@link List} view. Each call creates a new view.
     *
     * @return a view of this list
     */
    List<E> asList();

    @Override
    default ObjList<E> reversed() {
        return new ReversedObjList<>(this);
    }

    @Override
    default VectraKind kind() {
        return VectraKind.LIST;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(List.class, void.class, void.class, Object.class);
    }

    /**
     * Collects elements for an unmodifiable list. Each builder builds once.
     *
     * @param <E> the element type
     */
    final class Builder<E> {

        private ObjArrayList<E> list;

        private Builder(ObjArrayList<E> list) {
            this.list = list;
        }

        /**
         * Appends {@code value}.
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
         * Appends every value in {@code values}.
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
         * Returns the unmodifiable list.
         *
         * @return the list
         * @throws IllegalStateException if this builder already built
         */
        public ObjList<E> build() {
            ObjList<E> built = ImmutableObjList.copyOf(target());
            list = null;
            return built;
        }

        private ObjArrayList<E> target() {
            if (list == null) {
                throw new IllegalStateException("Builder already built");
            }
            return list;
        }

    }

}
