/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.floats;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.collection.floats.FloatIterator;
import com.cleanroommc.vectra.api.function.FloatConsumer;
import com.cleanroommc.vectra.api.function.FloatPredicate;
import com.cleanroommc.vectra.api.set.floats.FloatOrderedSet;
import com.cleanroommc.vectra.api.set.floats.FloatSet;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.floats.FloatSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.DoubleConsumer;
import java.util.stream.DoubleStream;
import java.util.stream.StreamSupport;

/**
 * {@link FloatHashSet} that keeps insertion order, like {@link java.util.LinkedHashSet}. An array lists the slots in
 * insertion order and each slot records its place in it, so iteration, streams and {@code forEach} walk that array
 * instead of chasing links. Adding a present element keeps its position.
 *
 * <p>Modifying the set other than through the active iterator while iterating is undefined.
 */
public final class FloatLinkedSet implements FloatOrderedSet, Trimmable {

    private float[] keys;

    // Index of each slot's entry in order
    private int[] ranks;

    // Slots in encounter order from head to tail, exclusive, with -1 where an entry left. Both ends hold an entry.
    private int[] order;
    private int head;
    private int tail;
    private int size;
    private boolean containsZero;

    /**
     * Creates an empty set.
     */
    public FloatLinkedSet() {
        keys = new float[Linear.DEFAULT_CAPACITY + 1];
        ranks = new int[Linear.DEFAULT_CAPACITY + 1];
        order = new int[Linear.DEFAULT_CAPACITY];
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
    public FloatLinkedSet(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            keys = new float[capacity + 1];
            ranks = new int[capacity + 1];
            order = new int[expectedSize];
        } else {
            keys = SharedArrays.FLOATS_2;
            ranks = SharedArrays.INTS_2;
            order = SharedArrays.INTS_2;
        }
    }

