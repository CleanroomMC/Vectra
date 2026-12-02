/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.map.bytes;

import com.cleanroommc.vectra.api.function.ByteFunction;
import com.cleanroommc.vectra.api.function.ByteObjConsumer;
import com.cleanroommc.vectra.api.function.ByteObjFunction;
import com.cleanroommc.vectra.api.function.ByteObjPredicate;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2ObjMap;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.internal.SlotSpliterator;
import com.cleanroommc.vectra.view.bytes.Byte2ObjMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.function.BiFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Direct {@link Byte2ObjMap}. A 256-slot value array is indexed by the unsigned key, so nothing hashes or probes.
 * Values are never {@code null}, so an absent key is a {@code null} slot.
 *
 * <p>Use this map for frequent lookups and updates across the byte range. The first insertion allocates
 * space for every possible key. For a fixed, sparse set of keys, {@link Byte2ObjMap#copyOf} packs the
 * values into a smaller array.
 *
 * <p>Modifying the map other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <V> the value type
 */
@SuppressWarnings("unchecked")
public final class Byte2ObjHashMap<V> implements Byte2ObjMap<V>, Trimmable {

    private Object[] values = SharedArrays.OBJS_256;
    private int size;

    /**
     * Creates an empty map.
     */
    public Byte2ObjHashMap() { }

    /**
     * Creates an empty map. Every map holds all 256 keys without resizing, so {@code expectedSize} is only checked.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative
     */
    public Byte2ObjHashMap(int expectedSize) {
        if (expectedSize < 0) {
            throw new IllegalArgumentException("Negative expected size: " + expectedSize);
        }
    }

    /**
     * Creates a map containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Byte2ObjHashMap(Byte2ObjMap<? extends V> map) {
        map.forEach(this::put);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public V get(byte key) {
        return (V) values[key & 0xFF];
    }

    @Override
    public V getOrDefault(byte key, V fallback) {
        V value = (V) values[key & 0xFF];
        return value != null ? value : fallback;
    }

    @Override
    public boolean containsKey(byte key) {
        return values[key & 0xFF] != null;
    }

    @Override
    public boolean containsValue(V value) {
        return !forEachWhile((_, v) -> !v.equals(value));
    }

    @Override
    public V put(byte key, V value) {
        Objects.requireNonNull(value);
        return store(key & 0xFF, value);
    }

    @Override
    public V putIfAbsent(byte key, V value) {
        Objects.requireNonNull(value);
        int i = key & 0xFF;
        V old = (V) values[i];
        return old != null ? old : store(i, value);
    }

    @Override
    public V remove(byte key) {
        return store(key & 0xFF, null);
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(values, null);
            size = 0;
        }
    }

    @Override
    public void trimToSize() {
        if (size == 0) {
            values = SharedArrays.OBJS_256;
        }
    }

    @Override
    public V computeIfAbsent(byte key, ByteFunction<? extends V> mapping) {
        int i = key & 0xFF;
        V old = (V) values[i];
        if (old != null) {
            return old;
        }
        V value = mapping.apply(key);
        store(i, value);
        return value;
    }

    @Override
    public V computeIfPresent(byte key, ByteObjFunction<? super V, ? extends V> remapping) {
        int i = key & 0xFF;
        V old = (V) values[i];
        if (old == null) {
            return null;
        }
        V value = remapping.apply(key, old);
        store(i, value);
        return value;
    }

    @Override
    public V compute(byte key, ByteObjFunction<? super V, ? extends V> remapping) {
        int i = key & 0xFF;
        V value = remapping.apply(key, (V) values[i]);
        store(i, value);
        return value;
    }

    @Override
    public V merge(byte key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(value);
        int i = key & 0xFF;
        V old = (V) values[i];
        V next = old != null ? remapping.apply(old, value) : value;
        store(i, next);
        return next;
    }

    @Override
    public void forEach(ByteObjConsumer<? super V> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean forEachWhile(ByteObjPredicate<? super V> action) {
        if (size == 0) {
            return true;
        }
        Object[] values = this.values;
        for (int i = 0; i < 256; i++) {
            Object v = values[i];
            if (v != null && !action.test((byte) i, (V) v)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(ByteObjPredicate<? super V> filter) {
        int before = size;
        Object[] values = this.values;
        for (int i = 0; i < 256 && size != 0; i++) {
            Object v = values[i];
            if (v != null && filter.test((byte) i, (V) v)) {
                store(i, null);
            }
        }
        return size != before;
    }

    @Override
    public IntStream keyStream() {
        return StreamSupport.intStream(SlotSpliterator.ofByte(values, -1, size, SharedArrays.BYTE_KEYS,
                        Spliterator.DISTINCT | Spliterator.NONNULL),
                false);
    }

    @Override
    public Stream<V> valueStream() {
        return StreamSupport.stream(SlotSpliterator.ofObj(values, -1, size, values, Spliterator.NONNULL), false);
    }

    @Override
    public Byte2ObjCursor<V> cursor() {
        return new Cursor();
    }

    @Override
    public Map<Byte, V> asMap() {
        return new Byte2ObjMapView<>(this);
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
     * Writes slot {@code i}, where {@code null} removes, and returns the previous value.
     */
    private V store(int i, V value) {
        Object[] values = this.values;
        V old = (V) values[i];
        if (old == null) {
            if (value == null) {
                return null;
            }
            if (values == SharedArrays.OBJS_256) {
                values = this.values = new Object[256];
            }
            size++;
        } else if (value == null) {
            size--;
        }
        values[i] = value;
        return old;
    }

    private int nextPresent(int from) {
        Object[] values = this.values;
        while (from < 256 && values[from] == null) {
            from++;
        }
        return from;
    }

    private final class Cursor implements Byte2ObjCursor<V> {

        private int next = nextPresent(0);
        private int current = -1;

        @Override
        public boolean hasNext() {
            return next < 256;
        }

        @Override
        public void next() {
            if (next >= 256) {
                throw new NoSuchElementException();
            }
            current = next;
            next = nextPresent(next + 1);
        }

        @Override
        public byte key() {
            return (byte) slot();
        }

        @Override
        public V value() {
            return (V) values[slot()];
        }

        @Override
        public void value(V value) {
            values[slot()] = Objects.requireNonNull(value);
        }

        @Override
        public void remove() {
            store(slot(), null);
            current = -1;
        }

        private int slot() {
            if (current < 0) {
                throw new IllegalStateException();
            }
            return current;
        }

    }

}
