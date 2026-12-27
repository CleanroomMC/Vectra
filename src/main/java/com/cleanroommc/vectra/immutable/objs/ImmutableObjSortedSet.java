/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.set.objs.ObjSortedSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.set.objs.ObjTreeSet;

import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class ImmutableObjSortedSet<E> implements ObjSortedSet<E>, Immutable {

    private final ObjSortedSet<E> delegate;

    private ImmutableObjSortedSet(ObjSortedSet<E> delegate) {
        this.delegate = delegate;
    }

    public static <E> ObjSortedSet<E> of() {
        return new ImmutableObjSortedSet<>(new ObjTreeSet<>());
    }

    @SuppressWarnings("unchecked")
    public static <E> ObjSortedSet<E> copyOf(ObjCollection<? extends E> source) {
        if (source instanceof ImmutableObjSortedSet<?> immutable) {
            return (ObjSortedSet<E>) immutable;
        }
        ObjTreeSet<E> copy = new ObjTreeSet<>(source instanceof ObjSortedSet<?> ordered
                        ? (Comparator<? super E>) ordered.comparator()
                        : null);
        copy.addAll(source);
        return new ImmutableObjSortedSet<>(copy);
    }

    public static <E> ObjSortedSet<E> wrap(ObjSortedSet<E> target) {
        if (target instanceof ImmutableObjSortedSet<?>) {
            return target;
        }
        return new ImmutableObjSortedSet<>(target);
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
    public E addOrGet(E value) {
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
    public Set<E> asSet() {
        return Collections.unmodifiableSet(delegate.asSet());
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
    public E removeFirst() {
        throw new UnsupportedOperationException();
    }

    @Override
    public E removeLast() {
        throw new UnsupportedOperationException();
    }

    @Override
    public E floor(E value) {
        return delegate.floor(value);
    }

    @Override
    public E ceiling(E value) {
        return delegate.ceiling(value);
    }

    @Override
    public E lower(E value) {
        return delegate.lower(value);
    }

    @Override
    public E higher(E value) {
        return delegate.higher(value);
    }

    @Override
    public Comparator<? super E> comparator() {
        return delegate.comparator();
    }

    @Override
    public ObjSortedSet<E> reversed() {
        return new ImmutableObjSortedSet<>(delegate.reversed());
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
