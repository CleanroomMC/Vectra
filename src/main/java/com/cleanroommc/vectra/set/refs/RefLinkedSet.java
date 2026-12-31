/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.refs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.set.objs.ObjOrderedSet;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.objs.ObjSetView;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * {@link RefHashSet} that keeps insertion order. Elements live in one array with linear probing and backward shift
 * deletion. A second array lists their slots in insertion order and each slot records its place in it, so iteration,
 * streams and {@code forEach} walk that array. Adding a present element keeps its position. Elements must not be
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
public final class RefLinkedSet<E> implements ObjOrderedSet<E>, Trimmable, KeySemantics.Identity {

    private Object[] keys;

    // Index of each slot's entry in order
    private int[] ranks;

    // Slots in encounter order from head to tail, exclusive, with -1 where an entry left. Both ends hold an entry.
    private int[] order;
    private int head;
    private int tail;
    private int size;

    /**
     * Creates an empty set.
     */
    public RefLinkedSet() {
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
    public RefLinkedSet(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            allocate(capacity);
        } else {
            keys = SharedArrays.OBJS_1;
            ranks = SharedArrays.INTS_1;
            order = SharedArrays.INTS_1;
        }
    }

    /**
     * Creates a set containing the distinct elements of {@code values}, in iteration order.
     *
     * @param values the elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public RefLinkedSet(ObjCollection<? extends E> values) {
        this(values.size());
        values.forEach(this::add);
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
        eraseAt(slot);
        return true;
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(keys, null);
            size = 0;
            head = 0;
            tail = 0;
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
    public E first() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return (E) keys[order[head]];
    }

    @Override
    public E last() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return (E) keys[order[tail - 1]];
    }

    @Override
    public E removeFirst() {
        return removeSlot(size == 0 ? -1 : order[head]);
    }

    @Override
    public E removeLast() {
        return removeSlot(size == 0 ? -1 : order[tail - 1]);
    }

    /**
     * Moves {@code value} to the front of the encounter order.
     *
     * @param value the element to move
     * @return {@code true} if this set contains {@code value}
     */
    public boolean moveToFirst(E value) {
        int slot = find(value, hash(value));
        if (slot < 0) {
            return false;
        }
        if (ranks[slot] != head) {
            unlinkSlot(slot);
            prepend(slot);
        }
        return true;
    }

    /**
     * Moves {@code value} to the back of the encounter order.
     *
     * @param value the element to move
     * @return {@code true} if this set contains {@code value}
     */
    public boolean moveToLast(E value) {
        int slot = find(value, hash(value));
        if (slot < 0) {
            return false;
        }
        if (ranks[slot] != tail - 1) {
            unlinkSlot(slot);
            append(slot);
        }
        return true;
    }

    @Override
    public ObjOrderedSet<E> reversed() {
        return new Reversed();
    }

    @Override
    public Iterator<E> iterator() {
        return new Iter(false);
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        int[] order = this.order;
        for (int r = head; r < tail; r++) {
            int i = order[r];
            if (i >= 0) {
                action.accept((E) keys[i]);
            }
        }
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(Predicate<? super E> action, boolean descending) {
        int[] order = this.order;
        if (descending) {
            for (int r = tail - 1; r >= head; r--) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                if (!action.test((E) keys[i])) {
                    return false;
                }
            }
        } else {
            for (int r = head; r < tail; r++) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                if (!action.test((E) keys[i])) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        int before = size;
        for (Iter it = new Iter(false); it.hasNext();) {
            if (filter.test(it.next())) {
                it.remove();
            }
        }
        return size != before;
    }

    @Override
    public Stream<E> stream() {
        return stream(false);
    }

    private Stream<E> stream(boolean descending) {
        return StreamSupport.stream(new Spliterators.AbstractSpliterator<E>(size,
                        Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.SIZED) {

                    private int rank = descending ? tail - 1 : head;

                    @Override
                    public boolean tryAdvance(Consumer<? super E> action) {
                        if (rank < head || rank >= tail) {
                            return false;
                        }
                        int i = order[rank];
                        rank = step(rank, descending);
                        action.accept((E) keys[i]);
                        return true;
                    }

                },
                false);
    }

    @Override
    public Object[] toArray() {
        return toArray(false);
    }

    private Object[] toArray(boolean descending) {
        Object[] array = new Object[size];
        int n = 0;
        int[] order = this.order;
        if (descending) {
            for (int r = tail - 1; r >= head; r--) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                array[n++] = keys[i];
            }
        } else {
            for (int r = head; r < tail; r++) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                array[n++] = keys[i];
            }
        }
        return array;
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

    private E removeSlot(int slot) {
        if (slot < 0) {
            throw new NoSuchElementException();
        }
        E value = (E) keys[slot];
        eraseAt(slot);
        return value;
    }

    private void allocate(int capacity) {
        keys = new Object[capacity];
        ranks = new int[capacity];
        order = new int[Math.max(Linear.DEFAULT_CAPACITY, size << 1)];
    }

    private int find(Object key, int hash) {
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

    /**
     * Returns the slot holding {@code key}, or the complement of the slot to insert it into.
     */
    private int locate(Object key, int hash) {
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
        append(slot);
        if (++size > Linear.maxFill(keys.length)) {
            rehash(keys.length << 1);
        }
    }

    private void eraseAt(int slot) {
        unlinkSlot(slot);
        size--;
        shift(slot);
    }

    /**
     * Closes the gap at {@code pos} by moving later entries of the same cluster back.
     */
    private void shift(int pos) {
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
            keys[last] = k;
            int rank = ranks[pos];
            ranks[last] = rank;
            order[rank] = last;
        }
    }

