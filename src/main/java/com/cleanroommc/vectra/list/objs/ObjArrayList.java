/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.list.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.api.trait.Trimmable;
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

/**
 * Resizable {@code Object[]}-backed {@link ObjList}. Elements are compared with {@code equals}.
 * Indexed access takes O(1) time. Appending takes amortized O(1) time.
 *
 * @param <E> the element type
 */
@SuppressWarnings("unchecked")
public final class ObjArrayList<E> implements ObjList<E>, Trimmable {

    private static final int DEFAULT_CAPACITY = 10;

    private Object[] elements;
    private int size;

    /**
     * Creates an empty list. The backing array is allocated on the first insertion.
     */
    public ObjArrayList() {
        elements = SharedArrays.OBJS_0;
    }

    /**
     * Creates an empty list with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    public ObjArrayList(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Negative capacity: " + capacity);
        }
        elements = capacity == 0 ? SharedArrays.OBJS_0 : new Object[capacity];
    }

    /**
     * Creates a list containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public ObjArrayList(ObjCollection<? extends E> values) {
        elements = values.toArray();
        size = elements.length;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(E value) {
        return indexOf(value) >= 0;
    }

    @Override
    public E get(int index) {
        Objects.checkIndex(index, size);
        return (E) elements[index];
    }

    @Override
    public E set(int index, E value) {
        Objects.requireNonNull(value);
        Objects.checkIndex(index, size);
        E old = (E) elements[index];
        elements[index] = value;
        return old;
    }

    @Override
    public boolean add(E value) {
        Objects.requireNonNull(value);
        if (size == elements.length) {
            grow();
        }
        elements[size++] = value;
        return true;
    }

    @Override
    public void add(int index, E value) {
        Objects.requireNonNull(value);
        Objects.checkIndex(index, size + 1);
        if (size == elements.length) {
            grow();
        }
        System.arraycopy(elements, index, elements, index + 1, size - index);
        elements[index] = value;
        size++;
    }

    @Override
    public E removeAt(int index) {
        Objects.checkIndex(index, size);
        E old = (E) elements[index];
        System.arraycopy(elements, index + 1, elements, index, --size - index);
        elements[size] = null;
        return old;
    }

    @Override
    public boolean remove(E value) {
        int index = indexOf(value);
        if (index < 0) {
            return false;
        }
        removeAt(index);
        return true;
    }

    @Override
    public void clear() {
        Arrays.fill(elements, 0, size, null);
        size = 0;
    }

    @Override
    public void trimToSize() {
        if (size < elements.length) {
            elements = size == 0 ? SharedArrays.OBJS_0 : Arrays.copyOf(elements, size);
        }
    }

    @Override
    public int indexOf(E value) {
        Objects.requireNonNull(value);
        Object[] elements = this.elements;
        for (int i = 0, n = size; i < n; i++) {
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
        for (int i = size - 1; i >= 0; i--) {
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
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next < size;
            }

            @Override
            public E next() {
                if (next >= size) {
                    throw new NoSuchElementException();
                }
                return (E) elements[last = next++];
            }

            @Override
            public void remove() {
                if (last < 0) {
                    throw new IllegalStateException();
                }
                removeAt(last);
                next = last;
                last = -1;
            }

        };
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        Object[] elements = this.elements;
        for (int i = 0, n = size; i < n; i++) {
            action.accept((E) elements[i]);
        }
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        Object[] elements = this.elements;
        for (int i = 0, n = size; i < n; i++) {
            if (!action.test((E) elements[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        Object[] elements = this.elements;
        int n = size;
        int kept = 0;
        int i = 0;
        try {
            for (; i < n; i++) {
                Object e = elements[i];
                if (!filter.test((E) e)) {
                    elements[kept++] = e;
                }
            }
        } finally {
            if (i < n) {
                System.arraycopy(elements, i, elements, kept, n - i);
                kept += n - i;
            }
            Arrays.fill(elements, kept, n, null);
            size = kept;
        }
        return kept != n;
    }

    @Override
    public Object[] toArray() {
        return Arrays.copyOf(elements, size);
    }

    @Override
    public Stream<E> stream() {
        return StreamSupport.stream(Spliterators.spliterator(elements, 0, size,
                        Spliterator.ORDERED | Spliterator.NONNULL),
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
        return Contracts.hashCode(this);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private void grow() {
        int length = elements.length;
        elements = Arrays.copyOf(elements, length == 0 ? DEFAULT_CAPACITY : length + (length >> 1) + 1);
    }

}
