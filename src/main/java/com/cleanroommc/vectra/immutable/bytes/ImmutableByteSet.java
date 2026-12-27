/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.collection.bytes.ByteIterator;
import com.cleanroommc.vectra.api.function.ByteConsumer;
import com.cleanroommc.vectra.api.function.BytePredicate;
import com.cleanroommc.vectra.api.set.bytes.ByteSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.set.bytes.ByteHashSet;
import com.cleanroommc.vectra.view.bytes.ByteSetView;

import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableByteSet implements ByteSet, Immutable {

    public static final ByteSet EMPTY = new ImmutableByteSet(new ByteHashSet());

    private final long[] words = new long[4];
    private final int size;

    private ImmutableByteSet(ByteHashSet set) {
        size = set.size();
        set.forEach(v -> Bits.set(words, v & 0xFF, true));
    }

    public static ByteSet of(byte[] values) {
        if (values.length == 0) {
            return EMPTY;
        }
        ByteHashSet set = new ByteHashSet();
        for (byte value : values) {
            if (!set.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return new ImmutableByteSet(set);
    }

    public static ByteSet copyOf(ByteCollection values) {
        if (values instanceof ImmutableByteSet) {
            return (ByteSet) values;
        }
        return values.isEmpty() ? EMPTY : new ImmutableByteSet(new ByteHashSet(values));
    }

    public static ByteSet wrap(ByteHashSet set) {
        return set.isEmpty() ? EMPTY : new ImmutableByteSet(set);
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
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(byte... values) {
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
    public ByteIterator iterator() {
        return new ByteIterator() {

            private int next = Bits.next(words, 0);

            @Override
            public boolean hasNext() {
                return next < 256;
            }

            @Override
            public byte nextByte() {
                if (next >= 256) {
                    throw new NoSuchElementException();
                }
                int current = next;
                next = Bits.next(words, next + 1);
                return (byte) current;
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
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
