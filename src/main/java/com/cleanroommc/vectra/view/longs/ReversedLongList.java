/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.longs;

import com.cleanroommc.vectra.api.collection.longs.LongIterator;
import com.cleanroommc.vectra.api.list.longs.LongList;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * Live reverse-order view of an {@link LongList}. Writes go through to the backing list.
 */
public final class ReversedLongList implements LongList {

    private final LongList list;

    public ReversedLongList(LongList list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public boolean contains(long value) {
        return list.contains(value);
    }

    @Override
    public long get(int index) {
        return list.get(flip(index));
    }

    @Override
    public long set(int index, long value) {
        return list.set(flip(index), value);
    }

    @Override
    public boolean add(long value) {
        list.add(0, value);
        return true;
    }

    @Override
    public void add(int index, long value) {
        list.add(list.size() - index, value);
    }

    @Override
    public long removeAt(int index) {
        return list.removeAt(flip(index));
    }

    @Override
    public boolean removeValue(long value) {
        int index = list.lastIndexOf(value);
        if (index < 0) {
            return false;
        }
        list.removeAt(index);
        return true;
    }

    @Override
    public boolean removeIf(LongPredicate filter) {
        return list.removeIf(filter);
    }

    @Override
    public void clear() {
        list.clear();
    }

    @Override
    public int indexOf(long value) {
        int index = list.lastIndexOf(value);
        return index < 0 ? -1 : flip(index);
    }

    @Override
    public int lastIndexOf(long value) {
        int index = list.indexOf(value);
        return index < 0 ? -1 : flip(index);
    }

    @Override
    public long firstLong() {
        return list.lastLong();
    }

    @Override
    public long lastLong() {
        return list.firstLong();
    }

    @Override
    public LongIterator iterator() {
        return new LongIterator() {

            private int next = list.size() - 1;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next >= 0;
            }

            @Override
            public long nextLong() {
                if (next < 0) {
                    throw new NoSuchElementException();
                }
                return list.get(last = next--);
            }

            @Override
            public void remove() {
                if (last < 0) {
                    throw new IllegalStateException();
                }
                list.removeAt(last);
                last = -1;
            }

        };
    }

    @Override
    public void forEach(LongConsumer action) {
        for (int i = list.size() - 1; i >= 0; i--) {
            action.accept(list.get(i));
        }
    }

    @Override
    public boolean forEachWhile(LongPredicate action) {
        for (int i = list.size() - 1; i >= 0; i--) {
            if (!action.test(list.get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public LongStream longStream() {
        int last = list.size() - 1;
        return IntStream.rangeClosed(0, last).mapToLong(i -> list.get(last - i));
    }

    @Override
    public long[] toLongArray() {
        long[] values = list.toLongArray();
        for (int i = 0, j = values.length - 1; i < j; i++,j--) {
            long value = values[i];
            values[i] = values[j];
            values[j] = value;
        }
        return values;
    }

    @Override
    public List<Long> asList() {
        return new LongListView(this);
    }

    @Override
    public LongList reversed() {
        return list;
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof LongList other
                        && size() == other.size()
                        && Arrays.equals(toLongArray(), other.toLongArray());
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(toLongArray());
    }

    @Override
    public String toString() {
        return Arrays.toString(toLongArray());
    }

    private int flip(int index) {
        return list.size() - 1 - index;
    }

}
