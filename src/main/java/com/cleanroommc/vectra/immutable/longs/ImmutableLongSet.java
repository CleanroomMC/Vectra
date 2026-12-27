/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.collection.longs.LongIterator;
import com.cleanroommc.vectra.api.set.longs.LongSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.set.longs.LongHashSet;
import com.cleanroommc.vectra.view.longs.LongSetView;

import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import java.util.stream.LongStream;
import java.util.stream.StreamSupport;

public final class ImmutableLongSet implements LongSet, Immutable {

    public static final LongSet EMPTY = new ImmutableLongSet(new LongHashSet());

    private final long[] elements;
    private final int size;
    private final boolean containsZero;

    private ImmutableLongSet(LongHashSet set) {
        elements = new long[Linear.frozenCapacityFor(set.size()) + 1];
        size = set.size();
        containsZero = set.contains(0);
        set.forEach(this::fill);
    }

    public static LongSet of(long[] values) {
        if (values.length == 0) {
            return EMPTY;
        }
        LongHashSet set = new LongHashSet(values.length);
        for (long value : values) {
            if (!set.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return new ImmutableLongSet(set);
    }

    public static LongSet copyOf(LongCollection values) {
        if (values instanceof ImmutableLongSet) {
            return (LongSet) values;
        }
        return values.isEmpty() ? EMPTY : new ImmutableLongSet(new LongHashSet(values));
    }

    public static LongSet wrap(LongHashSet set) {
        return set.isEmpty() ? EMPTY : new ImmutableLongSet(set);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(long value) {
        if (value == 0) {
            return containsZero;
        }
        long[] elements = this.elements;
        int mask = elements.length - 2;
        int i = Hashing.mix(value) & mask;
        for (;; i = (i + 1) & mask) {
            long e = elements[i];
            if (e == value) {
                return true;
            }
            if (e == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean add(long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(long... values) {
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
    public LongIterator iterator() {
        return new LongIterator() {

            private int pos = elements.length;
            private int remaining = size;

            @Override
            public boolean hasNext() {
                return remaining != 0;
            }

            @Override
            public long nextLong() {
                if (remaining == 0) {
                    throw new NoSuchElementException();
                }
                remaining--;
                long[] elements = ImmutableLongSet.this.elements;
                int p = pos - 1;
                if (p == elements.length - 1) {
                    if (containsZero) {
                        pos = p;
                        return 0;
                    }
                    p--;
                }
                while (elements[p] == 0) {
                    p--;
                }
                pos = p;
                return elements[p];
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(LongConsumer action) {
        forEachWhile(v -> {
            action.accept(v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(LongPredicate action) {
        if (containsZero && !action.test(0)) {
            return false;
        }
        long[] elements = this.elements;
        for (int i = elements.length - 2; i >= 0; i--) {
            long e = elements[i];
            if (e != 0 && !action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public long[] toLongArray() {
        long[] array = new long[size];
        int[] n = { 0 };
        forEach(v -> array[n[0]++] = v);
        return array;
    }

    @Override
    public LongStream longStream() {
        return StreamSupport.longStream(SlotSpliterator.ofLong(elements, containsZero ? elements.length - 1 : -1, size,
                        elements, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public Set<Long> asSet() {
        return new LongSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof LongSet other && size == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (long e : elements) {
            h += Long.hashCode(e);
        }
        return h;
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private void fill(long value) {
        int mask = elements.length - 2;
        if (value == 0) {
            return;
        }
        int i = Hashing.mix(value) & mask;
        while (elements[i] != 0) {
            i = (i + 1) & mask;
        }
        elements[i] = value;
    }

}
