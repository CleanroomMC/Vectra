/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.text;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.text.PrefixSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.text.PrefixArraySet;

import java.util.Collections;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class ImmutablePrefixSet implements PrefixSet, Immutable {

    private static final PrefixSet EMPTY = new ImmutablePrefixSet(new PrefixArraySet());

    private final PrefixSet delegate;

    private ImmutablePrefixSet(PrefixSet delegate) {
        this.delegate = delegate;
    }

    public static PrefixSet of() {
        return EMPTY;
    }

    public static PrefixSet copyOf(ObjCollection<? extends String> source) {
        if (source instanceof ImmutablePrefixSet immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutablePrefixSet(new PrefixArraySet(source));
    }

    public static PrefixSet wrap(PrefixSet target) {
        if (target instanceof ImmutablePrefixSet) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutablePrefixSet(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean contains(String value) {
        return delegate.contains(value);
    }

    @Override
    public boolean add(String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String addOrGet(String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(ObjCollection<? extends String> values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterator<String> iterator() {
        Iterator<String> it = delegate.iterator();
        return new Iterator<>() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public String next() {
                return it.next();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(Consumer<? super String> action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(Predicate<? super String> action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(Predicate<? super String> filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(ObjCollection<String> values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(ObjCollection<String> values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Stream<String> stream() {
        return delegate.stream();
    }

    @Override
    public Set<String> asSet() {
        return Collections.unmodifiableSet(delegate.asSet());
    }

    @Override
    public boolean anyStartsWith(String prefix) {
        return delegate.anyStartsWith(prefix);
    }

    @Override
    public int countStartingWith(String prefix) {
        return delegate.countStartingWith(prefix);
    }

    @Override
    public void forEachStartingWith(String prefix, Consumer<? super String> action) {
        delegate.forEachStartingWith(prefix, action);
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
