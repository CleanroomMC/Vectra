/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.text;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.text.SuffixSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.text.SuffixGramSet;

import java.util.Collections;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class ImmutableSuffixSet implements SuffixSet, Immutable {

    private static final SuffixSet EMPTY = new ImmutableSuffixSet(new SuffixGramSet());

    private final SuffixSet delegate;

    private ImmutableSuffixSet(SuffixSet delegate) {
        this.delegate = delegate;
    }

    public static SuffixSet of() {
        return EMPTY;
    }

    public static SuffixSet copyOf(ObjCollection<? extends String> source) {
        if (source instanceof ImmutableSuffixSet immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableSuffixSet(new SuffixGramSet(source));
    }

    public static SuffixSet wrap(SuffixSet target) {
        if (target instanceof ImmutableSuffixSet) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableSuffixSet(target);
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
    public boolean anyContains(String part) {
        return delegate.anyContains(part);
    }

    @Override
    public int countContaining(String part) {
        return delegate.countContaining(part);
    }

    @Override
    public void forEachContaining(String part, Consumer<? super String> action) {
        delegate.forEachContaining(part, action);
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
