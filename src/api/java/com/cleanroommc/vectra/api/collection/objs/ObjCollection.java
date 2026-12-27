/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.api.collection.objs;

import com.cleanroommc.vectra.api.Vectra;
import com.cleanroommc.vectra.api.VectraKind;
import com.cleanroommc.vectra.immutable.objs.ImmutableObjCollection;
import com.cleanroommc.vectra.list.objs.ObjArrayList;

import java.util.Collection;
import java.util.Iterator;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Collection of non-null objects.
 *
 * <p>Unrelated to {@link java.util.Collection}, like the primitive collections. Elements are objects already, so it is
 * {@link Iterable} and enhanced {@code for} loops work without boxing. Use the {@code asSet()} bridge of the subtypes to
 * hand one to JDK APIs.
 *
 * <p>Every method throws {@link NullPointerException} for a {@code null} element.
 *
 * @param <E> the element type
 */
public interface ObjCollection<E> extends Iterable<E>, Vectra {

    /**
     * Returns an unmodifiable collection of {@code values}.
     *
     * @param <E> the element type
     * @param values the elements
     * @return an unmodifiable collection containing {@code values}
     * @throws NullPointerException if any element is {@code null}
     */
    @SafeVarargs
    static <E> ObjCollection<E> of(E... values) {
        ObjArrayList<E> copy = new ObjArrayList<>(values.length);
        for (E value : values) {
            copy.add(value);
        }
        return ImmutableObjCollection.wrap(copy);
    }

    /**
     * Returns an unmodifiable copy of {@code values}. Returns {@code values} itself if it is already an
     * unmodifiable collection.
     *
     * @param <E> the element type
     * @param values the elements
     * @return an unmodifiable collection containing the elements of {@code values}
     */
    static <E> ObjCollection<E> copyOf(ObjCollection<? extends E> values) {
        return ImmutableObjCollection.copyOf(values);
    }

    /**
     * Returns a builder for an unmodifiable collection.
     *
     * @param <E> the element type
     * @return a new builder
     */
    static <E> Builder<E> builder() {
        return new Builder<>(new ObjArrayList<>());
    }

    /**
     * Returns a builder for an unmodifiable collection, sized for {@code expectedSize} elements.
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
     * Returns the number of elements in this collection.
     *
     * @return the number of elements in this collection
     */
    int size();

    /**
     * Returns {@code true} if this collection contains no elements.
     *
     * @return {@code true} if this collection contains no elements
     */
    default boolean isEmpty() {
        return size() == 0;
    }

    /**
     * Returns {@code true} if this collection contains {@code value}.
     *
     * @param value the element to look for
     * @return {@code true} if this collection contains {@code value}
     * @throws NullPointerException if {@code value} is {@code null}
     */
    boolean contains(E value);

    /**
     * Returns {@code true} if this collection contains every element of {@code values}.
     *
     * @param values the elements to look for
     * @return {@code true} if every element of {@code values} is present
     */
    default boolean containsAll(ObjCollection<? extends E> values) {
        return values.forEachWhile(this::contains);
    }

    /**
     * Adds {@code value} to this collection.
     *
     * @param value the element to add
     * @return {@code true} if this collection changed
     * @throws UnsupportedOperationException if this collection is unmodifiable
     * @throws NullPointerException if {@code value} is {@code null}
     */
    boolean add(E value);

    /**
     * Adds every element of {@code values} to this collection.
     *
     * @param values the elements to add
     * @return {@code true} if this collection changed
     * @throws UnsupportedOperationException if this collection is unmodifiable
     */
    default boolean addAll(ObjCollection<? extends E> values) {
        boolean[] changed = { false };
        values.forEach(v -> changed[0] |= add(v));
        return changed[0];
    }

    /**
     * Removes one occurrence of {@code value} from this collection.
     *
     * @param value the element to remove
     * @return {@code true} if this collection changed
     * @throws UnsupportedOperationException if this collection is unmodifiable
     * @throws NullPointerException if {@code value} is {@code null}
     */
    boolean remove(E value);

    /**
     * Removes every element from this collection.
     *
     * @throws UnsupportedOperationException if this collection is unmodifiable
     */
    void clear();

    /**
     * Returns an iterator over the elements of this collection.
     *
     * @return an iterator over the elements of this collection
     */
    @Override
    Iterator<E> iterator();

    /**
     * Performs {@code action} on every element of this collection, until all elements are processed or {@code action}
     * throws. Exceptions thrown by {@code action} reach the caller.
     *
     * <p>{@code action} must not modify this collection, except on a concurrent collection, where the traversal is
     * weakly consistent.
     *
     * @param action the action to perform on each element
     */
    @Override
    void forEach(Consumer<? super E> action);

    /**
     * Performs {@code action} on elements of this collection until {@code action} returns {@code false} or every
     * element is processed.
     *
     * @param action receives each element
     * @return {@code true} if every element was visited
     */
    boolean forEachWhile(Predicate<? super E> action);

    /**
     * Removes every element of this collection that matches {@code filter}.
     *
     * @param filter selects the elements to remove
     * @return {@code true} if any element was removed
     * @throws UnsupportedOperationException if this collection is unmodifiable
     */
    boolean removeIf(Predicate<? super E> filter);

    /**
     * Removes every element of this collection that {@code values} contains.
     *
     * @param values the elements to remove
     * @return {@code true} if any element was removed
     * @throws UnsupportedOperationException if this collection is unmodifiable
     */
    default boolean removeAll(ObjCollection<E> values) {
        return removeIf(values::contains);
    }

    /**
     * Removes every element of this collection that {@code values} does not contain.
     *
     * @param values the elements to keep
     * @return {@code true} if any element was removed
     * @throws UnsupportedOperationException if this collection is unmodifiable
     */
    default boolean retainAll(ObjCollection<E> values) {
        return removeIf(v -> !values.contains(v));
    }

    /**
     * Returns a sequential stream over the elements of this collection.
     *
     * @return a sequential stream over the elements of this collection
     */
    Stream<E> stream();

    /**
     * Returns a new array of the elements of this collection.
     *
     * @return the elements of this collection
     */
    default Object[] toArray() {
        return stream().toArray();
    }

    @Override
    default VectraKind kind() {
        return VectraKind.COLLECTION;
    }

    @Override
    default Type jdkEquivalent() {
        return new Type(Collection.class, void.class, void.class, Object.class);
    }

    /**
     * Collects elements for an unmodifiable collection. Each builder builds once.
     *
     * @param <E> the element type
     */
    final class Builder<E> {

        private ObjArrayList<E> target;

        private Builder(ObjArrayList<E> target) {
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
         * Returns the unmodifiable collection.
         *
         * @return the collection
         * @throws IllegalStateException if this builder already built
         */
        public ObjCollection<E> build() {
            ObjCollection<E> built = ImmutableObjCollection.wrap(target());
            target = null;
            return built;
        }

        private ObjArrayList<E> target() {
            if (target == null) {
                throw new IllegalStateException("Builder already built");
            }
            return target;
        }

    }

}
