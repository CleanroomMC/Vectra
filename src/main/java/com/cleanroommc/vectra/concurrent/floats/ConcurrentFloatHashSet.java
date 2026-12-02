/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.floats;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.collection.floats.FloatIterator;
import com.cleanroommc.vectra.api.function.FloatConsumer;
import com.cleanroommc.vectra.api.function.FloatPredicate;
import com.cleanroommc.vectra.api.set.floats.FloatSet;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.floats.FloatSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.DoubleStream;

/**
 * Concurrent {@link FloatSet}. Every operation on a single element is atomic and linearizable, and {@code contains}
 * never blocks.
 *
 * <p>Shares its table with {@link ConcurrentFloat2IntHashMap} and follows its rules for writes and growth.
 *
 * <p>{@code size}, {@code forEach}, {@code clear}, iterators and streams are weakly consistent. Iterators and streams
 * traverse a snapshot taken when they are created.
 */
public final class ConcurrentFloatHashSet extends ConcurrentFloatHashCore implements FloatSet {

    /**
     * Creates an empty set.
     */
    public ConcurrentFloatHashSet() {
        super(Linear.DEFAULT_CAPACITY);
    }

    /**
     * Creates an empty set that holds {@code expectedSize} elements before it resizes.
     *
     * <p>A very large {@code expectedSize} is capped at the maximum table size.
     *
     * @param expectedSize the number of elements to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public ConcurrentFloatHashSet(int expectedSize) {
        super(Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a set containing the distinct elements of {@code values}.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public ConcurrentFloatHashSet(FloatCollection values) {
        this(values.size());
        addAll(values);
    }

    @Override
    public boolean contains(float value) {
        return (lookup(value) & LIVE) != 0;
    }

    @Override
    public boolean add(float value) {
        return write(value, PUT_IF_ABSENT, 1, null) == 0;
    }

    @Override
    public boolean removeValue(float value) {
        return write(value, REMOVE, 0, null) != 0;
    }

    @Override
    public void clear() {
        forEach(this::removeValue);
    }

    @Override
    public FloatIterator iterator() {
        return new Iterator();
    }

    @Override
    public void forEach(FloatConsumer action) {
        scan((k, _) -> {
            action.accept(k);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(FloatPredicate action) {
        return scan((k, _) -> action.test(k));
    }

    @Override
    public boolean removeIf(FloatPredicate filter) {
        boolean[] removed = { false };
        forEach(v -> {
            if (filter.test(v)) {
                removed[0] |= removeValue(v);
            }
        });
        return removed[0];
    }

    @Override
    public DoubleStream doubleStream() {
        return ArraySpliterators.stream(toFloatArray());
    }

    @Override
    public float[] toFloatArray() {
        float[][] snapshot = { new float[Math.max(size(), 8)] };
        int[] n = { 0 };
        forEach(v -> {
            if (n[0] == snapshot[0].length) {
                snapshot[0] = Arrays.copyOf(snapshot[0], n[0] << 1);
            }
            snapshot[0][n[0]++] = v;
        });
        return Arrays.copyOf(snapshot[0], n[0]);
    }

    @Override
    public Set<Float> asSet() {
        return new FloatSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof FloatSet other && size() == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int[] h = { 0 };
        forEach(v -> h[0] += Float.hashCode(v));
        return h[0];
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private final class Iterator implements FloatIterator {

        private final float[] values = toFloatArray();

        private int pos = -1;
        private boolean removed;

        @Override
        public boolean hasNext() {
            return pos + 1 < values.length;
        }

        @Override
        public float nextFloat() {
            if (pos + 1 >= values.length) {
                throw new NoSuchElementException();
            }
            removed = false;
            return values[++pos];
        }

        @Override
        public void remove() {
            if (pos < 0 || removed) {
                throw new IllegalStateException();
            }
            removeValue(values[pos]);
            removed = true;
        }

    }

}
