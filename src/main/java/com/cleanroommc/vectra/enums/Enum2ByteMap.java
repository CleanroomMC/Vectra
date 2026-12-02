/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.enums;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjByteConsumer;
import com.cleanroommc.vectra.api.function.ObjBytePredicate;
import com.cleanroommc.vectra.api.function.ObjByteToByteFunction;
import com.cleanroommc.vectra.api.function.ToByteFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2ByteCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ByteMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.EnumUniverse;
import com.cleanroommc.vectra.view.objs.Obj2ByteMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Use this {@link Obj2ByteMap} for frequent lookups by constants of one enum. The ordinal indexes the value
 * array directly. Storage scales with the number of declared constants, and traversal follows declaration order.
 *
 * <p>Lookups with a key of another enum find nothing, and inserting one throws {@link ClassCastException}.
 *
 * @param <K> the key type
 */
@SuppressWarnings("unchecked")
public final class Enum2ByteMap<K extends Enum<K>> implements Obj2ByteMap<K> {

    private final Class<K> keyType;
    private final K[] universe;
    // Zero at absent keys, so get needs no presence check
    private final byte[] values;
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
    public Enum2ByteMap(Class<K> keyType) {
        this.keyType = keyType;
        universe = EnumUniverse.of(keyType);
        values = new byte[universe.length];
        present = new long[universe.length > 64 ? (universe.length + 63) >>> 6 : 0];
    }

    /**
     * Creates a map with the same key type and entries as {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Enum2ByteMap(Enum2ByteMap<K> map) {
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
    public byte get(K key) {
        return EnumUniverse.isConstantOf(key, keyType) ? values[key.ordinal()] : 0;
    }

    @Override
    public byte getOrDefault(K key, byte fallback) {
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
    public boolean containsValue(byte value) {
        return !forEachWhile((_, v) -> v != value);
    }

    @Override
    public byte put(K key, byte value) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            byte old = values[ordinal];
            values[ordinal] = value;
            return old;
        }
        insert(~ordinal, key, value);
        return 0;
    }

    @Override
    public byte putIfAbsent(K key, byte value) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return values[ordinal];
        }
        insert(~ordinal, key, value);
        return 0;
    }

    @Override
    public byte remove(K key) {
        int ordinal = find(key);
        if (ordinal < 0) {
            return 0;
        }
        byte old = values[ordinal];
        eraseAt(ordinal);
        return old;
    }

    @Override
    public byte addAndGet(K key, byte delta) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return values[ordinal] += delta;
        }
        insert(~ordinal, key, delta);
        return delta;
    }

    @Override
    public byte getAndAdd(K key, byte delta) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            byte old = values[ordinal];
            values[ordinal] = (byte) (old + delta);
            return old;
        }
        insert(~ordinal, key, delta);
        return 0;
    }

    @Override
    public byte updateAndGet(K key, ByteUnaryOperator update) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return values[ordinal] = update.applyAsByte(values[ordinal]);
        }
        byte value = update.applyAsByte((byte) 0);
        insert(~ordinal, key, value);
        return value;
    }

    @Override
    public byte getAndUpdate(K key, ByteUnaryOperator update) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            byte old = values[ordinal];
            values[ordinal] = update.applyAsByte(old);
            return old;
        }
        insert(~ordinal, key, update.applyAsByte((byte) 0));
        return 0;
    }

    @Override
    public byte computeIfAbsent(K key, ToByteFunction<? super K> mapping) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return values[ordinal];
        }
        byte value = mapping.applyAsByte(key);
        insert(~ordinal, key, value);
        return value;
    }

    @Override
    public byte computeIfPresent(K key, ObjByteToByteFunction<? super K> remapping) {
        int ordinal = find(key);
        if (ordinal < 0) {
            return 0;
        }
        return values[ordinal] = remapping.applyAsByte(key, values[ordinal]);
    }

    @Override
    public byte merge(K key, byte value, ByteBinaryOperator remapping) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return values[ordinal] = remapping.applyAsByte(values[ordinal], value);
        }
        insert(~ordinal, key, value);
        return value;
    }

    @Override
    public void forEach(ObjByteConsumer<? super K> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean removeIf(ObjBytePredicate<? super K> filter) {
        int before = size;
        for (Obj2ByteCursor<K> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<K, Byte> asMap() {
        return new Obj2ByteMapView<>(this);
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
            Arrays.fill(values, (byte) 0);
            size = 0;
        }
    }

    @Override
    public boolean forEachWhile(ObjBytePredicate<? super K> action) {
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
    public Obj2ByteCursor<K> cursor() {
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

    private void insert(int ordinal, K key, byte value) {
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

    private final class Cursor implements Obj2ByteCursor<K> {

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
        public byte value() {
            return values[current()];
        }

        @Override
        public void value(byte value) {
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
