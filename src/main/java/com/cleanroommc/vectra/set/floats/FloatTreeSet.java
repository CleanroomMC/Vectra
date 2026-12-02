/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.floats;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.collection.floats.FloatIterator;
import com.cleanroommc.vectra.api.function.FloatComparator;
import com.cleanroommc.vectra.api.function.FloatConsumer;
import com.cleanroommc.vectra.api.function.FloatPredicate;
import com.cleanroommc.vectra.api.set.floats.FloatSet;
import com.cleanroommc.vectra.api.set.floats.FloatSortedSet;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.floats.FloatSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.DoubleConsumer;
import java.util.stream.DoubleStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link FloatSortedSet} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link FloatHashSet} for unordered membership tests.
 *
 * <p>Elements follow their natural order or the order of a comparator given at construction. Modifying the set other
 * than through the active iterator while iterating is undefined.
 */
public final class FloatTreeSet implements FloatSortedSet {

    private final FloatComparator comparator;
    private final BPlusTree<float[], Void> tree = new BPlusTree<>(float[]::new, null, 128, 32);

    private int size;

    /**
     * Creates an empty set ordered by the natural order of its elements.
     */
    public FloatTreeSet() {
        this((FloatComparator) null);
    }

    /**
     * Creates an empty set ordered by {@code comparator}.
     *
     * @param comparator the element order, or {@code null} for the natural order
     */
    public FloatTreeSet(FloatComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a set containing the elements of {@code values}, ordered by their natural order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public FloatTreeSet(FloatCollection values) {
        this();
        values.forEach(this::add);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(float value) {
        var page = leaf(value);
        return search(page, page.count, value) >= 0;
    }

    @Override
    public boolean add(float value) {
        var page = leaf(value);
        int node = search(page, page.count, value);
        if (node >= 0) {
            return false;
        }
        insert(page, ~node, value);
        return true;
    }

    @Override
    public boolean removeValue(float value) {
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
    public float firstFloat() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public float lastFloat() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public float removeFirstFloat() {
        float value = firstFloat();
        tree.removeAt(tree.first, 0);
        size--;
        return value;
    }

    @Override
    public float removeLastFloat() {
        float value = lastFloat();
        tree.removeAt(tree.last, tree.last.count - 1);
        size--;
        return value;
    }

    @Override
    public float floor(float value, float fallback) {
        return bound(value, true, true, fallback);
    }

    @Override
    public float ceiling(float value, float fallback) {
        return bound(value, false, true, fallback);
    }

    @Override
    public float lower(float value, float fallback) {
        return bound(value, true, false, fallback);
    }

    @Override
    public float higher(float value, float fallback) {
        return bound(value, false, false, fallback);
    }

    @Override
    public FloatComparator comparator() {
        return comparator;
    }

    @Override
    public FloatSortedSet reversed() {
        return new Reversed();
    }

    @Override
    public FloatIterator iterator() {
        return new Iter(false);
    }

    @Override
    public void forEach(FloatConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i]);
            }
        }
    }

    @Override
    public boolean forEachWhile(FloatPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(FloatPredicate action, boolean descending) {
        var cursor = new Iter(descending);
        while (cursor.hasNext()) {
            if (!action.test(cursor.nextFloat())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(FloatPredicate filter) {
        int before = size;
        var iterator = new Iter(false);
        while (iterator.hasNext()) {
            if (filter.test(iterator.nextFloat())) {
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
    public float[] toFloatArray() {
        return toArray(false);
    }

    @Override
    public Set<Float> asSet() {
        return new FloatSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof FloatSet other && size() == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int[] h = { 0 };
        forEach(v -> h[0] += Float.hashCode(v));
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
                        action.accept(cursor.nextFloat());
                        return true;
                    }

                },
                false);
    }

    private float[] toArray(boolean descending) {
        float[] array = new float[size];
        int i = 0;
        var iterator = new Iter(descending);
        while (iterator.hasNext()) {
            array[i++] = iterator.nextFloat();
        }
        return array;
    }

    private Page<float[], Void> leaf(float key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<float[], Void> page, int count, float key) {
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

    private void insert(Page<float[], Void> page, int i, float key) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        tree.inserted(page, i);
        size++;
    }

    private float bound(float key, boolean floor, boolean inclusive, float fallback) {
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

    private final class Iter extends BPlusTree.Traversal<float[], Void> implements FloatIterator {

        Iter(boolean descending) {
            super(FloatTreeSet.this.tree, descending);
        }

        @Override
        public float nextFloat() {
            return advance().keys[slot];
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements FloatSortedSet {

        @Override
        public int size() {
            return FloatTreeSet.this.size();
        }

        @Override
        public boolean contains(float value) {
            return FloatTreeSet.this.contains(value);
        }

        @Override
        public boolean add(float value) {
            return FloatTreeSet.this.add(value);
        }

        @Override
        public boolean removeValue(float value) {
            return FloatTreeSet.this.removeValue(value);
        }

        @Override
        public void clear() {
            FloatTreeSet.this.clear();
        }

        @Override
        public boolean removeIf(FloatPredicate filter) {
            return FloatTreeSet.this.removeIf(filter);
        }

        @Override
        public FloatIterator iterator() {
            return new Iter(true);
        }

        @Override
        public void forEach(FloatConsumer action) {
            for (var page = tree.last; page != null; page = page.previous) {
                for (int i = page.count - 1; i >= 0; i--) {
                    action.accept(page.keys[i]);
                }
            }
        }

        @Override
        public boolean forEachWhile(FloatPredicate action) {
            return FloatTreeSet.this.forEachWhile(action, true);
        }

        @Override
        public DoubleStream doubleStream() {
            return FloatTreeSet.this.stream(true);
        }

        @Override
        public float[] toFloatArray() {
            return FloatTreeSet.this.toArray(true);
        }

        @Override
        public Set<Float> asSet() {
            return new FloatSetView(this);
        }

        @Override
        public float firstFloat() {
            return FloatTreeSet.this.lastFloat();
        }

        @Override
        public float lastFloat() {
            return FloatTreeSet.this.firstFloat();
        }

        @Override
        public float removeFirstFloat() {
            return FloatTreeSet.this.removeLastFloat();
        }

        @Override
        public float removeLastFloat() {
            return FloatTreeSet.this.removeFirstFloat();
        }

        @Override
        public float floor(float value, float fallback) {
            return FloatTreeSet.this.ceiling(value, fallback);
        }

        @Override
        public float ceiling(float value, float fallback) {
            return FloatTreeSet.this.floor(value, fallback);
        }

        @Override
        public float lower(float value, float fallback) {
            return FloatTreeSet.this.higher(value, fallback);
        }

        @Override
        public float higher(float value, float fallback) {
            return FloatTreeSet.this.lower(value, fallback);
        }

        @Override
        public FloatComparator comparator() {
            return comparator == null ? (a, b) -> Float.compare(b, a) : comparator.reversed();
        }

        @Override
        public FloatSortedSet reversed() {
            return FloatTreeSet.this;
        }

        @Override
        public boolean equals(Object o) {
            return o == this || o instanceof FloatSet other && size() == other.size() && forEachWhile(other::contains);
        }

        @Override
        public int hashCode() {
            int[] h = { 0 };
            forEach(v -> h[0] += Float.hashCode(v));
            return h[0];
        }

        @Override
        public String toString() {
            return Contracts.toString(this);
        }

    }

}
