/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.list.booleans;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.collection.booleans.BooleanIterator;
import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanConsumer;
import com.cleanroommc.vectra.api.function.BooleanPredicate;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.list.booleans.BooleanList;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.booleans.BooleanListView;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.locks.StampedLock;
import java.util.stream.IntStream;

/**
 * Thread-safe {@link BooleanList} guarded by a {@link StampedLock}. Individual operations are atomic.
 * The backing array stores one bit per element.
 *
 * <p>Use this list when several threads read by index and writes are infrequent. {@code get}, {@code size},
 * {@code firstBoolean} and {@code lastBoolean} read optimistically and take no lock unless a write overlaps them.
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
public final class StampedBooleanList implements BooleanList, Trimmable, Concurrent {

    private static final int DEFAULT_CAPACITY = 10;
    private static final VarHandle VERSION;

    static {
        try {
            VERSION = MethodHandles.lookup().findVarHandle(StampedBooleanList.class, "version", long.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private final StampedLock lock = new StampedLock();

    // Odd while a write is in progress. Optimistic reads validate against it instead of the lock, which saves a
    // dependent load through the lock object
    private long version;
    private long[] elements;
    private int size;

    /**
     * Creates an empty list. The backing array is allocated on the first insertion.
     */
    public StampedBooleanList() {
        elements = SharedArrays.LONGS_0;
    }

    /**
     * Creates an empty list with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    public StampedBooleanList(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Negative capacity: " + capacity);
        }
        elements = capacity == 0 ? SharedArrays.LONGS_0 : new long[Bits.words(capacity)];
    }

    /**
     * Creates a list containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public StampedBooleanList(BooleanCollection values) {
        boolean[] copy = values.toBooleanArray();
        elements = new long[Bits.words(copy.length)];
        for (int i = 0; i < copy.length; i++) {
            Bits.set(elements, i, copy[i]);
        }
        size = copy.length;
    }

    private static boolean[] unpack(long[] elements, int n) {
        boolean[] values = new boolean[n];
        for (int i = 0; i < n; i++) {
            values[i] = Bits.get(elements, i);
        }
        return values;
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
    public boolean contains(boolean value) {
        return indexOf(value) >= 0;
    }

    @Override
    public boolean get(int index) {
        long v = (long) VERSION.getAcquire(this);
        long[] elements = this.elements;
        int n = size;

        // A torn read can pair a new size with an old array, so the bound covers both
        if (index >= 0 && index < n && n <= elements.length << 6) {
            boolean value = Bits.get(elements, index);
            if (unchanged(v)) {
                return value;
            }
        }
        long stamp = lock.readLock();
        try {
            return Bits.get(this.elements, Objects.checkIndex(index, size));
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public boolean set(int index, boolean value) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            boolean old = Bits.get(elements, index);
            Bits.set(elements, index, value);
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean add(boolean value) {
        long stamp = startWrite();
        try {
            if (size == elements.length << 6) {
                grow(size + 1);
            }
            Bits.set(elements, size++, value);
            return true;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public void add(int index, boolean value) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size + 1);
            if (size == elements.length << 6) {
                grow(size + 1);
            }
            BooleanArrayList.shiftRight(elements, index, size);
            Bits.set(elements, index, value);
            size++;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean addAll(boolean... values) {
        int n = values.length;
        long stamp = startWrite();
        try {
            if (size + n > elements.length << 6) {
                grow(size + n);
            }
            for (boolean value : values) {
                Bits.set(elements, size++, value);
            }
            return n != 0;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean updateAndGet(int index, BooleanUnaryOperator update) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            return Bits.set(elements, index, update.applyAsBoolean(Bits.get(elements, index)));
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean getAndUpdate(int index, BooleanUnaryOperator update) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            boolean old = Bits.get(elements, index);
            Bits.set(elements, index, update.applyAsBoolean(old));
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean accumulateAndGet(int index, boolean x, BooleanBinaryOperator accumulator) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            return Bits.set(elements, index, accumulator.applyAsBoolean(Bits.get(elements, index), x));
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean getAndAccumulate(int index, boolean x, BooleanBinaryOperator accumulator) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            boolean old = Bits.get(elements, index);
            Bits.set(elements, index, accumulator.applyAsBoolean(old, x));
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean removeAt(int index) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            boolean old = Bits.get(elements, index);
            BooleanArrayList.shiftLeft(elements, index, size);
            size--;
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean removeValue(boolean value) {
        long stamp = startWrite();
        try {
            long[] elements = this.elements;
            for (int i = 0, n = size; i < n; i++) {
                if (Bits.get(elements, i) == value) {
                    BooleanArrayList.shiftLeft(elements, i, size);
                    size--;
                    return true;
                }
            }
            return false;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean containsAll(BooleanCollection values) {
        return containsAll(values.toBooleanArray());
    }

    @Override
    public boolean containsAll(boolean... values) {
        long stamp = lock.readLock();
        try {
            for (boolean value : values) {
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
    public boolean removeAll(BooleanCollection values) {
        boolean matchTrue = values.contains(true);
        boolean matchFalse = values.contains(false);
        return removeIf(v -> (v ? matchTrue : matchFalse));
    }

    @Override
    public boolean retainAll(BooleanCollection values) {
        boolean matchTrue = values.contains(true);
        boolean matchFalse = values.contains(false);
        return removeIf(v -> !(v ? matchTrue : matchFalse));
    }

    @Override
    public boolean removeIf(BooleanPredicate filter) {
        long stamp = startWrite();
        try {
            long[] elements = this.elements;
            int n = size;
            int kept = 0;
            int i = 0;
            try {
                for (; i < n; i++) {
                    boolean e = Bits.get(elements, i);
                    if (!filter.test(e)) {
                        Bits.set(elements, kept++, e);
                    }
                }
            } finally {
                if (i < n) {
                    Bits.copy(elements, i, elements, kept, n - i);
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
            if (Bits.words(size) < elements.length) {
                elements = size == 0 ? SharedArrays.LONGS_0 : Arrays.copyOf(elements, Bits.words(size));
            }
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public int indexOf(boolean value) {
        long stamp = lock.readLock();
        try {
            return find(value);
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public int lastIndexOf(boolean value) {
        long stamp = lock.readLock();
        try {
            long[] elements = this.elements;
            for (int i = size - 1; i >= 0; i--) {
                if (Bits.get(elements, i) == value) {
                    return i;
                }
            }
            return -1;
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public boolean firstBoolean() {
        long v = (long) VERSION.getAcquire(this);
        long[] elements = this.elements;
        int n = size;
        if (n > 0 && n <= elements.length << 6) {
            boolean value = Bits.get(elements, 0);
            if (unchanged(v)) {
                return value;
            }
        }
        long stamp = lock.readLock();
        try {
            if (size == 0) {
                throw new NoSuchElementException();
            }
            return Bits.get(this.elements, 0);
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public boolean lastBoolean() {
        long v = (long) VERSION.getAcquire(this);
        long[] elements = this.elements;
        int n = size;
        if (n > 0 && n <= elements.length << 6) {
            boolean value = Bits.get(elements, n - 1);
            if (unchanged(v)) {
                return value;
            }
        }
        long stamp = lock.readLock();
        try {
            if (size == 0) {
                throw new NoSuchElementException();
            }
            return Bits.get(this.elements, size - 1);
        } finally {
            lock.unlockRead(stamp);
        }
    }

    /**
     * Returns an iterator over a snapshot of this list. It does not support {@code remove}.
     */
    @Override
    public BooleanIterator iterator() {
        boolean[] snapshot = toBooleanArray();
        return new BooleanIterator() {

            private int next;

            @Override
            public boolean hasNext() {
                return next < snapshot.length;
            }

            @Override
            public boolean nextBoolean() {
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
    public void forEach(BooleanConsumer action) {
        for (boolean e : toBooleanArray()) {
            action.accept(e);
        }
    }

    @Override
    public boolean forEachWhile(BooleanPredicate action) {
        for (boolean e : toBooleanArray()) {
            if (!action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean[] toBooleanArray() {
        long v = (long) VERSION.getAcquire(this);
        long[] elements = this.elements;
        int n = size;
        if (n <= elements.length << 6) {
            boolean[] copy = unpack(elements, n);
            if (unchanged(v)) {
                return copy;
            }
        }
        long stamp = lock.readLock();
        try {
            return unpack(this.elements, size);
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public IntStream intStream() {
        return ArraySpliterators.stream(toBooleanArray());
    }

    @Override
    public List<Boolean> asList() {
        return new BooleanListView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof BooleanList other && Arrays.equals(toBooleanArray(), other.toBooleanArray());
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(toBooleanArray());
    }

    @Override
    public String toString() {
        return Arrays.toString(toBooleanArray());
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

    private int find(boolean value) {
        long[] elements = this.elements;
        for (int i = 0, n = size; i < n; i++) {
            if (Bits.get(elements, i) == value) {
                return i;
            }
        }
        return -1;
    }

    private void grow(int min) {
        int length = elements.length << 6;
        elements = Arrays.copyOf(elements, Bits.words(Math.max(min,
                        length == 0 ? DEFAULT_CAPACITY : length + (length >> 1) + 1)));
    }

}
