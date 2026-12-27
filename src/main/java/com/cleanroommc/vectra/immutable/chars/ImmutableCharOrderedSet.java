/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.collection.chars.CharIterator;
import com.cleanroommc.vectra.api.function.CharConsumer;
import com.cleanroommc.vectra.api.function.CharPredicate;
import com.cleanroommc.vectra.api.set.chars.CharOrderedSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.set.chars.CharLinkedSet;

import java.util.Collections;
import java.util.Set;
import java.util.stream.IntStream;

public final class ImmutableCharOrderedSet implements CharOrderedSet, Immutable {

    private static final CharOrderedSet EMPTY = new ImmutableCharOrderedSet(new CharLinkedSet());

    private final CharOrderedSet delegate;

    private ImmutableCharOrderedSet(CharOrderedSet delegate) {
        this.delegate = delegate;
    }

    public static CharOrderedSet of() {
        return EMPTY;
    }

    public static CharOrderedSet copyOf(CharCollection source) {
        if (source instanceof ImmutableCharOrderedSet immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableCharOrderedSet(new CharLinkedSet(source));
    }

    public static CharOrderedSet wrap(CharOrderedSet target) {
        if (target instanceof ImmutableCharOrderedSet) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharOrderedSet(target);
    }

    @Override
    public CharOrderedSet reversed() {
        return new ImmutableCharOrderedSet(delegate.reversed());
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
