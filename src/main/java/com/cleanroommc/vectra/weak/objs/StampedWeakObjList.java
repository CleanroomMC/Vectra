/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.weak.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.queue.objs.ObjSequence;
import com.cleanroommc.vectra.api.trait.Concurrent;
import com.cleanroommc.vectra.api.trait.Expungeable;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;

import java.util.Arrays;
import java.util.Iterator;
import java.util.concurrent.locks.StampedLock;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Thread-safe {@link WeakObjArrayList} behind a {@link StampedLock}. Every operation is atomic. Elements are compared
 * with {@code equals}.
 *
 * <p>Built for listener lists that many threads fire and few threads change. Lookups take the read lock. Writes and
 * {@code size} take the write lock, because they drop cleared elements.
 *
 * <p>Iterators, {@code forEach}, {@code forEachWhile} and streams walk a snapshot taken when they start, so the action
 * runs without the lock and may modify the list. The snapshot holds its elements strongly until the walk ends.
 * Iterators do not support {@code remove}. The filter given to {@code removeIf} runs under the write lock, and must not
 * access the list.
 *
 * <p>The bulk operations are atomic for this list. A list argument is read before this list is locked, so the call is
 * not atomic for an argument that changes meanwhile.
 *
 * @param <E> the element type
 */
@SuppressWarnings("unchecked")
public final class StampedWeakObjList<E> implements ObjSequence<E>, Trimmable, Expungeable, Concurrent {

    private final StampedLock lock = new StampedLock();
    private final WeakObjArrayList<E> list;

    /**
     * Creates an empty list. The array is allocated on the first insertion.
     */
    public StampedWeakObjList() {
        list = new WeakObjArrayList<>();
    }

    /**
     * Creates an empty list that holds {@code expectedSize} elements before it grows.
     *
     * @param expectedSize the number of elements to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    public StampedWeakObjList(int expectedSize) {
        list = new WeakObjArrayList<>(expectedSize);
    }

    /**
     * Creates a list containing the elements of {@code values}, in their iteration order.
     *
     * @param values the elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public StampedWeakObjList(ObjCollection<? extends E> values) {
        list = new WeakObjArrayList<>(values);
    }

    /**
     * Returns the number of live elements, after dropping the cleared ones. Elements the garbage collector clears
     * later may still be counted.
     */
    @Override
    public int size() {
        long stamp = lock.writeLock();
        try {
            return list.size();
        } finally {
            lock.unlockWrite(stamp);
        }
    }

    @Override
    public boolean contains(E value) {
        long stamp = lock.readLock();
        try {
            return list.contains(value);
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public E first() {
        long stamp = lock.readLock();
        try {
            return list.first();
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public E last() {
        long stamp = lock.readLock();
        try {
            return list.last();
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public boolean add(E value) {
        long stamp = lock.writeLock();
        try {
            return list.add(value);
        } finally {
            lock.unlockWrite(stamp);
        }
    }

    @Override
    public boolean addAll(ObjCollection<? extends E> values) {
        Object[] added = values.toArray();
        long stamp = lock.writeLock();
        try {
            for (Object e : added) {
                list.add((E) e);
            }
            return added.length != 0;
        } finally {
            lock.unlockWrite(stamp);
        }
    }

    @Override
    public void addFirst(E value) {
        long stamp = lock.writeLock();
        try {
            list.addFirst(value);
        } finally {
            lock.unlockWrite(stamp);
        }
    }

    @Override
    public boolean remove(E value) {
        long stamp = lock.writeLock();
        try {
            return list.remove(value);
        } finally {
            lock.unlockWrite(stamp);
        }
    }

    @Override
    public E removeFirst() {
        long stamp = lock.writeLock();
        try {
            return list.removeFirst();
        } finally {
            lock.unlockWrite(stamp);
        }
    }

    @Override
    public E removeLast() {
        long stamp = lock.writeLock();
        try {
            return list.removeLast();
        } finally {
            lock.unlockWrite(stamp);
        }
    }

    @Override
    public boolean containsAll(ObjCollection<? extends E> values) {
        Object[] wanted = values.toArray();
        long stamp = lock.readLock();
        try {
            for (Object e : wanted) {
                if (!list.contains((E) e)) {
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
        long stamp = lock.writeLock();
        try {
            return list.removeIf(filter);
        } finally {
            lock.unlockWrite(stamp);
        }
    }

    @Override
    public void clear() {
        long stamp = lock.writeLock();
        try {
            list.clear();
        } finally {
            lock.unlockWrite(stamp);
        }
    }

    @Override
    public void trimToSize() {
        long stamp = lock.writeLock();
        try {
            list.trimToSize();
        } finally {
            lock.unlockWrite(stamp);
        }
    }

    @Override
    public void expunge() {
        long stamp = lock.writeLock();
        try {
            list.expunge();
        } finally {
            lock.unlockWrite(stamp);
        }
    }

    /**
     * Returns an iterator over a snapshot of the live elements. It does not support {@code remove}.
     */
    @Override
    public Iterator<E> iterator() {
        return (Iterator<E>) Arrays.asList(toArray()).iterator();
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        for (Object e : toArray()) {
            action.accept((E) e);
        }
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        for (Object e : toArray()) {
            if (!action.test((E) e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Object[] toArray() {
        long stamp = lock.readLock();
        try {
            return list.toArray();
        } finally {
            lock.unlockRead(stamp);
        }
    }

    @Override
    public Stream<E> stream() {
        return (Stream<E>) Arrays.stream(toArray());
    }

    @Override
    public String toString() {
        return Arrays.toString(toArray());
    }

}
