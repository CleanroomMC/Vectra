/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.collection.longs.LongIterator;
import com.cleanroommc.vectra.api.list.longs.LongList;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.longs.LongListView;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import java.util.stream.LongStream;
import java.util.stream.StreamSupport;

public final class ImmutableLongList implements LongList, Immutable {

    public static final LongList EMPTY = new ImmutableLongList(SharedArrays.LONGS_0);

    private final long[] elements;

    private ImmutableLongList(long[] elements) {
        this.elements = elements;
    }

    public static LongList of(long[] values) {
        return values.length == 0 ? EMPTY : new ImmutableLongList(values.clone());
    }

    public static LongList copyOf(LongCollection values) {
        if (values instanceof ImmutableLongList) {
            return (LongList) values;
        }
        return values.isEmpty() ? EMPTY : new ImmutableLongList(values.toLongArray());
    }

    @Override
    public int size() {
        return elements.length;
    }

    @Override
    public boolean contains(long value) {
        return indexOf(value) >= 0;
    }

    @Override
    public long get(int index) {
        return elements[Objects.checkIndex(index, elements.length)];
    }

    @Override
    public long set(int index, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean add(long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void add(int index, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(long... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long removeAt(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(LongPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int indexOf(long value) {
        long[] elements = this.elements;
        for (int i = 0; i < elements.length; i++) {
            if (elements[i] == value) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int lastIndexOf(long value) {
        long[] elements = this.elements;
        for (int i = elements.length - 1; i >= 0; i--) {
            if (elements[i] == value) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public long firstLong() {
        if (elements.length == 0) {
            throw new NoSuchElementException();
        }
        return elements[0];
    }

    @Override
    public long lastLong() {
        if (elements.length == 0) {
            throw new NoSuchElementException();
        }
        return elements[elements.length - 1];
    }

    @Override
    public LongIterator iterator() {
        return new LongIterator() {

            private int next;

            @Override
            public boolean hasNext() {
                return next < elements.length;
            }

            @Override
            public long nextLong() {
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
    public void forEach(LongConsumer action) {
        for (long e : elements) {
            action.accept(e);
        }
    }

    @Override
    public boolean forEachWhile(LongPredicate action) {
        for (long e : elements) {
            if (!action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public long[] toLongArray() {
        return elements.clone();
    }

    @Override
    public LongStream longStream() {
        return StreamSupport.longStream(Spliterators.spliterator(elements, 0, elements.length,
                        Spliterator.ORDERED | Spliterator.NONNULL),
                false);
    }

    @Override
    public List<Long> asList() {
        return new LongListView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof LongList other
                        && elements.length == other.size()
                        && Arrays.equals(elements, other.toLongArray());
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
