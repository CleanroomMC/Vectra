/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.collection.shorts.ShortIterator;
import com.cleanroommc.vectra.api.function.ShortConsumer;
import com.cleanroommc.vectra.api.function.ShortPredicate;
import com.cleanroommc.vectra.api.list.shorts.ShortList;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.shorts.ShortListView;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableShortList implements ShortList, Immutable {

    public static final ShortList EMPTY = new ImmutableShortList(SharedArrays.SHORTS_0);

    private final short[] elements;

    private ImmutableShortList(short[] elements) {
        this.elements = elements;
    }

    public static ShortList of(short[] values) {
        return values.length == 0 ? EMPTY : new ImmutableShortList(values.clone());
    }

    public static ShortList copyOf(ShortCollection values) {
        if (values instanceof ImmutableShortList) {
            return (ShortList) values;
        }
        return values.isEmpty() ? EMPTY : new ImmutableShortList(values.toShortArray());
    }

    @Override
    public int size() {
        return elements.length;
    }

    @Override
    public boolean contains(short value) {
        return indexOf(value) >= 0;
    }

    @Override
    public short get(int index) {
        return elements[Objects.checkIndex(index, elements.length)];
    }

    @Override
    public short set(int index, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean add(short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void add(int index, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(short... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short removeAt(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ShortPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int indexOf(short value) {
        short[] elements = this.elements;
        for (int i = 0; i < elements.length; i++) {
            if (elements[i] == value) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int lastIndexOf(short value) {
        short[] elements = this.elements;
        for (int i = elements.length - 1; i >= 0; i--) {
            if (elements[i] == value) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public short firstShort() {
        if (elements.length == 0) {
            throw new NoSuchElementException();
        }
        return elements[0];
    }

    @Override
    public short lastShort() {
        if (elements.length == 0) {
            throw new NoSuchElementException();
        }
        return elements[elements.length - 1];
    }

    @Override
    public ShortIterator iterator() {
        return new ShortIterator() {

            private int next;

            @Override
            public boolean hasNext() {
                return next < elements.length;
            }

            @Override
            public short nextShort() {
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
    public void forEach(ShortConsumer action) {
        for (short e : elements) {
            action.accept(e);
        }
    }

    @Override
    public boolean forEachWhile(ShortPredicate action) {
        for (short e : elements) {
            if (!action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public short[] toShortArray() {
        return elements.clone();
    }

    @Override
    public IntStream intStream() {
        return StreamSupport.intStream(ArraySpliterators.spliterator(elements, 0, elements.length,
                        Spliterator.ORDERED | Spliterator.NONNULL),
                false);
    }

    @Override
    public List<Short> asList() {
        return new ShortListView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof ShortList other
                        && elements.length == other.size()
                        && Arrays.equals(elements, other.toShortArray());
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
