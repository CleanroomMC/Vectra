/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.list.bytes;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.collection.bytes.ByteIterator;
import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteConsumer;
import com.cleanroommc.vectra.api.function.BytePredicate;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.list.bytes.ByteList;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.set.bytes.ByteHashSet;
import com.cleanroommc.vectra.view.bytes.ByteListView;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.locks.StampedLock;
import java.util.stream.IntStream;

/**
 * Thread-safe {@link ByteList} guarded by a {@link StampedLock}. Individual operations are atomic.
 *
 * <p>Use this list when several threads read by index and writes are infrequent. {@code get}, {@code size},
 * {@code firstByte} and {@code lastByte} read optimistically and take no lock unless a write overlaps them.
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
public final class StampedByteList implements ByteList, Trimmable, Concurrent {

    private static final int DEFAULT_CAPACITY = 10;
    private static final VarHandle VERSION;

    static {
        try {
            VERSION = MethodHandles.lookup().findVarHandle(StampedByteList.class, "version", long.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private final StampedLock lock = new StampedLock();

    // Odd while a write is in progress. Optimistic reads validate against it instead of the lock, which saves a
    // dependent load through the lock object
    private long version;
    private byte[] elements;
    private int size;

    /**
     * Creates an empty list. The backing array is allocated on the first insertion.
     */
    public StampedByteList() {
        elements = SharedArrays.BYTES_0;
    }

    /**
     * Creates an empty list with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    public StampedByteList(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Negative capacity: " + capacity);
        }
        elements = capacity == 0 ? SharedArrays.BYTES_0 : new byte[capacity];
    }

    /**
     * Creates a list containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public StampedByteList(ByteCollection values) {
        elements = values.toByteArray();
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
    public boolean contains(byte value) {
        return indexOf(value) >= 0;
    }

    @Override
    public byte get(int index) {
        long v = (long) VERSION.getAcquire(this);
        byte[] elements = this.elements;
        int n = size;

        // A torn read can pair a new size with an old array, so the bound covers both
        if (index >= 0 && index < n && n <= elements.length) {
            byte value = elements[index];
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
    public byte set(int index, byte value) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            byte old = elements[index];
            elements[index] = value;
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean add(byte value) {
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
    public void add(int index, byte value) {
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
    public boolean addAll(byte... values) {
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
    public byte addAndGet(int index, byte delta) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            return elements[index] += delta;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public byte getAndAdd(int index, byte delta) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            byte old = elements[index];
            elements[index] = (byte) (old + delta);
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public byte updateAndGet(int index, ByteUnaryOperator update) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            return elements[index] = update.applyAsByte(elements[index]);
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public byte getAndUpdate(int index, ByteUnaryOperator update) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            byte old = elements[index];
            elements[index] = update.applyAsByte(old);
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public byte accumulateAndGet(int index, byte x, ByteBinaryOperator accumulator) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            return elements[index] = accumulator.applyAsByte(elements[index], x);
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public byte getAndAccumulate(int index, byte x, ByteBinaryOperator accumulator) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            byte old = elements[index];
            elements[index] = accumulator.applyAsByte(old, x);
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public byte removeAt(int index) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            byte old = elements[index];
            System.arraycopy(elements, index + 1, elements, index, --size - index);
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean removeValue(byte value) {
        long stamp = startWrite();
        try {
            byte[] elements = this.elements;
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
    public boolean containsAll(ByteCollection values) {
        return containsAll(values.toByteArray());
    }

    @Override
    public boolean containsAll(byte... values) {
        long stamp = lock.readLock();
        try {
            for (byte value : values) {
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
    public boolean removeAll(ByteCollection values) {
        ByteHashSet removed = new ByteHashSet(values);
        return removeIf(removed::contains);
    }

    @Override
    public boolean retainAll(ByteCollection values) {
        ByteHashSet kept = new ByteHashSet(values);
        return removeIf(v -> !kept.contains(v));
    }

    @Override
    public boolean removeIf(BytePredicate filter) {
        long stamp = startWrite();
        try {
            byte[] elements = this.elements;
            int n = size;
            int kept = 0;
            int i = 0;
            try {
                for (; i < n; i++) {
                    byte e = elements[i];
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
                elements = size == 0 ? SharedArrays.BYTES_0 : Arrays.copyOf(elements, size);
            }
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public int indexOf(byte value) {
        long stamp = lock.readLock();
        try {
            return find(value);
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public int lastIndexOf(byte value) {
        long stamp = lock.readLock();
        try {
            byte[] elements = this.elements;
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
    public byte firstByte() {
        long v = (long) VERSION.getAcquire(this);
        byte[] elements = this.elements;
        int n = size;
        if (n > 0 && n <= elements.length) {
            byte value = elements[0];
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
    public byte lastByte() {
        long v = (long) VERSION.getAcquire(this);
        byte[] elements = this.elements;
        int n = size;
        if (n > 0 && n <= elements.length) {
            byte value = elements[n - 1];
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
    public ByteIterator iterator() {
        byte[] snapshot = toByteArray();
        return new ByteIterator() {

            private int next;

            @Override
            public boolean hasNext() {
                return next < snapshot.length;
            }

            @Override
            public byte nextByte() {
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
    public void forEach(ByteConsumer action) {
        for (byte e : toByteArray()) {
            action.accept(e);
        }
    }

    @Override
    public boolean forEachWhile(BytePredicate action) {
        for (byte e : toByteArray()) {
            if (!action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public byte[] toByteArray() {
        long v = (long) VERSION.getAcquire(this);
        byte[] elements = this.elements;
        int n = size;
        if (n <= elements.length) {
            byte[] copy = Arrays.copyOf(elements, n);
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
        return ArraySpliterators.stream(toByteArray());
    }

    @Override
    public List<Byte> asList() {
        return new ByteListView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof ByteList other && Arrays.equals(toByteArray(), other.toByteArray());
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(toByteArray());
    }

    @Override
    public String toString() {
        return Arrays.toString(toByteArray());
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

    private int find(byte value) {
        byte[] elements = this.elements;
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
