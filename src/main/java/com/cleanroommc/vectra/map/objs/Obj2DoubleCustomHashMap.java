/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.objs;

import com.cleanroommc.vectra.api.function.HashStrategy;
import com.cleanroommc.vectra.api.function.ObjDoublePredicate;
import com.cleanroommc.vectra.api.function.ObjDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2DoubleMap;
import com.cleanroommc.vectra.api.trait.CustomKeyed;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.objs.Obj2DoubleMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.Spliterator;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ToDoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Open-addressing {@link Obj2DoubleMap} with linear probing and backward shift deletion. Keys, their cached hashes and
 * values live in parallel arrays, so there are no per-entry objects and a probe calls the strategy's {@code equals} only
 * on a hash match. Keys are hashed and compared by a {@link HashStrategy}.
 *
 * <p>The default constructor allocates a table for 16 entries. An expected size of 0 defers allocation to the
 * first insertion.
 *
 * <p>Equality and hashing use the key strategy. Maps compare equal only if they share the same strategy instance.
 * The {@code asMap()} view hands keys of any type to the strategy, which may throw {@link ClassCastException}.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <K> the key type
 */
@SuppressWarnings("unchecked")
public final class Obj2DoubleCustomHashMap<K> implements Obj2DoubleMap<K>, Trimmable, KeySemantics, CustomKeyed<K> {

    private final HashStrategy<? super K> strategy;

    private Object[] keys;
    private int[] hashes;
    private double[] values;
    private int size;

    /**
     * Creates an empty map. Keys are hashed and compared with {@code strategy}.
     *
     * @param strategy hashes and compares the keys
     * @throws NullPointerException if {@code strategy} is {@code null}
     */
    public Obj2DoubleCustomHashMap(HashStrategy<? super K> strategy) {
        this.strategy = Objects.requireNonNull(strategy);
        allocate(Linear.DEFAULT_CAPACITY);
    }

    /**
     * Creates an empty map that holds {@code expectedSize} entries before it resizes. Keys are hashed and compared with
     * {@code strategy}.
     *
     * <p>An {@code expectedSize} of 0 defers allocation to the first insertion.
     *
     * @param expectedSize the number of entries to expect
     * @param strategy hashes and compares the keys
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     * @throws NullPointerException if {@code strategy} is {@code null}
     */
    public Obj2DoubleCustomHashMap(int expectedSize, HashStrategy<? super K> strategy) {
        this.strategy = Objects.requireNonNull(strategy);
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            allocate(capacity);
        } else {
            keys = SharedArrays.OBJS_1;
            hashes = SharedArrays.INTS_1;
            values = SharedArrays.DOUBLES_1;
        }
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public double get(K key) {
        int slot = find(key, hash(key));
        return slot < 0 ? 0 : values[slot];
    }

    @Override
    public double getOrDefault(K key, double fallback) {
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
    public boolean containsValue(double value) {
        return !forEachWhile((_, v) -> Double.doubleToLongBits(v) != Double.doubleToLongBits(value));
    }

    @Override
    public double put(K key, double value) {
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            double old = values[slot];
            values[slot] = value;
            return old;
        }
        insert(~slot, hash, key, value);
        return 0;
    }

