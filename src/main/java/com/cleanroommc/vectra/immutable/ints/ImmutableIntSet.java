/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.set.ints.IntSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.set.ints.IntBitSet;
import com.cleanroommc.vectra.set.ints.IntHashSet;
import com.cleanroommc.vectra.view.ints.IntSetView;

import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableIntSet implements IntSet, Immutable {

    public static final IntSet EMPTY = new ImmutableIntSet(new IntHashSet());

    private final int[] elements;
    private final int size;
    private final boolean containsZero;

    private ImmutableIntSet(IntHashSet set) {
        elements = new int[Linear.frozenCapacityFor(set.size()) + 1];
        size = set.size();
        containsZero = set.contains(0);
        set.forEach(this::fill);
    }

    public static IntSet of(int[] values) {
        if (values.length == 0) {
            return EMPTY;
        }
        IntHashSet set = new IntHashSet(values.length);
        for (int value : values) {
            if (!set.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return new ImmutableIntSet(set);
    }

    public static IntSet copyOf(IntCollection values) {
        if (values instanceof ImmutableIntSet || values instanceof ImmutableIntBitSet) {
            return (IntSet) values;
        }
        if (values.isEmpty()) {
            return EMPTY;
        }
        if (values instanceof IntBitSet bits) {
            return new ImmutableIntBitSet(new IntBitSet(bits));
        }
        return new ImmutableIntSet(new IntHashSet(values));
    }

    public static IntSet wrap(IntHashSet set) {
        return set.isEmpty() ? EMPTY : new ImmutableIntSet(set);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(int value) {
        if (value == 0) {
            return containsZero;
        }
        int[] elements = this.elements;
        int mask = elements.length - 2;
        int i = Hashing.mix(value) & mask;
        for (;; i = (i + 1) & mask) {
            int e = elements[i];
            if (e == value) {
                return true;
            }
            if (e == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean add(int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(int... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(IntPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntIterator iterator() {
        return new IntIterator() {

            private int pos = elements.length;
            private int remaining = size;

            @Override
            public boolean hasNext() {
                return remaining != 0;
            }

            @Override
            public int nextInt() {
                if (remaining == 0) {
                    throw new NoSuchElementException();
                }
                remaining--;
                int[] elements = ImmutableIntSet.this.elements;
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
    public void forEach(IntConsumer action) {
        forEachWhile(v -> {
            action.accept(v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(IntPredicate action) {
        if (containsZero && !action.test(0)) {
            return false;
        }
        int[] elements = this.elements;
        for (int i = elements.length - 2; i >= 0; i--) {
            int e = elements[i];
            if (e != 0 && !action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int[] toIntArray() {
        int[] array = new int[size];
        int[] n = { 0 };
        forEach(v -> array[n[0]++] = v);
        return array;
    }

    @Override
    public IntStream intStream() {
        return StreamSupport.intStream(SlotSpliterator.ofInt(elements, containsZero ? elements.length - 1 : -1, size,
                        elements, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public Set<Integer> asSet() {
        return new IntSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof IntSet other && size == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (int e : elements) {
            h += e;
        }
        return h;
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private void fill(int value) {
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
