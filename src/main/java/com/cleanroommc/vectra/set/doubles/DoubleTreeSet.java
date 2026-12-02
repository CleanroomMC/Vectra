/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.doubles;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.collection.doubles.DoubleIterator;
import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.set.doubles.DoubleSet;
import com.cleanroommc.vectra.api.set.doubles.DoubleSortedSet;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.doubles.DoubleSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.DoubleConsumer;
import java.util.function.DoublePredicate;
import java.util.stream.DoubleStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link DoubleSortedSet} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link DoubleHashSet} for unordered membership tests.
 *
 * <p>Elements follow their natural order or the order of a comparator given at construction. Modifying the set other
 * than through the active iterator while iterating is undefined.
 */
public final class DoubleTreeSet implements DoubleSortedSet {

    private final DoubleComparator comparator;
    private final BPlusTree<double[], Void> tree = new BPlusTree<>(double[]::new, null, 128, 32);

    private int size;

    /**
     * Creates an empty set ordered by the natural order of its elements.
     */
    public DoubleTreeSet() {
        this((DoubleComparator) null);
    }

    /**
     * Creates an empty set ordered by {@code comparator}.
     *
     * @param comparator the element order, or {@code null} for the natural order
     */
    public DoubleTreeSet(DoubleComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a set containing the elements of {@code values}, ordered by their natural order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public DoubleTreeSet(DoubleCollection values) {
        this();
        values.forEach(this::add);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(double value) {
        var page = leaf(value);
        return search(page, page.count, value) >= 0;
    }

    @Override
    public boolean add(double value) {
        var page = leaf(value);
        int node = search(page, page.count, value);
        if (node >= 0) {
            return false;
        }
        insert(page, ~node, value);
        return true;
    }

    @Override
    public boolean removeValue(double value) {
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
    public double firstDouble() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public double lastDouble() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public double removeFirstDouble() {
        double value = firstDouble();
        tree.removeAt(tree.first, 0);
        size--;
        return value;
    }

    @Override
    public double removeLastDouble() {
        double value = lastDouble();
        tree.removeAt(tree.last, tree.last.count - 1);
        size--;
        return value;
    }

    @Override
    public double floor(double value, double fallback) {
        return bound(value, true, true, fallback);
    }

    @Override
    public double ceiling(double value, double fallback) {
        return bound(value, false, true, fallback);
    }

    @Override
    public double lower(double value, double fallback) {
        return bound(value, true, false, fallback);
    }

    @Override
    public double higher(double value, double fallback) {
        return bound(value, false, false, fallback);
    }

    @Override
    public DoubleComparator comparator() {
        return comparator;
    }

    @Override
    public DoubleSortedSet reversed() {
        return new Reversed();
    }

    @Override
    public DoubleIterator iterator() {
        return new Iter(false);
    }

    @Override
    public void forEach(DoubleConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i]);
            }
        }
    }

    @Override
    public boolean forEachWhile(DoublePredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(DoublePredicate action, boolean descending) {
        var cursor = new Iter(descending);
        while (cursor.hasNext()) {
            if (!action.test(cursor.nextDouble())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(DoublePredicate filter) {
        int before = size;
        var iterator = new Iter(false);
        while (iterator.hasNext()) {
            if (filter.test(iterator.nextDouble())) {
                iterator.remove();
            }
        }
        return size != before;
    }

    @Override
    public DoubleStream doubleStream() {
        return stream(false);
    }

    @Override
    public double[] toDoubleArray() {
        return toArray(false);
    }

    @Override
    public Set<Double> asSet() {
        return new DoubleSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof DoubleSet other && size() == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int[] h = { 0 };
        forEach(v -> h[0] += Double.hashCode(v));
        return h[0];
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private DoubleStream stream(boolean descending) {
        return StreamSupport.doubleStream(new Spliterators.AbstractDoubleSpliterator(size,
                        Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.SIZED) {

                    private final Iter cursor = new Iter(descending);

                    @Override
                    public boolean tryAdvance(DoubleConsumer action) {
                        if (!cursor.hasNext()) {
                            return false;
                        }
                        action.accept(cursor.nextDouble());
                        return true;
                    }

                },
                false);
    }

    private double[] toArray(boolean descending) {
        double[] array = new double[size];
        int i = 0;
        var iterator = new Iter(descending);
        while (iterator.hasNext()) {
            array[i++] = iterator.nextDouble();
        }
        return array;
    }

    private Page<double[], Void> leaf(double key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<double[], Void> page, int count, double key) {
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

    private void insert(Page<double[], Void> page, int i, double key) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        tree.inserted(page, i);
        size++;
    }

    private double bound(double key, boolean floor, boolean inclusive, double fallback) {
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

    private final class Iter extends BPlusTree.Traversal<double[], Void> implements DoubleIterator {

        Iter(boolean descending) {
            super(DoubleTreeSet.this.tree, descending);
        }

        @Override
        public double nextDouble() {
            return advance().keys[slot];
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements DoubleSortedSet {

        @Override
        public int size() {
            return DoubleTreeSet.this.size();
        }

        @Override
        public boolean contains(double value) {
            return DoubleTreeSet.this.contains(value);
        }

        @Override
        public boolean add(double value) {
            return DoubleTreeSet.this.add(value);
        }

        @Override
        public boolean removeValue(double value) {
            return DoubleTreeSet.this.removeValue(value);
        }

        @Override
        public void clear() {
            DoubleTreeSet.this.clear();
        }

        @Override
        public boolean removeIf(DoublePredicate filter) {
            return DoubleTreeSet.this.removeIf(filter);
        }

        @Override
        public DoubleIterator iterator() {
            return new Iter(true);
        }

        @Override
        public void forEach(DoubleConsumer action) {
            for (var page = tree.last; page != null; page = page.previous) {
                for (int i = page.count - 1; i >= 0; i--) {
                    action.accept(page.keys[i]);
                }
            }
        }

        @Override
        public boolean forEachWhile(DoublePredicate action) {
            return DoubleTreeSet.this.forEachWhile(action, true);
        }

        @Override
        public DoubleStream doubleStream() {
            return DoubleTreeSet.this.stream(true);
        }

        @Override
        public double[] toDoubleArray() {
            return DoubleTreeSet.this.toArray(true);
        }

        @Override
        public Set<Double> asSet() {
            return new DoubleSetView(this);
        }

        @Override
        public double firstDouble() {
            return DoubleTreeSet.this.lastDouble();
        }

        @Override
        public double lastDouble() {
            return DoubleTreeSet.this.firstDouble();
        }

        @Override
        public double removeFirstDouble() {
            return DoubleTreeSet.this.removeLastDouble();
        }

        @Override
        public double removeLastDouble() {
            return DoubleTreeSet.this.removeFirstDouble();
        }

        @Override
        public double floor(double value, double fallback) {
            return DoubleTreeSet.this.ceiling(value, fallback);
        }

        @Override
        public double ceiling(double value, double fallback) {
            return DoubleTreeSet.this.floor(value, fallback);
        }

        @Override
        public double lower(double value, double fallback) {
            return DoubleTreeSet.this.higher(value, fallback);
        }

        @Override
        public double higher(double value, double fallback) {
            return DoubleTreeSet.this.lower(value, fallback);
        }

        @Override
        public DoubleComparator comparator() {
            return comparator == null ? (a, b) -> Double.compare(b, a) : comparator.reversed();
        }

        @Override
        public DoubleSortedSet reversed() {
            return DoubleTreeSet.this;
        }

        @Override
        public boolean equals(Object o) {
            return o == this || o instanceof DoubleSet other && size() == other.size() && forEachWhile(other::contains);
        }

        @Override
        public int hashCode() {
            int[] h = { 0 };
            forEach(v -> h[0] += Double.hashCode(v));
            return h[0];
        }

        @Override
        public String toString() {
            return Contracts.toString(this);
        }

    }

}
