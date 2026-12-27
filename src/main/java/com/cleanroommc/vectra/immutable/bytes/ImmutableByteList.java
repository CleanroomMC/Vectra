/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.collection.bytes.ByteIterator;
import com.cleanroommc.vectra.api.function.ByteConsumer;
import com.cleanroommc.vectra.api.function.BytePredicate;
import com.cleanroommc.vectra.api.list.bytes.ByteList;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.bytes.ByteListView;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableByteList implements ByteList, Immutable {

    public static final ByteList EMPTY = new ImmutableByteList(SharedArrays.BYTES_0);

    private final byte[] elements;

    private ImmutableByteList(byte[] elements) {
        this.elements = elements;
    }

    public static ByteList of(byte[] values) {
        return values.length == 0 ? EMPTY : new ImmutableByteList(values.clone());
    }

    public static ByteList copyOf(ByteCollection values) {
        if (values instanceof ImmutableByteList) {
            return (ByteList) values;
        }
        return values.isEmpty() ? EMPTY : new ImmutableByteList(values.toByteArray());
    }

    @Override
    public int size() {
        return elements.length;
    }

    @Override
    public boolean contains(byte value) {
        return indexOf(value) >= 0;
    }

    @Override
    public byte get(int index) {
        return elements[Objects.checkIndex(index, elements.length)];
    }

    @Override
    public byte set(int index, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean add(byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void add(int index, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(byte... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte removeAt(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(BytePredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int indexOf(byte value) {
        byte[] elements = this.elements;
        for (int i = 0; i < elements.length; i++) {
            if (elements[i] == value) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int lastIndexOf(byte value) {
        byte[] elements = this.elements;
        for (int i = elements.length - 1; i >= 0; i--) {
            if (elements[i] == value) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public byte firstByte() {
        if (elements.length == 0) {
            throw new NoSuchElementException();
        }
        return elements[0];
    }

    @Override
    public byte lastByte() {
        if (elements.length == 0) {
            throw new NoSuchElementException();
        }
        return elements[elements.length - 1];
    }

    @Override
    public ByteIterator iterator() {
        return new ByteIterator() {

            private int next;

            @Override
            public boolean hasNext() {
                return next < elements.length;
            }

            @Override
            public byte nextByte() {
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
    public void forEach(ByteConsumer action) {
        for (byte e : elements) {
            action.accept(e);
        }
    }

    @Override
    public boolean forEachWhile(BytePredicate action) {
        for (byte e : elements) {
            if (!action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public byte[] toByteArray() {
        return elements.clone();
    }

    @Override
    public IntStream intStream() {
        return StreamSupport.intStream(ArraySpliterators.spliterator(elements, 0, elements.length,
                        Spliterator.ORDERED | Spliterator.NONNULL),
                false);
    }

    @Override
    public List<Byte> asList() {
        return new ByteListView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof ByteList other
                        && elements.length == other.size()
                        && Arrays.equals(elements, other.toByteArray());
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