    /**
     * Creates a set containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public FloatLinkedSet(FloatCollection values) {
        this(values.size());
        values.forEach(this::add);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(float value) {
        return find(value) >= 0;
    }

    @Override
    public boolean add(float value) {
        int slot = locate(value);
        if (slot >= 0) {
            return false;
        }
        insert(~slot, value);
        return true;
    }

    @Override
    public boolean removeValue(float value) {
        int slot = find(value);
        if (slot < 0) {
            return false;
        }
        eraseAt(slot);
        return true;
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(keys, 0);
            containsZero = false;
            size = 0;
            head = 0;
            tail = 0;
        }
    }

    @Override
    public void trimToSize() {
        int capacity = Linear.capacityFor(size);
        if (capacity < keys.length - 1) {
            rehash(capacity);
        }
    }

    @Override
    public float firstFloat() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return keys[order[head]];
    }

    @Override
    public float lastFloat() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return keys[order[tail - 1]];
    }

    @Override
    public float removeFirstFloat() {
        return removeSlot(size == 0 ? -1 : order[head]);
    }

    @Override
    public float removeLastFloat() {
        return removeSlot(size == 0 ? -1 : order[tail - 1]);
    }

    /**
     * Moves {@code value} to the front of the encounter order.
     *
     * @param value the element to move
     * @return {@code true} if this set contains {@code value}
     */
    public boolean moveToFirst(float value) {
        int slot = find(value);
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
    public boolean moveToLast(float value) {
        int slot = find(value);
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
    public FloatOrderedSet reversed() {
        return new Reversed();
    }

    @Override
    public FloatIterator iterator() {
        return new Iter(false);
    }

    @Override
    public void forEach(FloatConsumer action) {
        int[] order = this.order;
        for (int r = head; r < tail; r++) {
            int i = order[r];
            if (i >= 0) {
                action.accept(keys[i]);
            }
        }
    }

    @Override
    public boolean forEachWhile(FloatPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(FloatPredicate action, boolean descending) {
        int[] order = this.order;
        if (descending) {
            for (int r = tail - 1; r >= head; r--) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                if (!action.test(keys[i])) {
                    return false;
                }
            }
        } else {
            for (int r = head; r < tail; r++) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                if (!action.test(keys[i])) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(FloatPredicate filter) {
        int before = size;
        for (Iter it = new Iter(false); it.hasNext();) {
            if (filter.test(it.nextFloat())) {
                it.remove();
            }
        }
        return size != before;
    }

    @Override
    public DoubleStream doubleStream() {
        return stream(false);
    }

    @Override
    public float[] toFloatArray() {
        return toArray(false);
    }

    @Override
    public Set<Float> asSet() {
        return new FloatSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof FloatSet other && size() == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int[] h = { 0 };
        forEach(v -> h[0] += Float.hashCode(v));
        return h[0];
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private float removeSlot(int slot) {
        if (slot < 0) {
            throw new NoSuchElementException();
        }
        float value = keys[slot];
        eraseAt(slot);
        return value;
    }

    private DoubleStream stream(boolean descending) {
        return StreamSupport.doubleStream(new Spliterators.AbstractDoubleSpliterator(size,
                        Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.SIZED) {

                    private int rank = descending ? tail - 1 : head;

                    @Override
                    public boolean tryAdvance(DoubleConsumer action) {
                        if (rank < head || rank >= tail) {
                            return false;
                        }
                        int i = order[rank];
                        rank = step(rank, descending);
                        action.accept(keys[i]);
                        return true;
                    }

                },
                false);
    }

    private float[] toArray(boolean descending) {
        float[] array = new float[size];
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

    private int find(float key) {
        float[] keys = this.keys;
        int mask = keys.length - 2;
        if (Float.floatToRawIntBits(key) == 0) {
            return containsZero ? mask + 1 : -1;
        }
        int bits = Float.floatToIntBits(key);
        int i = Hashing.mix(bits) & mask;
        float k = keys[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Float.floatToRawIntBits(k) == bits) {
            return i;
        }
        if (Float.floatToRawIntBits(k) == 0) {
            return -1;
        }
        for (;;) {
            i = (i + 1) & mask;
            k = keys[i];
            if (Float.floatToRawIntBits(k) == bits) {
                return i;
            }
            if (Float.floatToRawIntBits(k) == 0) {
                return -1;
            }
        }
    }

    /**
     * Returns the slot holding {@code key}, or the complement of the slot to insert it into.
     */
    private int locate(float key) {
        float[] keys = this.keys;
        int mask = keys.length - 2;
        if (Float.floatToRawIntBits(key) == 0) {
            return containsZero ? mask + 1 : ~(mask + 1);
        }
        int bits = Float.floatToIntBits(key);
        int i = Hashing.mix(bits) & mask;
        for (;; i = (i + 1) & mask) {
            float k = keys[i];
            if (Float.floatToRawIntBits(k) == bits) {
                return i;
            }
            if (Float.floatToRawIntBits(k) == 0) {
                return ~i;
            }
        }
    }

    private void insert(int slot, float key) {
        if (keys == SharedArrays.FLOATS_2) {
            keys = new float[Linear.DEFAULT_CAPACITY + 1];
            ranks = new int[Linear.DEFAULT_CAPACITY + 1];
            order = new int[Linear.DEFAULT_CAPACITY];
            slot = ~locate(key);
        }
        if (Float.floatToRawIntBits(key) == 0) {
            containsZero = true;
        }

        // Lookups compare raw bits, so every NaN is stored as the canonical one.
        keys[slot] = Float.intBitsToFloat(Float.floatToIntBits(key));
        append(slot);
        if (++size > Linear.maxFill(keys.length - 1)) {
            rehash((keys.length - 1) << 1);
        }
    }

    private void eraseAt(int slot) {
        unlinkSlot(slot);
        size--;
        if (slot == keys.length - 1) {
            containsZero = false;
        } else {
            shift(slot);
        }
    }

    /**
     * Closes the gap at {@code pos} by moving later entries of the same cluster back.
     */
    private void shift(int pos) {
        float[] keys = this.keys;
        int mask = keys.length - 2;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            float k;
            for (;;) {
                if (Float.floatToRawIntBits((k = keys[pos])) == 0) {
                    keys[last] = 0;
                    return;
                }
                if (Linear.canShift(last, pos, Hashing.mix(k) & mask)) {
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
        float[] oldKeys = keys;
        int[] oldOrder = order;
        float[] keys = new float[capacity + 1];
        int[] ranks = new int[capacity + 1];
        int[] order = new int[Math.max(Linear.DEFAULT_CAPACITY, size << 1)];
        int mask = capacity - 1;
        int n = 0;
        for (int r = head; r < tail; r++) {
            int j = oldOrder[r];
            if (j < 0) {
                continue;
            }
            float k = oldKeys[j];
            int i = capacity;
            if (Float.floatToRawIntBits(k) != 0) {
                i = Hashing.mix(k) & mask;
                while (Float.floatToRawIntBits(keys[i]) != 0) {
                    i = (i + 1) & mask;
                }
            }
            keys[i] = k;
            ranks[i] = n;
            order[n++] = i;
        }
        head = 0;
        tail = n;
        this.keys = keys;
        this.ranks = ranks;
        this.order = order;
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

    private final class Iter implements FloatIterator {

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
        public float nextFloat() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            current = order[next];
            next = step(next, descending);
            return keys[current];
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
    private final class Reversed implements FloatOrderedSet {

        @Override
        public int size() {
            return FloatLinkedSet.this.size();
        }

        @Override
        public boolean contains(float value) {
            return FloatLinkedSet.this.contains(value);
        }

        @Override
        public boolean add(float value) {
            return FloatLinkedSet.this.add(value);
        }

        @Override
        public boolean removeValue(float value) {
            return FloatLinkedSet.this.removeValue(value);
        }

        @Override
        public void clear() {
            FloatLinkedSet.this.clear();
        }

        @Override
        public boolean removeIf(FloatPredicate filter) {
            return FloatLinkedSet.this.removeIf(filter);
        }

        @Override
        public FloatIterator iterator() {
            return new Iter(true);
        }

        @Override
        public void forEach(FloatConsumer action) {
            for (int r = tail - 1; r >= head; r--) {
                int i = order[r];
                if (i >= 0) {
                    action.accept(keys[i]);
                }
            }
        }

        @Override
        public boolean forEachWhile(FloatPredicate action) {
            return FloatLinkedSet.this.forEachWhile(action, true);
        }

        @Override
        public DoubleStream doubleStream() {
            return FloatLinkedSet.this.stream(true);
        }

        @Override
        public float[] toFloatArray() {
            return FloatLinkedSet.this.toArray(true);
        }

        @Override
        public Set<Float> asSet() {
            return new FloatSetView(this);
        }

        @Override
        public float firstFloat() {
            return FloatLinkedSet.this.lastFloat();
        }

        @Override
        public float lastFloat() {
            return FloatLinkedSet.this.firstFloat();
        }

        @Override
        public float removeFirstFloat() {
            return FloatLinkedSet.this.removeLastFloat();
        }

        @Override
        public float removeLastFloat() {
            return FloatLinkedSet.this.removeFirstFloat();
        }

        @Override
        public FloatOrderedSet reversed() {
            return FloatLinkedSet.this;
        }

        @Override
        public boolean equals(Object o) {
            return o == this || o instanceof FloatSet other && size() == other.size() && forEachWhile(other::contains);
        }

        @Override
        public int hashCode() {
            int[] h = { 0 };
            forEach(v -> h[0] += Float.hashCode(v));
            return h[0];
        }

        @Override
        public String toString() {
            return Contracts.toString(this);
        }

    }

}
