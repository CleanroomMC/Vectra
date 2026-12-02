/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.chars;

import com.cleanroommc.vectra.api.collection.chars.CharIterator;
import com.cleanroommc.vectra.api.function.CharConsumer;
import com.cleanroommc.vectra.api.function.CharPredicate;
import com.cleanroommc.vectra.api.list.chars.CharList;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.IntStream;

/**
 * Live reverse-order view of an {@link CharList}. Writes go through to the backing list.
 */
public final class ReversedCharList implements CharList {

    private final CharList list;

    public ReversedCharList(CharList list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public boolean contains(char value) {
        return list.contains(value);
    }

    @Override
    public char get(int index) {
        return list.get(flip(index));
    }

    @Override
    public char set(int index, char value) {
        return list.set(flip(index), value);
    }

    @Override
    public boolean add(char value) {
        list.add(0, value);
        return true;
    }

    @Override
    public void add(int index, char value) {
        list.add(list.size() - index, value);
    }

    @Override
    public char removeAt(int index) {
        return list.removeAt(flip(index));
    }

    @Override
    public boolean removeValue(char value) {
        int index = list.lastIndexOf(value);
        if (index < 0) {
            return false;
        }
        list.removeAt(index);
        return true;
    }

    @Override
    public boolean removeIf(CharPredicate filter) {
        return list.removeIf(filter);
    }

    @Override
    public void clear() {
        list.clear();
    }

    @Override
    public int indexOf(char value) {
        int index = list.lastIndexOf(value);
        return index < 0 ? -1 : flip(index);
    }

    @Override
    public int lastIndexOf(char value) {
        int index = list.indexOf(value);
        return index < 0 ? -1 : flip(index);
    }

    @Override
    public char firstChar() {
        return list.lastChar();
    }

    @Override
    public char lastChar() {
        return list.firstChar();
    }

    @Override
    public CharIterator iterator() {
        return new CharIterator() {

            private int next = list.size() - 1;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next >= 0;
            }

            @Override
            public char nextChar() {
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
    public void forEach(CharConsumer action) {
        for (int i = list.size() - 1; i >= 0; i--) {
            action.accept(list.get(i));
        }
    }

    @Override
    public boolean forEachWhile(CharPredicate action) {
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
    public char[] toCharArray() {
        char[] values = list.toCharArray();
        for (int i = 0, j = values.length - 1; i < j; i++,j--) {
            char value = values[i];
            values[i] = values[j];
            values[j] = value;
        }
        return values;
    }

    @Override
    public List<Character> asList() {
        return new CharListView(this);
    }

    @Override
    public CharList reversed() {
        return list;
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof CharList other
                        && size() == other.size()
                        && Arrays.equals(toCharArray(), other.toCharArray());
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(toCharArray());
    }

    @Override
    public String toString() {
        return Arrays.toString(toCharArray());
    }

    private int flip(int index) {
        return list.size() - 1 - index;
    }

}
