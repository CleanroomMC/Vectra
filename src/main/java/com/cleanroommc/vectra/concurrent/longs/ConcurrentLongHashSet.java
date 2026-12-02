/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.longs;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.collection.longs.LongIterator;
import com.cleanroommc.vectra.api.set.longs.LongSet;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.longs.LongSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import java.util.stream.LongStream;

/**
 * Concurrent {@link LongSet}. Every operation on a single element is atomic and linearizable, and {@code contains}
 * never blocks.
 *
 * <p>Shares its table with {@link ConcurrentLong2IntHashMap} and follows its rules for writes and growth.
 *
 * <p>{@code size}, {@code forEach}, {@code clear}, iterators and streams are weakly consistent. Iterators and streams
 * traverse a snapshot taken when they are created.
 */
public final class ConcurrentLongHashSet extends ConcurrentLongHashCore implements LongSet {

    /**
     * Creates an empty set.
     */
    public ConcurrentLongHashSet() {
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
    public ConcurrentLongHashSet(int expectedSize) {
        super(Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a set containing the distinct elements of {@code values}.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public ConcurrentLongHashSet(LongCollection values) {
        this(values.size());
        addAll(values);
    }

    @Override
    public boolean contains(long value) {
        return (lookup(value) & LIVE) != 0;
    }

    @Override
    public boolean add(long value) {
        return write(value, PUT_IF_ABSENT, 1, null) == 0;
    }

    @Override
    public boolean removeValue(long value) {
        return write(value, REMOVE, 0, null) != 0;
    }

    @Override
    public void clear() {
        forEach(this::removeValue);
    }

    @Override
    public LongIterator iterator() {
        return new Iterator();
    }

    @Override
    public void forEach(LongConsumer action) {
        scan((k, _) -> {
            action.accept(k);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(LongPredicate action) {
        return scan((k, _) -> action.test(k));
    }

    @Override
    public boolean removeIf(LongPredicate filter) {
        boolean[] removed = { false };
        forEach(v -> {
            if (filter.test(v)) {
                removed[0] |= removeValue(v);
            }
        });
        return removed[0];
    }

    @Override
    public LongStream longStream() {
        return LongStream.of(toLongArray());
    }

    @Override
    public long[] toLongArray() {
        long[][] snapshot = { new long[Math.max(size(), 8)] };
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
    public Set<Long> asSet() {
        return new LongSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof LongSet other && size() == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int[] h = { 0 };
        forEach(v -> h[0] += Long.hashCode(v));
        return h[0];
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private final class Iterator implements LongIterator {

        private final long[] values = toLongArray();

        private int pos = -1;
        private boolean removed;

        @Override
        public boolean hasNext() {
            return pos + 1 < values.length;
        }

        @Override
        public long nextLong() {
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
