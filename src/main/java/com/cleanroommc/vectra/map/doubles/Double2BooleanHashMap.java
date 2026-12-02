/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.doubles;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.DoubleBooleanConsumer;
import com.cleanroommc.vectra.api.function.DoubleBooleanPredicate;
import com.cleanroommc.vectra.api.function.DoubleBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.DoubleToBooleanFunction;
import com.cleanroommc.vectra.api.map.doubles.Double2BooleanCursor;
import com.cleanroommc.vectra.api.map.doubles.Double2BooleanMap;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.doubles.Double2BooleanMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Open-addressing {@link Double2BooleanMap} with linear probing and backward shift deletion. Keys and values live in
 * parallel arrays, so there are no per-entry objects and no tombstones.
 *
 * <p>Use {@link #flip} to toggle a flag. Flipping an absent key inserts {@code true}.
 *
 * <p>The default constructor allocates a table for 16 entries. An expected size of 0 defers allocation to the
 * first insertion.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Double2BooleanHashMap implements Double2BooleanMap, Trimmable {

    private double[] keys;
    private long[] values;
    private int size;
    private boolean containsZero;

    /**
     * Creates an empty map.
     */
    public Double2BooleanHashMap() {
        keys = new double[Linear.DEFAULT_CAPACITY + 1];
        values = new long[Bits.words(Linear.DEFAULT_CAPACITY + 1)];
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
    public Double2BooleanHashMap(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            keys = new double[capacity + 1];
            values = new long[Bits.words(capacity + 1)];
        } else {
            keys = SharedArrays.DOUBLES_2;
            values = SharedArrays.LONGS_1;
        }
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Double2BooleanHashMap(Double2BooleanMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean get(double key) {
        double[] keys = this.keys;
        int mask = keys.length - 2;
        if (Double.doubleToRawLongBits(key) == 0) {
            return containsZero ? Bits.get(values, mask + 1) : false;
        }
        long bits = Double.doubleToLongBits(key);
        int i = Hashing.mix(bits) & mask;
        double k = keys[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Double.doubleToRawLongBits(k) == bits) {
            return Bits.get(values, i);
        }
        if (Double.doubleToRawLongBits(k) == 0) {
            return false;
        }
        for (;;) {
            i = (i + 1) & mask;
            k = keys[i];
            if (Double.doubleToRawLongBits(k) == bits) {
                return Bits.get(values, i);
            }
            if (Double.doubleToRawLongBits(k) == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean getOrDefault(double key, boolean fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : Bits.get(values, slot);
    }

    @Override
    public OptionalInt getOptional(double key) {
        int slot = find(key);
        return slot < 0 ? OptionalInt.empty() : OptionalInt.of((Bits.get(values, slot) ? 1 : 0));
    }

    @Override
    public boolean containsKey(double key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(boolean value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public boolean put(double key, boolean value) {
        int slot = locate(key);
        if (slot >= 0) {
            boolean old = Bits.get(values, slot);
            Bits.set(values, slot, value);
            return old;
        }
        insert(~slot, key, value);
        return false;
    }

    @Override
    public boolean putIfAbsent(double key, boolean value) {
        int slot = locate(key);
        if (slot >= 0) {
            return Bits.get(values, slot);
        }
        insert(~slot, key, value);
        return false;
    }

    @Override
    public boolean remove(double key) {
        int slot = find(key);
        if (slot < 0) {
            return false;
        }
        boolean old = Bits.get(values, slot);
        eraseAt(slot);
        return old;
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(keys, 0);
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
    public boolean flip(double key) {
        int slot = locate(key);
        if (slot >= 0) {
            return Bits.flip(values, slot);
        }
        insert(~slot, key, true);
        return true;
    }

    @Override
    public boolean updateAndGet(double key, BooleanUnaryOperator update) {
        int slot = locate(key);
        if (slot >= 0) {
            return Bits.set(values, slot, update.applyAsBoolean(Bits.get(values, slot)));
        }
        boolean value = update.applyAsBoolean(false);
        insert(~slot, key, value);
        return value;
    }

    @Override
    public boolean getAndUpdate(double key, BooleanUnaryOperator update) {
        int slot = locate(key);
        if (slot >= 0) {
            boolean old = Bits.get(values, slot);
            Bits.set(values, slot, update.applyAsBoolean(old));
            return old;
        }
        insert(~slot, key, update.applyAsBoolean(false));
        return false;
    }

    @Override
    public boolean computeIfAbsent(double key, DoubleToBooleanFunction mapping) {
        int slot = locate(key);
        if (slot >= 0) {
            return Bits.get(values, slot);
        }
        boolean value = mapping.applyAsBoolean(key);
        insert(~slot, key, value);
        return value;
    }

    @Override
    public boolean computeIfPresent(double key, DoubleBooleanToBooleanFunction remapping) {
        int slot = find(key);
        if (slot < 0) {
            return false;
        }
        return Bits.set(values, slot, remapping.applyAsBoolean(key, Bits.get(values, slot)));
    }

    @Override
    public boolean merge(double key, boolean value, BooleanBinaryOperator remapping) {
        int slot = locate(key);
        if (slot >= 0) {
            return Bits.set(values, slot, remapping.applyAsBoolean(Bits.get(values, slot), value));
        }
        insert(~slot, key, value);
        return value;
    }

    @Override
    public void forEach(DoubleBooleanConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(DoubleBooleanPredicate action) {
        double[] keys = this.keys;
        long[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test(0, Bits.get(values, capacity))) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            double k = keys[i];
            if (Double.doubleToRawLongBits(k) != 0 && !action.test(k, Bits.get(values, i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(DoubleBooleanPredicate filter) {
        int before = size;
        for (Double2BooleanCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public DoubleStream keyStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofDouble(keys, containsZero ? keys.length - 1 : -1, size,
                        keys, Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public IntStream valueStream() {
        return StreamSupport.intStream(SlotSpliterator.ofBoolean(keys, containsZero ? keys.length - 1 : -1, size,
                        values, Spliterator.NONNULL),
                false);
    }

    @Override
    public Double2BooleanCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Double, Boolean> asMap() {
        return new Double2BooleanMapView(this);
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
    private int find(double key) {
        double[] keys = this.keys;
        int mask = keys.length - 2;
        if (Double.doubleToRawLongBits(key) == 0) {
            return containsZero ? mask + 1 : -1;
        }
        long bits = Double.doubleToLongBits(key);
        int i = Hashing.mix(bits) & mask;
        double k = keys[i];

        // Most keys sit in their home slot, so test it ahead of the loop.
        if (Double.doubleToRawLongBits(k) == bits) {
            return i;
        }
        if (Double.doubleToRawLongBits(k) == 0) {
            return -1;
        }
        for (;;) {
            i = (i + 1) & mask;
            k = keys[i];
            if (Double.doubleToRawLongBits(k) == bits) {
                return i;
            }
            if (Double.doubleToRawLongBits(k) == 0) {
                return -1;
            }
        }
    }

    /**
     * Returns the slot holding {@code key}, or the complement of the slot to insert it into.
     */
    private int locate(double key) {
        double[] keys = this.keys;
        int mask = keys.length - 2;
        if (Double.doubleToRawLongBits(key) == 0) {
            return containsZero ? mask + 1 : ~(mask + 1);
        }
        long bits = Double.doubleToLongBits(key);
        int i = Hashing.mix(bits) & mask;
        for (;; i = (i + 1) & mask) {
            double k = keys[i];
            if (Double.doubleToRawLongBits(k) == bits) {
                return i;
            }
            if (Double.doubleToRawLongBits(k) == 0) {
                return ~i;
            }
        }
    }

    private void insert(int slot, double key, boolean value) {
        if (keys == SharedArrays.DOUBLES_2) {
            keys = new double[Linear.DEFAULT_CAPACITY + 1];
            values = new long[Bits.words(Linear.DEFAULT_CAPACITY + 1)];
            slot = ~locate(key);
        }
        if (Double.doubleToRawLongBits(key) == 0) {
            containsZero = true;
        }

        // Lookups compare raw bits, so every NaN is stored as the canonical one.
        keys[slot] = Double.longBitsToDouble(Double.doubleToLongBits(key));
        Bits.set(values, slot, value);
        if (++size > Linear.maxFill(keys.length - 1)) {
            rehash((keys.length - 1) << 1);
        }
    }

    private void rehash(int capacity) {
        double[] oldKeys = keys;
        long[] oldValues = values;
        int oldCapacity = oldKeys.length - 1;
        double[] keys = new double[capacity + 1];
        long[] values = new long[Bits.words(capacity + 1)];
        int mask = capacity - 1;
        for (int j = 0; j < oldCapacity; j++) {
            double k = oldKeys[j];
            if (Double.doubleToRawLongBits(k) != 0) {
                int i = Hashing.mix(k) & mask;
                while (Double.doubleToRawLongBits(keys[i]) != 0) {
                    i = (i + 1) & mask;
                }
                keys[i] = k;
                Bits.set(values, i, Bits.get(oldValues, j));
            }
        }
        Bits.set(values, capacity, Bits.get(oldValues, oldCapacity));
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
        double[] keys = this.keys;
        int mask = keys.length - 2;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            double k;
            for (;;) {
                if (Double.doubleToRawLongBits((k = keys[pos])) == 0) {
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
            Bits.set(values, last, Bits.get(values, pos));
        }
    }

    /**
     * Walks slots from the zero slot downward. Backward shift only moves entries toward slots this order has already
     * visited, except for entries that wrap from the start of the table to its end. Removal collects those so they
     * are visited last, by key.
     */
    private final class Cursor implements Double2BooleanCursor {

        private static final int NONE = -1;
        private static final int WRAPPED = -2;

        private int pos = keys.length - 1;
        private int remaining = size;
        private boolean zeroPending = containsZero;
        private int current = NONE;
        private double[] wrapped;
        private int wrappedCount;
        private double wrappedKey;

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
            double[] keys = Double2BooleanHashMap.this.keys;
            while (--pos >= 0) {
                if (Double.doubleToRawLongBits(keys[pos]) != 0) {
                    current = pos;
                    return;
                }
            }
            current = WRAPPED;
            wrappedKey = wrapped[--wrappedCount];
        }

        @Override
        public double key() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> wrappedKey;
                default -> keys[current];
            };
        }

        @Override
        public boolean value() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> get(wrappedKey);
                default -> Bits.get(values, current);
            };
        }

        @Override
        public void value(boolean value) {
            switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> put(wrappedKey, value);
                default -> Bits.set(values, current, value);
            }
        }

        @Override
        public void remove() {
            switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> Double2BooleanHashMap.this.remove(wrappedKey);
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

        void addWrapped(double key) {
            if (wrapped == null) {
                wrapped = new double[2];
            } else if (wrappedCount == wrapped.length) {
                wrapped = Arrays.copyOf(wrapped, wrappedCount << 1);
            }
            wrapped[wrappedCount++] = key;
        }

    }

}
