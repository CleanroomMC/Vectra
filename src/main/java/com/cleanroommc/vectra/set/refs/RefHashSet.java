/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.refs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.set.objs.ObjSet;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.objs.ObjSetView;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Open-addressing {@link ObjSet} that compares elements by identity and hashes them with
 * {@link System#identityHashCode}, like a set view of a {@link java.util.IdentityHashMap}. Elements live in one array
 * with linear probing and backward shift deletion, so a probe is one reference compare per slot. Elements must not be
 * {@code null}.
 *
 * <p>Equality and hashing use identity for elements.
 *
 * <p>The default constructor allocates a table for 16 elements. An expected size of 0 defers allocation to the
 * first insertion.
 *
 * <p>Modifying the set other than through the active iterator while iterating is undefined.
 *
 * @param <E> the element type
 */
@SuppressWarnings("unchecked")
public final class RefHashSet<E> implements ObjSet<E>, Trimmable, KeySemantics.Identity {

    private Object[] keys;
    private int size;

    /**
     * Creates an empty set.
     */
    public RefHashSet() {
        allocate(Linear.DEFAULT_CAPACITY);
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
    public RefHashSet(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            allocate(capacity);
        } else {
            keys = SharedArrays.OBJS_1;
        }
    }

    /**
     * Creates a set containing the distinct elements of {@code values}.
     *
     * @param values the elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public RefHashSet(ObjCollection<? extends E> values) {
        this(values.size());
        addAll(values);
    }

    /**
     * Hashes by identity. Rejects {@code null}, which would otherwise match an empty slot.
     */
    private static int hash(Object key) {
        return Hashing.mix(System.identityHashCode(Objects.requireNonNull(key)));
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(E value) {
        return find(value, hash(value)) >= 0;
    }

    @Override
    public boolean add(E value) {
        int hash = hash(value);
        int slot = locate(value, hash);
        if (slot >= 0) {
            return false;
        }
        insert(~slot, hash, value);
        return true;
    }

    @Override
    public E addOrGet(E value) {
        add(value);
        return value;
    }

    @Override
    public boolean remove(E value) {
        int slot = find(value, hash(value));
        if (slot < 0) {
            return false;
        }
        size--;
        shift(slot, null);
        return true;
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(keys, null);
            size = 0;
        }
    }

    @Override
    public void trimToSize() {
        int capacity = Linear.capacityFor(size);
        if (capacity < keys.length) {
            rehash(capacity);
        }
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
            if (k != null && !action.test((E) k)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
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
        return StreamSupport.stream(SlotSpliterator.ofObj(keys, -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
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

    private void allocate(int capacity) {
        keys = new Object[capacity];
    }

    private int find(E key, int hash) {
        Object[] keys = this.keys;
        int mask = keys.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            Object k = keys[i];
            if (k == null) {
                return -1;
            }
            if (k == key) {
                return i;
            }
        }
    }

    private int locate(E key, int hash) {
        Object[] keys = this.keys;
        int mask = keys.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            Object k = keys[i];
            if (k == null) {
                return ~i;
            }
            if (k == key) {
                return i;
            }
        }
    }

    private void insert(int slot, int hash, E key) {
        if (keys == SharedArrays.OBJS_1) {
            allocate(Linear.DEFAULT_CAPACITY);
            slot = ~locate(key, hash);
        }
        keys[slot] = key;
        if (++size > Linear.maxFill(keys.length)) {
            rehash(keys.length << 1);
        }
    }

    private void rehash(int capacity) {
        Object[] oldKeys = keys;
        allocate(capacity);
        Object[] keys = this.keys;
        int mask = capacity - 1;
        for (int j = 0; j < oldKeys.length; j++) {
            Object k = oldKeys[j];
            if (k != null) {
                int i = hash(k) & mask;
                while (keys[i] != null) {
                    i = (i + 1) & mask;
                }
                keys[i] = k;
            }
        }
    }

    /**
     * Closes the gap at {@code pos} by moving later elements of the same cluster back. Elements that wrap from the
     * start of the table to its end are reported to {@code wrapped} when it is not {@code null}.
     */
    private void shift(int pos, Iter wrapped) {
        Object[] keys = this.keys;
        int mask = keys.length - 1;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            Object k;
            for (;;) {
                if ((k = keys[pos]) == null) {
                    keys[last] = null;
                    return;
                }
                if (Linear.canShift(last, pos, hash(k) & mask)) {
                    break;
                }
                pos = (pos + 1) & mask;
            }
            if (wrapped != null && pos < last) {
                wrapped.addWrapped(k);
            }
            keys[last] = k;
        }
    }

    /**
     * Walks slots downward. Backward shift only moves elements toward slots this order has already visited, except
     * for elements that wrap from the start of the table to its end. Removal collects those so they are visited last.
     */
    private final class Iter implements Iterator<E> {

        private static final int NONE = -1;
        private static final int WRAPPED = -2;

        private int pos = keys.length;
        private int remaining = size;
        private int current = NONE;
        private Object[] wrapped;
        private int wrappedCount;
        private E wrappedKey;

        @Override
        public boolean hasNext() {
            return remaining != 0;
        }

        @Override
        public E next() {
            if (remaining == 0) {
                throw new NoSuchElementException();
            }
            remaining--;
            Object[] keys = RefHashSet.this.keys;
            while (--pos >= 0) {
                if (keys[pos] != null) {
                    current = pos;
                    return (E) keys[pos];
                }
            }
            current = WRAPPED;
            wrappedKey = (E) wrapped[--wrappedCount];
            wrapped[wrappedCount] = null;
            return wrappedKey;
        }

        @Override
        public void remove() {
            switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> RefHashSet.this.remove(wrappedKey);
                default -> {
                    size--;
                    shift(current, this);
                }
            }
            current = NONE;
        }

        void addWrapped(Object key) {
            if (wrapped == null) {
                wrapped = new Object[2];
            } else if (wrappedCount == wrapped.length) {
                wrapped = Arrays.copyOf(wrapped, wrappedCount << 1);
            }
            wrapped[wrappedCount++] = key;
        }

    }

}
