/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.longs;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.LongBooleanConsumer;
import com.cleanroommc.vectra.api.function.LongBooleanPredicate;
import com.cleanroommc.vectra.api.function.LongBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.LongToBooleanFunction;
import com.cleanroommc.vectra.api.map.longs.Long2BooleanCursor;
import com.cleanroommc.vectra.api.map.longs.Long2BooleanMap;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.longs.Long2BooleanMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.StreamSupport;

/**
 * Open-addressing {@link Long2BooleanMap} with linear probing and backward shift deletion. Keys and values live in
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
public final class Long2BooleanHashMap implements Long2BooleanMap, Trimmable {

    private long[] keys;
    private long[] values;
    private int size;
    private boolean containsZero;

    /**
     * Creates an empty map.
     */
    public Long2BooleanHashMap() {
        keys = new long[Linear.DEFAULT_CAPACITY + 1];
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
    public Long2BooleanHashMap(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            keys = new long[capacity + 1];
            values = new long[Bits.words(capacity + 1)];
        } else {
            keys = SharedArrays.LONGS_2;
            values = SharedArrays.LONGS_1;
        }
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Long2BooleanHashMap(Long2BooleanMap map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean get(long key) {
        long[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? Bits.get(values, mask + 1) : false;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            long k = keys[i];
            if (k == key) {
                return Bits.get(values, i);
            }
            if (k == 0) {
                return false;
            }
        }
    }

    @Override
    public boolean getOrDefault(long key, boolean fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : Bits.get(values, slot);
    }

    @Override
    public OptionalInt getOptional(long key) {
        int slot = find(key);
        return slot < 0 ? OptionalInt.empty() : OptionalInt.of((Bits.get(values, slot) ? 1 : 0));
    }

    @Override
    public boolean containsKey(long key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(boolean value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public boolean put(long key, boolean value) {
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
    public boolean putIfAbsent(long key, boolean value) {
        int slot = locate(key);
        if (slot >= 0) {
            return Bits.get(values, slot);
        }
        insert(~slot, key, value);
        return false;
    }

    @Override
    public boolean remove(long key) {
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
    public boolean flip(long key) {
        int slot = locate(key);
        if (slot >= 0) {
            return Bits.flip(values, slot);
        }
        insert(~slot, key, true);
        return true;
    }

    @Override
    public boolean updateAndGet(long key, BooleanUnaryOperator update) {
        int slot = locate(key);
        if (slot >= 0) {
            return Bits.set(values, slot, update.applyAsBoolean(Bits.get(values, slot)));
        }
        boolean value = update.applyAsBoolean(false);
        insert(~slot, key, value);
        return value;
    }

    @Override
    public boolean getAndUpdate(long key, BooleanUnaryOperator update) {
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
    public boolean computeIfAbsent(long key, LongToBooleanFunction mapping) {
        int slot = locate(key);
        if (slot >= 0) {
            return Bits.get(values, slot);
        }
        boolean value = mapping.applyAsBoolean(key);
        insert(~slot, key, value);
        return value;
    }

    @Override
    public boolean computeIfPresent(long key, LongBooleanToBooleanFunction remapping) {
        int slot = find(key);
        if (slot < 0) {
            return false;
        }
        return Bits.set(values, slot, remapping.applyAsBoolean(key, Bits.get(values, slot)));
    }

    @Override
    public boolean merge(long key, boolean value, BooleanBinaryOperator remapping) {
        int slot = locate(key);
        if (slot >= 0) {
            return Bits.set(values, slot, remapping.applyAsBoolean(Bits.get(values, slot), value));
        }
        insert(~slot, key, value);
        return value;
    }

    @Override
    public void forEach(LongBooleanConsumer action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(LongBooleanPredicate action) {
        long[] keys = this.keys;
        long[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test(0, Bits.get(values, capacity))) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            long k = keys[i];
            if (k != 0 && !action.test(k, Bits.get(values, i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(LongBooleanPredicate filter) {
        int before = size;
        for (Long2BooleanCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public LongStream keyStream() {
        return StreamSupport.longStream(SlotSpliterator.ofLong(keys, containsZero ? keys.length - 1 : -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public IntStream valueStream() {
        return StreamSupport.intStream(SlotSpliterator.ofBoolean(keys, containsZero ? keys.length - 1 : -1, size,
                        values, Spliterator.NONNULL),
                false);
    }

    @Override
    public Long2BooleanCursor cursor() {
        return new Cursor();
    }

    @Override
    public Map<Long, Boolean> asMap() {
        return new Long2BooleanMapView(this);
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
    private int find(long key) {
        long[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? mask + 1 : -1;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            long k = keys[i];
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
    private int locate(long key) {
        long[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? mask + 1 : ~(mask + 1);
        }
        int i = Hashing.mix(key) & mask;
        for (;; i = (i + 1) & mask) {
            long k = keys[i];
            if (k == key) {
                return i;
            }
            if (k == 0) {
                return ~i;
            }
        }
    }

    private void insert(int slot, long key, boolean value) {
        if (keys == SharedArrays.LONGS_2) {
            keys = new long[Linear.DEFAULT_CAPACITY + 1];
            values = new long[Bits.words(Linear.DEFAULT_CAPACITY + 1)];
            slot = ~locate(key);
        }
        if (key == 0) {
            containsZero = true;
        }
        keys[slot] = key;
        Bits.set(values, slot, value);
        if (++size > Linear.maxFill(keys.length - 1)) {
            rehash((keys.length - 1) << 1);
        }
    }

    private void rehash(int capacity) {
        long[] oldKeys = keys;
        long[] oldValues = values;
        int oldCapacity = oldKeys.length - 1;
        long[] keys = new long[capacity + 1];
        long[] values = new long[Bits.words(capacity + 1)];
        int mask = capacity - 1;
        for (int j = 0; j < oldCapacity; j++) {
            long k = oldKeys[j];
            if (k != 0) {
                int i = Hashing.mix(k) & mask;
                while (keys[i] != 0) {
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
        long[] keys = this.keys;
        int mask = keys.length - 2;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            long k;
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
            Bits.set(values, last, Bits.get(values, pos));
        }
    }

    /**
     * Walks slots from the zero slot downward. Backward shift only moves entries toward slots this order has already
     * visited, except for entries that wrap from the start of the table to its end. Removal collects those so they
     * are visited last, by key.
     */
    private final class Cursor implements Long2BooleanCursor {

        private static final int NONE = -1;
        private static final int WRAPPED = -2;

        private int pos = keys.length - 1;
        private int remaining = size;
        private boolean zeroPending = containsZero;
        private int current = NONE;
        private long[] wrapped;
        private int wrappedCount;
        private long wrappedKey;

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
            long[] keys = Long2BooleanHashMap.this.keys;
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
        public long key() {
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
                case WRAPPED -> Long2BooleanHashMap.this.remove(wrappedKey);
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

        void addWrapped(long key) {
            if (wrapped == null) {
                wrapped = new long[2];
            } else if (wrappedCount == wrapped.length) {
                wrapped = Arrays.copyOf(wrapped, wrappedCount << 1);
            }
            wrapped[wrappedCount++] = key;
        }

    }

}
