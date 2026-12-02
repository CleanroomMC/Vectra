/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.weak.refs;

import com.cleanroommc.vectra.api.function.ObjIntPredicate;
import com.cleanroommc.vectra.api.function.ObjIntToIntFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2IntCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.KeySemantics;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.WeakKey;
import com.cleanroommc.vectra.view.objs.Obj2IntMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * {@link Obj2IntMap} that holds its keys weakly and compares them by identity, like a
 * {@link java.util.WeakHashMap} keyed by {@code ==} and {@link System#identityHashCode}. Once a key is only weakly
 * reachable, the garbage collector may clear it, and its entry disappears from the map.
 *
 * <p>Equality and hashing use identity for keys.
 *
 * <p>Open addressing with linear probing and backward shift deletion. Each slot holds a weak reference to its key, the
 * key's cached hash and the value.
 *
 * <p>Reads never modify the table, so threads may read concurrently while nobody writes. {@link #size()} and every
 * write first drop the entries whose keys were cleared. Until then, a cleared entry still takes up a slot, but reads,
 * iteration and streams skip it.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <K> the key type
 */
@SuppressWarnings("unchecked")
public final class WeakRef2IntHashMap<K> extends WeakRefHashCore<K> implements Obj2IntMap<K>, KeySemantics.Identity {

    /**
     * Creates an empty map.
     */
    public WeakRef2IntHashMap() {
        super(Linear.LOW_LOAD_DEFAULT_CAPACITY, true);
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
    public WeakRef2IntHashMap(int expectedSize) {
        super(expectedSize == 0 ? 0 : Linear.weakCapacityFor(expectedSize), true);
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public WeakRef2IntHashMap(Obj2IntMap<? extends K> map) {
        this(map.size());
        putAll(map);
    }

    @Override
    public int get(K key) {
        int slot = find(key, hash(key));
        return slot < 0 ? 0 : values[slot];
    }

    @Override
    public int getOrDefault(K key, int fallback) {
        int slot = find(key, hash(key));
        return slot < 0 ? fallback : values[slot];
    }

    @Override
    public OptionalInt getOptional(K key) {
        int slot = find(key, hash(key));
        return slot < 0 ? OptionalInt.empty() : OptionalInt.of(values[slot]);
    }

    @Override
    public boolean containsKey(K key) {
        return find(key, hash(key)) >= 0;
    }

    @Override
    public boolean containsValue(int value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public int put(K key, int value) {
        return put(key, value, null);
    }

    private int put(K key, int value, boolean[] present) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            if (present != null) {
                present[0] = true;
            }
            int old = values[slot];
            values[slot] = value;
            return old;
        }
        insert(~slot, hash, key, value);
        return 0;
    }

    @Override
    public int putIfAbsent(K key, int value) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot];
        }
        insert(~slot, hash, key, value);
        return 0;
    }

    @Override
    public int remove(K key) {
        return remove(key, null);
    }

    private int remove(K key, boolean[] present) {
        expunge();
        int slot = find(key, hash(key));
        if (slot < 0) {
            return 0;
        }
        if (present != null) {
            present[0] = true;
        }
        int old = values[slot];
        eraseAt(slot);
        return old;
    }

    @Override
    public int addAndGet(K key, int delta) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot] += delta;
        }
        insert(~slot, hash, key, delta);
        return delta;
    }

    @Override
    public int getAndAdd(K key, int delta) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            int old = values[slot];
            values[slot] = old + delta;
            return old;
        }
        insert(~slot, hash, key, delta);
        return 0;
    }

    @Override
    public int updateAndGet(K key, IntUnaryOperator update) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot] = update.applyAsInt(values[slot]);
        }
        int value = update.applyAsInt(0);
        insert(~slot, hash, key, value);
        return value;
    }

    @Override
    public int getAndUpdate(K key, IntUnaryOperator update) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            int old = values[slot];
            values[slot] = update.applyAsInt(old);
            return old;
        }
        insert(~slot, hash, key, update.applyAsInt(0));
        return 0;
    }

    @Override
    public int computeIfAbsent(K key, ToIntFunction<? super K> mapping) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot];
        }
        int value = mapping.applyAsInt(key);
        insert(~slot, hash, key, value);
        return value;
    }

    @Override
    public int computeIfPresent(K key, ObjIntToIntFunction<? super K> remapping) {
        expunge();
        int slot = find(key, hash(key));
        if (slot < 0) {
            return 0;
        }
        return values[slot] = remapping.applyAsInt(key, values[slot]);
    }

    @Override
    public int merge(K key, int value, IntBinaryOperator remapping) {
        expunge();
        int hash = hash(key);
        int slot = locate(key, hash);
        if (slot >= 0) {
            return values[slot] = remapping.applyAsInt(values[slot], value);
        }
        insert(~slot, hash, key, value);
        return value;
    }

    @Override
    public void forEach(ObjIntConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ObjIntPredicate<? super K> action) {
        Object[] keys = this.keys;
        int[] values = this.values;
        for (int i = keys.length - 1; i >= 0; i--) {
            Object k = keys[i];
            if (k != null && (k = ((WeakKey) k).get()) != null && !action.test((K) k, values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(ObjIntPredicate<? super K> filter) {
        expunge();
        int before = size;
        for (Obj2IntCursor<K> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Stream<K> keyStream() {
        return Arrays.stream(keys).map(k -> k == null ? null : (K) ((WeakKey) k).get()).filter(Objects::nonNull);
    }

    @Override
    public IntStream valueStream() {
        Object[] keys = this.keys;
        int[] values = this.values;
        return IntStream.range(0, keys.length)
                .filter(i -> keys[i] != null && ((WeakKey) keys[i]).get() != null)
                .map(i -> values[i]);
    }

    @Override
    public Obj2IntCursor<K> cursor() {
        return new Cursor();
    }

    @Override
    public Map<K, Integer> asMap() {
        return new Obj2IntMapView<>(this, this::putBoxed, this::removeBoxed);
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

    private Integer putBoxed(K key, int value) {
        boolean[] present = new boolean[1];
        int old = put(key, value, present);
        return present[0] ? old : null;
    }

    private Integer removeBoxed(K key) {
        boolean[] present = new boolean[1];
        int old = remove(key, present);
        return present[0] ? old : null;
    }

    private final class Cursor extends Walker implements Obj2IntCursor<K> {

        @Override
        public void next() {
            step();
        }

        @Override
        public int value() {
            return switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> get(currentKey);
                default -> values[current];
            };
        }

        @Override
        public void value(int value) {
            switch (current) {
                case NONE -> throw new IllegalStateException();
                case WRAPPED -> values[find(currentKey, hash(currentKey))] = value;
                default -> values[current] = value;
            }
        }

    }

}
