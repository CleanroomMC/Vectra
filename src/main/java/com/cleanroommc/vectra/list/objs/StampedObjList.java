/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.list.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.list.objs.ObjList;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.objs.ObjListView;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.locks.StampedLock;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

/**
 * Thread-safe {@link ObjList} guarded by a {@link StampedLock}. Individual operations are atomic.
 * Elements are compared with {@code equals}.
 *
 * <p>Use this list when several threads read by index and writes are infrequent. {@code get}, {@code size},
 * {@code first} and {@code last} read optimistically and take no lock unless a write overlaps them.
 * Scans take the read lock and writes take the write lock.
 *
 * <p>Iterators, {@code forEach}, {@code forEachWhile} and streams walk a snapshot taken when they start, so the action
 * runs without the lock and may modify the list. Iterators do not support {@code remove}. The functions given to
 * {@code removeIf} and the update methods run under the write lock, and must not access the list.
 *
 * <p>The bulk operations are atomic for this list. A list argument is read before this list is locked, so the call is
 * not atomic for an argument that changes meanwhile. The {@link #reversed()} and {@link #asList()} views make several
 * separate calls for operations that span elements, such as traversal.
 *
 * @param <E> the element type
 */
@SuppressWarnings("unchecked")
public final class StampedObjList<E> implements ObjList<E>, Trimmable, Concurrent {

    private static final int DEFAULT_CAPACITY = 10;
    private static final VarHandle VERSION;

