/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.chars;

import com.cleanroommc.vectra.api.function.CharDoubleConsumer;
import com.cleanroommc.vectra.api.function.CharDoublePredicate;
import com.cleanroommc.vectra.api.function.CharDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.function.CharToDoubleFunction;
import com.cleanroommc.vectra.api.map.chars.Char2DoubleCursor;
import com.cleanroommc.vectra.api.map.chars.Char2DoubleMap;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.chars.Char2DoubleMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Open-addressing {@link Char2DoubleMap} with linear probing and backward shift deletion. Keys and values live in
 * parallel arrays, so there are no per-entry objects and no tombstones.
 *
 * <p>Use {@link #addAndGet} for counters. It locates the key once and adds the delta in place, or inserts
 * the delta if the key is absent.
 *
 * <p>The default constructor allocates a table for 16 entries. An expected size of 0 defers allocation to the
 * first insertion.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Char2DoubleHashMap implements Char2DoubleMap, Trimmable {

    private char[] keys;
    private double[] values;
    private int size;
    private boolean containsZero;

    /**
     * Creates an empty map.
     */
    public Char2DoubleHashMap() {
        keys = new char[Linear.DEFAULT_CAPACITY + 1];
        values = new double[Linear.DEFAULT_CAPACITY + 1];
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
    public Char2DoubleHashMap(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            keys = new char[capacity + 1];
            values = new double[capacity + 1];
        } else {
            keys = SharedArrays.CHARS_2;
            values = SharedArrays.DOUBLES_2;
        }
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Char2DoubleHashMap(Char2DoubleMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public double get(char key) {
        char[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? values[mask + 1] : 0;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            char k = keys[i];
            if (k == key) {
                return values[i];
            }
            if (k == 0) {
                return 0;
            }
        }
    }

    @Override
    public double getOrDefault(char key, double fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalDouble getOptional(char key) {
        int slot = find(key);
        return slot < 0 ? OptionalDouble.empty() : OptionalDouble.of(values[slot]);
    }

    @Override
    public boolean containsKey(char key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(double value) {
        return !forEachWhile((_, v) -> Double.doubleToLongBits(v) != Double.doubleToLongBits(value));
    }

    @Override
    public double put(char key, double value) {
        int slot = locate(key);
        if (slot >= 0) {
            double old = values[slot];
            values[slot] = value;
            return old;
        }
        insert(~slot, key, value);
        return 0;
    }

    @Override
    public double putIfAbsent(char key, double value) {
        int slot = locate(key);
        if (slot >= 0) {
            return values[slot];
        }
        insert(~slot, key, value);
        return 0;
    }

    @Override
    public double remove(char key) {
        int slot = find(key);
        if (slot < 0) {
            return 0;
        }
        double old = values[slot];
        eraseAt(slot);
        return old;
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(keys, (char) 0);
            size = 0;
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
    public double addAndGet(char key, double delta) {
        int slot = locate(key);
        if (slot >= 0) {
            return values[slot] += delta;
        }
        insert(~slot, key, delta);
        return delta;
    }

    @Override
    public double getAndAdd(char key, double delta) {
        int slot = locate(key);
        if (slot >= 0) {
            double old = values[slot];
            values[slot] = old + delta;
            return old;
        }
        insert(~slot, key, delta);
        return 0;
    }

    @Override
    public double updateAndGet(char key, DoubleUnaryOperator update) {
        int slot = locate(key);
        if (slot >= 0) {
            return values[slot] = update.applyAsDouble(values[slot]);
        }
        double value = update.applyAsDouble(0);
        insert(~slot, key, value);
        return value;
    }

    @Override
    public double getAndUpdate(char key, DoubleUnaryOperator update) {
        int slot = locate(key);
        if (slot >= 0) {
            double old = values[slot];
            values[slot] = update.applyAsDouble(old);
            return old;
        }
        insert(~slot, key, update.applyAsDouble(0));
        return 0;
    }

    @Override
    public double computeIfAbsent(char key, CharToDoubleFunction mapping) {
        int slot = locate(key);
        if (slot >= 0) {
            return values[slot];
        }
        double value = mapping.applyAsDouble(key);
        insert(~slot, key, value);
        return value;
    }

    @Override
    public double computeIfPresent(char key, CharDoubleToDoubleFunction remapping) {
        int slot = find(key);
        if (slot < 0) {
            return 0;
        }
        return values[slot] = remapping.applyAsDouble(key, values[slot]);
    }

    @Override
    public double merge(char key, double value, DoubleBinaryOperator remapping) {
        int slot = locate(key);
        if (slot >= 0) {
            return values[slot] = remapping.applyAsDouble(values[slot], value);
        }
        insert(~slot, key, value);
        return value;
    }

    @Override
    public void forEach(CharDoubleConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(CharDoublePredicate action) {
        char[] keys = this.keys;
        double[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test((char) 0, values[capacity])) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            char k = keys[i];
            if (k != 0 && !action.test(k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(CharDoublePredicate filter) {
        int before = size;
        for (Char2DoubleCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public IntStream keyStream() {
        return StreamSupport.intStream(SlotSpliterator.ofChar(keys, containsZero ? keys.length - 1 : -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public DoubleStream valueStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofDouble(keys, containsZero ? keys.length - 1 : -1, size,
                        values, Spliterator.NONNULL),
                false);
    }

    @Override
    public Char2DoubleCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Character, Double> asMap() {
        return new Char2DoubleMapView(this);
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
    private int find(char key) {
        char[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? mask + 1 : -1;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            char k = keys[i];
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
    private int locate(char key) {
        char[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? mask + 1 : ~(mask + 1);
        }
        int i = Hashing.mix(key) & mask;
        for (;; i = (i + 1) & mask) {
            char k = keys[i];
            if (k == key) {
                return i;
            }
            if (k == 0) {
                return ~i;
            }
        }
    }

    private void insert(int slot, char key, double value) {
        if (keys == SharedArrays.CHARS_2) {
            keys = new char[Linear.DEFAULT_CAPACITY + 1];
            values = new double[Linear.DEFAULT_CAPACITY + 1];
            slot = ~locate(key);
        }
        if (key == 0) {
            containsZero = true;
        }
        keys[slot] = key;
        values[slot] = value;
        if (++size > Linear.maxFill(keys.length - 1)) {
            rehash((keys.length - 1) << 1);
        }
    }

    private void rehash(int capacity) {
        char[] oldKeys = keys;
        double[] oldValues = values;
        int oldCapacity = oldKeys.length - 1;
        char[] keys = new char[capacity + 1];
        double[] values = new double[capacity + 1];
        int mask = capacity - 1;
        for (int j = 0; j < oldCapacity; j++) {
            char k = oldKeys[j];
            if (k != 0) {
                int i = Hashing.mix(k) & mask;
                while (keys[i] != 0) {
                    i = (i + 1) & mask;
                }
                keys[i] = k;
                values[i] = oldValues[j];
            }
        }
        values[capacity] = oldValues[oldCapacity];
        this.keys = keys;
        this.values = values;
    }

    private void eraseAt(int slot) {
        size--;
        if (slot == keys.length - 1) {
            containsZero = false;
        } else {
            shift(slot, null);
        }
    }

    /**
     * Closes the gap at {@code pos} by moving later entries of the same cluster back. Entries that wrap from the
     * start of the table to its end are reported to {@code wrapped} when it is not {@code null}.
     */
    private void shift(int pos, Cursor wrapped) {
        char[] keys = this.keys;
        int mask = keys.length - 2;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            char k;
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
            if (wrapped != null && pos < last) {
                wrapped.addWrapped(k);
            }
            keys[last] = k;
            values[last] = values[pos];
        }
    }

    /**
     * Walks slots from the zero slot downward. Backward shift only moves entries toward slots this order has already
     * visited, except for entries that wrap from the start of the table to its end. Removal collects those so they
     * are visited last, by key.
     */
    private final class Cursor implements Char2DoubleCursor {

        private static final int NONE = -1;
        private static final int WRAPPED = -2;

        private int pos = keys.length - 1;
        private int remaining = size;
        private boolean zeroPending = containsZero;
        private int current = NONE;
        private char[] wrapped;
        private int wrappedCount;
        private char wrappedKey;

        @Override
        public boolean hasNext() {
            return remaining != 0;
        }

        @Override
        public void next() {
            if (remaining == 0) {
                throw new NoSuchElementException();
            }
            remaining--;
            if (zeroPending) {
                zeroPending = false;
                current = keys.length - 1;
                return;
            }
            char[] keys = Char2DoubleHashMap.this.keys;
            while (--pos >= 0) {
                if (keys[pos] != 0) {
                    current = pos;
                    return;
                }
            }
            current = WRAPPED;
            wrappedKey = wrapped[--wrappedCount];
        }

        @Override
        public char key() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> wrappedKey;
                default -> keys[current];
            };
        }

        @Override
        public double value() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> get(wrappedKey);
                default -> values[current];
            };
        }

        @Override
        public void value(double value) {
            switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> put(wrappedKey, value);
                default -> values[current] = value;
            }
        }

        @Override
        public void remove() {
            switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> Char2DoubleHashMap.this.remove(wrappedKey);
                default -> {
                    if (current == keys.length - 1) {
                        containsZero = false;
                    } else {
                        shift(current, this);
                    }
                    size--;
                }
            }
            current = NONE;
        }

        void addWrapped(char key) {
            if (wrapped == null) {
                wrapped = new char[2];
            } else if (wrappedCount == wrapped.length) {
                wrapped = Arrays.copyOf(wrapped, wrappedCount << 1);
            }
            wrapped[wrappedCount++] = key;
        }

    }

}
