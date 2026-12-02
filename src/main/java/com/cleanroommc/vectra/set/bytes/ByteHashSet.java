/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.bytes;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.collection.bytes.ByteIterator;
import com.cleanroommc.vectra.api.function.ByteConsumer;
import com.cleanroommc.vectra.api.function.BytePredicate;
import com.cleanroommc.vectra.api.set.bytes.ByteSet;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.bytes.ByteSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * {@link ByteSet} as a 256-bit set indexed by the unsigned element. It takes 32 bytes of storage whatever it holds.
 *
 * <p>Modifying the set other than through the active iterator while iterating is undefined.
 */
public final class ByteHashSet implements ByteSet {

    private final long[] words = new long[4];

    private int size;

    /**
     * Creates an empty set.
     */
    public ByteHashSet() { }

    /**
     * Creates an empty set. Every set holds all 256 values, so {@code expectedSize} is only checked.
     *
     * @param expectedSize the number of elements to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    public ByteHashSet(int expectedSize) {
        if (expectedSize < 0) {
            throw new IllegalArgumentException("Negative expected size: " + expectedSize);
        }
    }

    /**
     * Creates a set containing the elements of {@code values}.
     *
     * @param values the elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public ByteHashSet(ByteCollection values) {
        values.forEach(this::add);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(byte value) {
        return Bits.get(words, value & 0xFF);
    }

    @Override
    public boolean add(byte value) {
        int i = value & 0xFF;
        if (Bits.get(words, i)) {
            return false;
        }
        Bits.set(words, i, true);
        size++;
        return true;
    }

    @Override
    public boolean removeValue(byte value) {
        int i = value & 0xFF;
        if (!Bits.get(words, i)) {
            return false;
        }
        Bits.set(words, i, false);
        size--;
        return true;
    }

    @Override
    public void clear() {
        Arrays.fill(words, 0);
        size = 0;
    }

    @Override
    public ByteIterator iterator() {
        return new ByteIterator() {

            private int next = Bits.next(words, 0);
            private int current = -1;

            @Override
            public boolean hasNext() {
                return next < 256;
            }

            @Override
            public byte nextByte() {
                if (next >= 256) {
                    throw new NoSuchElementException();
                }
                current = next;
                next = Bits.next(words, next + 1);
                return (byte) current;
            }

            @Override
            public void remove() {
                if (current < 0) {
                    throw new IllegalStateException();
                }
                removeValue((byte) current);
                current = -1;
            }

        };
    }

    @Override
    public void forEach(ByteConsumer action) {
        forEachWhile(v -> {
            action.accept(v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(BytePredicate action) {
        long[] words = this.words;
        for (int i = Bits.next(words, 0); i < 256; i = Bits.next(words, i + 1)) {
            if (!action.test((byte) i)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(BytePredicate filter) {
        int before = size;
        long[] words = this.words;
        for (int i = Bits.next(words, 0); i < 256; i = Bits.next(words, i + 1)) {
            if (filter.test((byte) i)) {
                Bits.set(words, i, false);
                size--;
            }
        }
        return size != before;
    }

    @Override
    public byte[] toByteArray() {
        byte[] array = new byte[size];
        int[] n = { 0 };
        forEach(v -> array[n[0]++] = v);
        return array;
    }

    @Override
    public IntStream intStream() {
        return StreamSupport.intStream(SlotSpliterator.ofByte(new SlotSpliterator.Bitmap(words), -1, size,
                        SharedArrays.BYTE_KEYS, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public Set<Byte> asSet() {
        return new ByteSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof ByteHashSet other) {
            return Arrays.equals(words, other.words);
        }
        return o == this || o instanceof ByteSet other && size == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (int i = Bits.next(words, 0); i < 256; i = Bits.next(words, i + 1)) {
            h += (byte) i;
        }
        return h;
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

}
