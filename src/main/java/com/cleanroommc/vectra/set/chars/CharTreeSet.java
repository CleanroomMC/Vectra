/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.chars;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.collection.chars.CharIterator;
import com.cleanroommc.vectra.api.function.CharComparator;
import com.cleanroommc.vectra.api.function.CharConsumer;
import com.cleanroommc.vectra.api.function.CharPredicate;
import com.cleanroommc.vectra.api.set.chars.CharSet;
import com.cleanroommc.vectra.api.set.chars.CharSortedSet;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.chars.CharSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link CharSortedSet} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link CharHashSet} for unordered membership tests.
 *
 * <p>Elements follow their natural order or the order of a comparator given at construction. Modifying the set other
 * than through the active iterator while iterating is undefined.
 */
public final class CharTreeSet implements CharSortedSet {

    private final CharComparator comparator;
    private final BPlusTree<char[], Void> tree = new BPlusTree<>(char[]::new, null, 128, 32);

    private int size;

    /**
     * Creates an empty set ordered by the natural order of its elements.
     */
    public CharTreeSet() {
        this((CharComparator) null);
    }

    /**
     * Creates an empty set ordered by {@code comparator}.
     *
     * @param comparator the element order, or {@code null} for the natural order
     */
    public CharTreeSet(CharComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a set containing the elements of {@code values}, ordered by their natural order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public CharTreeSet(CharCollection values) {
        this();
        values.forEach(this::add);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(char value) {
        var page = leaf(value);
        return search(page, page.count, value) >= 0;
    }

    @Override
    public boolean add(char value) {
        var page = leaf(value);
        int node = search(page, page.count, value);
        if (node >= 0) {
            return false;
        }
        insert(page, ~node, value);
        return true;
    }

    @Override
    public boolean removeValue(char value) {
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
    public char firstChar() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public char lastChar() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public char removeFirstChar() {
        char value = firstChar();
        tree.removeAt(tree.first, 0);
        size--;
        return value;
    }

    @Override
    public char removeLastChar() {
        char value = lastChar();
        tree.removeAt(tree.last, tree.last.count - 1);
        size--;
        return value;
    }

    @Override
    public char floor(char value, char fallback) {
        return bound(value, true, true, fallback);
    }

    @Override
    public char ceiling(char value, char fallback) {
        return bound(value, false, true, fallback);
    }

    @Override
    public char lower(char value, char fallback) {
        return bound(value, true, false, fallback);
    }

    @Override
    public char higher(char value, char fallback) {
        return bound(value, false, false, fallback);
    }

    @Override
    public CharComparator comparator() {
        return comparator;
    }

    @Override
    public CharSortedSet reversed() {
        return new Reversed();
    }

    @Override
    public CharIterator iterator() {
        return new Iter(false);
    }

    @Override
    public void forEach(CharConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i]);
            }
        }
    }

    @Override
    public boolean forEachWhile(CharPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(CharPredicate action, boolean descending) {
        var cursor = new Iter(descending);
        while (cursor.hasNext()) {
            if (!action.test(cursor.nextChar())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(CharPredicate filter) {
        int before = size;
        var iterator = new Iter(false);
        while (iterator.hasNext()) {
            if (filter.test(iterator.nextChar())) {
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
    public char[] toCharArray() {
        return toArray(false);
    }

    @Override
    public Set<Character> asSet() {
        return new CharSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof CharSet other && size() == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int[] h = { 0 };
        forEach(v -> h[0] += Character.hashCode(v));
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
                        action.accept(cursor.nextChar());
                        return true;
                    }

                },
                false);
    }

    private char[] toArray(boolean descending) {
        char[] array = new char[size];
        int i = 0;
        var iterator = new Iter(descending);
        while (iterator.hasNext()) {
            array[i++] = iterator.nextChar();
        }
        return array;
    }

    private Page<char[], Void> leaf(char key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<char[], Void> page, int count, char key) {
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

    private void insert(Page<char[], Void> page, int i, char key) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        tree.inserted(page, i);
        size++;
    }

    private char bound(char key, boolean floor, boolean inclusive, char fallback) {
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

    private final class Iter extends BPlusTree.Traversal<char[], Void> implements CharIterator {

        Iter(boolean descending) {
            super(CharTreeSet.this.tree, descending);
        }

        @Override
        public char nextChar() {
            return advance().keys[slot];
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements CharSortedSet {

        @Override
        public int size() {
            return CharTreeSet.this.size();
        }

        @Override
        public boolean contains(char value) {
            return CharTreeSet.this.contains(value);
        }

        @Override
        public boolean add(char value) {
            return CharTreeSet.this.add(value);
        }

        @Override
        public boolean removeValue(char value) {
            return CharTreeSet.this.removeValue(value);
        }

        @Override
        public void clear() {
            CharTreeSet.this.clear();
        }

        @Override
        public boolean removeIf(CharPredicate filter) {
            return CharTreeSet.this.removeIf(filter);
        }

        @Override
        public CharIterator iterator() {
            return new Iter(true);
        }

        @Override
        public void forEach(CharConsumer action) {
            for (var page = tree.last; page != null; page = page.previous) {
                for (int i = page.count - 1; i >= 0; i--) {
                    action.accept(page.keys[i]);
                }
            }
        }

        @Override
        public boolean forEachWhile(CharPredicate action) {
            return CharTreeSet.this.forEachWhile(action, true);
        }

        @Override
        public IntStream intStream() {
            return CharTreeSet.this.stream(true);
        }

        @Override
        public char[] toCharArray() {
            return CharTreeSet.this.toArray(true);
        }

        @Override
        public Set<Character> asSet() {
            return new CharSetView(this);
        }

        @Override
        public char firstChar() {
            return CharTreeSet.this.lastChar();
        }

        @Override
        public char lastChar() {
            return CharTreeSet.this.firstChar();
        }

        @Override
        public char removeFirstChar() {
            return CharTreeSet.this.removeLastChar();
        }

        @Override
        public char removeLastChar() {
            return CharTreeSet.this.removeFirstChar();
        }

        @Override
        public char floor(char value, char fallback) {
            return CharTreeSet.this.ceiling(value, fallback);
        }

        @Override
        public char ceiling(char value, char fallback) {
            return CharTreeSet.this.floor(value, fallback);
        }

        @Override
        public char lower(char value, char fallback) {
            return CharTreeSet.this.higher(value, fallback);
        }

        @Override
        public char higher(char value, char fallback) {
            return CharTreeSet.this.lower(value, fallback);
        }

        @Override
        public CharComparator comparator() {
            return comparator == null ? (a, b) -> Character.compare(b, a) : comparator.reversed();
        }

        @Override
        public CharSortedSet reversed() {
            return CharTreeSet.this;
        }

        @Override
        public boolean equals(Object o) {
            return o == this || o instanceof CharSet other && size() == other.size() && forEachWhile(other::contains);
        }

        @Override
        public int hashCode() {
            int[] h = { 0 };
            forEach(v -> h[0] += Character.hashCode(v));
            return h[0];
        }

        @Override
        public String toString() {
            return Contracts.toString(this);
        }

    }

}
