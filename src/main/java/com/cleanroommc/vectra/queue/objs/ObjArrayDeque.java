/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.queue.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.queue.objs.ObjSequence;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * {@link ObjSequence} for FIFO queues and stacks. The circular array lets either end move
 * without shifting the remaining elements.
 * Adding at either end takes amortized O(1) time. Removing at either end takes O(1) time.
 * Elements must not be {@code null}.
 *
 * <p>The backing array is allocated on the first insertion unless a capacity is given.
 *
 * @param <E> the element type
 */
@SuppressWarnings("unchecked")
public final class ObjArrayDeque<E> implements ObjSequence<E>, Trimmable {

    private static final int DEFAULT_CAPACITY = 16;

    private Object[] elements;
    private int head;
    private int size;

    /**
     * Creates an empty deque.
     */
    public ObjArrayDeque() {
        elements = SharedArrays.OBJS_0;
    }

    /**
     * Creates an empty deque with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @throws IllegalArgumentException if {@code capacity} is negative or greater than 2<sup>30</sup>
     */
    public ObjArrayDeque(int capacity) {
        elements = capacity == 0 ? SharedArrays.OBJS_0 : new Object[capacityFor(capacity)];
    }

    /**
     * Creates a deque containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is or contains {@code null}
     */
    public ObjArrayDeque(ObjCollection<? extends E> values) {
        this(values.size());
        values.forEach(this::addLast);
    }

    private static int capacityFor(int capacity) {
        if (capacity < 0 || capacity > 1 << 30) {
            throw new IllegalArgumentException("Illegal capacity: " + capacity);
        }
        return Math.max(DEFAULT_CAPACITY, Integer.highestOneBit(capacity - 1) << 1);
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
    public boolean add(E value) {
        addLast(value);
        return true;
    }

    @Override
    public void addFirst(E value) {
        Objects.requireNonNull(value);
        if (size == elements.length) {
            grow();
        }
        head = (head - 1) & (elements.length - 1);
        elements[head] = value;
        size++;
    }

    @Override
    public void addLast(E value) {
        Objects.requireNonNull(value);
        if (size == elements.length) {
            grow();
        }
        elements[(head + size) & (elements.length - 1)] = value;
        size++;
    }

    @Override
    public E first() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return (E) elements[head];
    }

    @Override
    public E last() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return (E) elements[(head + size - 1) & (elements.length - 1)];
    }

    @Override
    public E removeFirst() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        E value = (E) elements[head];
        elements[head] = null;
        head = (head + 1) & (elements.length - 1);
        size--;
        return value;
    }

    @Override
    public E removeLast() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        int slot = (head + --size) & (elements.length - 1);
        E value = (E) elements[slot];
        elements[slot] = null;
        return value;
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
        int mask = elements.length - 1;
        for (int i = 0; i < size; i++) {
            elements[(head + i) & mask] = null;
        }
        head = 0;
        size = 0;
    }

    @Override
    public void trimToSize() {
        int capacity = size == 0 ? 0 : capacityFor(size);
        if (capacity < elements.length) {
            elements = capacity == 0 ? SharedArrays.OBJS_0 : copyTo(new Object[capacity]);
            head = 0;
        }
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
                return (E) elements[(head + (last = next++)) & (elements.length - 1)];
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
        int mask = elements.length - 1;
        for (int i = 0, n = size; i < n; i++) {
            action.accept((E) elements[(head + i) & mask]);
        }
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        Object[] elements = this.elements;
        int mask = elements.length - 1;
        for (int i = 0, n = size; i < n; i++) {
            if (!action.test((E) elements[(head + i) & mask])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        Object[] elements = this.elements;
        int mask = elements.length - 1;
        int n = size;
        int kept = 0;
        int i = 0;
        try {
            for (; i < n; i++) {
                Object e = elements[(head + i) & mask];
                if (!filter.test((E) e)) {
                    elements[(head + kept++) & mask] = e;
                }
            }
        } finally {
            for (; i < n; i++) {
                elements[(head + kept++) & mask] = elements[(head + i) & mask];
            }
            for (int j = kept; j < n; j++) {
                elements[(head + j) & mask] = null;
            }
            size = kept;
        }
        return kept != n;
    }

    @Override
    public Stream<E> stream() {
        int end = head + size;
        if (end <= elements.length) {
            return (Stream<E>) Arrays.stream(elements, head, end);
        }
        return (Stream<E>) Stream.concat(Arrays.stream(elements, head, elements.length), Arrays.stream(elements, 0,
                        end - elements.length));
    }

    @Override
    public Object[] toArray() {
        return copyTo(new Object[size]);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private int indexOf(E value) {
        Object[] elements = this.elements;
        int mask = elements.length - 1;
        for (int i = 0, n = size; i < n; i++) {
            if (value.equals(elements[(head + i) & mask])) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Removes the element {@code index} places after the head, moving whichever side of it is shorter.
     */
    private void removeAt(int index) {
        Object[] elements = this.elements;
        int mask = elements.length - 1;
        if (index < size >>> 1) {
            for (int i = index; i > 0; i--) {
                elements[(head + i) & mask] = elements[(head + i - 1) & mask];
            }
            elements[head] = null;
            head = (head + 1) & mask;
        } else {
            for (int i = index + 1; i < size; i++) {
                elements[(head + i - 1) & mask] = elements[(head + i) & mask];
            }
            elements[(head + size - 1) & mask] = null;
        }
        size--;
    }

    private Object[] copyTo(Object[] target) {
        int first = Math.min(size, elements.length - head);
        System.arraycopy(elements, head, target, 0, first);
        System.arraycopy(elements, 0, target, first, size - first);
        return target;
    }

    private void grow() {
        int length = elements.length;
        if (length == 1 << 30) {
            throw new IllegalStateException("Deque too large");
        }
        elements = copyTo(new Object[length == 0 ? DEFAULT_CAPACITY : length << 1]);
        head = 0;
    }

}
