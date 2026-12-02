/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.doubles;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.collection.doubles.DoubleIterator;
import com.cleanroommc.vectra.api.set.doubles.DoubleSet;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.doubles.DoubleSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.DoubleConsumer;
import java.util.function.DoublePredicate;
import java.util.stream.DoubleStream;
import java.util.stream.StreamSupport;

/**
 * Open-addressing {@link DoubleSet} with linear probing and backward shift deletion. Elements live in one {@code double[]}
 * with no tombstones.
 *
 * <p>The default constructor allocates a table for 16 entries. An expected size of 0 defers allocation to the
 * first insertion.
 *
 * <p>Modifying the set other than through the active iterator while iterating is undefined.
 */
public final class DoubleHashSet implements DoubleSet, Trimmable {

    private double[] elements;
    private int size;
    private boolean containsZero;

    /**
     * Creates an empty set.
     */
    public DoubleHashSet() {
        elements = new double[Linear.DEFAULT_CAPACITY + 1];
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
    public DoubleHashSet(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            elements = new double[capacity + 1];
        } else {
            elements = SharedArrays.DOUBLES_2;
        }
    }

    /**
     * Creates a set containing the distinct elements of {@code values}.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public DoubleHashSet(DoubleCollection values) {
        this(values.size());
        values.forEach(this::add);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(double value) {
        if (Double.doubleToRawLongBits(value) == 0) {
            return containsZero;
        }
        double[] elements = this.elements;
        int mask = elements.length - 2;
        long bits = Double.doubleToLongBits(value);
        int i = Hashing.mix(bits) & mask;
        double e = elements[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Double.doubleToRawLongBits(e) == bits) {
            return true;
        }
        if (Double.doubleToRawLongBits(e) == 0) {
            return false;
        }
        for (;;) {
            i = (i + 1) & mask;
            e = elements[i];
            if (Double.doubleToRawLongBits(e) == bits) {
                return true;
            }
            if (Double.doubleToRawLongBits(e) == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean add(double value) {
        if (Double.doubleToRawLongBits(value) == 0) {
            if (containsZero) {
                return false;
            }
            containsZero = true;
        } else {
            if (elements == SharedArrays.DOUBLES_2) {
                elements = new double[Linear.DEFAULT_CAPACITY + 1];
            }
            double[] elements = this.elements;
            int mask = elements.length - 2;
            long bits = Double.doubleToLongBits(value);
            int i = Hashing.mix(bits) & mask;
            for (;; i = (i + 1) & mask) {
                double e = elements[i];
                if (Double.doubleToRawLongBits(e) == bits) {
                    return false;
                }
                if (Double.doubleToRawLongBits(e) == 0) {
                    break;
                }
            }

            // Lookups compare raw bits, so every NaN is stored as the canonical one.
            elements[i] = Double.longBitsToDouble(Double.doubleToLongBits(value));
        }
        if (++size > Linear.maxFill(elements.length - 1)) {
            rehash(Math.max(Linear.DEFAULT_CAPACITY, (elements.length - 1) << 1));
        }
        return true;
    }

    @Override
    public boolean removeValue(double value) {
        if (Double.doubleToRawLongBits(value) == 0) {
            if (!containsZero) {
                return false;
            }
            containsZero = false;
            size--;
            return true;
        }
        double[] elements = this.elements;
        int mask = elements.length - 2;
        long bits = Double.doubleToLongBits(value);
        int i = Hashing.mix(bits) & mask;
        for (;; i = (i + 1) & mask) {
            double e = elements[i];
            if (Double.doubleToRawLongBits(e) == bits) {
                size--;
                shift(i, null);
                return true;
            }
            if (Double.doubleToRawLongBits(e) == 0) {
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
    public DoubleIterator iterator() {
        return new Iterator();
    }

    @Override
    public void forEach(DoubleConsumer action) {
        forEachWhile(v -> {
            action.accept(v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(DoublePredicate action) {
        if (containsZero && !action.test(0)) {
            return false;
        }
        double[] elements = this.elements;
        for (int i = elements.length - 2; i >= 0; i--) {
            double e = elements[i];
            if (Double.doubleToRawLongBits(e) != 0 && !action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(DoublePredicate filter) {
        int before = size;
        for (DoubleIterator it = iterator(); it.hasNext();) {
            if (filter.test(it.nextDouble())) {
                it.remove();
            }
        }
        return size != before;
    }

    @Override
    public double[] toDoubleArray() {
        double[] array = new double[size];
        int[] n = { 0 };
        forEach(v -> array[n[0]++] = v);
        return array;
    }

    @Override
    public DoubleStream doubleStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofDouble(elements, containsZero ? elements.length - 1 : -1,
                        size, elements, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public Set<Double> asSet() {
        return new DoubleSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof DoubleSet other && size == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (double e : elements) {
            h += Double.hashCode(e);
        }
        return h;
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private void rehash(int capacity) {
        double[] old = elements;
        double[] elements = new double[capacity + 1];
        int mask = capacity - 1;
        for (int j = 0; j < old.length - 1; j++) {
            double e = old[j];
            if (Double.doubleToRawLongBits(e) != 0) {
                int i = Hashing.mix(e) & mask;
                while (Double.doubleToRawLongBits(elements[i]) != 0) {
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
        double[] elements = this.elements;
        int mask = elements.length - 2;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            double e;
            for (;;) {
                if (Double.doubleToRawLongBits((e = elements[pos])) == 0) {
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
    private final class Iterator implements DoubleIterator {

        private static final int NONE = -1;
        private static final int ZERO = -2;
        private static final int WRAPPED = -3;

        private int pos = elements.length - 1;
        private int remaining = size;
        private boolean zeroPending = containsZero;
        private int current = NONE;
        private double[] wrapped;
        private int wrappedCount;
        private double wrappedValue;

        @Override
        public boolean hasNext() {
            return remaining != 0;
        }

        @Override
        public double nextDouble() {
            if (remaining == 0) {
                throw new NoSuchElementException();
            }
            remaining--;
            if (zeroPending) {
                zeroPending = false;
                current = ZERO;
                return 0;
            }
            double[] elements = DoubleHashSet.this.elements;
            while (--pos >= 0) {
                if (Double.doubleToRawLongBits(elements[pos]) != 0) {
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

        void addWrapped(double value) {
            if (wrapped == null) {
                wrapped = new double[2];
            } else if (wrappedCount == wrapped.length) {
                wrapped = Arrays.copyOf(wrapped, wrappedCount << 1);
            }
            wrapped[wrappedCount++] = value;
        }

    }

}
