/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.chars;

import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharCharConsumer;
import com.cleanroommc.vectra.api.function.CharCharPredicate;
import com.cleanroommc.vectra.api.function.CharComparator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.map.chars.Char2CharCursor;
import com.cleanroommc.vectra.api.map.chars.Char2CharMap;
import com.cleanroommc.vectra.api.map.chars.Char2CharSortedMap;
import com.cleanroommc.vectra.internal.BPlusTree;
import com.cleanroommc.vectra.internal.BPlusTree.Page;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.view.chars.Char2CharMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * B+ tree {@link Char2CharSortedMap} for sorted scans and neighbor searches. Iteration walks linked leaves.
 * Lookups, inserts and removals take O(log n) time. Prefer {@link Char2CharHashMap} for exact lookups
 * when key order does not matter.
 *
 * <p>Keys follow their natural order or the order of a comparator given at construction. Modifying the map other than
 * through the active cursor while iterating, or from inside a mapping function, is undefined.
 */
public final class Char2CharTreeMap implements Char2CharSortedMap {

    private final CharComparator comparator;
    private final BPlusTree<char[], char[]> tree = new BPlusTree<>(char[]::new, char[]::new, 128, 32);

    private int size;

    /**
     * Creates an empty map ordered by the natural order of its keys.
     */
    public Char2CharTreeMap() {
        this((CharComparator) null);
    }

    /**
     * Creates an empty map ordered by {@code comparator}.
     *
     * @param comparator the key order, or {@code null} for the natural order
     */
    public Char2CharTreeMap(CharComparator comparator) {
        this.comparator = comparator;
    }