    /**
     * Rebuilds the table at {@code capacity}, inserting entries in encounter order and packing the order.
     */
    private void rehash(int capacity) {
        Object[] oldKeys = keys;
        int[] oldOrder = order;
        allocate(capacity);
        Object[] keys = this.keys;
        int[] ranks = this.ranks;
        int[] order = this.order;
        int mask = capacity - 1;
        int n = 0;
        for (int r = head; r < tail; r++) {
            int j = oldOrder[r];
            if (j < 0) {
                continue;
            }
            Object k = oldKeys[j];
            int i = hash(k) & mask;
            while (keys[i] != null) {
                i = (i + 1) & mask;
            }
            keys[i] = k;
            ranks[i] = n;
            order[n++] = i;
        }
        head = 0;
        tail = n;
    }

    private void append(int slot) {
        if (tail == order.length) {
            pack(0);
        }
        ranks[slot] = tail;
        order[tail++] = slot;
    }

    private void prepend(int slot) {
        if (head == 0) {
            pack(Math.max(1, size >> 2));
        }
        ranks[slot] = --head;
        order[head] = slot;
    }

    /**
     * Removes the holes from order and starts it at {@code front}, leaving room behind the entries for three times as
     * many.
     */
    private void pack(int front) {
        int[] old = order;
        int length = Math.max(Linear.DEFAULT_CAPACITY, front + (size << 2));
        // Packing to the front moves entries left, so it can reuse the array
        int[] order = front == 0 && length <= old.length ? old : new int[length];
        int[] ranks = this.ranks;
        int n = front;

        // Branch-free, since holes fall at random
        for (int r = head; r < tail; r++) {
            int i = old[r];
            order[n] = i;
            n += ~i >>> 31;
        }
        for (int r = front; r < n; r++) {
            ranks[order[r]] = r;
        }
        head = front;
        tail = n;
        this.order = order;
    }

    private void unlinkSlot(int slot) {
        int[] order = this.order;
        int rank = ranks[slot];
        order[rank] = -1;
        if (rank == head) {
            head++;
            while (head < tail && order[head] < 0) {
                head++;
            }
        } else if (rank == tail - 1) {
            tail--;
            while (tail > head && order[tail - 1] < 0) {
                tail--;
            }
        }
    }

    /**
     * Returns the next rank after {@code rank} that holds an entry, or one past the end.
     */
    private int step(int rank, boolean descending) {
        int[] order = this.order;
        if (descending) {
            rank--;
            while (rank >= head && order[rank] < 0) {
                rank--;
            }
        } else {
            rank++;
            while (rank < tail && order[rank] < 0) {
                rank++;
            }
        }
        return rank;
    }

    private final class Iter implements Iterator<E> {

        private final boolean descending;

        private int next;
        private int current = -1;

        Iter(boolean descending) {
            this.descending = descending;
            next = descending ? tail - 1 : head;
        }

        @Override
        public boolean hasNext() {
            return next >= head && next < tail;
        }

        @Override
        public E next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            current = order[next];
            next = step(next, descending);
            return (E) keys[current];
        }

        @Override
        public void remove() {
            if (current < 0) {
                throw new IllegalStateException();
            }
            eraseAt(current);
            current = -1;
        }

    }

    /**
     * View in reverse encounter order. Writes reach the set.
     */
    private final class Reversed implements ObjOrderedSet<E>, KeySemantics.Identity {

        @Override
        public int size() {
            return RefLinkedSet.this.size();
        }

        @Override
        public boolean contains(E value) {
            return RefLinkedSet.this.contains(value);
        }

        @Override
        public boolean add(E value) {
            return RefLinkedSet.this.add(value);
        }

        @Override
        public E addOrGet(E value) {
            return RefLinkedSet.this.addOrGet(value);
        }

        @Override
        public boolean remove(E value) {
            return RefLinkedSet.this.remove(value);
        }

        @Override
        public void clear() {
            RefLinkedSet.this.clear();
        }

        @Override
        public boolean removeIf(Predicate<? super E> filter) {
            return RefLinkedSet.this.removeIf(filter);
        }

        @Override
        public Iterator<E> iterator() {
            return new Iter(true);
        }

        @Override
        public void forEach(Consumer<? super E> action) {
            for (int r = tail - 1; r >= head; r--) {
                int i = order[r];
                if (i >= 0) {
                    action.accept((E) keys[i]);
                }
            }
        }

        @Override
        public boolean forEachWhile(Predicate<? super E> action) {
            return RefLinkedSet.this.forEachWhile(action, true);
        }

        @Override
        public Stream<E> stream() {
            return RefLinkedSet.this.stream(true);
        }

        @Override
        public Object[] toArray() {
            return RefLinkedSet.this.toArray(true);
        }

        @Override
        public Set<E> asSet() {
            return new ObjSetView<>(this);
        }

        @Override
        public E first() {
            return RefLinkedSet.this.last();
        }

        @Override
        public E last() {
            return RefLinkedSet.this.first();
        }

        @Override
        public E removeFirst() {
            return RefLinkedSet.this.removeLast();
        }

        @Override
        public E removeLast() {
            return RefLinkedSet.this.removeFirst();
        }

        @Override
        public ObjOrderedSet<E> reversed() {
            return RefLinkedSet.this;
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

    }

}
