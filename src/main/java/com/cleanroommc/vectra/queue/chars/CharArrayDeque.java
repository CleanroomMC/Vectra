/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.queue.chars;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.collection.chars.CharIterator;
import com.cleanroommc.vectra.api.function.CharConsumer;
import com.cleanroommc.vectra.api.function.CharPredicate;
import com.cleanroommc.vectra.api.queue.chars.CharSeq;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;

import java.util.NoSuchElementException;
import java.util.stream.IntStream;

/**
 * {@link CharSeq} for FIFO queues and stacks. The circular array lets either end move
 * without shifting the remaining elements.
 * Adding at either end takes amortized O(1) time. Removing at either end takes O(1) time.
 *
 * <p>The backing array is allocated on the first insertion unless a capacity is given.
 */
public final class CharArrayDeque implements CharSeq, Trimmable {

    private static final int DEFAULT_CAPACITY = 16;

    private char[] elements;
    private int head;
    private int size;

    /**
     * Creates an empty deque.
     */
    public CharArrayDeque() {
        elements = SharedArrays.CHARS_0;
    }

    /**
     * Creates an empty deque with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @throws IllegalArgumentException if {@code capacity} is negative or greater than 2<sup>30</sup>
     */
    public CharArrayDeque(int capacity) {
        elements = capacity == 0 ? SharedArrays.CHARS_0 : new char[capacityFor(capacity)];
    }

    /**
     * Creates a deque containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public CharArrayDeque(CharCollection values) {
        char[] copy = values.toCharArray();
        elements = copy.length == 0 ? SharedArrays.CHARS_0 : new char[capacityFor(copy.length)];
        System.arraycopy(copy, 0, elements, 0, copy.length);
        size = copy.length;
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
    public boolean contains(char value) {
        return indexOf(value) >= 0;
    }

    @Override
    public boolean add(char value) {
        addLast(value);
        return true;
    }

    @Override
    public void addFirst(char value) {
        if (size == elements.length) {
            grow();
        }
        head = (head - 1) & (elements.length - 1);
        elements[head] = value;
        size++;
    }

    @Override
    public void addLast(char value) {
        if (size == elements.length) {
            grow();
        }
        elements[(head + size) & (elements.length - 1)] = value;
        size++;
    }

    @Override
    public char firstChar() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return elements[head];
    }

    @Override
    public char lastChar() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return elements[(head + size - 1) & (elements.length - 1)];
    }

    @Override
    public char removeFirstChar() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        char value = elements[head];
        head = (head + 1) & (elements.length - 1);
        size--;
        return value;
    }

    @Override
    public char removeLastChar() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return elements[(head + --size) & (elements.length - 1)];
    }

    @Override
    public boolean removeValue(char value) {
        int index = indexOf(value);
        if (index < 0) {
            return false;
        }
        removeAt(index);
        return true;
    }

    @Override
    public void clear() {
        head = 0;
        size = 0;
    }

    @Override
    public void trimToSize() {
        int capacity = size == 0 ? 0 : capacityFor(size);
        if (capacity < elements.length) {
            elements = capacity == 0 ? SharedArrays.CHARS_0 : copyTo(new char[capacity]);
            head = 0;
        }
    }

    @Override
    public CharIterator iterator() {
        return new CharIterator() {

            private int next;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next < size;
            }

            @Override
            public char nextChar() {
                if (next >= size) {
                    throw new NoSuchElementException();
                }
                return elements[(head + (last = next++)) & (elements.length - 1)];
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
    public void forEach(CharConsumer action) {
        char[] elements = this.elements;
        int mask = elements.length - 1;
        for (int i = 0, n = size; i < n; i++) {
            action.accept(elements[(head + i) & mask]);
        }
    }

    @Override
    public boolean forEachWhile(CharPredicate action) {
        char[] elements = this.elements;
        int mask = elements.length - 1;
        for (int i = 0, n = size; i < n; i++) {
            if (!action.test(elements[(head + i) & mask])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(CharPredicate filter) {
        char[] elements = this.elements;
        int mask = elements.length - 1;
        int n = size;
        int kept = 0;
        int i = 0;
        try {
            for (; i < n; i++) {
                char e = elements[(head + i) & mask];
                if (!filter.test(e)) {
                    elements[(head + kept++) & mask] = e;
                }
            }
        } finally {
            for (; i < n; i++) {
                elements[(head + kept++) & mask] = elements[(head + i) & mask];
            }
            size = kept;
        }
        return kept != n;
    }

    @Override
    public IntStream intStream() {
        int end = head + size;
        if (end <= elements.length) {
            return ArraySpliterators.stream(elements, head, end);
        }
        return IntStream.concat(ArraySpliterators.stream(elements, head, elements.length), ArraySpliterators.stream(
                        elements, 0, end - elements.length));
    }

    @Override
    public char[] toCharArray() {
        return copyTo(new char[size]);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private int indexOf(char value) {
        char[] elements = this.elements;
        int mask = elements.length - 1;
        for (int i = 0, n = size; i < n; i++) {
            if (elements[(head + i) & mask] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Removes the element {@code index} places after the head, moving whichever side of it is shorter.
     */
    private void removeAt(int index) {
        char[] elements = this.elements;
        int mask = elements.length - 1;
        if (index < size >>> 1) {
            for (int i = index; i > 0; i--) {
                elements[(head + i) & mask] = elements[(head + i - 1) & mask];
            }
            head = (head + 1) & mask;
        } else {
            for (int i = index + 1; i < size; i++) {
                elements[(head + i - 1) & mask] = elements[(head + i) & mask];
            }
        }
        size--;
    }

    private char[] copyTo(char[] target) {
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
        elements = copyTo(new char[length == 0 ? DEFAULT_CAPACITY : length << 1]);
        head = 0;
    }

}
