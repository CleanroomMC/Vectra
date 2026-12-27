/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.list.ints.IntList;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.ints.IntListView;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableIntList implements IntList, Immutable {

    public static final IntList EMPTY = new ImmutableIntList(SharedArrays.INTS_0);

    private final int[] elements;

    private ImmutableIntList(int[] elements) {
        this.elements = elements;
    }

    public static IntList of(int[] values) {
        return values.length == 0 ? EMPTY : new ImmutableIntList(values.clone());
    }

    public static IntList copyOf(IntCollection values) {
        if (values instanceof ImmutableIntList) {
            return (IntList) values;
        }
        return values.isEmpty() ? EMPTY : new ImmutableIntList(values.toIntArray());
    }

    @Override
    public int size() {
        return elements.length;
    }

    @Override
    public boolean contains(int value) {
        return indexOf(value) >= 0;
    }

    @Override
    public int get(int index) {
        return elements[Objects.checkIndex(index, elements.length)];
    }

    @Override
    public int set(int index, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean add(int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void add(int index, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(int... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAt(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(IntPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int indexOf(int value) {
        int[] elements = this.elements;
        for (int i = 0; i < elements.length; i++) {
            if (elements[i] == value) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int lastIndexOf(int value) {
        int[] elements = this.elements;
        for (int i = elements.length - 1; i >= 0; i--) {
            if (elements[i] == value) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int firstInt() {
        if (elements.length == 0) {
            throw new NoSuchElementException();
        }
        return elements[0];
    }

    @Override
    public int lastInt() {
        if (elements.length == 0) {
            throw new NoSuchElementException();
        }
        return elements[elements.length - 1];
    }

    @Override
    public IntIterator iterator() {
        return new IntIterator() {

            private int next;

            @Override
            public boolean hasNext() {
                return next < elements.length;
            }

            @Override
            public int nextInt() {
                if (next >= elements.length) {
                    throw new NoSuchElementException();
                }
                return elements[next++];
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(IntConsumer action) {
        for (int e : elements) {
            action.accept(e);
        }
    }

    @Override
    public boolean forEachWhile(IntPredicate action) {
        for (int e : elements) {
            if (!action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int[] toIntArray() {
        return elements.clone();
    }

    @Override
    public IntStream intStream() {
        return StreamSupport.intStream(Spliterators.spliterator(elements, 0, elements.length,
                        Spliterator.ORDERED | Spliterator.NONNULL),
                false);
    }

    @Override
    public List<Integer> asList() {
        return new IntListView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof IntList other
                        && elements.length == other.size()
                        && Arrays.equals(elements, other.toIntArray());
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(elements);
    }

    @Override
    public String toString() {
        return Arrays.toString(elements);
    }

}
