/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.list.objs.ObjArrayList;

import java.util.Iterator;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class ImmutableObjCollection<E> implements ObjCollection<E>, Immutable {

    private static final ObjCollection<?> EMPTY = new ImmutableObjCollection<>(new ObjArrayList<>());

    private final ObjCollection<E> delegate;

    private ImmutableObjCollection(ObjCollection<E> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <E> ObjCollection<E> of() {
        return (ObjCollection<E>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <E> ObjCollection<E> copyOf(ObjCollection<? extends E> source) {
        if (source instanceof ImmutableObjCollection<?> immutable) {
            return (ObjCollection<E>) immutable;
        }
        if (Contracts.keySemantics(source) == KeySemantics.Identity.class) {
            return source instanceof Immutable ? (ObjCollection<E>) source : ImmutableObjSet.copyOf(source);
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableObjCollection<>(new ObjArrayList<>(source));
    }

    public static <E> ObjCollection<E> wrap(ObjCollection<E> target) {
        if (target instanceof ImmutableObjCollection<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjCollection<>(target);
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
