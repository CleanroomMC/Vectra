/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.queue.objs.ObjPriorityQueue;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.queue.objs.ObjHeapPriorityQueue;

import java.util.Comparator;
import java.util.Iterator;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class ImmutableObjPriorityQueue<E> implements ObjPriorityQueue<E>, Immutable {

    private final ObjPriorityQueue<E> delegate;

    private ImmutableObjPriorityQueue(ObjPriorityQueue<E> delegate) {
        this.delegate = delegate;
    }

    public static <E> ObjPriorityQueue<E> of() {
        return new ImmutableObjPriorityQueue<>(new ObjHeapPriorityQueue<>());
    }

    @SuppressWarnings("unchecked")
    public static <E> ObjPriorityQueue<E> copyOf(ObjCollection<? extends E> source) {
        if (source instanceof ImmutableObjPriorityQueue<?> immutable) {
            return (ObjPriorityQueue<E>) immutable;
        }
        ObjHeapPriorityQueue<E> copy = new ObjHeapPriorityQueue<>(source instanceof ObjPriorityQueue<?> ordered
                        ? (Comparator<? super E>) ordered.comparator()
                        : null);
        copy.addAll(source);
        return new ImmutableObjPriorityQueue<>(copy);
    }

    public static <E> ObjPriorityQueue<E> wrap(ObjPriorityQueue<E> target) {
        if (target instanceof ImmutableObjPriorityQueue<?>) {
            return target;
        }
        return new ImmutableObjPriorityQueue<>(target);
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
    public E removeFirst() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Comparator<? super E> comparator() {
        return delegate.comparator();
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
