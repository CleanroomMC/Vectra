/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.set.objs.ObjOrderedSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.set.objs.ObjLinkedSet;
import com.cleanroommc.vectra.set.refs.RefHashSet;

import java.util.Collections;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class ImmutableObjOrderedSet<E> implements ObjOrderedSet<E>, Immutable {

    private static final ObjOrderedSet<?> EMPTY = new ImmutableObjOrderedSet<>(new ObjLinkedSet<>());

    private final ObjOrderedSet<E> delegate;

    private ImmutableObjOrderedSet(ObjOrderedSet<E> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <E> ObjOrderedSet<E> of() {
        return (ObjOrderedSet<E>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <E> ObjOrderedSet<E> copyOf(ObjCollection<? extends E> source) {
        if (source instanceof ImmutableObjOrderedSet || source instanceof ImmutableKeyedObjOrderedSet) {
            return (ObjOrderedSet<E>) source;
        }
        if (Contracts.keySemantics(source) == KeySemantics.Identity.class) {
            Object[] order = source.stream().toArray();
            RefHashSet<E> lookup = new RefHashSet<>(order.length);
            for (Object element : order) {
                lookup.add((E) element);
            }
            return new ImmutableKeyedObjOrderedSet<>(lookup, order);
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableObjOrderedSet<>(new ObjLinkedSet<>(source));
    }

    public static <E> ObjOrderedSet<E> wrap(ObjOrderedSet<E> target) {
        if (target instanceof ImmutableObjOrderedSet<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjOrderedSet<>(target);
    }

    @Override
    public ObjOrderedSet<E> reversed() {
        return new ImmutableObjOrderedSet<>(delegate.reversed());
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
