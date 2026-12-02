/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.objs;

import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.internal.Contracts;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Live reverse-order view of an {@link ObjList}. Writes go through to the backing list.
 *
 * @param <E> the element type
 */
public final class ReversedObjList<E> implements ObjList<E> {

    private final ObjList<E> list;

    public ReversedObjList(ObjList<E> list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public boolean contains(E value) {
        return list.contains(value);
    }

    @Override
    public E get(int index) {
        return list.get(flip(index));
    }

    @Override
    public E set(int index, E value) {
        return list.set(flip(index), value);
    }

    @Override
    public boolean add(E value) {
        list.add(0, value);
        return true;
    }

    @Override
    public void add(int index, E value) {
        list.add(list.size() - index, value);
    }

    @Override
    public E removeAt(int index) {
        return list.removeAt(flip(index));
    }

    @Override
    public boolean remove(E value) {
        int index = list.lastIndexOf(value);
        if (index < 0) {
            return false;
        }
        list.removeAt(index);
        return true;
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        return list.removeIf(filter);
    }

    @Override
    public void clear() {
        list.clear();
    }

    @Override
    public int indexOf(E value) {
        int index = list.lastIndexOf(value);
        return index < 0 ? -1 : flip(index);
    }

    @Override
    public int lastIndexOf(E value) {
        int index = list.indexOf(value);
        return index < 0 ? -1 : flip(index);
    }

    @Override
    public E first() {
        return list.last();
    }

    @Override
    public E last() {
        return list.first();
    }

    @Override
    public void addFirst(E value) {
        list.addLast(value);
    }

    @Override
    public void addLast(E value) {
        list.addFirst(value);
    }

    @Override
    public E removeFirst() {
        return list.removeLast();
    }

    @Override
    public E removeLast() {
        return list.removeFirst();
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {

            private int next = list.size() - 1;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next >= 0;
            }

            @Override
            public E next() {
                if (next < 0) {
                    throw new NoSuchElementException();
                }
                return list.get(last = next--);
            }

            @Override
            public void remove() {
                if (last < 0) {
                    throw new IllegalStateException();
                }
                list.removeAt(last);
                last = -1;
            }

        };
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        for (int i = list.size() - 1; i >= 0; i--) {
            action.accept(list.get(i));
        }
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        for (int i = list.size() - 1; i >= 0; i--) {
            if (!action.test(list.get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Stream<E> stream() {
        int last = list.size() - 1;
        return IntStream.rangeClosed(0, last).mapToObj(i -> list.get(last - i));
    }

    @Override
    public Object[] toArray() {
        Object[] values = list.toArray();
        Collections.reverse(Arrays.asList(values));
        return values;
    }

    @Override
    public List<E> asList() {
        return new ObjListView<>(this);
    }

    @Override
    public ObjList<E> reversed() {
        return list;
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.equals(this, o);
    }

    @Override
    public int hashCode() {
        return Contracts.hashCode(this);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private int flip(int index) {
        return list.size() - 1 - index;
    }

}
