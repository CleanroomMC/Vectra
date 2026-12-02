/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.shorts;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.collection.shorts.ShortIterator;
import com.cleanroommc.vectra.api.function.ShortComparator;
import com.cleanroommc.vectra.api.function.ShortConsumer;
import com.cleanroommc.vectra.api.function.ShortPredicate;
import com.cleanroommc.vectra.api.set.shorts.ShortSet;
import com.cleanroommc.vectra.api.set.shorts.ShortSortedSet;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.shorts.ShortSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link ShortSortedSet} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link ShortHashSet} for unordered membership tests.
 *
 * <p>Elements follow their natural order or the order of a comparator given at construction. Modifying the set other
 * than through the active iterator while iterating is undefined.
 */
public final class ShortTreeSet implements ShortSortedSet {

    private final ShortComparator comparator;
    private final BPlusTree<short[], Void> tree = new BPlusTree<>(short[]::new, null, 128, 32);

    private int size;

    /**
     * Creates an empty set ordered by the natural order of its elements.
     */
    public ShortTreeSet() {
        this((ShortComparator) null);
    }

    /**
     * Creates an empty set ordered by {@code comparator}.
     *
     * @param comparator the element order, or {@code null} for the natural order
     */
    public ShortTreeSet(ShortComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a set containing the elements of {@code values}, ordered by their natural order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public ShortTreeSet(ShortCollection values) {
        this();
        values.forEach(this::add);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(short value) {
        var page = leaf(value);
        return search(page, page.count, value) >= 0;
    }

    @Override
    public boolean add(short value) {
        var page = leaf(value);
        int node = search(page, page.count, value);
        if (node >= 0) {
            return false;
        }
        insert(page, ~node, value);
        return true;
    }

    @Override
    public boolean removeValue(short value) {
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
    public short firstShort() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public short lastShort() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public short removeFirstShort() {
        short value = firstShort();
        tree.removeAt(tree.first, 0);
        size--;
        return value;
    }

    @Override
    public short removeLastShort() {
        short value = lastShort();
        tree.removeAt(tree.last, tree.last.count - 1);
        size--;
        return value;
    }

    @Override
    public short floor(short value, short fallback) {
        return bound(value, true, true, fallback);
    }

    @Override
    public short ceiling(short value, short fallback) {
        return bound(value, false, true, fallback);
    }

    @Override
    public short lower(short value, short fallback) {
        return bound(value, true, false, fallback);
    }

    @Override
    public short higher(short value, short fallback) {
        return bound(value, false, false, fallback);
    }

    @Override
    public ShortComparator comparator() {
        return comparator;
    }

    @Override
    public ShortSortedSet reversed() {
        return new Reversed();
    }

    @Override
    public ShortIterator iterator() {
        return new Iter(false);
    }

    @Override
    public void forEach(ShortConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i]);
            }
        }
    }

    @Override
    public boolean forEachWhile(ShortPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(ShortPredicate action, boolean descending) {
        var cursor = new Iter(descending);
        while (cursor.hasNext()) {
            if (!action.test(cursor.nextShort())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(ShortPredicate filter) {
        int before = size;
        var iterator = new Iter(false);
        while (iterator.hasNext()) {
            if (filter.test(iterator.nextShort())) {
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
    public short[] toShortArray() {
        return toArray(false);
    }

    @Override
    public Set<Short> asSet() {
        return new ShortSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof ShortSet other && size() == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int[] h = { 0 };
        forEach(v -> h[0] += Short.hashCode(v));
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
                        action.accept(cursor.nextShort());
                        return true;
                    }

                },
                false);
    }

    private short[] toArray(boolean descending) {
        short[] array = new short[size];
        int i = 0;
        var iterator = new Iter(descending);
        while (iterator.hasNext()) {
            array[i++] = iterator.nextShort();
        }
        return array;
    }

    private Page<short[], Void> leaf(short key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<short[], Void> page, int count, short key) {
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

    private void insert(Page<short[], Void> page, int i, short key) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        tree.inserted(page, i);
        size++;
    }

    private short bound(short key, boolean floor, boolean inclusive, short fallback) {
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

    private final class Iter extends BPlusTree.Traversal<short[], Void> implements ShortIterator {

        Iter(boolean descending) {
            super(ShortTreeSet.this.tree, descending);
        }

        @Override
        public short nextShort() {
            return advance().keys[slot];
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements ShortSortedSet {

        @Override
        public int size() {
            return ShortTreeSet.this.size();
        }

        @Override
        public boolean contains(short value) {
            return ShortTreeSet.this.contains(value);
        }

        @Override
        public boolean add(short value) {
            return ShortTreeSet.this.add(value);
        }

        @Override
        public boolean removeValue(short value) {
            return ShortTreeSet.this.removeValue(value);
        }

        @Override
        public void clear() {
            ShortTreeSet.this.clear();
        }

        @Override
        public boolean removeIf(ShortPredicate filter) {
            return ShortTreeSet.this.removeIf(filter);
        }

        @Override
        public ShortIterator iterator() {
            return new Iter(true);
        }

        @Override
        public void forEach(ShortConsumer action) {
            for (var page = tree.last; page != null; page = page.previous) {
                for (int i = page.count - 1; i >= 0; i--) {
                    action.accept(page.keys[i]);
                }
            }
        }

        @Override
        public boolean forEachWhile(ShortPredicate action) {
            return ShortTreeSet.this.forEachWhile(action, true);
        }

        @Override
        public IntStream intStream() {
            return ShortTreeSet.this.stream(true);
        }

        @Override
        public short[] toShortArray() {
            return ShortTreeSet.this.toArray(true);
        }

        @Override
        public Set<Short> asSet() {
            return new ShortSetView(this);
        }

        @Override
        public short firstShort() {
            return ShortTreeSet.this.lastShort();
        }

        @Override
        public short lastShort() {
            return ShortTreeSet.this.firstShort();
        }

        @Override
        public short removeFirstShort() {
            return ShortTreeSet.this.removeLastShort();
        }

        @Override
        public short removeLastShort() {
            return ShortTreeSet.this.removeFirstShort();
        }

        @Override
        public short floor(short value, short fallback) {
            return ShortTreeSet.this.ceiling(value, fallback);
        }

        @Override
        public short ceiling(short value, short fallback) {
            return ShortTreeSet.this.floor(value, fallback);
        }

        @Override
        public short lower(short value, short fallback) {
            return ShortTreeSet.this.higher(value, fallback);
        }

        @Override
        public short higher(short value, short fallback) {
            return ShortTreeSet.this.lower(value, fallback);
        }

        @Override
        public ShortComparator comparator() {
            return comparator == null ? (a, b) -> Short.compare(b, a) : comparator.reversed();
        }

        @Override
        public ShortSortedSet reversed() {
            return ShortTreeSet.this;
        }

        @Override
        public boolean equals(Object o) {
            return o == this || o instanceof ShortSet other && size() == other.size() && forEachWhile(other::contains);
        }

        @Override
        public int hashCode() {
            int[] h = { 0 };
            forEach(v -> h[0] += Short.hashCode(v));
            return h[0];
        }

        @Override
        public String toString() {
            return Contracts.toString(this);
        }

    }

}
