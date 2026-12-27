/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.list.shorts;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.collection.shorts.ShortIterator;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortConsumer;
import com.cleanroommc.vectra.api.function.ShortPredicate;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.list.shorts.ShortList;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.set.shorts.ShortHashSet;
import com.cleanroommc.vectra.view.shorts.ShortListView;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.locks.StampedLock;
import java.util.stream.IntStream;

/**
 * Thread-safe {@link ShortList} guarded by a {@link StampedLock}. Individual operations are atomic.
 *
 * <p>Use this list when several threads read by index and writes are infrequent. {@code get}, {@code size},
 * {@code firstShort} and {@code lastShort} read optimistically and take no lock unless a write overlaps them.
 * Scans take the read lock and writes take the write lock.
 *
 * <p>Iterators, {@code forEach}, {@code forEachWhile} and streams walk a snapshot taken when they start, so the action
 * runs without the lock and may modify the list. Iterators do not support {@code remove}. The functions given to
 * {@code removeIf} and the update methods run under the write lock, and must not access the list.
 *
 * <p>The bulk operations are atomic for this list. A collection argument is read before this list is locked, so the
 * call is not atomic for an argument that changes meanwhile. The {@link #reversed()} and {@link #asList()} views make
 * several separate calls for operations that span elements, such as traversal.
 */
public final class StampedShortList implements ShortList, Trimmable, Concurrent {

    private static final int DEFAULT_CAPACITY = 10;
    private static final VarHandle VERSION;

