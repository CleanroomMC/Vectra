/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.concurrent.refs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.view.objs.ObjSetView;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Concurrent {@link ObjSet} that holds its elements weakly, like a set view of a {@link java.util.WeakHashMap}.
 * Elements are compared by identity. Once an element is only weakly reachable, the garbage collector may clear it, and
 * it disappears from the set.
 *
 * <p>Equality and hashing use identity for elements.
 *
 * <p>Shares its table with {@link ConcurrentWeakRef2IntHashMap} and follows its rules for reads, writes and cleared
 * elements.
 *
 * @param <E> the element type
 */
@SuppressWarnings("unchecked")
public final class ConcurrentWeakRefHashSet<E> extends ConcurrentWeakRefHashCore<E> implements ObjSet<E>,
        KeySemantics.Identity {

    /**
     * Creates an empty set.
     */
    public ConcurrentWeakRefHashSet() {
        super(Linear.DEFAULT_CAPACITY);
    }

    /**
     * Creates an empty set that holds {@code expectedSize} elements before it resizes.
     *
     * @param expectedSize the number of elements to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public ConcurrentWeakRefHashSet(int expectedSize) {
        super(Math.min(Linear.sparseCapacityFor(expectedSize), MAX_CAPACITY));
    }

    /**
     * Creates a set containing the elements of {@code values}.
     *
     * @param values the elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public ConcurrentWeakRefHashSet(ObjCollection<? extends E> values) {
        this(values.size());
        addAll(values);
    }

    @Override
    public boolean contains(E value) {
        return (lookup(table, value, hash(value)) & LIVE) != 0;
    }

    @Override
    public boolean add(E value) {
        return write(value, PUT_IF_ABSENT, 1, null) == 0;
    }

    @Override
    public E addOrGet(E value) {
        add(value);
        return value;
    }

    @Override
    public boolean remove(E value) {
        return write(value, REMOVE, 0, null) != 0;
    }

    @Override
    public void clear() {
        forEach(this::remove);
    }

    @Override
    public Iterator<E> iterator() {
        return new Iter();
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        scan((k, _) -> {
            action.accept(k);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        return scan((k, _) -> action.test(k));
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        boolean[] removed = { false };
        forEach(v -> {
            if (filter.test(v)) {
                removed[0] |= remove(v);
            }
        });
        return removed[0];
    }

    @Override
    public Stream<E> stream() {
        return Arrays.stream((E[]) toArray());
    }

    @Override
    public Object[] toArray() {
        Object[][] snapshot = { new Object[Math.max(size(), 8)] };
        int[] n = { 0 };
        forEach(v -> {
            if (n[0] == snapshot[0].length) {
                snapshot[0] = Arrays.copyOf(snapshot[0], n[0] << 1);
            }
            snapshot[0][n[0]++] = v;
        });
        return Arrays.copyOf(snapshot[0], n[0]);
    }

    @Override
    public Set<E> asSet() {
        return new ObjSetView<>(this);
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.equals(this, o);
    }

    @Override
    public int hashCode() {
        return Contracts.hashCode(this);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    /**
     * Traverses a snapshot taken when it is created. The snapshot holds its elements strongly.
     */
    private final class Iter implements Iterator<E> {

        private final Object[] values = toArray();

        private int pos = -1;
        private boolean removed;

        @Override
        public boolean hasNext() {
            return pos + 1 < values.length;
        }

        @Override
        public E next() {
            if (pos + 1 >= values.length) {
                throw new NoSuchElementException();
            }
            removed = false;
            return (E) values[++pos];
        }

        @Override
        public void remove() {
            if (pos < 0 || removed) {
                throw new IllegalStateException();
            }
            ConcurrentWeakRefHashSet.this.remove((E) values[pos]);
            removed = true;
        }

    }

}
