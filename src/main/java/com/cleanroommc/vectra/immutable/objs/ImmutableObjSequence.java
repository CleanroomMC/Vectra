/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.queue.objs.ObjSequence;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.queue.objs.ObjArrayDeque;

import java.util.Iterator;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class ImmutableObjSequence<E> implements ObjSequence<E>, Immutable {

    private static final ObjSequence<?> EMPTY = new ImmutableObjSequence<>(new ObjArrayDeque<>());

    private final ObjSequence<E> delegate;

    private ImmutableObjSequence(ObjSequence<E> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <E> ObjSequence<E> of() {
        return (ObjSequence<E>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <E> ObjSequence<E> copyOf(ObjCollection<? extends E> source) {
        if (source instanceof ImmutableObjSequence<?> immutable) {
            return (ObjSequence<E>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableObjSequence<>(new ObjArrayDeque<>(source));
    }

    public static <E> ObjSequence<E> wrap(ObjSequence<E> target) {
        if (target instanceof ImmutableObjSequence<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjSequence<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean contains(E value) {
        return delegate.contains(value);
    }

    @Override
    public boolean add(E value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(ObjCollection<? extends E> values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(E value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterator<E> iterator() {
        Iterator<E> it = delegate.iterator();
        return new Iterator<>() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public E next() {
                return it.next();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(ObjCollection<E> values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(ObjCollection<E> values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<E> stream() {
        return delegate.stream();
    }

    @Override
    public E first() {
        return delegate.first();
    }

    @Override
    public E last() {
        return delegate.last();
    }

    @Override
    public void addFirst(E value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addLast(E value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public E removeFirst() {
        throw new UnsupportedOperationException();
    }

    @Override
    public E removeLast() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean equals(Object o) {
        return o == this || delegate.equals(o);
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }

    @Override
    public String toString() {
        return delegate.toString();
    }

}
