/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.set.objs.ObjOrderedSet;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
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
 * {@link ObjHashSet} that keeps insertion order, like {@link java.util.LinkedHashSet}. An array lists the slots in
 * insertion order and each slot records its place in it, so iteration, streams and {@code forEach} walk that array
 * instead of chasing links. Adding a present element keeps its position.
 * Elements are compared with {@code equals} and must not be {@code null}.
 *
 * <p>Modifying the set other than through the active iterator while iterating is undefined.
 *
 * @param <E> the element type
 */
@SuppressWarnings("unchecked")
public final class ObjLinkedSet<E> implements ObjOrderedSet<E>, Trimmable {

    private Object[] keys;
    private int[] hashes;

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
    public ObjLinkedSet() {
        allocate(Linear.LOW_LOAD_DEFAULT_CAPACITY);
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
    public ObjLinkedSet(int expectedSize) {
        int capacity = Linear.lowLoadCapacityFor(expectedSize);
        if (expectedSize > 0) {
            allocate(capacity);
        } else {
            keys = SharedArrays.OBJS_1;
            hashes = SharedArrays.INTS_1;
            ranks = SharedArrays.INTS_1;
            order = SharedArrays.INTS_1;
        }
    }

    /**
     * Creates a set containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public ObjLinkedSet(ObjCollection<? extends E> values) {
        this(values.size());
        values.forEach(this::add);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(E value) {
        return find(value, Hashing.tag(value.hashCode())) >= 0;
    }

    @Override
    public boolean add(E value) {
        Objects.requireNonNull(value);
        int hash = Hashing.tag(value.hashCode());
        int slot = locate(value, hash);
        if (slot >= 0) {
            return false;
        }
        insert(~slot, hash, value);
        return true;
    }

    @Override
    public E addOrGet(E value) {
        Objects.requireNonNull(value);
        int hash = Hashing.tag(value.hashCode());
        int slot = locate(value, hash);
        if (slot >= 0) {
            return (E) keys[slot];
        }
        insert(~slot, hash, value);
        return value;
    }

    @Override
    public boolean remove(E value) {
        int slot = find(value, Hashing.tag(value.hashCode()));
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
            Arrays.fill(hashes, 0);
            size = 0;
            head = 0;
            tail = 0;
        }
    }

    @Override
    public void trimToSize() {
        int capacity = Linear.lowLoadCapacityFor(size);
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
        int slot = find(value, Hashing.tag(value.hashCode()));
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
        int slot = find(value, Hashing.tag(value.hashCode()));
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
        hashes = new int[capacity];
        ranks = new int[capacity];
        order = new int[Math.max(Linear.DEFAULT_CAPACITY, size << 1)];
    }

    private int find(Object key, int hash) {
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == 0) {
                return -1;
            }
            if (h == hash && key.equals(keys[i])) {
                return i;
            }
        }
    }

    /**
     * Returns the slot holding {@code key}, or the complement of the slot to insert it into.
     */
    private int locate(Object key, int hash) {
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == 0) {
                return ~i;
            }
            if (h == hash && key.equals(keys[i])) {
                return i;
            }
        }
    }

    private void insert(int slot, int hash, E key) {
        if (keys == SharedArrays.OBJS_1) {
            allocate(Linear.LOW_LOAD_DEFAULT_CAPACITY);
            slot = ~locate(key, hash);
        }
        keys[slot] = key;
        hashes[slot] = hash;
        append(slot);
        if (++size > Linear.lowLoadMaxFill(keys.length)) {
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
        int[] hashes = this.hashes;
        int mask = keys.length - 1;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            for (;;) {
                if (keys[pos] == null) {
                    keys[last] = null;
                    hashes[last] = 0;
                    return;
                }
                if (Linear.canShift(last, pos, hashes[pos] & mask)) {
                    break;
                }
                pos = (pos + 1) & mask;
            }
            keys[last] = keys[pos];
            hashes[last] = hashes[pos];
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
        int[] oldHashes = hashes;
        int[] oldOrder = order;
        allocate(capacity);
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int[] ranks = this.ranks;
        int[] order = this.order;
        int mask = capacity - 1;
        int n = 0;
        for (int r = head; r < tail; r++) {
            int j = oldOrder[r];
            if (j < 0) {
                continue;
            }
            int i = oldHashes[j] & mask;
            while (keys[i] != null) {
                i = (i + 1) & mask;
            }
            keys[i] = oldKeys[j];
            hashes[i] = oldHashes[j];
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
    private final class Reversed implements ObjOrderedSet<E> {

        @Override
        public int size() {
            return ObjLinkedSet.this.size();
        }

        @Override
        public boolean contains(E value) {
            return ObjLinkedSet.this.contains(value);
        }

        @Override
        public boolean add(E value) {
            return ObjLinkedSet.this.add(value);
        }

        @Override
        public E addOrGet(E value) {
            return ObjLinkedSet.this.addOrGet(value);
        }

        @Override
        public boolean remove(E value) {
            return ObjLinkedSet.this.remove(value);
        }

        @Override
        public void clear() {
            ObjLinkedSet.this.clear();
        }

        @Override
        public boolean removeIf(Predicate<? super E> filter) {
            return ObjLinkedSet.this.removeIf(filter);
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
            return ObjLinkedSet.this.forEachWhile(action, true);
        }

        @Override
        public Stream<E> stream() {
            return ObjLinkedSet.this.stream(true);
        }

        @Override
        public Object[] toArray() {
            return ObjLinkedSet.this.toArray(true);
        }

        @Override
        public Set<E> asSet() {
            return new ObjSetView<>(this);
        }

        @Override
        public E first() {
            return ObjLinkedSet.this.last();
        }

        @Override
        public E last() {
            return ObjLinkedSet.this.first();
        }

        @Override
        public E removeFirst() {
            return ObjLinkedSet.this.removeLast();
        }

        @Override
        public E removeLast() {
            return ObjLinkedSet.this.removeFirst();
        }

        @Override
        public ObjOrderedSet<E> reversed() {
            return ObjLinkedSet.this;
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
