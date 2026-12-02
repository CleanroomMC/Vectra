/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.text;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.text.PrefixSet;
import com.cleanroommc.vectra.internal.PrefixIndex;
import com.cleanroommc.vectra.set.objs.ObjHashSet;
import com.cleanroommc.vectra.view.objs.ObjSetView;

import java.util.Iterator;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * {@link PrefixSet} over a hash set for exact operations and a sorted array of the keys.
 * A prefix query is one binary search and a walk over the keys that share the prefix.
 *
 * <p>New keys collect in a pending set that queries scan. A query bakes them into the index once that set outgrows a
 * sixteenth of the index, so a query can write and concurrent queries need external locking. Removed keys stay in
 * the index until the next bake and are skipped.
 */
public final class PrefixArraySet implements PrefixSet {

    private final ObjHashSet<String> delegate;
    private final PrefixIndex index;

    /**
     * Creates an empty set.
     */
    public PrefixArraySet() {
        this(new ObjHashSet<>());
    }

    /**
     * Creates an empty set that holds {@code expectedSize} elements before its hash table resizes.
     *
     * @param expectedSize the number of elements to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public PrefixArraySet(int expectedSize) {
        this(new ObjHashSet<>(expectedSize));
    }

    /**
     * Creates a set holding the elements of {@code values}.
     *
     * @param values the elements to copy
     */
    public PrefixArraySet(ObjCollection<? extends String> values) {
        this(new ObjHashSet<>(values));
    }

    private PrefixArraySet(ObjHashSet<String> delegate) {
        this.delegate = delegate;
        this.index = new PrefixIndex(delegate);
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
        int size = delegate.size();
        boolean result = delegate.add(value);
        sync(size, value);
        return result;
    }

    @Override
    public String addOrGet(String value) {
        int size = delegate.size();
        String result = delegate.addOrGet(value);
        sync(size, value);
        return result;
    }

    @Override
    public boolean remove(String value) {
        int size = delegate.size();
        boolean result = delegate.remove(value);
        index.removed(size - delegate.size());
        return result;
    }

    @Override
    public void clear() {
        delegate.clear();
        index.clear();
    }

    @Override
    public Iterator<String> iterator() {
        return delegate.iterator();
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
        int size = delegate.size();
        boolean result = delegate.removeIf(filter);
        index.removed(size - delegate.size());
        return result;
    }

    @Override
    public Stream<String> stream() {
        return delegate.stream();
    }

    @Override
    public Set<String> asSet() {
        return new ObjSetView<>(this);
    }

    @Override
    public boolean anyStartsWith(String prefix) {
        return !index.forEach(prefix, key -> false);
    }

    @Override
    public int countStartingWith(String prefix) {
        int[] count = { 0 };
        index.forEach(prefix, key -> {
            count[0]++;
            return true;
        });
        return count[0];
    }

    @Override
    public void forEachStartingWith(String prefix, Consumer<? super String> action) {
        index.forEach(prefix, key -> {
            action.accept(key);
            return true;
        });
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

    private void sync(int size, String key) {
        int now = delegate.size();
        if (now > size) {
            index.added(key);
        } else if (now < size) {
            index.removed(size - now);
        }
    }

}
