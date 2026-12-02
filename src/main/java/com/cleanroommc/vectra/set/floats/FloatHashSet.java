/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.floats;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.collection.floats.FloatIterator;
import com.cleanroommc.vectra.api.function.FloatConsumer;
import com.cleanroommc.vectra.api.function.FloatPredicate;
import com.cleanroommc.vectra.api.set.floats.FloatSet;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.floats.FloatSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.stream.DoubleStream;
import java.util.stream.StreamSupport;

/**
 * Open-addressing {@link FloatSet} with linear probing and backward shift deletion. Elements live in one {@code float[]}
 * with no tombstones.
 *
 * <p>The default constructor allocates a table for 16 entries. An expected size of 0 defers allocation to the
 * first insertion.
 *
 * <p>Modifying the set other than through the active iterator while iterating is undefined.
 */
public final class FloatHashSet implements FloatSet, Trimmable {

    private float[] elements;
    private int size;
    private boolean containsZero;

    /**
     * Creates an empty set.
     */
    public FloatHashSet() {
        elements = new float[Linear.DEFAULT_CAPACITY + 1];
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
    public FloatHashSet(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            elements = new float[capacity + 1];
        } else {
            elements = SharedArrays.FLOATS_2;
        }
    }

    /**
     * Creates a set containing the distinct elements of {@code values}.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public FloatHashSet(FloatCollection values) {
        this(values.size());
        values.forEach(this::add);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(float value) {
        if (Float.floatToRawIntBits(value) == 0) {
            return containsZero;
        }
        float[] elements = this.elements;
        int mask = elements.length - 2;
        int bits = Float.floatToIntBits(value);
        int i = Hashing.mix(bits) & mask;
        float e = elements[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Float.floatToRawIntBits(e) == bits) {
            return true;
        }
        if (Float.floatToRawIntBits(e) == 0) {
            return false;
        }
        for (;;) {
            i = (i + 1) & mask;
            e = elements[i];
            if (Float.floatToRawIntBits(e) == bits) {
                return true;
            }
            if (Float.floatToRawIntBits(e) == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean add(float value) {
        if (Float.floatToRawIntBits(value) == 0) {
            if (containsZero) {
                return false;
            }
            containsZero = true;
        } else {
            if (elements == SharedArrays.FLOATS_2) {
                elements = new float[Linear.DEFAULT_CAPACITY + 1];
            }
            float[] elements = this.elements;
            int mask = elements.length - 2;
            int bits = Float.floatToIntBits(value);
            int i = Hashing.mix(bits) & mask;
            for (;; i = (i + 1) & mask) {
                float e = elements[i];
                if (Float.floatToRawIntBits(e) == bits) {
                    return false;
                }
                if (Float.floatToRawIntBits(e) == 0) {
                    break;
                }
            }

            // Lookups compare raw bits, so every NaN is stored as the canonical one.
            elements[i] = Float.intBitsToFloat(Float.floatToIntBits(value));
        }
        if (++size > Linear.maxFill(elements.length - 1)) {
            rehash(Math.max(Linear.DEFAULT_CAPACITY, (elements.length - 1) << 1));
        }
        return true;
    }

    @Override
    public boolean removeValue(float value) {
        if (Float.floatToRawIntBits(value) == 0) {
            if (!containsZero) {
                return false;
            }
            containsZero = false;
            size--;
            return true;
        }
        float[] elements = this.elements;
        int mask = elements.length - 2;
        int bits = Float.floatToIntBits(value);
        int i = Hashing.mix(bits) & mask;
        for (;; i = (i + 1) & mask) {
            float e = elements[i];
            if (Float.floatToRawIntBits(e) == bits) {
                size--;
                shift(i, null);
                return true;
            }
            if (Float.floatToRawIntBits(e) == 0) {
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
    public FloatIterator iterator() {
        return new Iterator();
    }

    @Override
    public void forEach(FloatConsumer action) {
        forEachWhile(v -> {
            action.accept(v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(FloatPredicate action) {
        if (containsZero && !action.test(0)) {
            return false;
        }
        float[] elements = this.elements;
        for (int i = elements.length - 2; i >= 0; i--) {
            float e = elements[i];
            if (Float.floatToRawIntBits(e) != 0 && !action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(FloatPredicate filter) {
        int before = size;
        for (FloatIterator it = iterator(); it.hasNext();) {
            if (filter.test(it.nextFloat())) {
                it.remove();
            }
        }
        return size != before;
    }

    @Override
    public float[] toFloatArray() {
        float[] array = new float[size];
        int[] n = { 0 };
        forEach(v -> array[n[0]++] = v);
        return array;
    }

    @Override
    public DoubleStream doubleStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofFloat(elements, containsZero ? elements.length - 1 : -1,
                        size, elements, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public Set<Float> asSet() {
        return new FloatSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof FloatSet other && size == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (float e : elements) {
            h += Float.hashCode(e);
        }
        return h;
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private void rehash(int capacity) {
        float[] old = elements;
        float[] elements = new float[capacity + 1];
        int mask = capacity - 1;
        for (int j = 0; j < old.length - 1; j++) {
            float e = old[j];
            if (Float.floatToRawIntBits(e) != 0) {
                int i = Hashing.mix(e) & mask;
                while (Float.floatToRawIntBits(elements[i]) != 0) {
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
        float[] elements = this.elements;
        int mask = elements.length - 2;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            float e;
            for (;;) {
                if (Float.floatToRawIntBits((e = elements[pos])) == 0) {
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
    private final class Iterator implements FloatIterator {

        private static final int NONE = -1;
        private static final int ZERO = -2;
        private static final int WRAPPED = -3;

        private int pos = elements.length - 1;
        private int remaining = size;
        private boolean zeroPending = containsZero;
        private int current = NONE;
        private float[] wrapped;
        private int wrappedCount;
        private float wrappedValue;

        @Override
        public boolean hasNext() {
            return remaining != 0;
        }

        @Override
        public float nextFloat() {
            if (remaining == 0) {
                throw new NoSuchElementException();
            }
            remaining--;
            if (zeroPending) {
                zeroPending = false;
                current = ZERO;
                return 0;
            }
            float[] elements = FloatHashSet.this.elements;
            while (--pos >= 0) {
                if (Float.floatToRawIntBits(elements[pos]) != 0) {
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

        void addWrapped(float value) {
            if (wrapped == null) {
                wrapped = new float[2];
            } else if (wrappedCount == wrapped.length) {
                wrapped = Arrays.copyOf(wrapped, wrappedCount << 1);
            }
            wrapped[wrappedCount++] = value;
        }

    }

}
