/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.ints;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.set.ints.IntSet;
import com.cleanroommc.vectra.api.set.ints.IntSortedSet;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.ints.IntSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link IntSortedSet} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link IntHashSet} for unordered membership tests.
 *
 * <p>Elements follow their natural order or the order of a comparator given at construction. Modifying the set other
 * than through the active iterator while iterating is undefined.
 */
public final class IntTreeSet implements IntSortedSet {

    private final IntComparator comparator;
    private final BPlusTree<int[], Void> tree = new BPlusTree<>(int[]::new, null, 128, 32);

    private int size;

    /**
     * Creates an empty set ordered by the natural order of its elements.
     */
    public IntTreeSet() {
        this((IntComparator) null);
    }

    /**
     * Creates an empty set ordered by {@code comparator}.
     *
     * @param comparator the element order, or {@code null} for the natural order
     */
    public IntTreeSet(IntComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a set containing the elements of {@code values}, ordered by their natural order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public IntTreeSet(IntCollection values) {
        this();
        values.forEach(this::add);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(int value) {
        var page = leaf(value);
        return search(page, page.count, value) >= 0;
    }

    @Override
    public boolean add(int value) {
        var page = leaf(value);
        int node = search(page, page.count, value);
        if (node >= 0) {
            return false;
        }
        insert(page, ~node, value);
        return true;
    }

    @Override
    public boolean removeValue(int value) {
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
    public int firstInt() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public int lastInt() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public int removeFirstInt() {
        int value = firstInt();
        tree.removeAt(tree.first, 0);
        size--;
        return value;
    }

    @Override
    public int removeLastInt() {
        int value = lastInt();
        tree.removeAt(tree.last, tree.last.count - 1);
        size--;
        return value;
    }

    @Override
    public int floor(int value, int fallback) {
        return bound(value, true, true, fallback);
    }

    @Override
    public int ceiling(int value, int fallback) {
        return bound(value, false, true, fallback);
    }

    @Override
    public int lower(int value, int fallback) {
        return bound(value, true, false, fallback);
    }

    @Override
    public int higher(int value, int fallback) {
        return bound(value, false, false, fallback);
    }

    @Override
    public IntComparator comparator() {
        return comparator;
    }

    @Override
    public IntSortedSet reversed() {
        return new Reversed();
    }

    @Override
    public IntIterator iterator() {
        return new Iter(false);
    }

    @Override
    public void forEach(IntConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i]);
            }
        }
    }

    @Override
    public boolean forEachWhile(IntPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(IntPredicate action, boolean descending) {
        var cursor = new Iter(descending);
        while (cursor.hasNext()) {
            if (!action.test(cursor.nextInt())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(IntPredicate filter) {
        int before = size;
        var iterator = new Iter(false);
        while (iterator.hasNext()) {
            if (filter.test(iterator.nextInt())) {
                iterator.remove();
            }
        }
        return size != before;
    }

    @Override
    public IntStream intStream() {
        return stream(false);
    }

    @Override
    public int[] toIntArray() {
        return toArray(false);
    }

    @Override
    public Set<Integer> asSet() {
        return new IntSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof IntSet other && size() == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int[] h = { 0 };
        forEach(v -> h[0] += v);
        return h[0];
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private IntStream stream(boolean descending) {
        return StreamSupport.intStream(new Spliterators.AbstractIntSpliterator(size,
                        Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.SIZED) {

                    private final Iter cursor = new Iter(descending);

                    @Override
                    public boolean tryAdvance(IntConsumer action) {
                        if (!cursor.hasNext()) {
                            return false;
                        }
                        action.accept(cursor.nextInt());
                        return true;
                    }

                },
                false);
    }

    private int[] toArray(boolean descending) {
        int[] array = new int[size];
        int i = 0;
        var iterator = new Iter(descending);
        while (iterator.hasNext()) {
            array[i++] = iterator.nextInt();
        }
        return array;
    }

    private Page<int[], Void> leaf(int key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<int[], Void> page, int count, int key) {
        if (comparator == null) {
            return Arrays.binarySearch(page.keys, 0, count, key);
        }
        int low = 0;
        int high = count - 1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            int c = comparator.compare(key, page.keys[mid]);
            if (c == 0) {
                return mid;
            }
            if (c < 0) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return ~low;
    }

    private void insert(Page<int[], Void> page, int i, int key) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        tree.inserted(page, i);
        size++;
    }

    private int bound(int key, boolean floor, boolean inclusive, int fallback) {
        var page = leaf(key);
        int i = search(page, page.count, key);
        if (i < 0) {
            i = floor ? ~i - 1 : ~i;
        } else if (!inclusive) {
            i += floor ? -1 : 1;
        }
        if (i < 0) {
            page = page.previous;
            return page == null ? fallback : page.keys[page.count - 1];
        }
        if (i == page.count) {
            page = page.next;
            return page == null ? fallback : page.keys[0];
        }
        return page.keys[i];
    }

    private final class Iter extends BPlusTree.Traversal<int[], Void> implements IntIterator {

        Iter(boolean descending) {
            super(IntTreeSet.this.tree, descending);
        }

        @Override
        public int nextInt() {
            return advance().keys[slot];
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements IntSortedSet {

        @Override
        public int size() {
            return IntTreeSet.this.size();
        }

        @Override
        public boolean contains(int value) {
            return IntTreeSet.this.contains(value);
        }

        @Override
        public boolean add(int value) {
            return IntTreeSet.this.add(value);
        }

        @Override
        public boolean removeValue(int value) {
            return IntTreeSet.this.removeValue(value);
        }

        @Override
        public void clear() {
            IntTreeSet.this.clear();
        }

        @Override
        public boolean removeIf(IntPredicate filter) {
            return IntTreeSet.this.removeIf(filter);
        }

        @Override
        public IntIterator iterator() {
            return new Iter(true);
        }

        @Override
        public void forEach(IntConsumer action) {
            for (var page = tree.last; page != null; page = page.previous) {
                for (int i = page.count - 1; i >= 0; i--) {
                    action.accept(page.keys[i]);
                }
            }
        }

        @Override
        public boolean forEachWhile(IntPredicate action) {
            return IntTreeSet.this.forEachWhile(action, true);
        }

        @Override
        public IntStream intStream() {
            return IntTreeSet.this.stream(true);
        }

        @Override
        public int[] toIntArray() {
            return IntTreeSet.this.toArray(true);
        }

        @Override
        public Set<Integer> asSet() {
            return new IntSetView(this);
        }

        @Override
        public int firstInt() {
            return IntTreeSet.this.lastInt();
        }

        @Override
        public int lastInt() {
            return IntTreeSet.this.firstInt();
        }

        @Override
        public int removeFirstInt() {
            return IntTreeSet.this.removeLastInt();
        }

        @Override
        public int removeLastInt() {
            return IntTreeSet.this.removeFirstInt();
        }

        @Override
        public int floor(int value, int fallback) {
            return IntTreeSet.this.ceiling(value, fallback);
        }

        @Override
        public int ceiling(int value, int fallback) {
            return IntTreeSet.this.floor(value, fallback);
        }

        @Override
        public int lower(int value, int fallback) {
            return IntTreeSet.this.higher(value, fallback);
        }

        @Override
        public int higher(int value, int fallback) {
            return IntTreeSet.this.lower(value, fallback);
        }

        @Override
        public IntComparator comparator() {
            return comparator == null ? (a, b) -> Integer.compare(b, a) : comparator.reversed();
        }

        @Override
        public IntSortedSet reversed() {
            return IntTreeSet.this;
        }

        @Override
        public boolean equals(Object o) {
            return o == this || o instanceof IntSet other && size() == other.size() && forEachWhile(other::contains);
        }

        @Override
        public int hashCode() {
            int[] h = { 0 };
            forEach(v -> h[0] += v);
            return h[0];
        }

        @Override
        public String toString() {
            return Contracts.toString(this);
        }

    }

}
