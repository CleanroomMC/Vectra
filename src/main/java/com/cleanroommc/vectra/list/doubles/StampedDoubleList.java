/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.list.doubles;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.collection.doubles.DoubleIterator;
import com.cleanroommc.vectra.api.list.doubles.DoubleList;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.set.doubles.DoubleHashSet;
import com.cleanroommc.vectra.view.doubles.DoubleListView;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.locks.StampedLock;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleConsumer;
import java.util.function.DoublePredicate;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;

/**
 * Thread-safe {@link DoubleList} guarded by a {@link StampedLock}. Individual operations are atomic.
 *
 * <p>Use this list when several threads read by index and writes are infrequent. {@code get}, {@code size},
 * {@code firstDouble} and {@code lastDouble} read optimistically and take no lock unless a write overlaps them.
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
public final class StampedDoubleList implements DoubleList, Trimmable, Concurrent {

    private static final int DEFAULT_CAPACITY = 10;
    private static final VarHandle VERSION;

    static {
        try {
            VERSION = MethodHandles.lookup().findVarHandle(StampedDoubleList.class, "version", long.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private final StampedLock lock = new StampedLock();

    // Odd while a write is in progress. Optimistic reads validate against it instead of the lock, which saves a
    // dependent load through the lock object
    private long version;
    private double[] elements;
    private int size;

    /**
     * Creates an empty list. The backing array is allocated on the first insertion.
     */
    public StampedDoubleList() {
        elements = SharedArrays.DOUBLES_0;
    }

    /**
     * Creates an empty list with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    public StampedDoubleList(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Negative capacity: " + capacity);
        }
        elements = capacity == 0 ? SharedArrays.DOUBLES_0 : new double[capacity];
    }

    /**
     * Creates a list containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public StampedDoubleList(DoubleCollection values) {
        elements = values.toDoubleArray();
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
    public boolean contains(double value) {
        return indexOf(value) >= 0;
    }

    @Override
    public double get(int index) {
        long v = (long) VERSION.getAcquire(this);
        double[] elements = this.elements;
        int n = size;

        // A torn read can pair a new size with an old array, so the bound covers both
        if (index >= 0 && index < n && n <= elements.length) {
            double value = elements[index];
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
    public double set(int index, double value) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            double old = elements[index];
            elements[index] = value;
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean add(double value) {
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
    public void add(int index, double value) {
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
    public boolean addAll(double... values) {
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
    public double addAndGet(int index, double delta) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            return elements[index] += delta;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public double getAndAdd(int index, double delta) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            double old = elements[index];
            elements[index] = old + delta;
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public double updateAndGet(int index, DoubleUnaryOperator update) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            return elements[index] = update.applyAsDouble(elements[index]);
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public double getAndUpdate(int index, DoubleUnaryOperator update) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            double old = elements[index];
            elements[index] = update.applyAsDouble(old);
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public double accumulateAndGet(int index, double x, DoubleBinaryOperator accumulator) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            return elements[index] = accumulator.applyAsDouble(elements[index], x);
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public double getAndAccumulate(int index, double x, DoubleBinaryOperator accumulator) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            double old = elements[index];
            elements[index] = accumulator.applyAsDouble(old, x);
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public double removeAt(int index) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            double old = elements[index];
            System.arraycopy(elements, index + 1, elements, index, --size - index);
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean removeValue(double value) {
        long stamp = startWrite();
        try {
            double[] elements = this.elements;
            for (int i = 0, n = size; i < n; i++) {
                if (Double.doubleToLongBits(elements[i]) == Double.doubleToLongBits(value)) {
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
    public boolean containsAll(DoubleCollection values) {
        return containsAll(values.toDoubleArray());
    }

    @Override
    public boolean containsAll(double... values) {
        long stamp = lock.readLock();
        try {
            for (double value : values) {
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
    public boolean removeAll(DoubleCollection values) {
        DoubleHashSet removed = new DoubleHashSet(values);
        return removeIf(removed::contains);
    }

    @Override
    public boolean retainAll(DoubleCollection values) {
        DoubleHashSet kept = new DoubleHashSet(values);
        return removeIf(v -> !kept.contains(v));
    }

    @Override
    public boolean removeIf(DoublePredicate filter) {
        long stamp = startWrite();
        try {
            double[] elements = this.elements;
            int n = size;
            int kept = 0;
            int i = 0;
            try {
                for (; i < n; i++) {
                    double e = elements[i];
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
                elements = size == 0 ? SharedArrays.DOUBLES_0 : Arrays.copyOf(elements, size);
            }
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public int indexOf(double value) {
        long stamp = lock.readLock();
        try {
            return find(value);
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public int lastIndexOf(double value) {
        long stamp = lock.readLock();
        try {
            double[] elements = this.elements;
            for (int i = size - 1; i >= 0; i--) {
                if (Double.doubleToLongBits(elements[i]) == Double.doubleToLongBits(value)) {
                    return i;
                }
            }
            return -1;
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public double firstDouble() {
        long v = (long) VERSION.getAcquire(this);
        double[] elements = this.elements;
        int n = size;
        if (n > 0 && n <= elements.length) {
            double value = elements[0];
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
    public double lastDouble() {
        long v = (long) VERSION.getAcquire(this);
        double[] elements = this.elements;
        int n = size;
        if (n > 0 && n <= elements.length) {
            double value = elements[n - 1];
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
    public DoubleIterator iterator() {
        double[] snapshot = toDoubleArray();
        return new DoubleIterator() {

            private int next;

            @Override
            public boolean hasNext() {
                return next < snapshot.length;
            }

            @Override
            public double nextDouble() {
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
    public void forEach(DoubleConsumer action) {
        for (double e : toDoubleArray()) {
            action.accept(e);
        }
    }

    @Override
    public boolean forEachWhile(DoublePredicate action) {
        for (double e : toDoubleArray()) {
            if (!action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public double[] toDoubleArray() {
        long v = (long) VERSION.getAcquire(this);
        double[] elements = this.elements;
        int n = size;
        if (n <= elements.length) {
            double[] copy = Arrays.copyOf(elements, n);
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
    public DoubleStream doubleStream() {
        return Arrays.stream(toDoubleArray());
    }

    @Override
    public List<Double> asList() {
        return new DoubleListView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof DoubleList other && Arrays.equals(toDoubleArray(), other.toDoubleArray());
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(toDoubleArray());
    }

    @Override
    public String toString() {
        return Arrays.toString(toDoubleArray());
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

    private int find(double value) {
        double[] elements = this.elements;
        for (int i = 0, n = size; i < n; i++) {
            if (Double.doubleToLongBits(elements[i]) == Double.doubleToLongBits(value)) {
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
