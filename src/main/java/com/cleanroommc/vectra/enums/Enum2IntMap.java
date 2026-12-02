/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.enums;

import com.cleanroommc.vectra.api.function.ObjIntPredicate;
import com.cleanroommc.vectra.api.function.ObjIntToIntFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2IntCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.EnumUniverse;
import com.cleanroommc.vectra.view.objs.Obj2IntMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Use this {@link Obj2IntMap} for frequent lookups by constants of one enum. The ordinal indexes the value
 * array directly. Storage scales with the number of declared constants, and traversal follows declaration order.
 *
 * <p>Lookups with a key of another enum find nothing, and inserting one throws {@link ClassCastException}.
 *
 * @param <K> the key type
 */
@SuppressWarnings("unchecked")
public final class Enum2IntMap<K extends Enum<K>> implements Obj2IntMap<K> {

    private final Class<K> keyType;
    private final K[] universe;
    // Zero at absent keys, so get needs no presence check
    private final int[] values;
    // Empty when the universe fits in low
    private final long[] present;

    private long low;

    private int size;

    /**
     * Creates an empty map for the constants of {@code keyType}.
     *
     * @param keyType the enum class of the keys
     * @throws IllegalArgumentException if {@code keyType} is not an enum class
     */
    public Enum2IntMap(Class<K> keyType) {
        this.keyType = keyType;
        universe = EnumUniverse.of(keyType);
        values = new int[universe.length];
        present = new long[universe.length > 64 ? (universe.length + 63) >>> 6 : 0];
    }

    /**
     * Creates a map with the same key type and entries as {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Enum2IntMap(Enum2IntMap<K> map) {
        keyType = map.keyType;
        universe = map.universe;
        values = map.values.clone();
        present = map.present.clone();
        low = map.low;
        size = map.size;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public int get(K key) {
        return EnumUniverse.isConstantOf(key, keyType) ? values[key.ordinal()] : 0;
    }

    @Override
    public int getOrDefault(K key, int fallback) {
        int ordinal = find(key);
        return ordinal < 0 ? fallback : values[ordinal];
    }

    @Override
    public OptionalInt getOptional(K key) {
        int ordinal = find(key);
        return ordinal < 0 ? OptionalInt.empty() : OptionalInt.of(values[ordinal]);
    }

    @Override
    public boolean containsKey(K key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(int value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public int put(K key, int value) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            int old = values[ordinal];
            values[ordinal] = value;
            return old;
        }
        insert(~ordinal, key, value);
        return 0;
    }

    @Override
    public int putIfAbsent(K key, int value) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return values[ordinal];
        }
        insert(~ordinal, key, value);
        return 0;
    }

    @Override
    public int remove(K key) {
        int ordinal = find(key);
        if (ordinal < 0) {
            return 0;
        }
        int old = values[ordinal];
        eraseAt(ordinal);
        return old;
    }

    @Override
    public int addAndGet(K key, int delta) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return values[ordinal] += delta;
        }
        insert(~ordinal, key, delta);
        return delta;
    }

    @Override
    public int getAndAdd(K key, int delta) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            int old = values[ordinal];
            values[ordinal] = old + delta;
            return old;
        }
        insert(~ordinal, key, delta);
        return 0;
    }

    @Override
    public int updateAndGet(K key, IntUnaryOperator update) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return values[ordinal] = update.applyAsInt(values[ordinal]);
        }
        int value = update.applyAsInt(0);
        insert(~ordinal, key, value);
        return value;
    }

    @Override
    public int getAndUpdate(K key, IntUnaryOperator update) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            int old = values[ordinal];
            values[ordinal] = update.applyAsInt(old);
            return old;
        }
        insert(~ordinal, key, update.applyAsInt(0));
        return 0;
    }

    @Override
    public int computeIfAbsent(K key, ToIntFunction<? super K> mapping) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return values[ordinal];
        }
        int value = mapping.applyAsInt(key);
        insert(~ordinal, key, value);
        return value;
    }

    @Override
    public int computeIfPresent(K key, ObjIntToIntFunction<? super K> remapping) {
        int ordinal = find(key);
        if (ordinal < 0) {
            return 0;
        }
        return values[ordinal] = remapping.applyAsInt(key, values[ordinal]);
    }

    @Override
    public int merge(K key, int value, IntBinaryOperator remapping) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return values[ordinal] = remapping.applyAsInt(values[ordinal], value);
        }
        insert(~ordinal, key, value);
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
    public boolean removeIf(ObjIntPredicate<? super K> filter) {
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
    public Map<K, Integer> asMap() {
        return new Obj2IntMapView<>(this);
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
            low = 0;
            Arrays.fill(present, 0);
            Arrays.fill(values, 0);
            size = 0;
        }
    }

    @Override
    public boolean forEachWhile(ObjIntPredicate<? super K> action) {
        for (int i = 0; i < universe.length; i++) {
            if (occupied(i) && !action.test(universe[i], values[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Stream<K> keyStream() {
        return IntStream.range(0, universe.length).filter(this::occupied).mapToObj(i -> universe[i]);
    }

    @Override
    public IntStream valueStream() {
        return IntStream.range(0, universe.length).filter(this::occupied).map(i -> values[i]);
    }

    @Override
    public Obj2IntCursor<K> cursor() {
        return new Cursor();
    }

    private boolean occupied(int i) {
        long[] present = this.present;
        return ((present.length == 0 ? low : present[i >>> 6]) & 1L << i) != 0;
    }

    /**
     * Returns the ordinal of {@code key} if this map holds it, or {@code -1}.
     */
    private int find(K key) {
        if (!EnumUniverse.isConstantOf(key, keyType)) {
            return -1;
        }
        int ordinal = key.ordinal();
        return occupied(ordinal) ? ordinal : -1;
    }

    /**
     * Returns the ordinal of {@code key} if this map holds it, or its complement.
     *
     * @throws ClassCastException if {@code key} is not a constant of the key type
     */
    private int locate(K key) {
        if (!EnumUniverse.isConstantOf(key, keyType)) {
            throw new ClassCastException(key.getClass() + " is not " + keyType);
        }
        int ordinal = key.ordinal();
        return occupied(ordinal) ? ordinal : ~ordinal;
    }

    private void insert(int ordinal, K key, int value) {
        if (present.length == 0) {
            low |= 1L << ordinal;
        } else {
            present[ordinal >>> 6] |= 1L << ordinal;
        }
        values[ordinal] = value;
        size++;
    }

    private void eraseAt(int ordinal) {
        values[ordinal] = 0;
        if (present.length == 0) {
            low &= ~(1L << ordinal);
        } else {
            present[ordinal >>> 6] &= ~(1L << ordinal);
        }
        size--;
    }

    private final class Cursor implements Obj2IntCursor<K> {

        private int next = advance(0);
        private int current = -1;

        @Override
        public boolean hasNext() {
            return next < universe.length;
        }

        @Override
        public void next() {
            if (next >= universe.length) {
                throw new NoSuchElementException();
            }
            current = next;
            next = advance(next + 1);
        }

        @Override
        public K key() {
            return universe[current()];
        }

        @Override
        public int value() {
            return values[current()];
        }

        @Override
        public void value(int value) {
            values[current()] = value;
        }

        @Override
        public void remove() {
            eraseAt(current());
            current = -1;
        }

        private int advance(int from) {
            while (from < universe.length && !occupied(from)) {
                from++;
            }
            return from;
        }

        private int current() {
            if (current < 0) {
                throw new IllegalStateException();
            }
            return current;
        }

    }

}
