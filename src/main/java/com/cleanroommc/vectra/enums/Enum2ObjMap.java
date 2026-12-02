/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.enums;

import com.cleanroommc.vectra.api.map.objs.Obj2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2ObjMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.EnumUniverse;
import com.cleanroommc.vectra.view.objs.Obj2ObjMapView;

import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Use this {@link Obj2ObjMap} for frequent lookups by constants of one enum. The ordinal indexes the value
 * array directly. Storage scales with the number of declared constants, and traversal follows declaration order.
 *
 * <p>Lookups with a key of another enum find nothing, and inserting one throws {@link ClassCastException}.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
@SuppressWarnings("unchecked")
public final class Enum2ObjMap<K extends Enum<K>, V> implements Obj2ObjMap<K, V> {

    private final Class<K> keyType;
    private final K[] universe;
    private final Object[] values;

    private int size;

    /**
     * Creates an empty map for the constants of {@code keyType}.
     *
     * @param keyType the enum class of the keys
     * @throws IllegalArgumentException if {@code keyType} is not an enum class
     */
    public Enum2ObjMap(Class<K> keyType) {
        this.keyType = keyType;
        universe = EnumUniverse.of(keyType);
        values = new Object[universe.length];
    }

    /**
     * Creates a map with the same key type and entries as {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Enum2ObjMap(Enum2ObjMap<K, ? extends V> map) {
        keyType = map.keyType;
        universe = map.universe;
        values = map.values.clone();
        size = map.size;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public V get(K key) {
        int ordinal = find(key);
        return ordinal < 0 ? null : (V) values[ordinal];
    }

    @Override
    public V getOrDefault(K key, V fallback) {
        int ordinal = find(key);
        return ordinal < 0 ? fallback : (V) values[ordinal];
    }

    @Override
    public boolean containsKey(K key) {
        return find(key) >= 0;
    }

    @Override
    public boolean containsValue(V value) {
        return !forEachWhile((_, v) -> !v.equals(value));
    }

    @Override
    public V put(K key, V value) {
        Objects.requireNonNull(value);
        int ordinal = locate(key);
        if (ordinal >= 0) {
            V old = (V) values[ordinal];
            values[ordinal] = value;
            return old;
        }
        insert(~ordinal, key, value);
        return null;
    }

    @Override
    public V putIfAbsent(K key, V value) {
        Objects.requireNonNull(value);
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return (V) values[ordinal];
        }
        insert(~ordinal, key, value);
        return null;
    }

    @Override
    public V remove(K key) {
        int ordinal = find(key);
        return ordinal < 0 ? null : eraseAt(ordinal);
    }

    @Override
    public V computeIfAbsent(K key, Function<? super K, ? extends V> mapping) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return (V) values[ordinal];
        }
        V value = mapping.apply(key);
        if (value != null) {
            insert(~ordinal, key, value);
        }
        return value;
    }

    @Override
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
        int ordinal = find(key);
        return ordinal < 0 ? null : remapAt(ordinal, remapping.apply(key, (V) values[ordinal]));
    }

    @Override
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remapping) {
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return remapAt(ordinal, remapping.apply(key, (V) values[ordinal]));
        }
        V value = remapping.apply(key, null);
        if (value != null) {
            insert(~ordinal, key, value);
        }
        return value;
    }

    @Override
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(value);
        int ordinal = locate(key);
        if (ordinal >= 0) {
            return remapAt(ordinal, remapping.apply((V) values[ordinal], value));
        }
        insert(~ordinal, key, value);
        return value;
    }

    @Override
    public void forEach(BiConsumer<? super K, ? super V> action) {
        forEachWhile((k, v) -> {
            action.accept(k, v);
            return true;
        });
    }

    @Override
    public boolean removeIf(BiPredicate<? super K, ? super V> filter) {
        int before = size;
        for (Obj2ObjCursor<K, V> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return size != before;
    }

    @Override
    public Map<K, V> asMap() {
        return new Obj2ObjMapView<>(this);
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
            Arrays.fill(values, null);
            size = 0;
        }
    }

    @Override
    public boolean forEachWhile(BiPredicate<? super K, ? super V> action) {
        for (int i = 0; i < universe.length; i++) {
            if (values[i] != null && !action.test(universe[i], (V) values[i])) {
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
    public Stream<V> valueStream() {
        return IntStream.range(0, universe.length).filter(this::occupied).mapToObj(i -> (V) values[i]);
    }

    @Override
    public Obj2ObjCursor<K, V> cursor() {
        return new Cursor();
    }

    private V remapAt(int ordinal, V value) {
        if (value == null) {
            eraseAt(ordinal);
        } else {
            values[ordinal] = value;
        }
        return value;
    }

    private boolean occupied(int i) {
        return values[i] != null;
    }

    /**
     * Returns the ordinal of {@code key} if this map holds it, or {@code -1}.
     */
    private int find(K key) {
        if (!EnumUniverse.isConstantOf(key, keyType)) {
            return -1;
        }
        int ordinal = key.ordinal();
        return values[ordinal] != null ? ordinal : -1;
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
        return values[ordinal] != null ? ordinal : ~ordinal;
    }

    private void insert(int ordinal, K key, V value) {
        values[ordinal] = value;
        size++;
    }

    private V eraseAt(int ordinal) {
        V old = (V) values[ordinal];
        values[ordinal] = null;
        size--;
        return old;
    }

    private final class Cursor implements Obj2ObjCursor<K, V> {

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
        public V value() {
            return (V) values[current()];
        }

        @Override
        public void value(V value) {
            Objects.requireNonNull(value);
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
