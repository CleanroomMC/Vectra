/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.ints;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.set.ints.IntSet;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.ints.IntSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Open-addressing {@link IntSet} with linear probing and backward shift deletion. Elements live in one {@code int[]}
 * with no tombstones.
 *
 * <p>The default constructor allocates a table for 16 entries. An expected size of 0 defers allocation to the
 * first insertion.
 *
 * <p>Modifying the set other than through the active iterator while iterating is undefined.
 */
public final class IntHashSet implements IntSet, Trimmable {

    private int[] elements;
    private int size;
    private boolean containsZero;

    /**
     * Creates an empty set.
     */
    public IntHashSet() {
        elements = new int[Linear.DEFAULT_CAPACITY + 1];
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
    public IntHashSet(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            elements = new int[capacity + 1];
        } else {
            elements = SharedArrays.INTS_2;
        }
    }

    /**
     * Creates a set containing the distinct elements of {@code values}.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public IntHashSet(IntCollection values) {
        this(values.size());
        values.forEach(this::add);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(int value) {
        if (value == 0) {
            return containsZero;
        }
        int[] elements = this.elements;
        int mask = elements.length - 2;
        int i = Hashing.mix(value) & mask;
        for (;; i = (i + 1) & mask) {
            int e = elements[i];
            if (e == value) {
                return true;
            }
            if (e == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean add(int value) {
        if (value == 0) {
            if (containsZero) {
                return false;
            }
            containsZero = true;
        } else {
            if (elements == SharedArrays.INTS_2) {
                elements = new int[Linear.DEFAULT_CAPACITY + 1];
            }
            int[] elements = this.elements;
            int mask = elements.length - 2;
            int i = Hashing.mix(value) & mask;
            for (;; i = (i + 1) & mask) {
                int e = elements[i];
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
    public boolean removeValue(int value) {
        if (value == 0) {
            if (!containsZero) {
                return false;
            }
            containsZero = false;
            size--;
            return true;
        }
        int[] elements = this.elements;
        int mask = elements.length - 2;
        int i = Hashing.mix(value) & mask;
        for (;; i = (i + 1) & mask) {
            int e = elements[i];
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
            Arrays.fill(elements, 0);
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
    public IntIterator iterator() {
        return new Iterator();
    }

    @Override
    public void forEach(IntConsumer action) {
        forEachWhile(v -> {
            action.accept(v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(IntPredicate action) {
        if (containsZero && !action.test(0)) {
            return false;
        }
        int[] elements = this.elements;
        for (int i = elements.length - 2; i >= 0; i--) {
            int e = elements[i];
            if (e != 0 && !action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(IntPredicate filter) {
        int before = size;
        for (IntIterator it = iterator(); it.hasNext();) {
            if (filter.test(it.nextInt())) {
                it.remove();
            }
        }
        return size != before;
    }

    @Override
    public int[] toIntArray() {
        int[] array = new int[size];
        int[] n = { 0 };
        forEach(v -> array[n[0]++] = v);
        return array;
    }

    @Override
    public IntStream intStream() {
        return StreamSupport.intStream(SlotSpliterator.ofInt(elements, containsZero ? elements.length - 1 : -1, size,
                        elements, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public Set<Integer> asSet() {
        return new IntSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof IntSet other && size == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (int e : elements) {
            h += e;
        }
        return h;
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private void rehash(int capacity) {
        int[] old = elements;
        int[] elements = new int[capacity + 1];
        int mask = capacity - 1;
        for (int j = 0; j < old.length - 1; j++) {
            int e = old[j];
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
        int[] elements = this.elements;
        int mask = elements.length - 2;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            int e;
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
    private final class Iterator implements IntIterator {

        private static final int NONE = -1;
        private static final int ZERO = -2;
        private static final int WRAPPED = -3;

        private int pos = elements.length - 1;
        private int remaining = size;
        private boolean zeroPending = containsZero;
        private int current = NONE;
        private int[] wrapped;
        private int wrappedCount;
        private int wrappedValue;

        @Override
        public boolean hasNext() {
            return remaining != 0;
        }

        @Override
        public int nextInt() {
            if (remaining == 0) {
                throw new NoSuchElementException();
            }
            remaining--;
            if (zeroPending) {
                zeroPending = false;
                current = ZERO;
                return 0;
            }
            int[] elements = IntHashSet.this.elements;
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

        void addWrapped(int value) {
            if (wrapped == null) {
                wrapped = new int[2];
            } else if (wrappedCount == wrapped.length) {
                wrapped = Arrays.copyOf(wrapped, wrappedCount << 1);
            }
            wrapped[wrappedCount++] = value;
        }

    }

}
