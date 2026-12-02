/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.enums;

import com.cleanroommc.vectra.api.function.BooleanBinaryOperator;
import com.cleanroommc.vectra.api.function.BooleanUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjBooleanPredicate;
import com.cleanroommc.vectra.api.function.ObjBooleanToBooleanFunction;
import com.cleanroommc.vectra.api.function.ToBooleanFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2BooleanMap;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.EnumUniverse;
import com.cleanroommc.vectra.view.objs.Obj2BooleanMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Use this {@link Obj2BooleanMap} for frequent lookups by constants of one enum. The ordinal indexes the value
 * array directly. Storage scales with the number of declared constants, and traversal follows declaration order.
 *
 * <p>Lookups with a key of another enum find nothing, and inserting one throws {@link ClassCastException}.
 *
 * @param <K> the key type
 */
@SuppressWarnings("unchecked")
public final class Enum2BooleanMap<K extends Enum<K>> implements Obj2BooleanMap<K> {

    private final Class<K> keyType;
    private final K[] universe;
    // Zero at absent keys, so get needs no presence check
    private final long[] values;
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
    public Enum2BooleanMap(Class<K> keyType) {
        this.keyType = keyType;
        universe = EnumUniverse.of(keyType);
        values = new long[Bits.words(universe.length)];
        present = new long[universe.length > 64 ? (universe.length + 63) >>> 6 : 0];
    }

    /**
     * Creates a map with the same key type and entries as {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Enum2BooleanMap(Enum2BooleanMap<K> map) {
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
    public boolean get(K key) {
        return EnumUniverse.isConstantOf(key, keyType) ? Bits.get(values, key.ordinal()) : false;
    }

    @Override
    public boolean getOrDefault(K key, boolean fallback) {
        int ordinal = find(key);
        return ordinal < 0 ? fallback : Bits.get(values, ordinal);
    }

    @Override
    public OptionalInt getOptional(K key) {
        int ordinal = find(key);
        return ordinal < 0 ? OptionalInt.empty() : OptionalInt.of((Bits.get(values, ordinal) ? 1 : 0));
    }

    @Override
    public boolean containsKey(K key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(boolean value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public boolean put(K key, boolean value) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            boolean old = Bits.get(values, ordinal);
            Bits.set(values, ordinal, value);
            return old;
        }
        insert(~ordinal, key, value);
        return false;
    }

    @Override
    public boolean putIfAbsent(K key, boolean value) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return Bits.get(values, ordinal);
        }
        insert(~ordinal, key, value);
        return false;
    }

    @Override
    public boolean remove(K key) {
        int ordinal = find(key);
        if (ordinal < 0) {
            return false;
        }
        boolean old = Bits.get(values, ordinal);
        eraseAt(ordinal);
        return old;
    }

    @Override
    public boolean updateAndGet(K key, BooleanUnaryOperator update) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return Bits.set(values, ordinal, update.applyAsBoolean(Bits.get(values, ordinal)));
        }
        boolean value = update.applyAsBoolean(false);
        insert(~ordinal, key, value);
        return value;
    }

    @Override
    public boolean getAndUpdate(K key, BooleanUnaryOperator update) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            boolean old = Bits.get(values, ordinal);
            Bits.set(values, ordinal, update.applyAsBoolean(old));
            return old;
        }
        insert(~ordinal, key, update.applyAsBoolean(false));
        return false;
    }

    @Override
    public boolean computeIfAbsent(K key, ToBooleanFunction<? super K> mapping) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return Bits.get(values, ordinal);
        }
        boolean value = mapping.applyAsBoolean(key);
        insert(~ordinal, key, value);
        return value;
    }

    @Override
    public boolean computeIfPresent(K key, ObjBooleanToBooleanFunction<? super K> remapping) {
        int ordinal = find(key);
        if (ordinal < 0) {
            return false;
        }
        return Bits.set(values, ordinal, remapping.applyAsBoolean(key, Bits.get(values, ordinal)));
    }

    @Override
    public boolean merge(K key, boolean value, BooleanBinaryOperator remapping) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return Bits.set(values, ordinal, remapping.applyAsBoolean(Bits.get(values, ordinal), value));
        }
        insert(~ordinal, key, value);
        return value;
    }

    @Override
    public void forEach(ObjBooleanConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean removeIf(ObjBooleanPredicate<? super K> filter) {
        int before = size;
        for (Obj2BooleanCursor<K> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<K, Boolean> asMap() {
        return new Obj2BooleanMapView<>(this);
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
            Arrays.fill(values, 0L);
            size = 0;
        }
    }

    @Override
    public boolean forEachWhile(ObjBooleanPredicate<? super K> action) {
        for (int i = 0; i < universe.length; i++) {
            if (occupied(i) && !action.test(universe[i], Bits.get(values, i))) {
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
        return IntStream.range(0, universe.length).filter(this::occupied).map(i -> Bits.get(values, i) ? 1 : 0);
    }

    @Override
    public Obj2BooleanCursor<K> cursor() {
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

    private void insert(int ordinal, K key, boolean value) {
        if (present.length == 0) {
            low |= 1L << ordinal;
        } else {
            present[ordinal >>> 6] |= 1L << ordinal;
        }
        Bits.set(values, ordinal, value);
        size++;
    }

    private void eraseAt(int ordinal) {
        Bits.set(values, ordinal, false);
        if (present.length == 0) {
            low &= ~(1L << ordinal);
        } else {
            present[ordinal >>> 6] &= ~(1L << ordinal);
        }
        size--;
    }

    private final class Cursor implements Obj2BooleanCursor<K> {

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
        public boolean value() {
            return Bits.get(values, current());
        }

        @Override
        public void value(boolean value) {
            Bits.set(values, current(), value);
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
