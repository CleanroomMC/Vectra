/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.refs;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatPredicate;
import com.cleanroommc.vectra.api.function.ObjFloatToFloatFunction;
import com.cleanroommc.vectra.api.function.ToFloatFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2FloatMap;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.objs.Obj2FloatMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Open-addressing {@link Obj2FloatMap} that compares keys by identity and hashes them with
 * {@link System#identityHashCode}, like {@link java.util.IdentityHashMap}. Keys and values live in parallel arrays,
 * with linear probing and backward shift deletion, so there are no per-entry objects. A probe is one reference compare
 * per slot.
 *
 * <p>Use this map to track distinct instances even when they compare equal. Use
 * {@link Obj2FloatMap#create()} when equal keys should share a value.
 *
 * <p>The default constructor allocates a table for 16 entries. An expected size of 0 defers allocation to the
 * first insertion.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <K> the key type
 */
@SuppressWarnings("unchecked")
public final class Ref2FloatHashMap<K> implements Obj2FloatMap<K>, Trimmable, KeySemantics.Identity {

    private Object[] keys;
    private float[] values;
    private int size;

    /**
     * Creates an empty map.
     */
    public Ref2FloatHashMap() {
        allocate(Linear.DEFAULT_CAPACITY);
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
    public Ref2FloatHashMap(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            allocate(capacity);
        } else {
            keys = SharedArrays.OBJS_1;
            values = SharedArrays.FLOATS_1;
        }
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Ref2FloatHashMap(Obj2FloatMap<? extends K> map) {
        this(map.size());
        putAll(map);
    }

    /**
     * Hashes by identity. Rejects {@code null}, which would otherwise match an empty slot.
     */
    private static int hash(Object key) {
        return Hashing.mix(System.identityHashCode(Objects.requireNonNull(key)));
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public float get(K key) {
        int slot = find(key, hash(key));
        return slot < 0 ? 0 : values[slot];
    }

    @Override
    public float getOrDefault(K key, float fallback) {
        int slot = find(key, hash(key));
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalDouble getOptional(K key) {
        int slot = find(key, hash(key));
        return slot < 0 ? OptionalDouble.empty() : OptionalDouble.of(values[slot]);
    }

    @Override
    public boolean containsKey(K key) {
        return find(key, hash(key)) >= 0;
    }

    @Override
    public boolean containsValue(float value) {
        return !forEachWhile((_, v) -> Float.floatToIntBits(v) != Float.floatToIntBits(value));
    }

    @Override
    public float put(K key, float value) {
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            float old = values[slot];
            values[slot] = value;
            return old;
        }
        insert(~slot, hash, key, value);
        return 0;
    }

    @Override
    public float putIfAbsent(K key, float value) {
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot];
        }
        insert(~slot, hash, key, value);
        return 0;
    }

    @Override
    public float remove(K key) {
        int slot = find(key, hash(key));
        if (slot < 0) {
            return 0;
        }
        float old = values[slot];
        eraseAt(slot);
        return old;
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(keys, null);
            size = 0;
        }
    }

    @Override
    public void trimToSize() {
        int capacity = Linear.capacityFor(size);
        if (capacity < keys.length) {
            rehash(capacity);
        }
    }

    @Override
    public float addAndGet(K key, float delta) {
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot] += delta;
        }
        insert(~slot, hash, key, delta);
        return delta;
    }

    @Override
    public float getAndAdd(K key, float delta) {
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            float old = values[slot];
            values[slot] = old + delta;
            return old;
        }
        insert(~slot, hash, key, delta);
        return 0;
    }

    @Override
    public float updateAndGet(K key, FloatUnaryOperator update) {
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot] = update.applyAsFloat(values[slot]);
        }
        float value = update.applyAsFloat(0);
        insert(~slot, hash, key, value);
        return value;
    }

    @Override
    public float getAndUpdate(K key, FloatUnaryOperator update) {
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            float old = values[slot];
            values[slot] = update.applyAsFloat(old);
            return old;
        }
        insert(~slot, hash, key, update.applyAsFloat(0));
        return 0;
    }

    @Override
    public float computeIfAbsent(K key, ToFloatFunction<? super K> mapping) {
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot];
        }
        float value = mapping.applyAsFloat(key);
        insert(~slot, hash, key, value);
        return value;
    }

    @Override
    public float computeIfPresent(K key, ObjFloatToFloatFunction<? super K> remapping) {
        int slot = find(key, hash(key));
        if (slot < 0) {
            return 0;
        }
        return values[slot] = remapping.applyAsFloat(key, values[slot]);
    }

    @Override
    public float merge(K key, float value, FloatBinaryOperator remapping) {
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot] = remapping.applyAsFloat(values[slot], value);
        }
        insert(~slot, hash, key, value);
        return value;
    }

    @Override
    public void forEach(ObjFloatConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ObjFloatPredicate<? super K> action) {
        Object[] keys = this.keys;
        float[] values = this.values;
        for (int i = keys.length - 1; i >= 0; i--) {
            Object k = keys[i];
            if (k != null && !action.test((K) k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(ObjFloatPredicate<? super K> filter) {
        int before = size;
        for (Obj2FloatCursor<K> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Stream<K> keyStream() {
        return StreamSupport.stream(SlotSpliterator.ofObj(keys, -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public DoubleStream valueStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofFloat(keys, -1, size, values, Spliterator.NONNULL), false);
    }

    @Override
    public Obj2FloatCursor<K> cursor() {
        return new Cursor();
    }

    @Override
    public Map<K, Float> asMap() {
        return new Obj2FloatMapView<>(this);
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

    private void allocate(int capacity) {
        keys = new Object[capacity];
        values = new float[capacity];
    }

    private int find(K key, int hash) {
        Object[] keys = this.keys;
        int mask = keys.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            Object k = keys[i];
            if (k == null) {
                return -1;
            }
            if (k == key) {
                return i;
            }
        }
    }

    private int locate(K key, int hash) {
        Object[] keys = this.keys;
        int mask = keys.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            Object k = keys[i];
            if (k == null) {
                return ~i;
            }
            if (k == key) {
                return i;
            }
        }
    }

    private void insert(int slot, int hash, K key, float value) {
        if (keys == SharedArrays.OBJS_1) {
            allocate(Linear.DEFAULT_CAPACITY);
            slot = ~locate(key, hash);
        }
        keys[slot] = key;
        values[slot] = value;
        if (++size > Linear.maxFill(keys.length)) {
            rehash(keys.length << 1);
        }
    }

    private void rehash(int capacity) {
        Object[] oldKeys = keys;
        float[] oldValues = values;
        allocate(capacity);
        Object[] keys = this.keys;
        int mask = capacity - 1;
        for (int j = 0; j < oldKeys.length; j++) {
            Object k = oldKeys[j];
            if (k != null) {
                int i = hash(k) & mask;
                while (keys[i] != null) {
                    i = (i + 1) & mask;
                }
                keys[i] = k;
                values[i] = oldValues[j];
            }
        }
    }

    private void eraseAt(int slot) {
        size--;
        shift(slot, null);
    }

    /**
     * Closes the gap at {@code pos} by moving later entries of the same cluster back. Entries that wrap from the
     * start of the table to its end are reported to {@code wrapped} when it is not {@code null}.
     */
    private void shift(int pos, Cursor wrapped) {
        Object[] keys = this.keys;
        float[] values = this.values;
        int mask = keys.length - 1;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            Object k;
            for (;;) {
                if ((k = keys[pos]) == null) {
                    keys[last] = null;
                    return;
                }
                if (Linear.canShift(last, pos, hash(k) & mask)) {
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
     * Walks slots downward. Backward shift only moves entries toward slots this order has already visited, except
     * for entries that wrap from the start of the table to its end. Removal collects those so they are visited last,
     * by key.
     */
    private final class Cursor implements Obj2FloatCursor<K> {

        private static final int NONE = -1;
        private static final int WRAPPED = -2;

        private int pos = keys.length;
        private int remaining = size;
        private int current = NONE;
        private Object[] wrapped;
        private int wrappedCount;
        private K wrappedKey;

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
            Object[] keys = Ref2FloatHashMap.this.keys;
            while (--pos >= 0) {
                if (keys[pos] != null) {
                    current = pos;
                    return;
                }
            }
            current = WRAPPED;
            wrappedKey = (K) wrapped[--wrappedCount];
            wrapped[wrappedCount] = null;
        }

        @Override
        public K key() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> wrappedKey;
                default -> (K) keys[current];
            };
        }

        @Override
        public float value() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> get(wrappedKey);
                default -> values[current];
            };
        }

        @Override
        public void value(float value) {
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
                case WRAPPED -> Ref2FloatHashMap.this.remove(wrappedKey);
                default -> {
                    size--;
                    shift(current, this);
                }
            }
            current = NONE;
        }

        void addWrapped(Object key) {
            if (wrapped == null) {
                wrapped = new Object[2];
            } else if (wrappedCount == wrapped.length) {
                wrapped = Arrays.copyOf(wrapped, wrappedCount << 1);
            }
            wrapped[wrappedCount++] = key;
        }

    }

}
