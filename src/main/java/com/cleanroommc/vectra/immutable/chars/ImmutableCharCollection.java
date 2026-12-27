/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.collection.chars.CharIterator;
import com.cleanroommc.vectra.api.function.CharConsumer;
import com.cleanroommc.vectra.api.function.CharPredicate;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.list.chars.CharArrayList;

import java.util.stream.IntStream;

public final class ImmutableCharCollection implements CharCollection, Immutable {

    private static final CharCollection EMPTY = new ImmutableCharCollection(new CharArrayList());

    private final CharCollection delegate;

    private ImmutableCharCollection(CharCollection delegate) {
        this.delegate = delegate;
    }

    public static CharCollection of() {
        return EMPTY;
    }

    public static CharCollection copyOf(CharCollection source) {
        if (source instanceof ImmutableCharCollection immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableCharCollection(new CharArrayList(source));
    }

    public static CharCollection wrap(CharCollection target) {
        if (target instanceof ImmutableCharCollection) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharCollection(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean contains(char value) {
        return delegate.contains(value);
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
    public boolean addAll(CharCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public CharIterator iterator() {
        CharIterator it = delegate.iterator();
        return new CharIterator() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public char nextChar() {
                return it.nextChar();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(CharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(CharCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(char... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(CharCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(char... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream intStream() {
        return delegate.intStream();
    }

    @Override
    public char[] toCharArray() {
        return delegate.toCharArray();
    }

    @Override
    public boolean equals(Object o) {
        return o == this || delegate.equals(o);
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }

    @Override
    public String toString() {
        return delegate.toString();
    }

}