    @Override
    public double putIfAbsent(K key, double value) {
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot];
        }
        insert(~slot, hash, key, value);
        return 0;
    }

    @Override
    public double remove(K key) {
        int slot = find(key, hash(key));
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
            Arrays.fill(keys, null);
            Arrays.fill(hashes, 0);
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
    public double addAndGet(K key, double delta) {
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot] += delta;
        }
        insert(~slot, hash, key, delta);
        return delta;
    }

    @Override
    public double getAndAdd(K key, double delta) {
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            double old = values[slot];
            values[slot] = old + delta;
            return old;
        }
        insert(~slot, hash, key, delta);
        return 0;
    }

    @Override
    public double updateAndGet(K key, DoubleUnaryOperator update) {
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot] = update.applyAsDouble(values[slot]);
        }
        double value = update.applyAsDouble(0);
        insert(~slot, hash, key, value);
        return value;
    }

    @Override
    public double getAndUpdate(K key, DoubleUnaryOperator update) {
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            double old = values[slot];
            values[slot] = update.applyAsDouble(old);
            return old;
        }
        insert(~slot, hash, key, update.applyAsDouble(0));
        return 0;
    }

    @Override
    public double computeIfAbsent(K key, ToDoubleFunction<? super K> mapping) {
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot];
        }
        double value = mapping.applyAsDouble(key);
        insert(~slot, hash, key, value);
        return value;
    }

    @Override
    public double computeIfPresent(K key, ObjDoubleToDoubleFunction<? super K> remapping) {
        int slot = find(key, hash(key));
        if (slot < 0) {
            return 0;
        }
        return values[slot] = remapping.applyAsDouble(key, values[slot]);
    }

    @Override
    public double merge(K key, double value, DoubleBinaryOperator remapping) {
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot] = remapping.applyAsDouble(values[slot], value);
        }
        insert(~slot, hash, key, value);
        return value;
    }

    @Override
    public void forEach(ObjDoubleConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ObjDoublePredicate<? super K> action) {
        Object[] keys = this.keys;
        double[] values = this.values;
        for (int i = keys.length - 1; i >= 0; i--) {
            Object k = keys[i];
            if (k != null && !action.test((K) k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(ObjDoublePredicate<? super K> filter) {
        int before = size;
        for (Obj2DoubleCursor<K> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Stream<K> keyStream() {
        return StreamSupport.stream(SlotSpliterator.ofObj(hashes, -1, size, keys,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public DoubleStream valueStream() {
        return StreamSupport.doubleStream(SlotSpliterator.ofDouble(hashes, -1, size, values, Spliterator.NONNULL),
                false);
    }

    @Override
    public Obj2DoubleCursor<K> cursor() {
        return new Cursor();
    }

    @Override
    public Map<K, Double> asMap() {
        return new Obj2DoubleMapView<>(this);
    }

    @Override
    public Object keySemantics() {
        return strategy;
    }

    @Override
    public HashStrategy<? super K> strategy() {
        return strategy;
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

    private int hash(K key) {
        return Hashing.tag(strategy.hashCode(Objects.requireNonNull(key)));
    }

    private void allocate(int capacity) {
        keys = new Object[capacity];
        hashes = new int[capacity];
        values = new double[capacity];
    }

    private int find(K key, int hash) {
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == 0) {
                return -1;
            }
            if (h == hash && strategy.equals(key, (K) keys[i])) {
                return i;
            }
        }
    }

    private int locate(K key, int hash) {
        Object[] keys = this.keys;
        int[] hashes = this.hashes;
        int mask = hashes.length - 1;
        for (int i = hash & mask;; i = (i + 1) & mask) {
            int h = hashes[i];
            if (h == 0) {
                return ~i;
            }
            if (h == hash && strategy.equals(key, (K) keys[i])) {
                return i;
            }
        }
    }

    private void insert(int slot, int hash, K key, double value) {
        if (keys == SharedArrays.OBJS_1) {
            allocate(Linear.DEFAULT_CAPACITY);
            slot = ~locate(key, hash);
        }
        keys[slot] = key;
        hashes[slot] = hash;
        values[slot] = value;
        if (++size > Linear.maxFill(keys.length)) {
            rehash(keys.length << 1);
        }
    }

    private void rehash(int capacity) {
        Object[] oldKeys = keys;
        int[] oldHashes = hashes;
        double[] oldValues = values;
        allocate(capacity);
        Object[] keys = this.keys;
        int mask = capacity - 1;
        for (int j = 0; j < oldKeys.length; j++) {
            Object k = oldKeys[j];
            if (k != null) {
                int i = oldHashes[j] & mask;
                while (keys[i] != null) {
                    i = (i + 1) & mask;
                }
                keys[i] = k;
                hashes[i] = oldHashes[j];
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
        int[] hashes = this.hashes;
        double[] values = this.values;
        int mask = keys.length - 1;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            Object k;
            for (;;) {
                if ((k = keys[pos]) == null) {
                    keys[last] = null;
                    hashes[last] = 0;
                    return;
                }
                if (Linear.canShift(last, pos, hashes[pos] & mask)) {
                    break;
                }
                pos = (pos + 1) & mask;
            }
            if (wrapped != null && pos < last) {
                wrapped.addWrapped(k);
            }
            keys[last] = k;
            hashes[last] = hashes[pos];
            values[last] = values[pos];
        }
    }

    /**
     * Walks slots downward. Backward shift only moves entries toward slots this order has already visited, except
     * for entries that wrap from the start of the table to its end. Removal collects those so they are visited last,
     * by key.
     */
    private final class Cursor implements Obj2DoubleCursor<K> {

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
            Object[] keys = Obj2DoubleCustomHashMap.this.keys;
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
                case WRAPPED -> Obj2DoubleCustomHashMap.this.remove(wrappedKey);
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
