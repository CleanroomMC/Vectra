/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.booleans;

import com.cleanroommc.vectra.api.collection.booleans.BooleanIterator;
import com.cleanroommc.vectra.api.function.BooleanConsumer;
import com.cleanroommc.vectra.api.function.BooleanPredicate;
import com.cleanroommc.vectra.api.list.booleans.BooleanList;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.IntStream;

/**
 * Live reverse-order view of an {@link BooleanList}. Writes go through to the backing list.
 */
public final class ReversedBooleanList implements BooleanList {

    private final BooleanList list;

    public ReversedBooleanList(BooleanList list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public boolean contains(boolean value) {
        return list.contains(value);
    }

    @Override
    public boolean get(int index) {
        return list.get(mirror(index));
    }

    @Override
    public boolean set(int index, boolean value) {
        return list.set(mirror(index), value);
    }

    @Override
    public boolean add(boolean value) {
        list.add(0, value);
        return true;
    }

    @Override
    public void add(int index, boolean value) {
        list.add(list.size() - index, value);
    }

    @Override
    public boolean removeAt(int index) {
        return list.removeAt(mirror(index));
    }

    @Override
    public boolean removeValue(boolean value) {
        int index = list.lastIndexOf(value);
        if (index < 0) {
            return false;
        }
        list.removeAt(index);
        return true;
    }

    @Override
    public boolean removeIf(BooleanPredicate filter) {
        return list.removeIf(filter);
    }

    @Override
    public void clear() {
        list.clear();
    }

    @Override
    public int indexOf(boolean value) {
        int index = list.lastIndexOf(value);
        return index < 0 ? -1 : mirror(index);
    }

    @Override
    public int lastIndexOf(boolean value) {
        int index = list.indexOf(value);
        return index < 0 ? -1 : mirror(index);
    }

    @Override
    public boolean firstBoolean() {
        return list.lastBoolean();
    }

    @Override
    public boolean lastBoolean() {
        return list.firstBoolean();
    }

    @Override
    public BooleanIterator iterator() {
        return new BooleanIterator() {

            private int next = list.size() - 1;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next >= 0;
            }

            @Override
            public boolean nextBoolean() {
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
    public void forEach(BooleanConsumer action) {
        for (int i = list.size() - 1; i >= 0; i--) {
            action.accept(list.get(i));
        }
    }

    @Override
    public boolean forEachWhile(BooleanPredicate action) {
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
        return IntStream.rangeClosed(0, last).map(i -> list.get(last - i) ? 1 : 0);
    }

    @Override
    public boolean[] toBooleanArray() {
        boolean[] values = list.toBooleanArray();
        for (int i = 0, j = values.length - 1; i < j; i++,j--) {
            boolean value = values[i];
            values[i] = values[j];
            values[j] = value;
        }
        return values;
    }

    @Override
    public List<Boolean> asList() {
        return new BooleanListView(this);
    }

    @Override
    public BooleanList reversed() {
        return list;
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof BooleanList other
                        && size() == other.size()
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

    private int mirror(int index) {
        return list.size() - 1 - index;
    }

}