    /**
     * Creates a map containing the entries of {@code map}, ordered by the natural order of its keys.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Char2CharTreeMap(Char2CharMap map) {
        this();
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public char get(char key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? 0 : page.values[node];
    }

    @Override
    public char getOrDefault(char key, char fallback) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? fallback : page.values[node];
    }

    @Override
    public OptionalInt getOptional(char key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        return node < 0 ? OptionalInt.empty() : OptionalInt.of(page.values[node]);
    }

    @Override
    public boolean containsKey(char key) {
        var page = leaf(key);
        return search(page, page.count, key) >= 0;
    }

    @Override
    public boolean containsValue(char value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public char put(char key, char value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            char old = page.values[node];
            page.values[node] = value;
            return old;
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public char putIfAbsent(char key, char value) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        insert(page, ~node, key, value);
        return 0;
    }

    @Override
    public char remove(char key) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        char old = page.values[node];
        tree.removeAt(page, node);
        size--;
        return old;
    }

    @Override
    public char addAndGet(char key, char delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] += delta;
        }
        insert(page, ~node, key, delta);
        return delta;
    }

    @Override
    public char getAndAdd(char key, char delta) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            char old = page.values[node];
            page.values[node] = (char) (old + delta);
            return old;
        }
        insert(page, ~node, key, delta);
        return 0;
    }

    @Override
    public char updateAndGet(char key, CharUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = update.applyAsChar(page.values[node]);
        }
        char value = update.applyAsChar((char) 0);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public char getAndUpdate(char key, CharUnaryOperator update) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            char old = page.values[node];
            page.values[node] = update.applyAsChar(old);
            return old;
        }
        insert(page, ~node, key, update.applyAsChar((char) 0));
        return 0;
    }

    @Override
    public char computeIfAbsent(char key, CharUnaryOperator mapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node];
        }
        char value = mapping.applyAsChar(key);
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public char computeIfPresent(char key, CharBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node < 0) {
            return 0;
        }
        return page.values[node] = remapping.applyAsChar(key, page.values[node]);
    }

    @Override
    public char merge(char key, char value, CharBinaryOperator remapping) {
        var page = leaf(key);
        int node = search(page, page.count, key);
        if (node >= 0) {
            return page.values[node] = remapping.applyAsChar(page.values[node], value);
        }
        insert(page, ~node, key, value);
        return value;
    }

    @Override
    public void forEach(CharCharConsumer action) {
        for (var page = tree.first; page != null; page = page.next) {
            for (int i = 0; i < page.count; i++) {
                action.accept(page.keys[i], page.values[i]);
            }
        }
    }

    @Override
    public boolean removeIf(CharCharPredicate filter) {
        int before = size;
        for (Char2CharCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Character, Character> asMap() {
        return new Char2CharMapView(this);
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

    @Override
    public void clear() {
        if (size != 0) {
            tree.clear();
            size = 0;
        }
    }

    @Override
    public boolean forEachWhile(CharCharPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(CharCharPredicate action, boolean descending) {
        var cursor = new Cursor(descending);
        while (cursor.hasNext()) {
            cursor.next();
            if (!action.test(cursor.key(), cursor.value())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public IntStream keyStream() {
        return keyStream(false);
    }

    private IntStream keyStream(boolean descending) {
        return StreamSupport.intStream(new Spliterators.AbstractIntSpliterator(size,
                        Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.SIZED) {

                    private final Cursor cursor = new Cursor(descending);

                    @Override
                    public boolean tryAdvance(IntConsumer action) {
                        if (!cursor.hasNext()) {
                            return false;
                        }
                        cursor.next();
                        action.accept(cursor.key());
                        return true;
                    }

                },
                false);
    }

    @Override
    public IntStream valueStream() {
        return valueStream(false);
    }

    private IntStream valueStream(boolean descending) {
        return StreamSupport.intStream(new Spliterators.AbstractIntSpliterator(size,
                        Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.SIZED) {

                    private final Cursor cursor = new Cursor(descending);

                    @Override
                    public boolean tryAdvance(IntConsumer action) {
                        if (!cursor.hasNext()) {
                            return false;
                        }
                        cursor.next();
                        action.accept(cursor.value());
                        return true;
                    }

                },
                false);
    }

    @Override
    public Char2CharCursor cursor() {
        return new Cursor(false);
    }

    @Override
    public char firstKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.first.keys[0];
    }

    @Override
    public char lastKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return tree.last.keys[tree.last.count - 1];
    }

    @Override
    public char floorKey(char key, char fallback) {
        return bound(key, true, true, fallback);
    }

    @Override
    public char ceilingKey(char key, char fallback) {
        return bound(key, false, true, fallback);
    }

    @Override
    public char lowerKey(char key, char fallback) {
        return bound(key, true, false, fallback);
    }

    @Override
    public char higherKey(char key, char fallback) {
        return bound(key, false, false, fallback);
    }

    @Override
    public CharComparator comparator() {
        return comparator;
    }

    @Override
    public Char2CharSortedMap reversed() {
        return new Reversed();
    }

    private Page<char[], char[]> leaf(char key) {
        var page = tree.root;
        while (page.children != null) {
            int i = search(page, page.count - 1, key);
            page = page.children[i < 0 ? ~i : i];
        }
        return page;
    }

    private int search(Page<char[], char[]> page, int count, char key) {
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

    private void insert(Page<char[], char[]> page, int i, char key, char value) {
        page.copy(i, page, i + 1, page.count - i);
        page.keys[i] = key;
        page.values[i] = value;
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

    private final class Cursor extends BPlusTree.Traversal<char[], char[]> implements Char2CharCursor {

        Cursor(boolean descending) {
            super(Char2CharTreeMap.this.tree, descending);
        }

        @Override
        public void next() {
            advance();
        }

        @Override
        public char key() {
            return current().keys[slot];
        }

        @Override
        public char value() {
            return current().values[slot];
        }

        @Override
        public void value(char value) {
            current().values[slot] = value;
        }

        @Override
        public void remove() {
            removeCurrent();
            size--;
        }

    }

    private final class Reversed implements Char2CharSortedMap {

        @Override
        public int size() {
            return Char2CharTreeMap.this.size();
        }

        @Override
        public char get(char key) {
            return Char2CharTreeMap.this.get(key);
        }

        @Override
        public char getOrDefault(char key, char fallback) {
            return Char2CharTreeMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(char key) {
            return Char2CharTreeMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(char key) {
            return Char2CharTreeMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(char value) {
            return Char2CharTreeMap.this.containsValue(value);
        }

        @Override
        public char put(char key, char value) {
            return Char2CharTreeMap.this.put(key, value);
        }

        @Override
        public char putIfAbsent(char key, char value) {
            return Char2CharTreeMap.this.putIfAbsent(key, value);
        }

        @Override
        public char remove(char key) {
            return Char2CharTreeMap.this.remove(key);
        }

        @Override
        public void clear() {
            Char2CharTreeMap.this.clear();
        }

        @Override
        public char addAndGet(char key, char delta) {
            return Char2CharTreeMap.this.addAndGet(key, delta);
        }

        @Override
        public char getAndAdd(char key, char delta) {
            return Char2CharTreeMap.this.getAndAdd(key, delta);
        }

        @Override
        public char updateAndGet(char key, CharUnaryOperator update) {
            return Char2CharTreeMap.this.updateAndGet(key, update);
        }

        @Override
        public char getAndUpdate(char key, CharUnaryOperator update) {
            return Char2CharTreeMap.this.getAndUpdate(key, update);
        }

        @Override
        public char computeIfAbsent(char key, CharUnaryOperator mapping) {
            return Char2CharTreeMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public char computeIfPresent(char key, CharBinaryOperator remapping) {
            return Char2CharTreeMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public char merge(char key, char value, CharBinaryOperator remapping) {
            return Char2CharTreeMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(CharCharPredicate filter) {
            return Char2CharTreeMap.this.removeIf(filter);
        }

        @Override
        public void forEach(CharCharConsumer action) {
            Char2CharTreeMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(CharCharPredicate action) {
            return Char2CharTreeMap.this.forEachWhile(action, true);
        }

        @Override
        public IntStream keyStream() {
            return Char2CharTreeMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Char2CharTreeMap.this.valueStream(true);
        }

        @Override
        public Char2CharCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Character, Character> asMap() {
            return new Char2CharMapView(this);
        }

        @Override
        public char firstKey() {
            return Char2CharTreeMap.this.lastKey();
        }

        @Override
        public char lastKey() {
            return Char2CharTreeMap.this.firstKey();
        }

        @Override
        public char floorKey(char key, char fallback) {
            return Char2CharTreeMap.this.ceilingKey(key, fallback);
        }

        @Override
        public char ceilingKey(char key, char fallback) {
            return Char2CharTreeMap.this.floorKey(key, fallback);
        }

        @Override
        public char lowerKey(char key, char fallback) {
            return Char2CharTreeMap.this.higherKey(key, fallback);
        }

        @Override
        public char higherKey(char key, char fallback) {
            return Char2CharTreeMap.this.lowerKey(key, fallback);
        }

        @Override
        public CharComparator comparator() {
            return comparator == null ? (a, b) -> Character.compare(b, a) : comparator.reversed();
        }

        @Override
        public Char2CharSortedMap reversed() {
            return Char2CharTreeMap.this;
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
