/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.chars;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.collection.chars.CharIterator;
import com.cleanroommc.vectra.api.function.CharConsumer;
import com.cleanroommc.vectra.api.function.CharPredicate;
import com.cleanroommc.vectra.api.set.chars.CharSet;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.chars.CharSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Concurrent {@link CharSet}. Every operation on a single element is atomic and linearizable, and {@code contains}
 * never blocks.
 *
 * <p>Shares its table with {@link ConcurrentChar2IntHashMap} and follows its rules for writes and growth.
 *
 * <p>{@code size}, {@code forEach}, {@code clear}, iterators and streams are weakly consistent. Iterators and streams
 * traverse a snapshot taken when they are created.
 */
public final class ConcurrentCharHashSet extends ConcurrentCharHashCore implements CharSet {

    /**
     * Creates an empty set.
     */
    public ConcurrentCharHashSet() {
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
    public ConcurrentCharHashSet(int expectedSize) {
        super(Math.min(Linear.capacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a set containing the distinct elements of {@code values}.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public ConcurrentCharHashSet(CharCollection values) {
        this(values.size());
        addAll(values);
    }

    @Override
    public boolean contains(char value) {
        return (lookup(value) & LIVE) != 0;
    }

    @Override
    public boolean add(char value) {
        return write(value, PUT_IF_ABSENT, 1, null) == 0;
    }

    @Override
    public boolean removeValue(char value) {
        return write(value, REMOVE, 0, null) != 0;
    }

    @Override
    public void clear() {
        forEach(this::removeValue);
    }

    @Override
    public CharIterator iterator() {
        return new Iterator();
    }

    @Override
    public void forEach(CharConsumer action) {
        scan((k, _) -> {
            action.accept(k);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(CharPredicate action) {
        return scan((k, _) -> action.test(k));
    }

    @Override
    public boolean removeIf(CharPredicate filter) {
        boolean[] removed = { false };
        forEach(v -> {
            if (filter.test(v)) {
                removed[0] |= removeValue(v);
            }
        });
        return removed[0];
    }

    @Override
    public IntStream intStream() {
        return ArraySpliterators.stream(toCharArray());
    }

    @Override
    public char[] toCharArray() {
        char[][] snapshot = { new char[Math.max(size(), 8)] };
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
    public Set<Character> asSet() {
        return new CharSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof CharSet other && size() == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int[] h = { 0 };
        forEach(v -> h[0] += Character.hashCode(v));
        return h[0];
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private final class Iterator implements CharIterator {

        private final char[] values = toCharArray();

        private int pos = -1;
        private boolean removed;

        @Override
        public boolean hasNext() {
            return pos + 1 < values.length;
        }

        @Override
        public char nextChar() {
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
