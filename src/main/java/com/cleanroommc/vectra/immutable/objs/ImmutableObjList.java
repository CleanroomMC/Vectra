/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.objs.ObjListView;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@SuppressWarnings("unchecked")
public final class ImmutableObjList<E> implements ObjList<E>, Immutable {

    private static final ObjList<?> EMPTY = new ImmutableObjList<>(SharedArrays.OBJS_0);

    private final Object[] elements;

    private ImmutableObjList(Object[] elements) {
        this.elements = elements;
    }

    public static <E> ObjList<E> of(Object[] values) {
        if (values.length == 0) {
            return (ObjList<E>) EMPTY;
        }
        Object[] elements = values.clone();
        for (Object e : elements) {
            Objects.requireNonNull(e);
        }
        return new ImmutableObjList<>(elements);
    }

    public static <E> ObjList<E> copyOf(ObjCollection<? extends E> values) {
        if (values instanceof ImmutableObjList) {
            return (ObjList<E>) values;
        }
        return values.isEmpty() ? (ObjList<E>) EMPTY : new ImmutableObjList<>(values.toArray());
    }

    @Override
    public int size() {
        return elements.length;
    }

    @Override
    public boolean contains(E value) {
        return indexOf(value) >= 0;
    }

    @Override
    public E get(int index) {
        return (E) elements[Objects.checkIndex(index, elements.length)];
    }

    @Override
    public E set(int index, E value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean add(E value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void add(int index, E value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(ObjCollection<? extends E> values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public E removeAt(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(E value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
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
    public int indexOf(E value) {
        Objects.requireNonNull(value);
        Object[] elements = this.elements;
        for (int i = 0; i < elements.length; i++) {
            if (value.equals(elements[i])) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int lastIndexOf(E value) {
        Objects.requireNonNull(value);
        Object[] elements = this.elements;
        for (int i = elements.length - 1; i >= 0; i--) {
            if (value.equals(elements[i])) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {

            private int next;

            @Override
            public boolean hasNext() {
                return next < elements.length;
            }

            @Override
            public E next() {
                if (next >= elements.length) {
                    throw new NoSuchElementException();
                }
                return (E) elements[next++];
            }

        };
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        for (Object e : elements) {
            action.accept((E) e);
        }
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        for (Object e : elements) {
            if (!action.test((E) e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Object[] toArray() {
        return elements.clone();
    }

    @Override
    public Stream<E> stream() {
        return StreamSupport.stream(Spliterators.spliterator(elements, 0, elements.length,
                        Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.IMMUTABLE),
                false);
    }

    @Override
    public List<E> asList() {
        return new ObjListView<>(this);
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.equals(this, o);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(elements);
    }

    @Override
    public String toString() {
        return Arrays.toString(elements);
    }

}
