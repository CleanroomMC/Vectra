/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.collection.chars.CharIterator;
import com.cleanroommc.vectra.api.function.CharConsumer;
import com.cleanroommc.vectra.api.function.CharPredicate;
import com.cleanroommc.vectra.api.list.chars.CharList;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.chars.CharListView;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public final class ImmutableCharList implements CharList, Immutable {

    public static final CharList EMPTY = new ImmutableCharList(SharedArrays.CHARS_0);

    private final char[] elements;

    private ImmutableCharList(char[] elements) {
        this.elements = elements;
    }

    public static CharList of(char[] values) {
        return values.length == 0 ? EMPTY : new ImmutableCharList(values.clone());
    }

    public static CharList copyOf(CharCollection values) {
        if (values instanceof ImmutableCharList) {
            return (CharList) values;
        }
        return values.isEmpty() ? EMPTY : new ImmutableCharList(values.toCharArray());
    }

    @Override
    public int size() {
        return elements.length;
    }

    @Override
    public boolean contains(char value) {
        return indexOf(value) >= 0;
    }

    @Override
    public char get(int index) {
        return elements[Objects.checkIndex(index, elements.length)];
    }

    @Override
    public char set(int index, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean add(char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void add(int index, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(char... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char removeAt(int index) {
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
    public int indexOf(char value) {
        char[] elements = this.elements;
        for (int i = 0; i < elements.length; i++) {
            if (elements[i] == value) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int lastIndexOf(char value) {
        char[] elements = this.elements;
        for (int i = elements.length - 1; i >= 0; i--) {
            if (elements[i] == value) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public char firstChar() {
        if (elements.length == 0) {
            throw new NoSuchElementException();
        }
        return elements[0];
    }

    @Override
    public char lastChar() {
        if (elements.length == 0) {
            throw new NoSuchElementException();
        }
        return elements[elements.length - 1];
    }

    @Override
    public CharIterator iterator() {
        return new CharIterator() {

            private int next;

            @Override
            public boolean hasNext() {
                return next < elements.length;
            }

            @Override
            public char nextChar() {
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
    public void forEach(CharConsumer action) {
        for (char e : elements) {
            action.accept(e);
        }
    }

    @Override
    public boolean forEachWhile(CharPredicate action) {
        for (char e : elements) {
            if (!action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public char[] toCharArray() {
        return elements.clone();
    }

    @Override
    public IntStream intStream() {
        return StreamSupport.intStream(ArraySpliterators.spliterator(elements, 0, elements.length,
                        Spliterator.ORDERED | Spliterator.NONNULL),
                false);
    }

    @Override
    public List<Character> asList() {
        return new CharListView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof CharList other
                        && elements.length == other.size()
                        && Arrays.equals(elements, other.toCharArray());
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
