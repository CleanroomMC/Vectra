/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.longs;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.collection.longs.LongIterator;
import com.cleanroommc.vectra.api.function.LongComparator;
import com.cleanroommc.vectra.api.set.longs.LongSet;
import com.cleanroommc.vectra.api.set.longs.LongSortedSet;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.longs.LongSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import java.util.stream.LongStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link LongSortedSet} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link LongHashSet} for unordered membership tests.
 *
 * <p>Elements follow their natural order or the order of a comparator given at construction. Modifying the set other
 * than through the active iterator while iterating is undefined.
 */
public final class LongTreeSet implements LongSortedSet {

    private final LongComparator comparator;
    private final BPlusTree<long[], Void> tree = new BPlusTree<>(long[]::new, null, 128, 32);

    private int size;

    /**
     * Creates an empty set ordered by the natural order of its elements.
     */
    public LongTreeSet() {
        this((LongComparator) null);
    }

    /**
     * Creates an empty set ordered by {@code comparator}.
     *
     * @param comparator the element order, or {@code null} for the natural order
     */
    public LongTreeSet(LongComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a set containing the elements of {@code values}, ordered by their natural order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public LongTreeSet(LongCollection values) {
        this();
        values.forEach(this::add);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(long value) {
        var page = leaf(value);
        return search(page, page.count, value) >= 0;
    }

    @Override
    public boolean add(long value) {
        var page = leaf(value);
        int node = search(page, page.count, value);
        if (node >= 0) {
            return false;
        }
        insert(page, ~node, value);
        return true;
    }

    @Override
    public boolean removeValue(long value) {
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
    public long firstLong() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public long lastLong() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public long removeFirstLong() {
        long value = firstLong();
        tree.removeAt(tree.first, 0);
        size--;
        return value;
    }

    @Override
    public long removeLastLong() {
        long value = lastLong();
        tree.removeAt(tree.last, tree.last.count - 1);
        size--;
        return value;
    }

    @Override
    public long floor(long value, long fallback) {
        return bound(value, true, true, fallback);
    }

    @Override
    public long ceiling(long value, long fallback) {
        return bound(value, false, true, fallback);
    }

    @Override
    public long lower(long value, long fallback) {
        return bound(value, true, false, fallback);
    }

    @Override
    public long higher(long value, long fallback) {
        return bound(value, false, false, fallback);
    }

    @Override
    public LongComparator comparator() {
        return comparator;
    }

    @Override
    public LongSortedSet reversed() {
        return new Reversed();
    }

    @Override
    public LongIterator iterator() {
        return new Iter(false);
    }

    @Override
    public void forEach(LongConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i]);
            }
        }
    }

    @Override
    public boolean forEachWhile(LongPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(LongPredicate action, boolean descending) {
        var cursor = new Iter(descending);
        while (cursor.hasNext()) {
            if (!action.test(cursor.nextLong())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(LongPredicate filter) {
        int before = size;
        var iterator = new Iter(false);
        while (iterator.hasNext()) {
            if (filter.test(iterator.nextLong())) {
                iterator.remove();
            }
        }
        return size != before;
    }

    @Override
    public LongStream longStream() {
        return stream(false);
    }

    @Override
    public long[] toLongArray() {
        return toArray(false);
    }

    @Override
    public Set<Long> asSet() {
        return new LongSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof LongSet other && size() == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int[] h = { 0 };
        forEach(v -> h[0] += Long.hashCode(v));
        return h[0];
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private LongStream stream(boolean descending) {
        return StreamSupport.longStream(new Spliterators.AbstractLongSpliterator(size,
                        Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.SIZED) {

                    private final Iter cursor = new Iter(descending);

                    @Override
                    public boolean tryAdvance(LongConsumer action) {
                        if (!cursor.hasNext()) {
                            return false;
                        }
                        action.accept(cursor.nextLong());
                        return true;
                    }

                },
                false);
    }

    private long[] toArray(boolean descending) {
        long[] array = new long[size];
        int i = 0;
        var iterator = new Iter(descending);
        while (iterator.hasNext()) {
            array[i++] = iterator.nextLong();
        }
        return array;
    }

    private Page<long[], Void> leaf(long key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<long[], Void> page, int count, long key) {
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

    private void insert(Page<long[], Void> page, int i, long key) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        tree.inserted(page, i);
        size++;
    }

    private long bound(long key, boolean floor, boolean inclusive, long fallback) {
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

    private final class Iter extends BPlusTree.Traversal<long[], Void> implements LongIterator {

        Iter(boolean descending) {
            super(LongTreeSet.this.tree, descending);
        }

        @Override
        public long nextLong() {
            return advance().keys[slot];
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements LongSortedSet {

        @Override
        public int size() {
            return LongTreeSet.this.size();
        }

        @Override
        public boolean contains(long value) {
            return LongTreeSet.this.contains(value);
        }

        @Override
        public boolean add(long value) {
            return LongTreeSet.this.add(value);
        }

        @Override
        public boolean removeValue(long value) {
            return LongTreeSet.this.removeValue(value);
        }

        @Override
        public void clear() {
            LongTreeSet.this.clear();
        }

        @Override
        public boolean removeIf(LongPredicate filter) {
            return LongTreeSet.this.removeIf(filter);
        }

        @Override
        public LongIterator iterator() {
            return new Iter(true);
        }

        @Override
        public void forEach(LongConsumer action) {
            for (var page = tree.last; page != null; page = page.previous) {
                for (int i = page.count - 1; i >= 0; i--) {
                    action.accept(page.keys[i]);
                }
            }
        }

        @Override
        public boolean forEachWhile(LongPredicate action) {
            return LongTreeSet.this.forEachWhile(action, true);
        }

        @Override
        public LongStream longStream() {
            return LongTreeSet.this.stream(true);
        }

        @Override
        public long[] toLongArray() {
            return LongTreeSet.this.toArray(true);
        }

        @Override
        public Set<Long> asSet() {
            return new LongSetView(this);
        }

        @Override
        public long firstLong() {
            return LongTreeSet.this.lastLong();
        }

        @Override
        public long lastLong() {
            return LongTreeSet.this.firstLong();
        }

        @Override
        public long removeFirstLong() {
            return LongTreeSet.this.removeLastLong();
        }

        @Override
        public long removeLastLong() {
            return LongTreeSet.this.removeFirstLong();
        }

        @Override
        public long floor(long value, long fallback) {
            return LongTreeSet.this.ceiling(value, fallback);
        }

        @Override
        public long ceiling(long value, long fallback) {
            return LongTreeSet.this.floor(value, fallback);
        }

        @Override
        public long lower(long value, long fallback) {
            return LongTreeSet.this.higher(value, fallback);
        }

        @Override
        public long higher(long value, long fallback) {
            return LongTreeSet.this.lower(value, fallback);
        }

        @Override
        public LongComparator comparator() {
            return comparator == null ? (a, b) -> Long.compare(b, a) : comparator.reversed();
        }

        @Override
        public LongSortedSet reversed() {
            return LongTreeSet.this;
        }

        @Override
        public boolean equals(Object o) {
            return o == this || o instanceof LongSet other && size() == other.size() && forEachWhile(other::contains);
        }

        @Override
        public int hashCode() {
            int[] h = { 0 };
            forEach(v -> h[0] += Long.hashCode(v));
            return h[0];
        }

        @Override
        public String toString() {
            return Contracts.toString(this);
        }

    }

}
