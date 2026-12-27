/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.collection.chars.CharIterator;
import com.cleanroommc.vectra.api.function.CharComparator;
import com.cleanroommc.vectra.api.function.CharConsumer;
import com.cleanroommc.vectra.api.function.CharPredicate;
import com.cleanroommc.vectra.api.set.chars.CharSortedSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.set.chars.CharTreeSet;

import java.util.Collections;
import java.util.Set;
import java.util.stream.IntStream;

public final class ImmutableCharSortedSet implements CharSortedSet, Immutable {

    private final CharSortedSet delegate;

    private ImmutableCharSortedSet(CharSortedSet delegate) {
        this.delegate = delegate;
    }

    public static CharSortedSet of() {
        return new ImmutableCharSortedSet(new CharTreeSet());
    }

    public static CharSortedSet copyOf(CharCollection source) {
        if (source instanceof ImmutableCharSortedSet immutable) {
            return immutable;
        }
        CharTreeSet copy = new CharTreeSet(source instanceof CharSortedSet ordered ? ordered.comparator() : null);
        copy.addAll(source);
        return new ImmutableCharSortedSet(copy);
    }

    public static CharSortedSet wrap(CharSortedSet target) {
        if (target instanceof ImmutableCharSortedSet) {
            return target;
        }
        return new ImmutableCharSortedSet(target);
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
    public Set<Character> asSet() {
        return Collections.unmodifiableSet(delegate.asSet());
    }

    @Override
    public char firstChar() {
        return delegate.firstChar();
    }

    @Override
    public char lastChar() {
        return delegate.lastChar();
    }

    @Override
    public char removeFirstChar() {
        throw new UnsupportedOperationException();
    }

    @Override
    public char removeLastChar() {
        throw new UnsupportedOperationException();
    }

    @Override
    public char floor(char value, char fallback) {
        return delegate.floor(value, fallback);
    }

    @Override
    public char ceiling(char value, char fallback) {
        return delegate.ceiling(value, fallback);
    }

    @Override
    public char lower(char value, char fallback) {
        return delegate.lower(value, fallback);
    }

    @Override
    public char higher(char value, char fallback) {
        return delegate.higher(value, fallback);
    }

    @Override
    public CharComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public CharSortedSet reversed() {
        return new ImmutableCharSortedSet(delegate.reversed());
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
