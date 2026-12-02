/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.shorts;

import com.cleanroommc.vectra.api.collection.shorts.ShortIterator;
import com.cleanroommc.vectra.api.function.ShortConsumer;
import com.cleanroommc.vectra.api.function.ShortPredicate;
import com.cleanroommc.vectra.api.list.shorts.ShortList;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.IntStream;

/**
 * Live reverse-order view of an {@link ShortList}. Writes go through to the backing list.
 */
public final class ReversedShortList implements ShortList {

    private final ShortList list;

    public ReversedShortList(ShortList list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public boolean contains(short value) {
        return list.contains(value);
    }

    @Override
    public short get(int index) {
        return list.get(flip(index));
    }

    @Override
    public short set(int index, short value) {
        return list.set(flip(index), value);
    }

    @Override
    public boolean add(short value) {
        list.add(0, value);
        return true;
    }

    @Override
    public void add(int index, short value) {
        list.add(list.size() - index, value);
    }

    @Override
    public short removeAt(int index) {
        return list.removeAt(flip(index));
    }

    @Override
    public boolean removeValue(short value) {
        int index = list.lastIndexOf(value);
        if (index < 0) {
            return false;
        }
        list.removeAt(index);
        return true;
    }

    @Override
    public boolean removeIf(ShortPredicate filter) {
        return list.removeIf(filter);
    }

    @Override
    public void clear() {
        list.clear();
    }

    @Override
    public int indexOf(short value) {
        int index = list.lastIndexOf(value);
        return index < 0 ? -1 : flip(index);
    }

    @Override
    public int lastIndexOf(short value) {
        int index = list.indexOf(value);
        return index < 0 ? -1 : flip(index);
    }

    @Override
    public short firstShort() {
        return list.lastShort();
    }

    @Override
    public short lastShort() {
        return list.firstShort();
    }

    @Override
    public ShortIterator iterator() {
        return new ShortIterator() {

            private int next = list.size() - 1;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next >= 0;
            }

            @Override
            public short nextShort() {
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
    public void forEach(ShortConsumer action) {
        for (int i = list.size() - 1; i >= 0; i--) {
            action.accept(list.get(i));
        }
    }

    @Override
    public boolean forEachWhile(ShortPredicate action) {
        for (int i = list.size() - 1; i >= 0; i--) {
            if (!action.test(list.get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public IntStream intStream() {
        int last = list.size() - 1;
        return IntStream.rangeClosed(0, last).map(i -> list.get(last - i));
    }

    @Override
    public short[] toShortArray() {
        short[] values = list.toShortArray();
        for (int i = 0, j = values.length - 1; i < j; i++,j--) {
            short value = values[i];
            values[i] = values[j];
            values[j] = value;
        }
        return values;
    }

    @Override
    public List<Short> asList() {
        return new ShortListView(this);
    }

    @Override
    public ShortList reversed() {
        return list;
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof ShortList other
                        && size() == other.size()
                        && Arrays.equals(toShortArray(), other.toShortArray());
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(toShortArray());
    }

    @Override
    public String toString() {
        return Arrays.toString(toShortArray());
    }

    private int flip(int index) {
        return list.size() - 1 - index;
    }

}
