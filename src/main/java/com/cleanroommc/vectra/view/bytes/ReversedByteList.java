/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.bytes;

import com.cleanroommc.vectra.api.collection.bytes.ByteIterator;
import com.cleanroommc.vectra.api.function.ByteConsumer;
import com.cleanroommc.vectra.api.function.BytePredicate;
import com.cleanroommc.vectra.api.list.bytes.ByteList;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.IntStream;

/**
 * Live reverse-order view of an {@link ByteList}. Writes go through to the backing list.
 */
public final class ReversedByteList implements ByteList {

    private final ByteList list;

    public ReversedByteList(ByteList list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public boolean contains(byte value) {
        return list.contains(value);
    }

    @Override
    public byte get(int index) {
        return list.get(flip(index));
    }

    @Override
    public byte set(int index, byte value) {
        return list.set(flip(index), value);
    }

    @Override
    public boolean add(byte value) {
        list.add(0, value);
        return true;
    }

    @Override
    public void add(int index, byte value) {
        list.add(list.size() - index, value);
    }

    @Override
    public byte removeAt(int index) {
        return list.removeAt(flip(index));
    }

    @Override
    public boolean removeValue(byte value) {
        int index = list.lastIndexOf(value);
        if (index < 0) {
            return false;
        }
        list.removeAt(index);
        return true;
    }

    @Override
    public boolean removeIf(BytePredicate filter) {
        return list.removeIf(filter);
    }

    @Override
    public void clear() {
        list.clear();
    }

    @Override
    public int indexOf(byte value) {
        int index = list.lastIndexOf(value);
        return index < 0 ? -1 : flip(index);
    }

    @Override
    public int lastIndexOf(byte value) {
        int index = list.indexOf(value);
        return index < 0 ? -1 : flip(index);
    }

    @Override
    public byte firstByte() {
        return list.lastByte();
    }

    @Override
    public byte lastByte() {
        return list.firstByte();
    }

    @Override
    public ByteIterator iterator() {
        return new ByteIterator() {

            private int next = list.size() - 1;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next >= 0;
            }

            @Override
            public byte nextByte() {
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
    public void forEach(ByteConsumer action) {
        for (int i = list.size() - 1; i >= 0; i--) {
            action.accept(list.get(i));
        }
    }

    @Override
    public boolean forEachWhile(BytePredicate action) {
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
    public byte[] toByteArray() {
        byte[] values = list.toByteArray();
        for (int i = 0, j = values.length - 1; i < j; i++,j--) {
            byte value = values[i];
            values[i] = values[j];
            values[j] = value;
        }
        return values;
    }

    @Override
    public List<Byte> asList() {
        return new ByteListView(this);
    }

    @Override
    public ByteList reversed() {
        return list;
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof ByteList other
                        && size() == other.size()
                        && Arrays.equals(toByteArray(), other.toByteArray());
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(toByteArray());
    }

    @Override
    public String toString() {
        return Arrays.toString(toByteArray());
    }

    private int flip(int index) {
        return list.size() - 1 - index;
    }

}
