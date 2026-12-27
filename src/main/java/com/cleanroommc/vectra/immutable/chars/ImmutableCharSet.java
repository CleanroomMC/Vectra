/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.collection.chars.CharIterator;
import com.cleanroommc.vectra.api.function.CharConsumer;
import com.cleanroommc.vectra.api.function.CharPredicate;
import com.cleanroommc.vectra.api.set.chars.CharSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.set.chars.CharHashSet;
import com.cleanroommc.vectra.view.chars.CharSetView;

import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableCharSet implements CharSet, Immutable {

    public static final CharSet EMPTY = new ImmutableCharSet(new CharHashSet());

    private final char[] elements;
    private final int size;
    private final boolean containsZero;

    private ImmutableCharSet(CharHashSet set) {
        elements = new char[Linear.frozenCapacityFor(set.size()) + 1];
        size = set.size();
        containsZero = set.contains((char) 0);
        set.forEach(this::fill);
    }

    public static CharSet of(char[] values) {
        if (values.length == 0) {
            return EMPTY;
        }
        CharHashSet set = new CharHashSet(values.length);
        for (char value : values) {
            if (!set.add(value)) {
                throw new IllegalArgumentException("Duplicate element: " + value);
            }
        }
        return new ImmutableCharSet(set);
    }

    public static CharSet copyOf(CharCollection values) {
        if (values instanceof ImmutableCharSet) {
            return (CharSet) values;
        }
        return values.isEmpty() ? EMPTY : new ImmutableCharSet(new CharHashSet(values));
    }

    public static CharSet wrap(CharHashSet set) {
        return set.isEmpty() ? EMPTY : new ImmutableCharSet(set);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(char value) {
        if (value == 0) {
            return containsZero;
        }
        char[] elements = this.elements;
        int mask = elements.length - 2;
        int i = Hashing.mix(value) & mask;
        for (;; i = (i + 1) & mask) {
            char e = elements[i];
            if (e == value) {
                return true;
            }
            if (e == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean add(char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(char... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(CharPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public CharIterator iterator() {
        return new CharIterator() {

            private int pos = elements.length;
            private int remaining = size;

            @Override
            public boolean hasNext() {
                return remaining != 0;
            }

            @Override
            public char nextChar() {
                if (remaining == 0) {
                    throw new NoSuchElementException();
                }
                remaining--;
                char[] elements = ImmutableCharSet.this.elements;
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
    public void forEach(CharConsumer action) {
        forEachWhile(v -> {
            action.accept(v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(CharPredicate action) {
        if (containsZero && !action.test((char) 0)) {
            return false;
        }
        char[] elements = this.elements;
        for (int i = elements.length - 2; i >= 0; i--) {
            char e = elements[i];
            if (e != 0 && !action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public char[] toCharArray() {
        char[] array = new char[size];
        int[] n = { 0 };
        forEach(v -> array[n[0]++] = v);
        return array;
    }

    @Override
    public IntStream intStream() {
        return StreamSupport.intStream(SlotSpliterator.ofChar(elements, containsZero ? elements.length - 1 : -1, size,
                        elements, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public Set<Character> asSet() {
        return new CharSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof CharSet other && size == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (char e : elements) {
            h += Character.hashCode(e);
        }
        return h;
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private void fill(char value) {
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
