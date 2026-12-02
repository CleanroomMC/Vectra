/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.weak.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.WeakKey;
import com.cleanroommc.vectra.view.objs.ObjSetView;

import java.util.Arrays;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * {@link ObjSet} that holds its elements weakly, like a set view of a {@link java.util.WeakHashMap}. Elements are
 * compared with {@code equals}. Once an element is only weakly reachable, the garbage collector may clear it, and it
 * disappears from the set.
 *
 * <p>Shares its table with {@link WeakObj2IntHashMap} and follows its rules for reads, writes and cleared elements.
 *
 * @param <E> the element type
 */
@SuppressWarnings("unchecked")
public final class WeakObjHashSet<E> extends WeakObjHashCore<E> implements ObjSet<E> {

    /**
     * Creates an empty set.
     */
    public WeakObjHashSet() {
        super(Linear.LOW_LOAD_DEFAULT_CAPACITY, false);
    }

    /**
     * Creates an empty set that holds {@code expectedSize} elements before it resizes.
     *
     * <p>An {@code expectedSize} of 0 defers allocation to the first insertion.
     *
     * @param expectedSize the number of elements to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public WeakObjHashSet(int expectedSize) {
        super(expectedSize == 0 ? 0 : Linear.weakCapacityFor(expectedSize), false);
    }

    /**
     * Creates a set containing the elements of {@code values}.
     *
     * @param values the elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public WeakObjHashSet(ObjCollection<? extends E> values) {
        this(values.size());
        addAll(values);
    }

    @Override
    public boolean contains(E value) {
        return find(value, hash(value)) >= 0;
    }

    @Override
    public boolean add(E value) {
        expunge();
        int hash = hash(value);
        int slot = locate(value, hash);
        if (slot >= 0) {
            return false;
        }
        insert(~slot, hash, value, 0);
        return true;
    }

    @Override
    public E addOrGet(E value) {
        expunge();
        int hash = hash(value);
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == 0) {
                insert(i, hash, value, 0);
                return value;
            }
            if (h == hash) {
                Object held = ((WeakKey) keys[i]).get();
                if (value.equals(held)) {
                    return (E) held;
                }
            }
        }
    }

    @Override
    public boolean remove(E value) {
        expunge();
        int slot = find(value, hash(value));
        if (slot < 0) {
            return false;
        }
        eraseAt(slot);
        return true;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iter();
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        forEachWhile(v -> {
            action.accept(v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        Object[] keys = this.keys;
        for (int i = keys.length - 1; i >= 0; i--) {
            Object k = keys[i];
            if (k != null && (k = ((WeakKey) k).get()) != null && !action.test((E) k)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        expunge();
        int before = size;
        for (Iterator<E> it = iterator(); it.hasNext();) {
            if (filter.test(it.next())) {
                it.remove();
            }
        }
        return size != before;
    }

    @Override
    public Stream<E> stream() {
        return Arrays.stream(keys).map(k -> k == null ? null : (E) ((WeakKey) k).get()).filter(Objects::nonNull);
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

    private final class Iter extends Walker implements Iterator<E> {

        @Override
        public E next() {
            step();
            return currentKey;
        }

    }

}
