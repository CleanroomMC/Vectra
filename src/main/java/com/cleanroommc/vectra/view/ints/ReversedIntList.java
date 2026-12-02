/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.ints;

import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.list.ints.IntList;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;

/**
 * Live reverse-order view of an {@link IntList}. Writes go through to the backing list.
 */
public final class ReversedIntList implements IntList {

    private final IntList list;

    public ReversedIntList(IntList list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public boolean contains(int value) {
        return list.contains(value);
    }

    @Override
    public int get(int index) {
        return list.get(flip(index));
    }

    @Override
    public int set(int index, int value) {
        return list.set(flip(index), value);
    }

    @Override
    public boolean add(int value) {
        list.add(0, value);
        return true;
    }

    @Override
    public void add(int index, int value) {
        list.add(list.size() - index, value);
    }

    @Override
    public int removeAt(int index) {
        return list.removeAt(flip(index));
    }

    @Override
    public boolean removeValue(int value) {
        int index = list.lastIndexOf(value);
        if (index < 0) {
            return false;
        }
        list.removeAt(index);
        return true;
    }

    @Override
    public boolean removeIf(IntPredicate filter) {
        return list.removeIf(filter);
    }

    @Override
    public void clear() {
        list.clear();
    }

    @Override
    public int indexOf(int value) {
        int index = list.lastIndexOf(value);
        return index < 0 ? -1 : flip(index);
    }

    @Override
    public int lastIndexOf(int value) {
        int index = list.indexOf(value);
        return index < 0 ? -1 : flip(index);
    }

    @Override
    public int firstInt() {
        return list.lastInt();
    }

    @Override
    public int lastInt() {
        return list.firstInt();
    }

    @Override
    public IntIterator iterator() {
        return new IntIterator() {

            private int next = list.size() - 1;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next >= 0;
            }

            @Override
            public int nextInt() {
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
    public void forEach(IntConsumer action) {
        for (int i = list.size() - 1; i >= 0; i--) {
            action.accept(list.get(i));
        }
    }

    @Override
    public boolean forEachWhile(IntPredicate action) {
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
    public int[] toIntArray() {
        int[] values = list.toIntArray();
        for (int i = 0, j = values.length - 1; i < j; i++,j--) {
            int value = values[i];
            values[i] = values[j];
            values[j] = value;
        }
        return values;
    }

    @Override
    public List<Integer> asList() {
        return new IntListView(this);
    }

    @Override
    public IntList reversed() {
        return list;
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof IntList other
                        && size() == other.size()
                        && Arrays.equals(toIntArray(), other.toIntArray());
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(toIntArray());
    }

    @Override
    public String toString() {
        return Arrays.toString(toIntArray());
    }

    private int flip(int index) {
        return list.size() - 1 - index;
    }

}
