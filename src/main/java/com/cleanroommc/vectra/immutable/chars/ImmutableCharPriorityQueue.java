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
import com.cleanroommc.vectra.api.queue.chars.CharPriorityQueue;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.queue.chars.CharHeapPriorityQueue;

import java.util.stream.IntStream;

public final class ImmutableCharPriorityQueue implements CharPriorityQueue, Immutable {

    private final CharPriorityQueue delegate;

    private ImmutableCharPriorityQueue(CharPriorityQueue delegate) {
        this.delegate = delegate;
    }

    public static CharPriorityQueue of() {
        return new ImmutableCharPriorityQueue(new CharHeapPriorityQueue());
    }

    public static CharPriorityQueue copyOf(CharCollection source) {
        if (source instanceof ImmutableCharPriorityQueue immutable) {
            return immutable;
        }
        CharHeapPriorityQueue copy = new CharHeapPriorityQueue(source instanceof CharPriorityQueue ordered
                        ? ordered.comparator()
                        : null);
        copy.addAll(source);
        return new ImmutableCharPriorityQueue(copy);
    }

    public static CharPriorityQueue wrap(CharPriorityQueue target) {
        if (target instanceof ImmutableCharPriorityQueue) {
            return target;
        }
        return new ImmutableCharPriorityQueue(target);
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
    public char firstChar() {
        return delegate.firstChar();
    }

    @Override
    public char removeFirstChar() {
        throw new UnsupportedOperationException();
    }

    @Override
    public CharComparator comparator() {
        return delegate.comparator();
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
