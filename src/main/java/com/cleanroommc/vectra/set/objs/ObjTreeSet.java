/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.set.objs.ObjSortedSet;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.objs.ObjSetView;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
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
 * B+ tree {@link ObjSortedSet} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link ObjHashSet} for unordered membership tests.
 *
 * <p>Elements follow their natural order or the order of a comparator given at construction. Modifying the set other
 * than through the active iterator while iterating is undefined.
 *
 * @param <E> the element type
 */
@SuppressWarnings("unchecked")
public final class ObjTreeSet<E> implements ObjSortedSet<E> {

    private final Comparator<? super E> comparator;
    private final BPlusTree<Object[], Void> tree = new BPlusTree<>(Object[]::new, null, 64, 32);

    private int size;

    /**
     * Creates an empty set ordered by the natural order of its elements.
     */
    public ObjTreeSet() {
        this((Comparator<? super E>) null);
    }

    /**
     * Creates an empty set ordered by {@code comparator}.
     *
     * @param comparator the element order, or {@code null} for the natural order
     */
    public ObjTreeSet(Comparator<? super E> comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a set containing the elements of {@code values}, ordered by their natural order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public ObjTreeSet(ObjCollection<? extends E> values) {
        this();
        values.forEach(this::add);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(E value) {
        var page = leaf(value);
        return search(page, page.count, value) >= 0;
    }

    @Override
    public boolean add(E value) {
        Objects.requireNonNull(value);
        var page = leaf(value);
        int node = search(page, page.count, value);
        if (node >= 0) {
            return false;
        }
        insert(page, ~node, value);
        return true;
    }

    @Override
    public E addOrGet(E value) {
        Objects.requireNonNull(value);
        var page = leaf(value);
        int node = search(page, page.count, value);
        if (node >= 0) {
            return (E) page.keys[node];
        }
        insert(page, ~node, value);
        return value;
    }

    @Override
    public boolean remove(E value) {
        var page = leaf(value);
        int node = search(page, page.count, value);
        if (node < 0) {
            return false;
        }
        tree.removeAt(page, node);
        size--;
        return true;
    }

    @Override
    public void clear() {
        if (size != 0) {
            tree.clear();
            size = 0;
        }
    }

    @Override
    public E first() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return (E) tree.first.keys[0];
    }

    @Override
    public E last() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return (E) tree.last.keys[tree.last.count - 1];
    }

    @Override
    public E removeFirst() {
        E value = first();
        tree.removeAt(tree.first, 0);
        size--;
        return value;
    }

    @Override
    public E removeLast() {
        E value = last();
        tree.removeAt(tree.last, tree.last.count - 1);
        size--;
        return value;
    }

    @Override
    public E floor(E value) {
        return bound(value, true, true);
    }

    @Override
    public E ceiling(E value) {
        return bound(value, false, true);
    }

    @Override
    public E lower(E value) {
        return bound(value, true, false);
    }

    @Override
    public E higher(E value) {
        return bound(value, false, false);
    }

    @Override
    public Comparator<? super E> comparator() {
        return comparator;
    }

    @Override
    public ObjSortedSet<E> reversed() {
        return new Reversed();
    }

    @Override
    public Iterator<E> iterator() {
        return new Iter(false);
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept((E) page.keys[i]);
            }
        }
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(Predicate<? super E> action, boolean descending) {
        var cursor = new Iter(descending);
        while (cursor.hasNext()) {
            if (!action.test(cursor.next())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        int before = size;
        var iterator = new Iter(false);
        while (iterator.hasNext()) {
            if (filter.test(iterator.next())) {
                iterator.remove();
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

                    private final Iter cursor = new Iter(descending);

                    @Override
                    public boolean tryAdvance(Consumer<? super E> action) {
                        if (!cursor.hasNext()) {
                            return false;
                        }
                        action.accept(cursor.next());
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
        int i = 0;
        var iterator = new Iter(descending);
        while (iterator.hasNext()) {
            array[i++] = iterator.next();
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

    private Page<Object[], Void> leaf(E key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<Object[], Void> page, int count, E key) {
        return Arrays.binarySearch((E[]) page.keys, 0, count, key, comparator);
    }

    private void insert(Page<Object[], Void> page, int i, E key) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        tree.inserted(page, i);
        size++;
    }

    private E bound(E key, boolean floor, boolean inclusive) {
        var page = leaf(key);
        int i = search(page, page.count, key);
        if (i < 0) {
            i = floor ? ~i - 1 : ~i;
        } else if (!inclusive) {
            i += floor ? -1 : 1;
        }
        if (i < 0) {
            page = page.previous;
            return page == null ? null : (E) page.keys[page.count - 1];
        }
        if (i == page.count) {
            page = page.next;
            return page == null ? null : (E) page.keys[0];
        }
        return (E) page.keys[i];
    }

    private final class Iter extends BPlusTree.Traversal<Object[], Void> implements Iterator<E> {

        Iter(boolean descending) {
            super(ObjTreeSet.this.tree, descending);
        }

        @Override
        public E next() {
            return (E) advance().keys[slot];
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements ObjSortedSet<E> {

        @Override
        public int size() {
            return ObjTreeSet.this.size();
        }

        @Override
        public boolean contains(E value) {
            return ObjTreeSet.this.contains(value);
        }

        @Override
        public boolean add(E value) {
            return ObjTreeSet.this.add(value);
        }

        @Override
        public E addOrGet(E value) {
            return ObjTreeSet.this.addOrGet(value);
        }

        @Override
        public boolean remove(E value) {
            return ObjTreeSet.this.remove(value);
        }

        @Override
        public void clear() {
            ObjTreeSet.this.clear();
        }

        @Override
        public boolean removeIf(Predicate<? super E> filter) {
            return ObjTreeSet.this.removeIf(filter);
        }

        @Override
        public Iterator<E> iterator() {
            return new Iter(true);
        }

        @Override
        public void forEach(Consumer<? super E> action) {
            for (var page = tree.last; page != null; page = page.previous) {
                for (int i = page.count - 1; i >= 0; i--) {
                    action.accept((E) page.keys[i]);
                }
            }
        }

        @Override
        public boolean forEachWhile(Predicate<? super E> action) {
            return ObjTreeSet.this.forEachWhile(action, true);
        }

        @Override
        public Stream<E> stream() {
            return ObjTreeSet.this.stream(true);
        }

        @Override
        public Object[] toArray() {
            return ObjTreeSet.this.toArray(true);
        }

        @Override
        public Set<E> asSet() {
            return new ObjSetView<>(this);
        }

        @Override
        public E first() {
            return ObjTreeSet.this.last();
        }

        @Override
        public E last() {
            return ObjTreeSet.this.first();
        }

        @Override
        public E removeFirst() {
            return ObjTreeSet.this.removeLast();
        }

        @Override
        public E removeLast() {
            return ObjTreeSet.this.removeFirst();
        }

        @Override
        public E floor(E value) {
            return ObjTreeSet.this.ceiling(value);
        }

        @Override
        public E ceiling(E value) {
            return ObjTreeSet.this.floor(value);
        }

        @Override
        public E lower(E value) {
            return ObjTreeSet.this.higher(value);
        }

        @Override
        public E higher(E value) {
            return ObjTreeSet.this.lower(value);
        }

        @Override
        public Comparator<? super E> comparator() {
            return Collections.reverseOrder(comparator);
        }

        @Override
        public ObjSortedSet<E> reversed() {
            return ObjTreeSet.this;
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
