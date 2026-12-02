/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.bytes;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.collection.bytes.ByteIterator;
import com.cleanroommc.vectra.api.function.ByteComparator;
import com.cleanroommc.vectra.api.function.ByteConsumer;
import com.cleanroommc.vectra.api.function.BytePredicate;
import com.cleanroommc.vectra.api.set.bytes.ByteSet;
import com.cleanroommc.vectra.api.set.bytes.ByteSortedSet;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.bytes.ByteSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link ByteSortedSet} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link ByteHashSet} for unordered membership tests.
 *
 * <p>Elements follow their natural order or the order of a comparator given at construction. Modifying the set other
 * than through the active iterator while iterating is undefined.
 */
public final class ByteTreeSet implements ByteSortedSet {

    private final ByteComparator comparator;
    private final BPlusTree<byte[], Void> tree = new BPlusTree<>(byte[]::new, null, 128, 32);

    private int size;

    /**
     * Creates an empty set ordered by the natural order of its elements.
     */
    public ByteTreeSet() {
        this((ByteComparator) null);
    }

    /**
     * Creates an empty set ordered by {@code comparator}.
     *
     * @param comparator the element order, or {@code null} for the natural order
     */
    public ByteTreeSet(ByteComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a set containing the elements of {@code values}, ordered by their natural order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public ByteTreeSet(ByteCollection values) {
        this();
        values.forEach(this::add);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(byte value) {
        var page = leaf(value);
        return search(page, page.count, value) >= 0;
    }

    @Override
    public boolean add(byte value) {
        var page = leaf(value);
        int node = search(page, page.count, value);
        if (node >= 0) {
            return false;
        }
        insert(page, ~node, value);
        return true;
    }

    @Override
    public boolean removeValue(byte value) {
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
    public byte firstByte() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public byte lastByte() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public byte removeFirstByte() {
        byte value = firstByte();
        tree.removeAt(tree.first, 0);
        size--;
        return value;
    }

    @Override
    public byte removeLastByte() {
        byte value = lastByte();
        tree.removeAt(tree.last, tree.last.count - 1);
        size--;
        return value;
    }

    @Override
    public byte floor(byte value, byte fallback) {
        return bound(value, true, true, fallback);
    }

    @Override
    public byte ceiling(byte value, byte fallback) {
        return bound(value, false, true, fallback);
    }

    @Override
    public byte lower(byte value, byte fallback) {
        return bound(value, true, false, fallback);
    }

    @Override
    public byte higher(byte value, byte fallback) {
        return bound(value, false, false, fallback);
    }

    @Override
    public ByteComparator comparator() {
        return comparator;
    }

    @Override
    public ByteSortedSet reversed() {
        return new Reversed();
    }

    @Override
    public ByteIterator iterator() {
        return new Iter(false);
    }

    @Override
    public void forEach(ByteConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i]);
            }
        }
    }

    @Override
    public boolean forEachWhile(BytePredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(BytePredicate action, boolean descending) {
        var cursor = new Iter(descending);
        while (cursor.hasNext()) {
            if (!action.test(cursor.nextByte())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(BytePredicate filter) {
        int before = size;
        var iterator = new Iter(false);
        while (iterator.hasNext()) {
            if (filter.test(iterator.nextByte())) {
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
    public byte[] toByteArray() {
        return toArray(false);
    }

    @Override
    public Set<Byte> asSet() {
        return new ByteSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof ByteSet other && size() == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int[] h = { 0 };
        forEach(v -> h[0] += Byte.hashCode(v));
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
                        action.accept(cursor.nextByte());
                        return true;
                    }

                },
                false);
    }

    private byte[] toArray(boolean descending) {
        byte[] array = new byte[size];
        int i = 0;
        var iterator = new Iter(descending);
        while (iterator.hasNext()) {
            array[i++] = iterator.nextByte();
        }
        return array;
    }

    private Page<byte[], Void> leaf(byte key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<byte[], Void> page, int count, byte key) {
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

    private void insert(Page<byte[], Void> page, int i, byte key) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        tree.inserted(page, i);
        size++;
    }

    private byte bound(byte key, boolean floor, boolean inclusive, byte fallback) {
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

    private final class Iter extends BPlusTree.Traversal<byte[], Void> implements ByteIterator {

        Iter(boolean descending) {
            super(ByteTreeSet.this.tree, descending);
        }

        @Override
        public byte nextByte() {
            return advance().keys[slot];
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements ByteSortedSet {

        @Override
        public int size() {
            return ByteTreeSet.this.size();
        }

        @Override
        public boolean contains(byte value) {
            return ByteTreeSet.this.contains(value);
        }

        @Override
        public boolean add(byte value) {
            return ByteTreeSet.this.add(value);
        }

        @Override
        public boolean removeValue(byte value) {
            return ByteTreeSet.this.removeValue(value);
        }

        @Override
        public void clear() {
            ByteTreeSet.this.clear();
        }

        @Override
        public boolean removeIf(BytePredicate filter) {
            return ByteTreeSet.this.removeIf(filter);
        }

        @Override
        public ByteIterator iterator() {
            return new Iter(true);
        }

        @Override
        public void forEach(ByteConsumer action) {
            for (var page = tree.last; page != null; page = page.previous) {
                for (int i = page.count - 1; i >= 0; i--) {
                    action.accept(page.keys[i]);
                }
            }
        }

        @Override
        public boolean forEachWhile(BytePredicate action) {
            return ByteTreeSet.this.forEachWhile(action, true);
        }

        @Override
        public IntStream intStream() {
            return ByteTreeSet.this.stream(true);
        }

        @Override
        public byte[] toByteArray() {
            return ByteTreeSet.this.toArray(true);
        }

        @Override
        public Set<Byte> asSet() {
            return new ByteSetView(this);
        }

        @Override
        public byte firstByte() {
            return ByteTreeSet.this.lastByte();
        }

        @Override
        public byte lastByte() {
            return ByteTreeSet.this.firstByte();
        }

        @Override
        public byte removeFirstByte() {
            return ByteTreeSet.this.removeLastByte();
        }

        @Override
        public byte removeLastByte() {
            return ByteTreeSet.this.removeFirstByte();
        }

        @Override
        public byte floor(byte value, byte fallback) {
            return ByteTreeSet.this.ceiling(value, fallback);
        }

        @Override
        public byte ceiling(byte value, byte fallback) {
            return ByteTreeSet.this.floor(value, fallback);
        }

        @Override
        public byte lower(byte value, byte fallback) {
            return ByteTreeSet.this.higher(value, fallback);
        }

        @Override
        public byte higher(byte value, byte fallback) {
            return ByteTreeSet.this.lower(value, fallback);
        }

        @Override
        public ByteComparator comparator() {
            return comparator == null ? (a, b) -> Byte.compare(b, a) : comparator.reversed();
        }

        @Override
        public ByteSortedSet reversed() {
            return ByteTreeSet.this;
        }

        @Override
        public boolean equals(Object o) {
            return o == this || o instanceof ByteSet other && size() == other.size() && forEachWhile(other::contains);
        }

        @Override
        public int hashCode() {
            int[] h = { 0 };
            forEach(v -> h[0] += Byte.hashCode(v));
            return h[0];
        }

        @Override
        public String toString() {
            return Contracts.toString(this);
        }

    }

}
