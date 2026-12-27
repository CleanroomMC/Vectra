/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.collection.shorts.ShortIterator;
import com.cleanroommc.vectra.api.function.ShortConsumer;
import com.cleanroommc.vectra.api.function.ShortPredicate;
import com.cleanroommc.vectra.api.set.shorts.ShortSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.set.shorts.ShortHashSet;
import com.cleanroommc.vectra.view.shorts.ShortSetView;

import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableShortSet implements ShortSet, Immutable {

    public static final ShortSet EMPTY = new ImmutableShortSet(new ShortHashSet());

    private final short[] elements;
    private final int size;
    private final boolean containsZero;

    private ImmutableShortSet(ShortHashSet set) {
        elements = new short[Linear.frozenCapacityFor(set.size()) + 1];
        size = set.size();
        containsZero = set.contains((short) 0);
        set.forEach(this::fill);
    }

    public static ShortSet of(short[] values) {
        if (values.length == 0) {
            return EMPTY;
        }
        ShortHashSet set = new ShortHashSet(values.length);
        for (short value : values) {
            if (!set.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return new ImmutableShortSet(set);
    }

    public static ShortSet copyOf(ShortCollection values) {
        if (values instanceof ImmutableShortSet) {
            return (ShortSet) values;
        }
        return values.isEmpty() ? EMPTY : new ImmutableShortSet(new ShortHashSet(values));
    }

    public static ShortSet wrap(ShortHashSet set) {
        return set.isEmpty() ? EMPTY : new ImmutableShortSet(set);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(short value) {
        if (value == 0) {
            return containsZero;
        }
        short[] elements = this.elements;
        int mask = elements.length - 2;
        int i = Hashing.mix(value) & mask;
        for (;; i = (i + 1) & mask) {
            short e = elements[i];
            if (e == value) {
                return true;
            }
            if (e == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean add(short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(short... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(ShortPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ShortIterator iterator() {
        return new ShortIterator() {

            private int pos = elements.length;
            private int remaining = size;

            @Override
            public boolean hasNext() {
                return remaining != 0;
            }

            @Override
            public short nextShort() {
                if (remaining == 0) {
                    throw new NoSuchElementException();
                }
                remaining--;
                short[] elements = ImmutableShortSet.this.elements;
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
    public void forEach(ShortConsumer action) {
        forEachWhile(v -> {
            action.accept(v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ShortPredicate action) {
        if (containsZero && !action.test((short) 0)) {
            return false;
        }
        short[] elements = this.elements;
        for (int i = elements.length - 2; i >= 0; i--) {
            short e = elements[i];
            if (e != 0 && !action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public short[] toShortArray() {
        short[] array = new short[size];
        int[] n = { 0 };
        forEach(v -> array[n[0]++] = v);
        return array;
    }

    @Override
    public IntStream intStream() {
        return StreamSupport.intStream(SlotSpliterator.ofShort(elements, containsZero ? elements.length - 1 : -1, size,
                        elements, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public Set<Short> asSet() {
        return new ShortSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof ShortSet other && size == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (short e : elements) {
            h += Short.hashCode(e);
        }
        return h;
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private void fill(short value) {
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
