/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.longs;

import com.cleanroommc.vectra.api.function.LongObjConsumer;
import com.cleanroommc.vectra.api.function.LongObjFunction;
import com.cleanroommc.vectra.api.function.LongObjPredicate;
import com.cleanroommc.vectra.api.map.longs.Long2ObjCursor;
import com.cleanroommc.vectra.api.map.longs.Long2ObjMap;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.longs.Long2ObjMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.function.BiFunction;
import java.util.function.LongFunction;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Open-addressing {@link Long2ObjMap} with linear probing and backward shift deletion. Keys and values live in
 * parallel arrays, so there are no per-entry objects and no tombstones.
 *
 * <p>Use this map for exact lookups. Choose {@link Long2ObjLinkedMap} if iteration must follow insertion order.
 *
 * <p>The default constructor allocates a table for 16 entries. An expected size of 0 defers allocation to the
 * first insertion.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <V> the value type
 */
@SuppressWarnings("unchecked")
public final class Long2ObjHashMap<V> implements Long2ObjMap<V>, Trimmable {

    private long[] keys;
    private Object[] values;
    private int size;
    private boolean containsZero;

    /**
     * Creates an empty map.
     */
    public Long2ObjHashMap() {
        keys = new long[Linear.DEFAULT_CAPACITY + 1];
        values = new Object[Linear.DEFAULT_CAPACITY + 1];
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
    public Long2ObjHashMap(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            keys = new long[capacity + 1];
            values = new Object[capacity + 1];
        } else {
            keys = SharedArrays.LONGS_2;
            values = SharedArrays.OBJS_2;
        }
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Long2ObjHashMap(Long2ObjMap<? extends V> map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public V get(long key) {
        long[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? (V) values[mask + 1] : null;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            long k = keys[i];
            if (k == key) {
                return (V) values[i];
            }
            if (k == 0) {
                return null;
            }
        }
    }

    @Override
    public V getOrDefault(long key, V fallback) {
        int slot = find(key);
        return slot < 0 ? fallback : (V) values[slot];
    }

    @Override
    public boolean containsKey(long key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(V value) {
        return !forEachWhile((_, v) -> !v.equals(value));
    }

    @Override
    public V put(long key, V value) {
        Objects.requireNonNull(value);
        int slot = locate(key);
        if (slot >= 0) {
            V old = (V) values[slot];
            values[slot] = value;
            return old;
        }
        insert(~slot, key, value);
        return null;
    }

    @Override
    public V putIfAbsent(long key, V value) {
        Objects.requireNonNull(value);
        int slot = locate(key);
        if (slot >= 0) {
            return (V) values[slot];
        }
        insert(~slot, key, value);
        return null;
    }

    @Override
    public V remove(long key) {
        int slot = find(key);
        return slot < 0 ? null : eraseAt(slot);
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(keys, 0);
            Arrays.fill(values, null);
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
    public V computeIfAbsent(long key, LongFunction<? extends V> mapping) {
        int slot = locate(key);
        if (slot >= 0) {
            return (V) values[slot];
        }
        V value = mapping.apply(key);
        if (value != null) {
            insert(~slot, key, value);
        }
        return value;
    }

    @Override
    public V computeIfPresent(long key, LongObjFunction<? super V, ? extends V> remapping) {
        int slot = find(key);
        return slot < 0 ? null : remapAt(slot, remapping.apply(key, (V) values[slot]));
    }

    @Override
    public V compute(long key, LongObjFunction<? super V, ? extends V> remapping) {
        int slot = locate(key);
        if (slot >= 0) {
            return remapAt(slot, remapping.apply(key, (V) values[slot]));
        }
        V value = remapping.apply(key, null);
        if (value != null) {
            insert(~slot, key, value);
        }
        return value;
    }

    @Override
    public V merge(long key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(value);
        int slot = locate(key);
        if (slot >= 0) {
            return remapAt(slot, remapping.apply((V) values[slot], value));
        }
        insert(~slot, key, value);
        return value;
    }

    @Override
    public void forEach(LongObjConsumer<? super V> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(LongObjPredicate<? super V> action) {
        long[] keys = this.keys;
        Object[] values = this.values;
        int capacity = keys.length - 1;
        if (containsZero && !action.test(0, (V) values[capacity])) {
            return false;
        }
        for (int i = capacity - 1; i >= 0; i--) {
            long k = keys[i];
            if (k != 0 && !action.test(k, (V) values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(LongObjPredicate<? super V> filter) {
        int before = size;
        for (Long2ObjCursor<V> cursor = cursor(); cursor.hasNext();) {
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
    public Stream<V> valueStream() {
        return StreamSupport.stream(SlotSpliterator.ofObj(keys, containsZero ? keys.length - 1 : -1, size, values,
                        Spliterator.NONNULL),
                false);
    }

    @Override
    public Long2ObjCursor<V> cursor() {
        return new Cursor();
    }

    @Override
    public Map<Long, V> asMap() {
        return new Long2ObjMapView<>(this);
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

    private void insert(int slot, long key, V value) {
        if (keys == SharedArrays.LONGS_2) {
            keys = new long[Linear.DEFAULT_CAPACITY + 1];
            values = new Object[Linear.DEFAULT_CAPACITY + 1];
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
        long[] oldKeys = keys;
        Object[] oldValues = values;
        int oldCapacity = oldKeys.length - 1;
        long[] keys = new long[capacity + 1];
        Object[] values = new Object[capacity + 1];
        int mask = capacity - 1;
        for (int j = 0; j < oldCapacity; j++) {
            long k = oldKeys[j];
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

    private V eraseAt(int slot) {
        V old = (V) values[slot];
        size--;
        if (slot == keys.length - 1) {
            containsZero = false;
            values[slot] = null;
        } else {
            shift(slot, null);
        }
        return old;
    }

    /**
     * Closes the gap at {@code pos} by moving later entries of the same cluster back. Entries that wrap from the
     * start of the table to its end are reported to {@code wrapped} when it is not {@code null}.
     */
    private void shift(int pos, Cursor wrapped) {
        long[] keys = this.keys;
        Object[] values = this.values;
        int mask = keys.length - 2;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            long k;
            for (;;) {
                if ((k = keys[pos]) == 0) {
                    keys[last] = 0;
                    values[last] = null;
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

    private V remapAt(int slot, V value) {
        if (value == null) {
            eraseAt(slot);
        } else {
            values[slot] = value;
        }
        return value;
    }

    /**
     * Walks slots from the zero slot downward. Backward shift only moves entries toward slots this order has already
     * visited, except for entries that wrap from the start of the table to its end. Removal collects those so they
     * are visited last, by key.
     */
    private final class Cursor implements Long2ObjCursor<V> {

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
            long[] keys = Long2ObjHashMap.this.keys;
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
        public V value() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> get(wrappedKey);
                default -> (V) values[current];
            };
        }

        @Override
        public void value(V value) {
            Objects.requireNonNull(value);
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
                case WRAPPED -> Long2ObjHashMap.this.remove(wrappedKey);
                default -> {
                    size--;
                    if (current == keys.length - 1) {
                        containsZero = false;
                        values[current] = null;
                    } else {
                        shift(current, this);
                    }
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
