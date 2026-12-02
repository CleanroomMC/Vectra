/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.chars;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.collection.chars.CharIterator;
import com.cleanroommc.vectra.api.function.CharConsumer;
import com.cleanroommc.vectra.api.function.CharPredicate;
import com.cleanroommc.vectra.api.set.chars.CharSet;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.chars.CharSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Open-addressing {@link CharSet} with linear probing and backward shift deletion. Elements live in one {@code char[]}
 * with no tombstones.
 *
 * <p>The default constructor allocates a table for 16 entries. An expected size of 0 defers allocation to the
 * first insertion.
 *
 * <p>Modifying the set other than through the active iterator while iterating is undefined.
 */
public final class CharHashSet implements CharSet, Trimmable {

    private char[] elements;
    private int size;
    private boolean containsZero;

    /**
     * Creates an empty set.
     */
    public CharHashSet() {
        elements = new char[Linear.DEFAULT_CAPACITY + 1];
    }

    /**
     * Creates an empty set that holds {@code expectedSize} elements before it resizes.
     *
     * <p>An {@code expectedSize} of 0 defers allocation to the first insertion.
     *
     * @param expectedSize the number of elements to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public CharHashSet(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            elements = new char[capacity + 1];
        } else {
            elements = SharedArrays.CHARS_2;
        }
    }

    /**
     * Creates a set containing the distinct elements of {@code values}.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public CharHashSet(CharCollection values) {
        this(values.size());
        values.forEach(this::add);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(char value) {
        if (value == 0) {
            return containsZero;
        }
        char[] elements = this.elements;
        int mask = elements.length - 2;
        int i = Hashing.mix(value) & mask;
        for (;; i = (i + 1) & mask) {
            char e = elements[i];
            if (e == value) {
                return true;
            }
            if (e == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean add(char value) {
        if (value == 0) {
            if (containsZero) {
                return false;
            }
            containsZero = true;
        } else {
            if (elements == SharedArrays.CHARS_2) {
                elements = new char[Linear.DEFAULT_CAPACITY + 1];
            }
            char[] elements = this.elements;
            int mask = elements.length - 2;
            int i = Hashing.mix(value) & mask;
            for (;; i = (i + 1) & mask) {
                char e = elements[i];
                if (e == value) {
                    return false;
                }
                if (e == 0) {
                    break;
                }
            }
            elements[i] = value;
        }
        if (++size > Linear.maxFill(elements.length - 1)) {
            rehash(Math.max(Linear.DEFAULT_CAPACITY, (elements.length - 1) << 1));
        }
        return true;
    }

    @Override
    public boolean removeValue(char value) {
        if (value == 0) {
            if (!containsZero) {
                return false;
            }
            containsZero = false;
            size--;
            return true;
        }
        char[] elements = this.elements;
        int mask = elements.length - 2;
        int i = Hashing.mix(value) & mask;
        for (;; i = (i + 1) & mask) {
            char e = elements[i];
            if (e == value) {
                size--;
                shift(i, null);
                return true;
            }
            if (e == 0) {
                return false;
            }
        }
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(elements, (char) 0);
            size = 0;
            containsZero = false;
        }
    }

    @Override
    public void trimToSize() {
        int capacity = Linear.capacityFor(size);
        if (capacity < elements.length - 1) {
            rehash(capacity);
        }
    }

    @Override
    public CharIterator iterator() {
        return new Iterator();
    }

    @Override
    public void forEach(CharConsumer action) {
        forEachWhile(v -> {
            action.accept(v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(CharPredicate action) {
        if (containsZero && !action.test((char) 0)) {
            return false;
        }
        char[] elements = this.elements;
        for (int i = elements.length - 2; i >= 0; i--) {
            char e = elements[i];
            if (e != 0 && !action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(CharPredicate filter) {
        int before = size;
        for (CharIterator it = iterator(); it.hasNext();) {
            if (filter.test(it.nextChar())) {
                it.remove();
            }
        }
        return size != before;
    }

    @Override
    public char[] toCharArray() {
        char[] array = new char[size];
        int[] n = { 0 };
        forEach(v -> array[n[0]++] = v);
        return array;
    }

    @Override
    public IntStream intStream() {
        return StreamSupport.intStream(SlotSpliterator.ofChar(elements, containsZero ? elements.length - 1 : -1, size,
                        elements, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public Set<Character> asSet() {
        return new CharSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof CharSet other && size == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (char e : elements) {
            h += Character.hashCode(e);
        }
        return h;
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private void rehash(int capacity) {
        char[] old = elements;
        char[] elements = new char[capacity + 1];
        int mask = capacity - 1;
        for (int j = 0; j < old.length - 1; j++) {
            char e = old[j];
            if (e != 0) {
                int i = Hashing.mix(e) & mask;
                while (elements[i] != 0) {
                    i = (i + 1) & mask;
                }
                elements[i] = e;
            }
        }
        this.elements = elements;
    }

    /**
     * Closes the gap at {@code pos} by moving later elements of the same cluster back. Elements that wrap from the
     * start of the table to its end are reported to {@code wrapped} when it is not {@code null}.
     */
    private void shift(int pos, Iterator wrapped) {
        char[] elements = this.elements;
        int mask = elements.length - 2;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            char e;
            for (;;) {
                if ((e = elements[pos]) == 0) {
                    elements[last] = 0;
                    return;
                }
                if (Linear.canShift(last, pos, Hashing.mix(e) & mask)) {
                    break;
                }
                pos = (pos + 1) & mask;
            }
            if (wrapped != null && pos < last) {
                wrapped.addWrapped(e);
            }
            elements[last] = e;
        }
    }

    /**
     * Walks the zero element, then slots downward. Backward shift only moves elements toward slots this order has
     * already visited, except for elements that wrap from the start of the table to its end. Removal collects those
     * so they are visited last.
     */
    private final class Iterator implements CharIterator {

        private static final int NONE = -1;
        private static final int ZERO = -2;
        private static final int WRAPPED = -3;

        private int pos = elements.length - 1;
        private int remaining = size;
        private boolean zeroPending = containsZero;
        private int current = NONE;
        private char[] wrapped;
        private int wrappedCount;
        private char wrappedValue;

        @Override
        public boolean hasNext() {
            return remaining != 0;
        }

        @Override
        public char nextChar() {
            if (remaining == 0) {
                throw new NoSuchElementException();
            }
            remaining--;
            if (zeroPending) {
                zeroPending = false;
                current = ZERO;
                return 0;
            }
            char[] elements = CharHashSet.this.elements;
            while (--pos >= 0) {
                if (elements[pos] != 0) {
                    current = pos;
                    return elements[pos];
                }
            }
            current = WRAPPED;
            return wrappedValue = wrapped[--wrappedCount];
        }

        @Override
        public void remove() {
            switch (current) {
                case NONE -> throw new IllegalStateException();
                case ZERO -> {
                    containsZero = false;
                    size--;
                }
                case WRAPPED -> removeValue(wrappedValue);
                default -> {
                    size--;
                    shift(current, this);
                }
            }
            current = NONE;
        }

        void addWrapped(char value) {
            if (wrapped == null) {
                wrapped = new char[2];
            } else if (wrappedCount == wrapped.length) {
                wrapped = Arrays.copyOf(wrapped, wrappedCount << 1);
            }
            wrapped[wrappedCount++] = value;
        }

    }

}
