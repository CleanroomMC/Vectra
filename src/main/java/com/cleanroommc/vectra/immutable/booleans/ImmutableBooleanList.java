/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.booleans;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.collection.booleans.BooleanIterator;
import com.cleanroommc.vectra.api.function.BooleanConsumer;
import com.cleanroommc.vectra.api.function.BooleanPredicate;
import com.cleanroommc.vectra.api.list.booleans.BooleanList;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.booleans.BooleanListView;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableBooleanList implements BooleanList, Immutable {

    public static final BooleanList EMPTY = new ImmutableBooleanList(SharedArrays.BOOLEANS_0);

    /**
     * Bits, 64 to a word.
     */
    private final long[] elements;
    private final int size;

    private ImmutableBooleanList(boolean[] values) {
        elements = new long[Bits.words(values.length)];
        size = values.length;
        for (int i = 0; i < values.length; i++) {
            Bits.set(elements, i, values[i]);
        }
    }

    public static BooleanList of(boolean[] values) {
        return values.length == 0 ? EMPTY : new ImmutableBooleanList(values);
    }

    public static BooleanList copyOf(BooleanCollection values) {
        if (values instanceof ImmutableBooleanList) {
            return (BooleanList) values;
        }
        return values.isEmpty() ? EMPTY : new ImmutableBooleanList(values.toBooleanArray());
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(boolean value) {
        return indexOf(value) >= 0;
    }

    @Override
    public boolean get(int index) {
        return Bits.get(elements, Objects.checkIndex(index, size));
    }

    @Override
    public boolean set(int index, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean add(boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void add(int index, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(boolean... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAt(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(BooleanPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int indexOf(boolean value) {
        long[] elements = this.elements;
        for (int i = 0; i < size; i++) {
            if (Bits.get(elements, i) == value) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int lastIndexOf(boolean value) {
        long[] elements = this.elements;
        for (int i = size - 1; i >= 0; i--) {
            if (Bits.get(elements, i) == value) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public boolean firstBoolean() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return Bits.get(elements, 0);
    }

    @Override
    public boolean lastBoolean() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return Bits.get(elements, size - 1);
    }

    @Override
    public BooleanIterator iterator() {
        return new BooleanIterator() {

            private int next;

            @Override
            public boolean hasNext() {
                return next < size;
            }

            @Override
            public boolean nextBoolean() {
                if (next >= size) {
                    throw new NoSuchElementException();
                }
                return Bits.get(elements, next++);
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(BooleanConsumer action) {
        for (int i = 0; i < size; i++) {
            action.accept(Bits.get(elements, i));
        }
    }

    @Override
    public boolean forEachWhile(BooleanPredicate action) {
        for (int i = 0; i < size; i++) {
            if (!action.test(Bits.get(elements, i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean[] toBooleanArray() {
        boolean[] values = new boolean[size];
        for (int i = 0; i < size; i++) {
            values[i] = Bits.get(elements, i);
        }
        return values;
    }

    @Override
    public IntStream intStream() {
        return StreamSupport.intStream(ArraySpliterators.spliteratorBits(elements, 0, size,
                        Spliterator.ORDERED | Spliterator.NONNULL),
                false);
    }

    @Override
    public List<Boolean> asList() {
        return new BooleanListView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof BooleanList other
                        && size == other.size()
                        && Arrays.equals(toBooleanArray(), other.toBooleanArray());
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(toBooleanArray());
    }

    @Override
    public String toString() {
        return Arrays.toString(toBooleanArray());
    }

}
