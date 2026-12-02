/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.weak.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.queue.objs.ObjSequence;
import com.cleanroommc.vectra.api.trait.Expungeable;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * {@link ObjSequence} that holds its elements weakly. Elements are compared with {@code equals}. Once an
 * element is only weakly reachable, the garbage collector may clear it, and it drops out of the list.
 *
 * <p>Built for listener lists and other registrations that must not keep their owners alive. Elements keep their
 * insertion order, and duplicates are allowed. There is no index access, because the collector can clear an element
 * between two calls and shift every index after it.
 *
 * <p>Each element sits behind a {@link WeakReference}. A cleared reference keeps its slot until a write or
 * {@link #size()} compacts the array, and reads, iteration and streams skip it. {@code size} counts the live elements,
 * so it takes O(n) time in the slots in use.
 *
 * <p>Modifying the list other than through the active iterator while iterating is undefined.
 *
 * @param <E> the element type
 */
@SuppressWarnings("unchecked")
public final class WeakObjArrayList<E> implements ObjSequence<E>, Trimmable, Expungeable {

    private static final int DEFAULT_CAPACITY = 10;

    private Object[] refs;
    private int used;

    /**
     * Creates an empty list. The array is allocated on the first insertion.
     */
    public WeakObjArrayList() {
        refs = SharedArrays.OBJS_0;
    }

    /**
     * Creates an empty list that holds {@code expectedSize} elements before it grows.
     *
     * @param expectedSize the number of elements to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    public WeakObjArrayList(int expectedSize) {
        if (expectedSize < 0) {
            throw new IllegalArgumentException("Negative expected size: " + expectedSize);
        }
        refs = expectedSize == 0 ? SharedArrays.OBJS_0 : new Object[expectedSize];
    }

    /**
     * Creates a list containing the elements of {@code values}, in their iteration order.
     *
     * @param values the elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public WeakObjArrayList(ObjCollection<? extends E> values) {
        this(values.size());
        addAll(values);
    }

    private static boolean matches(Object element, Object value) {
        return value.equals(element);
    }

    /**
     * Returns the number of live elements, after dropping the cleared ones. Elements the garbage collector clears
     * later may still be counted.
     */
    @Override
    public int size() {
        compact();
        return used;
    }

    @Override
    public boolean contains(E value) {
        Objects.requireNonNull(value);
        Object[] refs = this.refs;
        for (int i = 0; i < used; i++) {
            if (matches(((WeakReference<?>) refs[i]).get(), value)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Appends {@code value}. A full array is compacted first, and grows only if at least half of it is still live.
     *
     * @param value the element to add
     * @return {@code true}
     * @throws NullPointerException if {@code value} is {@code null}
     */
    @Override
    public boolean add(E value) {
        Objects.requireNonNull(value);
        if (used == refs.length) {
            compact();
            if (used >= refs.length >> 1) {
                refs = Arrays.copyOf(refs, Math.max(DEFAULT_CAPACITY, refs.length << 1));
            }
        }
        refs[used++] = new WeakReference<>(value);
        return true;
    }

    /**
     * Inserts {@code value} before every other element. A full array is compacted first, as in {@link #add}.
     *
     * @param value the element to insert
     * @throws NullPointerException if {@code value} is {@code null}
     */
    @Override
    public void addFirst(E value) {
        Objects.requireNonNull(value);
        if (used == refs.length) {
            compact();
            if (used >= refs.length >> 1) {
                refs = Arrays.copyOf(refs, Math.max(DEFAULT_CAPACITY, refs.length << 1));
            }
        }
        System.arraycopy(refs, 0, refs, 1, used++);
        refs[0] = new WeakReference<>(value);
    }

    @Override
    public E first() {
        Object[] refs = this.refs;
        for (int i = 0; i < used; i++) {
            E e = ((WeakReference<E>) refs[i]).get();
            if (e != null) {
                return e;
            }
        }
        throw new NoSuchElementException();
    }

    @Override
    public E last() {
        Object[] refs = this.refs;
        for (int i = used - 1; i >= 0; i--) {
            E e = ((WeakReference<E>) refs[i]).get();
            if (e != null) {
                return e;
            }
        }
        throw new NoSuchElementException();
    }

    @Override
    public E removeFirst() {
        Object[] refs = this.refs;
        for (int i = 0; i < used; i++) {
            E e = ((WeakReference<E>) refs[i]).get();
            if (e != null) {
                removeAt(i);
                return e;
            }
        }
        throw new NoSuchElementException();
    }

    /**
     * Removes the last live element, and drops the cleared ones after it.
     */
    @Override
    public E removeLast() {
        Object[] refs = this.refs;
        while (used > 0) {
            E e = ((WeakReference<E>) refs[--used]).get();
            refs[used] = null;
            if (e != null) {
                return e;
            }
        }
        throw new NoSuchElementException();
    }

    /**
     * Removes the first occurrence of {@code value}.
     */
    @Override
    public boolean remove(E value) {
        Objects.requireNonNull(value);
        Object[] refs = this.refs;
        for (int i = 0; i < used; i++) {
            if (matches(((WeakReference<?>) refs[i]).get(), value)) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public void clear() {
        Arrays.fill(refs, 0, used, null);
        used = 0;
    }

    @Override
    public void trimToSize() {
        compact();
        if (used < refs.length) {
            refs = used == 0 ? SharedArrays.OBJS_0 : Arrays.copyOf(refs, used);
        }
    }

    @Override
    public void expunge() {
        compact();
    }

    @Override
    public Iterator<E> iterator() {
        return new Iter();
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        Object[] refs = this.refs;
        for (int i = 0; i < used; i++) {
            E e = ((WeakReference<E>) refs[i]).get();
            if (e != null) {
                action.accept(e);
            }
        }
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        Object[] refs = this.refs;
        for (int i = 0; i < used; i++) {
            E e = ((WeakReference<E>) refs[i]).get();
            if (e != null && !action.test(e)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Removes the matching elements and drops the cleared ones in one pass.
     */
    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        Object[] refs = this.refs;
        boolean removed = false;
        int n = used;
        int kept = 0;
        int i = 0;
        try {
            for (; i < n; i++) {
                E e = ((WeakReference<E>) refs[i]).get();
                if (e == null) {
                    continue;
                }
                if (filter.test(e)) {
                    removed = true;
                } else {
                    refs[kept++] = refs[i];
                }
            }
        } finally {
            if (i < n) {
                System.arraycopy(refs, i, refs, kept, n - i);
                kept += n - i;
            }
            Arrays.fill(refs, kept, n, null);
            used = kept;
        }
        return removed;
    }

    @Override
    public Stream<E> stream() {
        return Arrays.stream(refs, 0, used).map(r -> ((WeakReference<E>) r).get()).filter(Objects::nonNull);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private void compact() {
        Object[] refs = this.refs;
        int kept = 0;
        for (int i = 0; i < used; i++) {
            if (((WeakReference<?>) refs[i]).get() != null) {
                refs[kept++] = refs[i];
            }
        }
        Arrays.fill(refs, kept, used, null);
        used = kept;
    }

    private void removeAt(int i) {
        System.arraycopy(refs, i + 1, refs, i, used - i - 1);
        refs[--used] = null;
    }

    /**
     * {@code hasNext} holds the next element strongly until {@code next} returns it, so the collector cannot clear it
     * in between.
     */
    private final class Iter implements Iterator<E> {

        private int pos;
        private int last = -1;
        private E pending;

        @Override
        public boolean hasNext() {
            Object[] refs = WeakObjArrayList.this.refs;
            while (pending == null && pos < used) {
                pending = ((WeakReference<E>) refs[pos++]).get();
            }
            return pending != null;
        }

        @Override
        public E next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            E e = pending;
            pending = null;
            last = pos - 1;
            return e;
        }

        @Override
        public void remove() {
            if (last < 0) {
                throw new IllegalStateException();
            }
            removeAt(last);
            pos--;
            last = -1;
        }

    }

}