    static {
        try {
            VERSION = MethodHandles.lookup().findVarHandle(StampedObjList.class, "version", long.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private final StampedLock lock = new StampedLock();

    // Odd while a write is in progress. Optimistic reads validate against it instead of the lock, which saves a
    // dependent load through the lock object
    private long version;
    private Object[] elements;
    private int size;
    private volatile Object[] traversal;

    /**
     * Creates an empty list. The backing array is allocated on the first insertion.
     */
    public StampedObjList() {
        elements = SharedArrays.OBJS_0;
    }

    /**
     * Creates an empty list with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    public StampedObjList(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Negative capacity: " + capacity);
        }
        elements = capacity == 0 ? SharedArrays.OBJS_0 : new Object[capacity];
    }

    /**
     * Creates a list containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public StampedObjList(ObjCollection<? extends E> values) {
        elements = values.toArray();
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
    public boolean contains(E value) {
        return indexOf(value) >= 0;
    }

    @Override
    public E get(int index) {
        long v = (long) VERSION.getAcquire(this);
        Object[] elements = this.elements;

        // Slots at and past size are always null, so a non-null slot is in bounds
        if (index >= 0 && index < elements.length) {
            Object value = elements[index];
            if (value != null && unchanged(v)) {
                return (E) value;
            }
        }
        long stamp = lock.readLock();
        try {
            return (E) this.elements[Objects.checkIndex(index, size)];
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public E set(int index, E value) {
        Objects.requireNonNull(value);
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            E old = (E) elements[index];
            elements[index] = value;
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean add(E value) {
        Objects.requireNonNull(value);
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
    public void add(int index, E value) {
        Objects.requireNonNull(value);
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
    public void addFirst(E value) {
        add(0, value);
    }

    @Override
    public boolean addAll(ObjCollection<? extends E> values) {
        Object[] added = values.toArray();
        int n = added.length;
        long stamp = startWrite();
        try {
            if (size + n > elements.length) {
                grow(size + n);
            }
            System.arraycopy(added, 0, elements, size, n);
            size += n;
            return n != 0;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public E updateAndGet(int index, UnaryOperator<E> update) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            E value = Objects.requireNonNull(update.apply((E) elements[index]));
            elements[index] = value;
            return value;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public E getAndUpdate(int index, UnaryOperator<E> update) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            E old = (E) elements[index];
            elements[index] = Objects.requireNonNull(update.apply(old));
            return old;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public E removeAt(int index) {
        long stamp = startWrite();
        try {
            Objects.checkIndex(index, size);
            return unlink(index);
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public E removeFirst() {
        long stamp = startWrite();
        try {
            if (size == 0) {
                throw new NoSuchElementException();
            }
            return unlink(0);
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public E removeLast() {
        long stamp = startWrite();
        try {
            if (size == 0) {
                throw new NoSuchElementException();
            }
            return unlink(size - 1);
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean remove(E value) {
        Objects.requireNonNull(value);
        long stamp = startWrite();
        try {
            Object[] elements = this.elements;
            for (int i = 0, n = size; i < n; i++) {
                if (value.equals(elements[i])) {
                    unlink(i);
                    return true;
                }
            }
            return false;
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public boolean containsAll(ObjCollection<? extends E> values) {
        Object[] wanted = values.toArray();
        long stamp = lock.readLock();
        try {
            for (Object e : wanted) {
                if (find(e) < 0) {
                    return false;
                }
            }
            return true;
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public boolean removeAll(ObjCollection<E> values) {
        ObjCollection<E> removed = Contracts.withoutLock(values);
        return removeIf(removed::contains);
    }

    @Override
    public boolean retainAll(ObjCollection<E> values) {
        ObjCollection<E> kept = Contracts.withoutLock(values);
        return removeIf(e -> !kept.contains(e));
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        long stamp = startWrite();
        try {
            Object[] elements = this.elements;
            int n = size;
            int kept = 0;
            int i = 0;
            try {
                for (; i < n; i++) {
                    Object e = elements[i];
                    if (!filter.test((E) e)) {
                        elements[kept++] = e;
                    }
                }
            } finally {
                if (i < n) {
                    System.arraycopy(elements, i, elements, kept, n - i);
                    kept += n - i;
                }
                Arrays.fill(elements, kept, n, null);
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
        Arrays.fill(elements, 0, size, null);
        size = 0;
        finishWrite(stamp);
    }

    @Override
    public void trimToSize() {
        long stamp = startWrite();
        try {
            if (size < elements.length) {
                elements = size == 0 ? SharedArrays.OBJS_0 : Arrays.copyOf(elements, size);
            }
        } finally {
            finishWrite(stamp);
        }
    }

    @Override
    public int indexOf(E value) {
        Objects.requireNonNull(value);
        long stamp = lock.readLock();
        try {
            return find(value);
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public int lastIndexOf(E value) {
        Objects.requireNonNull(value);
        long stamp = lock.readLock();
        try {
            Object[] elements = this.elements;
            for (int i = size - 1; i >= 0; i--) {
                if (value.equals(elements[i])) {
                    return i;
                }
            }
            return -1;
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public E first() {
        long v = (long) VERSION.getAcquire(this);
        Object[] elements = this.elements;
        int n = size;
        if (n > 0 && n <= elements.length) {
            Object value = elements[0];
            if (unchanged(v)) {
                return (E) value;
            }
        }
        long stamp = lock.readLock();
        try {
            if (size == 0) {
                throw new NoSuchElementException();
            }
            return (E) this.elements[0];
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public E last() {
        long v = (long) VERSION.getAcquire(this);
        Object[] elements = this.elements;
        int n = size;
        if (n > 0 && n <= elements.length) {
            Object value = elements[n - 1];
            if (unchanged(v)) {
                return (E) value;
            }
        }
        long stamp = lock.readLock();
        try {
            if (size == 0) {
                throw new NoSuchElementException();
            }
            return (E) this.elements[size - 1];
        } finally {
            lock.unlockRead(stamp);
        }
    }

    /**
     * Returns an iterator over a snapshot of this list. It does not support {@code remove}.
     */
    @Override
    public Iterator<E> iterator() {
        return (Iterator<E>) Arrays.asList(snapshot()).iterator();
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        for (Object e : snapshot()) {
            action.accept((E) e);
        }
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        for (Object e : snapshot()) {
            if (!action.test((E) e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Object[] toArray() {
        long v = (long) VERSION.getAcquire(this);
        Object[] elements = this.elements;
        int n = size;
        if (n <= elements.length) {
            Object[] copy = Arrays.copyOf(elements, n);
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
    public Stream<E> stream() {
        return (Stream<E>) Arrays.stream(snapshot());
    }

    @Override
    public List<E> asList() {
        return new ObjListView<>(this);
    }

    @Override
    public boolean equals(Object o) {
        return Contracts.equals(this, o);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(toArray());
    }

    @Override
    public String toString() {
        return Arrays.toString(toArray());
    }

    private long startWrite() {
        long stamp = lock.writeLock();
        VERSION.setOpaque(this, version + 1);
        VarHandle.storeStoreFence();
        return stamp;
    }

    private void finishWrite(long stamp) {
        if (traversal != null) {
            traversal = null;
        }
        VERSION.setRelease(this, version + 1);
        lock.unlockWrite(stamp);
    }

    private boolean unchanged(long v) {
        VarHandle.loadLoadFence();
        return (v & 1) == 0 && v == (long) VERSION.getOpaque(this);
    }

    private Object[] snapshot() {
        Object[] copy = traversal;
        if (copy != null) {
            return copy;
        }
        long stamp = lock.readLock();
        try {
            copy = traversal;
            if (copy == null) {
                copy = Arrays.copyOf(elements, size);
                traversal = copy;
            }
            return copy;
        } finally {
            lock.unlockRead(stamp);
        }
    }

    private int find(Object value) {
        Object[] elements = this.elements;
        for (int i = 0, n = size; i < n; i++) {
            if (value.equals(elements[i])) {
                return i;
            }
        }
        return -1;
    }

    private E unlink(int index) {
        E old = (E) elements[index];
        System.arraycopy(elements, index + 1, elements, index, --size - index);
        elements[size] = null;
        return old;
    }

    private void grow(int min) {
        int length = elements.length;
        elements = Arrays.copyOf(elements, Math.max(min, length == 0 ? DEFAULT_CAPACITY : length + (length >> 1) + 1));
    }

}