    static {
        try {
            VERSION = MethodHandles.lookup().findVarHandle(StampedShortList.class, "version", long.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private final StampedLock lock = new StampedLock();

    // Odd while a write is in progress. Optimistic reads validate against it instead of the lock, which saves a
    // dependent load through the lock object
    private long version;
    private short[] elements;
    private int size;

    /**
     * Creates an empty list. The backing array is allocated on the first insertion.
     */
    public StampedShortList() {
        elements = SharedArrays.SHORTS_0;
    }

    /**
     * Creates an empty list with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    public StampedShortList(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Negative capacity: " + capacity);
        }
        elements = capacity == 0 ? SharedArrays.SHORTS_0 : new short[capacity];
    }

    /**
     * Creates a list containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public StampedShortList(ShortCollection values) {
        elements = values.toShortArray();
        size = elements.length;
    }

    @Override
    public int size() {
        long v = (long) VERSION.getAcquire(this);
        int n = size;
        if (unchanged(v)) {
            return n;
        }
        long stamp = lock.readLock();
        try {
            return size;
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public boolean contains(short value) {
        return indexOf(value) >= 0;
    }

    @Override
    public short get(int index) {
        long v = (long) VERSION.getAcquire(this);
        short[] elements = this.elements;
        int n = size;

        // A torn read can pair a new size with an old array, so the bound covers both
        if (index >= 0 && index < n && n <= elements.length) {
            short value = elements[index];
            if (unchanged(v)) {
                return value;
            }
        }
        long stamp = lock.readLock();
        try {
            return this.elements[Objects.checkIndex(index, size)];
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public short set(int index, short value) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            short old = elements[index];
            elements[index] = value;
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean add(short value) {
        long stamp = startWrite();
        try {
            if (size == elements.length) {
                grow(size + 1);
            }
            elements[size++] = value;
            return true;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public void add(int index, short value) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size + 1);
            if (size == elements.length) {
                grow(size + 1);
            }
            System.arraycopy(elements, index, elements, index + 1, size - index);
            elements[index] = value;
            size++;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean addAll(short... values) {
        int n = values.length;
        long stamp = startWrite();
        try {
            if (size + n > elements.length) {
                grow(size + n);
            }
            System.arraycopy(values, 0, elements, size, n);
            size += n;
            return n != 0;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public short addAndGet(int index, short delta) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            return elements[index] += delta;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public short getAndAdd(int index, short delta) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            short old = elements[index];
            elements[index] = (short) (old + delta);
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public short updateAndGet(int index, ShortUnaryOperator update) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            return elements[index] = update.applyAsShort(elements[index]);
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public short getAndUpdate(int index, ShortUnaryOperator update) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            short old = elements[index];
            elements[index] = update.applyAsShort(old);
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public short accumulateAndGet(int index, short x, ShortBinaryOperator accumulator) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            return elements[index] = accumulator.applyAsShort(elements[index], x);
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public short getAndAccumulate(int index, short x, ShortBinaryOperator accumulator) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            short old = elements[index];
            elements[index] = accumulator.applyAsShort(old, x);
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public short removeAt(int index) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            short old = elements[index];
            System.arraycopy(elements, index + 1, elements, index, --size - index);
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean removeValue(short value) {
        long stamp = startWrite();
        try {
            short[] elements = this.elements;
            for (int i = 0, n = size; i < n; i++) {
                if (elements[i] == value) {
                    System.arraycopy(elements, i + 1, elements, i, --size - i);
                    return true;
                }
            }
            return false;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean containsAll(ShortCollection values) {
        return containsAll(values.toShortArray());
    }

    @Override
    public boolean containsAll(short... values) {
        long stamp = lock.readLock();
        try {
            for (short value : values) {
                if (find(value) < 0) {
                    return false;
                }
            }
            return true;
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public boolean removeAll(ShortCollection values) {
        ShortHashSet removed = new ShortHashSet(values);
        return removeIf(removed::contains);
    }

    @Override
    public boolean retainAll(ShortCollection values) {
        ShortHashSet kept = new ShortHashSet(values);
        return removeIf(v -> !kept.contains(v));
    }

    @Override
    public boolean removeIf(ShortPredicate filter) {
        long stamp = startWrite();
        try {
            short[] elements = this.elements;
            int n = size;
            int kept = 0;
            int i = 0;
            try {
                for (; i < n; i++) {
                    short e = elements[i];
                    if (!filter.test(e)) {
                        elements[kept++] = e;
                    }
                }
            } finally {
                if (i < n) {
                    System.arraycopy(elements, i, elements, kept, n - i);
                    kept += n - i;
                }
                size = kept;
            }
            return kept != n;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public void clear() {
        long stamp = startWrite();
        size = 0;
        finishWrite(stamp);
    }

    @Override
    public void trimToSize() {
        long stamp = startWrite();
        try {
            if (size < elements.length) {
                elements = size == 0 ? SharedArrays.SHORTS_0 : Arrays.copyOf(elements, size);
            }
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public int indexOf(short value) {
        long stamp = lock.readLock();
        try {
            return find(value);
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public int lastIndexOf(short value) {
        long stamp = lock.readLock();
        try {
            short[] elements = this.elements;
            for (int i = size - 1; i >= 0; i--) {
                if (elements[i] == value) {
                    return i;
                }
            }
            return -1;
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public short firstShort() {
        long v = (long) VERSION.getAcquire(this);
        short[] elements = this.elements;
        int n = size;
        if (n > 0 && n <= elements.length) {
            short value = elements[0];
            if (unchanged(v)) {
                return value;
            }
        }
        long stamp = lock.readLock();
        try {
            if (size == 0) {
                throw new NoSuchElementException();
            }
            return this.elements[0];
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public short lastShort() {
        long v = (long) VERSION.getAcquire(this);
        short[] elements = this.elements;
        int n = size;
        if (n > 0 && n <= elements.length) {
            short value = elements[n - 1];
            if (unchanged(v)) {
                return value;
            }
        }
        long stamp = lock.readLock();
        try {
            if (size == 0) {
                throw new NoSuchElementException();
            }
            return this.elements[size - 1];
        } finally {
            lock.unlockRead(stamp);
        }
    }

    /**
     * Returns an iterator over a snapshot of this list. It does not support {@code remove}.
     */
    @Override
    public ShortIterator iterator() {
        short[] snapshot = toShortArray();
        return new ShortIterator() {

            private int next;

            @Override
            public boolean hasNext() {
                return next < snapshot.length;
            }

            @Override
            public short nextShort() {
                if (next >= snapshot.length) {
                    throw new NoSuchElementException();
                }
                return snapshot[next++];
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(ShortConsumer action) {
        for (short e : toShortArray()) {
            action.accept(e);
        }
    }

    @Override
    public boolean forEachWhile(ShortPredicate action) {
        for (short e : toShortArray()) {
            if (!action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public short[] toShortArray() {
        long v = (long) VERSION.getAcquire(this);
        short[] elements = this.elements;
        int n = size;
        if (n <= elements.length) {
            short[] copy = Arrays.copyOf(elements, n);
            if (unchanged(v)) {
                return copy;
            }
        }
        long stamp = lock.readLock();
        try {
            return Arrays.copyOf(this.elements, size);
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public IntStream intStream() {
        return ArraySpliterators.stream(toShortArray());
    }

    @Override
    public List<Short> asList() {
        return new ShortListView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof ShortList other && Arrays.equals(toShortArray(), other.toShortArray());
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(toShortArray());
    }

    @Override
    public String toString() {
        return Arrays.toString(toShortArray());
    }

    private long startWrite() {
        long stamp = lock.writeLock();
        VERSION.setOpaque(this, version + 1);
        VarHandle.storeStoreFence();
        return stamp;
    }

    private void finishWrite(long stamp) {
        VERSION.setRelease(this, version + 1);
        lock.unlockWrite(stamp);
    }

    private boolean unchanged(long v) {
        VarHandle.loadLoadFence();
        return (v & 1) == 0 && v == (long) VERSION.getOpaque(this);
    }

    private int find(short value) {
        short[] elements = this.elements;
        for (int i = 0, n = size; i < n; i++) {
            if (elements[i] == value) {
                return i;
            }
        }
        return -1;
    }

    private void grow(int min) {
        int length = elements.length;
        elements = Arrays.copyOf(elements, Math.max(min, length == 0 ? DEFAULT_CAPACITY : length + (length >> 1) + 1));
    }

}
