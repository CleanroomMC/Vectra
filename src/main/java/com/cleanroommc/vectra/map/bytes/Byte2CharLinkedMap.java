/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.bytes;

import com.cleanroommc.vectra.api.function.ByteCharConsumer;
import com.cleanroommc.vectra.api.function.ByteCharPredicate;
import com.cleanroommc.vectra.api.function.ByteCharToCharFunction;
import com.cleanroommc.vectra.api.function.ByteToCharFunction;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2CharCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2CharMap;
import com.cleanroommc.vectra.api.map.bytes.Byte2CharOrderedMap;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.bytes.Byte2CharMapView;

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
 * {@link Byte2CharHashMap} that keeps insertion order, like {@link java.util.LinkedHashMap}. An array lists the slots in
 * insertion order and each slot records its place in it, so cursors, streams and {@code forEach} walk that array
 * instead of chasing links.
 * Putting a present key keeps its position.
 *
 * <p>{@link #moveToFirst} and {@link #moveToLast} reorder an entry, which is enough to run an LRU cache.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Byte2CharLinkedMap implements Byte2CharOrderedMap, Trimmable {

    private byte[] keys;
    private char[] values;

    // Index of each slot's entry in order
    private int[] ranks;

    // Slots in encounter order from head to tail, exclusive, with -1 where an entry left. Both ends hold an entry.
    private int[] order;
    private int head;
    private int tail;
    private int size;
    private boolean containsZero;

    /**
     * Creates an empty map.
     */
    public Byte2CharLinkedMap() {
        keys = new byte[Linear.DEFAULT_CAPACITY + 1];
        values = new char[Linear.DEFAULT_CAPACITY + 1];
        ranks = new int[Linear.DEFAULT_CAPACITY + 1];
        order = new int[Linear.DEFAULT_CAPACITY];
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before it resizes.
     *
     * <p>An {@code expectedSize} of 0 defers allocation to the first insertion.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public Byte2CharLinkedMap(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            keys = new byte[capacity + 1];
            values = new char[capacity + 1];
            ranks = new int[capacity + 1];
            order = new int[expectedSize];
        } else {
            keys = SharedArrays.BYTES_2;
            values = SharedArrays.CHARS_2;
            ranks = SharedArrays.INTS_2;
            order = SharedArrays.INTS_2;
        }
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Byte2CharLinkedMap(Byte2CharMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public char get(byte key) {
        byte[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? values[mask + 1] : 0;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            byte k = keys[i];
            if (k == key) {
                return values[i];
            }
            if (k == 0) {
                return 0;
            }
        }
    }

    @Override
    public char getOrDefault(byte key, char fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalInt getOptional(byte key) {
        int slot = find(key);
        return slot < 0 ? OptionalInt.empty() : OptionalInt.of(values[slot]);
    }

    @Override
    public boolean containsKey(byte key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(char value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public char put(byte key, char value) {
        int slot = locate(key);
        if (slot >= 0) {
            char old = values[slot];
            values[slot] = value;
            return old;
        }
        insert(~slot, key, value);
        return 0;
    }

    @Override
    public char putIfAbsent(byte key, char value) {
        int slot = locate(key);
        if (slot >= 0) {
            return values[slot];
        }
        insert(~slot, key, value);
        return 0;
    }

    @Override
    public char remove(byte key) {
        int slot = find(key);
        if (slot < 0) {
            return 0;
        }
        char old = values[slot];
        eraseAt(slot);
        return old;
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(keys, (byte) 0);
            size = 0;
            head = 0;
            tail = 0;
            containsZero = false;
        }
    }

    @Override
    public void trimToSize() {
        int capacity = Linear.capacityFor(size);
        if (capacity < keys.length - 1) {
            rehash(capacity);
        }
    }

    @Override
    public char addAndGet(byte key, char delta) {
        int slot = locate(key);
        if (slot >= 0) {
            return values[slot] += delta;
        }
        insert(~slot, key, delta);
        return delta;
    }

    @Override
    public char getAndAdd(byte key, char delta) {
        int slot = locate(key);
        if (slot >= 0) {
            char old = values[slot];
            values[slot] = (char) (old + delta);
            return old;
        }
        insert(~slot, key, delta);
        return 0;
    }

    @Override
    public char updateAndGet(byte key, CharUnaryOperator update) {
        int slot = locate(key);
        if (slot >= 0) {
            return values[slot] = update.applyAsChar(values[slot]);
        }
        char value = update.applyAsChar((char) 0);
        insert(~slot, key, value);
        return value;
    }

    @Override
    public char getAndUpdate(byte key, CharUnaryOperator update) {
        int slot = locate(key);
        if (slot >= 0) {
            char old = values[slot];
            values[slot] = update.applyAsChar(old);
            return old;
        }
        insert(~slot, key, update.applyAsChar((char) 0));
        return 0;
    }

    @Override
    public char computeIfAbsent(byte key, ByteToCharFunction mapping) {
        int slot = locate(key);
        if (slot >= 0) {
            return values[slot];
        }
        char value = mapping.applyAsChar(key);
        insert(~slot, key, value);
        return value;
    }

    @Override
    public char computeIfPresent(byte key, ByteCharToCharFunction remapping) {
        int slot = find(key);
        if (slot < 0) {
            return 0;
        }
        return values[slot] = remapping.applyAsChar(key, values[slot]);
    }

    @Override
    public char merge(byte key, char value, CharBinaryOperator remapping) {
        int slot = locate(key);
        if (slot >= 0) {
            return values[slot] = remapping.applyAsChar(values[slot], value);
        }
        insert(~slot, key, value);
        return value;
    }

    @Override
    public void forEach(ByteCharConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean removeIf(ByteCharPredicate filter) {
        int before = size;
        for (Byte2CharCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<Byte, Character> asMap() {
        return new Byte2CharMapView(this);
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

    /**
     * Returns the slot holding {@code key}, or {@code -1}.
     */

    @Override
    public boolean forEachWhile(ByteCharPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(ByteCharPredicate action, boolean descending) {
        int[] order = this.order;
        if (descending) {
            for (int r = tail - 1; r >= head; r--) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                if (!action.test(keys[i], values[i])) {
                    return false;
                }
            }
        } else {
            for (int r = head; r < tail; r++) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                if (!action.test(keys[i], values[i])) {
                    return false;
                }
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

                    private int rank = descending ? tail - 1 : head;

                    @Override
                    public boolean tryAdvance(IntConsumer action) {
                        if (rank < head || rank >= tail) {
                            return false;
                        }
                        int i = order[rank];
                        rank = step(rank, descending);
                        action.accept(keys[i]);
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

                    private int rank = descending ? tail - 1 : head;

                    @Override
                    public boolean tryAdvance(IntConsumer action) {
                        if (rank < head || rank >= tail) {
                            return false;
                        }
                        int i = order[rank];
                        rank = step(rank, descending);
                        action.accept(values[i]);
                        return true;
                    }

                },
                false);
    }

    @Override
    public Byte2CharCursor cursor() {
        return new Cursor(false);
    }

    @Override
    public byte firstKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return keys[order[head]];
    }

    @Override
    public byte lastKey() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return keys[order[tail - 1]];
    }

    /**
     * Moves {@code key} to the front of the encounter order.
     *
     * @param key the key to move
     * @return {@code true} if this map contains {@code key}
     */
    public boolean moveToFirst(byte key) {
        int slot = find(key);
        if (slot < 0) {
            return false;
        }
        if (ranks[slot] != head) {
            unlinkSlot(slot);
            prepend(slot);
        }
        return true;
    }

    /**
     * Moves {@code key} to the back of the encounter order. An LRU cache calls this on every access and evicts
     * {@link #firstKey()}.
     *
     * @param key the key to move
     * @return {@code true} if this map contains {@code key}
     */
    public boolean moveToLast(byte key) {
        int slot = find(key);
        if (slot < 0) {
            return false;
        }
        if (ranks[slot] != tail - 1) {
            unlinkSlot(slot);
            append(slot);
        }
        return true;
    }

    @Override
    public Byte2CharOrderedMap reversed() {
        return new Reversed();
    }

    private int find(byte key) {
        byte[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? mask + 1 : -1;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            byte k = keys[i];
            if (k == key) {
                return i;
            }
            if (k == 0) {
                return -1;
            }
        }
    }

    /**
     * Returns the slot holding {@code key}, or the complement of the slot to insert it into.
     */
    private int locate(byte key) {
        byte[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? mask + 1 : ~(mask + 1);
        }
        int i = Hashing.mix(key) & mask;
        for (;; i = (i + 1) & mask) {
            byte k = keys[i];
            if (k == key) {
                return i;
            }
            if (k == 0) {
                return ~i;
            }
        }
    }

    private void insert(int slot, byte key, char value) {
        if (keys == SharedArrays.BYTES_2) {
            keys = new byte[Linear.DEFAULT_CAPACITY + 1];
            values = new char[Linear.DEFAULT_CAPACITY + 1];
            ranks = new int[Linear.DEFAULT_CAPACITY + 1];
            order = new int[Linear.DEFAULT_CAPACITY];
            slot = ~locate(key);
        }
        if (key == 0) {
            containsZero = true;
        }
        keys[slot] = key;
        values[slot] = value;
        append(slot);
        if (++size > Linear.maxFill(keys.length - 1)) {
            rehash((keys.length - 1) << 1);
        }
    }

    private void eraseAt(int slot) {
        unlinkSlot(slot);
        size--;
        if (slot == keys.length - 1) {
            containsZero = false;
        } else {
            shift(slot);
        }
    }

    /**
     * Closes the gap at {@code pos} by moving later entries of the same cluster back.
     */
    private void shift(int pos) {
        byte[] keys = this.keys;
        int mask = keys.length - 2;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            byte k;
            for (;;) {
                if ((k = keys[pos]) == 0) {
                    keys[last] = 0;
                    return;
                }
                if (Linear.canShift(last, pos, Hashing.mix(k) & mask)) {
                    break;
                }
                pos = (pos + 1) & mask;
            }
            keys[last] = k;
            values[last] = values[pos];
            int rank = ranks[pos];
            ranks[last] = rank;
            order[rank] = last;
        }
    }

    /**
     * Rebuilds the table at {@code capacity}, inserting entries in encounter order and packing the order.
     */
    private void rehash(int capacity) {
        byte[] oldKeys = keys;
        char[] oldValues = values;
        int[] oldOrder = order;
        byte[] keys = new byte[capacity + 1];
        char[] values = new char[capacity + 1];
        int[] ranks = new int[capacity + 1];
        int[] order = new int[Math.max(Linear.DEFAULT_CAPACITY, size << 1)];
        int mask = capacity - 1;
        int n = 0;
        for (int r = head; r < tail; r++) {
            int j = oldOrder[r];
            if (j < 0) {
                continue;
            }
            byte k = oldKeys[j];
            int i = capacity;
            if (k != 0) {
                i = Hashing.mix(k) & mask;
                while (keys[i] != 0) {
                    i = (i + 1) & mask;
                }
            }
            keys[i] = k;
            values[i] = oldValues[j];
            ranks[i] = n;
            order[n++] = i;
        }
        head = 0;
        tail = n;
        this.keys = keys;
        this.values = values;
        this.ranks = ranks;
        this.order = order;
    }

    private void append(int slot) {
        if (tail == order.length) {
            pack(0);
        }
        ranks[slot] = tail;
        order[tail++] = slot;
    }

    private void prepend(int slot) {
        if (head == 0) {
            pack(Math.max(1, size >> 2));
        }
        ranks[slot] = --head;
        order[head] = slot;
    }

    /**
     * Removes the holes from order and starts it at {@code front}, leaving room behind the entries for three times as
     * many.
     */
    private void pack(int front) {
        int[] old = order;
        int length = Math.max(Linear.DEFAULT_CAPACITY, front + (size << 2));
        // Packing to the front moves entries left, so it can reuse the array
        int[] order = front == 0 && length <= old.length ? old : new int[length];
        int[] ranks = this.ranks;
        int n = front;

        // Branch-free, since holes fall at random
        for (int r = head; r < tail; r++) {
            int i = old[r];
            order[n] = i;
            n += ~i >>> 31;
        }
        for (int r = front; r < n; r++) {
            ranks[order[r]] = r;
        }
        head = front;
        tail = n;
        this.order = order;
    }

    private void unlinkSlot(int slot) {
        int[] order = this.order;
        int rank = ranks[slot];
        order[rank] = -1;
        if (rank == head) {
            head++;
            while (head < tail && order[head] < 0) {
                head++;
            }
        } else if (rank == tail - 1) {
            tail--;
            while (tail > head && order[tail - 1] < 0) {
                tail--;
            }
        }
    }

    /**
     * Returns the next rank after {@code rank} that holds an entry, or one past the end.
     */
    private int step(int rank, boolean descending) {
        int[] order = this.order;
        if (descending) {
            rank--;
            while (rank >= head && order[rank] < 0) {
                rank--;
            }
        } else {
            rank++;
            while (rank < tail && order[rank] < 0) {
                rank++;
            }
        }
        return rank;
    }

    private final class Cursor implements Byte2CharCursor {

        private final boolean descending;

        private int next;
        private int current = -1;

        Cursor(boolean descending) {
            this.descending = descending;
            next = descending ? tail - 1 : head;
        }

        @Override
        public boolean hasNext() {
            return next >= head && next < tail;
        }

        @Override
        public void next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            current = order[next];
            next = step(next, descending);
        }

        @Override
        public byte key() {
            return keys[current()];
        }

        @Override
        public char value() {
            return values[current()];
        }

        @Override
        public void value(char value) {
            values[current()] = value;
        }

        @Override
        public void remove() {
            int slot = current();
            unlinkSlot(slot);
            size--;
            if (slot == keys.length - 1) {
                containsZero = false;
            } else {
                shift(slot);
            }
            current = -1;
        }

        private int current() {
            if (current < 0) {
                throw new IllegalStateException();
            }
            return current;
        }

    }

    /**
     * View in reverse encounter order. Writes reach the map.
     */
    private final class Reversed implements Byte2CharOrderedMap {

        @Override
        public int size() {
            return Byte2CharLinkedMap.this.size();
        }

        @Override
        public char get(byte key) {
            return Byte2CharLinkedMap.this.get(key);
        }

        @Override
        public char getOrDefault(byte key, char fallback) {
            return Byte2CharLinkedMap.this.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(byte key) {
            return Byte2CharLinkedMap.this.getOptional(key);
        }

        @Override
        public boolean containsKey(byte key) {
            return Byte2CharLinkedMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(char value) {
            return Byte2CharLinkedMap.this.containsValue(value);
        }

        @Override
        public char put(byte key, char value) {
            return Byte2CharLinkedMap.this.put(key, value);
        }

        @Override
        public char putIfAbsent(byte key, char value) {
            return Byte2CharLinkedMap.this.putIfAbsent(key, value);
        }

        @Override
        public char remove(byte key) {
            return Byte2CharLinkedMap.this.remove(key);
        }

        @Override
        public void clear() {
            Byte2CharLinkedMap.this.clear();
        }

        @Override
        public char addAndGet(byte key, char delta) {
            return Byte2CharLinkedMap.this.addAndGet(key, delta);
        }

        @Override
        public char getAndAdd(byte key, char delta) {
            return Byte2CharLinkedMap.this.getAndAdd(key, delta);
        }

        @Override
        public char updateAndGet(byte key, CharUnaryOperator update) {
            return Byte2CharLinkedMap.this.updateAndGet(key, update);
        }

        @Override
        public char getAndUpdate(byte key, CharUnaryOperator update) {
            return Byte2CharLinkedMap.this.getAndUpdate(key, update);
        }

        @Override
        public char computeIfAbsent(byte key, ByteToCharFunction mapping) {
            return Byte2CharLinkedMap.this.computeIfAbsent(key, mapping);
        }

        @Override
        public char computeIfPresent(byte key, ByteCharToCharFunction remapping) {
            return Byte2CharLinkedMap.this.computeIfPresent(key, remapping);
        }

        @Override
        public char merge(byte key, char value, CharBinaryOperator remapping) {
            return Byte2CharLinkedMap.this.merge(key, value, remapping);
        }

        @Override
        public boolean removeIf(ByteCharPredicate filter) {
            return Byte2CharLinkedMap.this.removeIf(filter);
        }

        @Override
        public void forEach(ByteCharConsumer action) {
            Byte2CharLinkedMap.this.forEachWhile((k, v) -> {
                        action.accept(k, v);
                        return true;
                    },
                    true);
        }

        @Override
        public boolean forEachWhile(ByteCharPredicate action) {
            return Byte2CharLinkedMap.this.forEachWhile(action, true);
        }

        @Override
        public IntStream keyStream() {
            return Byte2CharLinkedMap.this.keyStream(true);
        }

        @Override
        public IntStream valueStream() {
            return Byte2CharLinkedMap.this.valueStream(true);
        }

        @Override
        public Byte2CharCursor cursor() {
            return new Cursor(true);
        }

        @Override
        public Map<Byte, Character> asMap() {
            return new Byte2CharMapView(this);
        }

        @Override
        public byte firstKey() {
            return Byte2CharLinkedMap.this.lastKey();
        }

        @Override
        public byte lastKey() {
            return Byte2CharLinkedMap.this.firstKey();
        }

        @Override
        public Byte2CharOrderedMap reversed() {
            return Byte2CharLinkedMap.this;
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
