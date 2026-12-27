/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.set.objs.ObjOrderedSet;
import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.api.trait.IdentityKeyed;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.view.objs.ObjSetView;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Read-only ordered copy of an identity set. A hash set tests membership, and an array holds the elements in
 * encounter order.
 */
final class ImmutableKeyedObjOrderedSet<E> implements ObjOrderedSet<E>, Immutable, KeySemantics, IdentityKeyed {

    private final ObjSet<E> delegate;
    private final Object[] order;

    ImmutableKeyedObjOrderedSet(ObjSet<E> delegate, Object[] order) {
        this.delegate = delegate;
        this.order = order;
    }

    @Override
    public Object keySemantics() {
        return Contracts.keySemantics(delegate);
    }

    @Override
    public ObjOrderedSet<E> reversed() {
        Object[] reversed = new Object[order.length];
        for (int i = 0; i < order.length; i++) {
            reversed[i] = order[order.length - 1 - i];
        }
        return new ImmutableKeyedObjOrderedSet<>(delegate, reversed);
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
        return stream().iterator();
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        for (Object element : order) {
            action.accept((E) element);
        }
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        for (Object element : order) {
            if (!action.test((E) element)) {
                return false;
            }
        }
        return true;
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
        return Arrays.stream(order).map(element -> (E) element);
    }

    @Override
    public Set<E> asSet() {
        return new ObjSetView<>(this);
    }

    @Override
    public E first() {
        if (order.length == 0) {
            throw new NoSuchElementException();
        }
        return (E) order[0];
    }

    @Override
    public E last() {
        if (order.length == 0) {
            throw new NoSuchElementException();
        }
        return (E) order[order.length - 1];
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
        return Contracts.equals(this, o);
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

}
