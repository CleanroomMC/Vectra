/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.shorts;

import com.cleanroommc.vectra.api.bimap.objs.Obj2ShortBiMap;
import com.cleanroommc.vectra.api.bimap.shorts.Short2ObjBiMap;
import com.cleanroommc.vectra.api.function.ObjShortConsumer;
import com.cleanroommc.vectra.api.function.ObjShortPredicate;
import com.cleanroommc.vectra.api.function.ObjShortToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortFunction;
import com.cleanroommc.vectra.api.function.ShortObjConsumer;
import com.cleanroommc.vectra.api.function.ShortObjFunction;
import com.cleanroommc.vectra.api.function.ShortObjPredicate;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.function.ToShortFunction;
import com.cleanroommc.vectra.api.map.objs.Obj2ShortCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2ObjCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2ObjMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.objs.Obj2ShortHashMap;
import com.cleanroommc.vectra.map.shorts.Short2ObjHashMap;
import com.cleanroommc.vectra.view.objs.Obj2ShortMapView;
import com.cleanroommc.vectra.view.shorts.Short2ObjMapView;

import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.function.BiFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * {@link Short2ObjBiMap} over two hash maps, {@link Short2ObjHashMap} forward and {@link Obj2ShortHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <V> the value type
 */
public final class Short2ObjHashBiMap<V> implements Short2ObjBiMap<V> {

    private final Short2ObjHashMap<V> forward;
    private final Obj2ShortHashMap<V> backward;

    /**
     * Creates an empty bimap.
     */
    public Short2ObjHashBiMap() {
        forward = new Short2ObjHashMap<>();
        backward = new Obj2ShortHashMap<>();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Short2ObjHashBiMap(int expectedSize) {
        forward = new Short2ObjHashMap<>(expectedSize);
        backward = new Obj2ShortHashMap<>(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Short2ObjHashBiMap(Short2ObjMap<? extends V> map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public V forcePut(short key, V value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public V get(short key) {
        return forward.get(key);
    }

    @Override
    public V getOrDefault(short key, V fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public boolean containsKey(short key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(V value) {
        return backward.containsKey(value);
    }

    @Override
    public V put(short key, V value) {
        return bind(key, value, false);
    }

    @Override
    public V putIfAbsent(short key, V value) {
        V old = forward.get(key);
        return old != null ? old : bind(key, value, false);
    }

    @Override
    public V remove(short key) {
        V old = forward.remove(key);
        if (old != null) {
            backward.remove(old);
        }
        return old;
    }

    @Override
    public void clear() {
        forward.clear();
        backward.clear();
    }

    @Override
    public V computeIfAbsent(short key, ShortFunction<? extends V> mapping) {
        V old = forward.get(key);
        if (old != null) {
            return old;
        }
        V value = mapping.apply(key);
        if (value != null) {
            bind(key, value, false);
        }
        return value;
    }

    @Override
    public V computeIfPresent(short key, ShortObjFunction<? super V, ? extends V> remapping) {
        V old = forward.get(key);
        if (old == null) {
            return null;
        }
        V value = remapping.apply(key, old);
        if (value == null) {
            remove(key);
        } else {
            bind(key, value, false);
        }
        return value;
    }

    @Override
    public V compute(short key, ShortObjFunction<? super V, ? extends V> remapping) {
        V old = forward.get(key);
        V value = remapping.apply(key, old);
        if (value == null) {
            if (old != null) {
                remove(key);
            }
        } else {
            bind(key, value, false);
        }
        return value;
    }

    @Override
    public V merge(short key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(value);
        V old = forward.get(key);
        V merged = old == null ? value : remapping.apply(old, value);
        if (merged == null) {
            remove(key);
        } else {
            bind(key, merged, false);
        }
        return merged;
    }

    @Override
    public void forEach(ShortObjConsumer<? super V> action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortObjPredicate<? super V> action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortObjPredicate<? super V> filter) {
        int before = forward.size();
        for (Short2ObjCursor<V> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return forward.size() != before;
    }

    @Override
    public IntStream keyStream() {
        return forward.keyStream();
    }

    @Override
    public Stream<V> valueStream() {
        return forward.valueStream();
    }

    @Override
    public Short2ObjCursor<V> cursor() {
        Short2ObjCursor<V> cursor = forward.cursor();
        return new Short2ObjCursor<V>() {

            @Override
            public boolean hasNext() {
                return cursor.hasNext();
            }

            @Override
            public void next() {
                cursor.next();
            }

            @Override
            public short key() {
                return cursor.key();
            }

            @Override
            public V value() {
                return cursor.value();
            }

            @Override
            public void value(V value) {
                Objects.requireNonNull(value);
                V old = cursor.value();
                if (old.equals(value)) {
                    return;
                }
                if (backward.containsKey(value)) {
                    throw duplicate(value);
                }
                backward.remove(old);
                cursor.value(value);
                backward.put(value, cursor.key());
            }

            @Override
            public void remove() {
                V old = cursor.value();
                cursor.remove();
                backward.remove(old);
            }

        };
    }

    @Override
    public Map<Short, V> asMap() {
        return new Short2ObjMapView<>(this);
    }

    @Override
    public Obj2ShortBiMap<V> inverse() {
        return new Inverse();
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
     * Maps {@code key} to {@code value} in both directions. Throws if another key holds {@code value}, unless
     * {@code force} is set, which removes that key.
     */
    private V bind(short key, V value, boolean force) {
        Objects.requireNonNull(value);
        // One probe both checks the value is free and binds it
        int size = backward.size();
        short prev = backward.putIfAbsent(value, key);
        if (backward.size() == size) {
            if (prev == key) {
                return forward.get(key);
            }
            if (!force) {
                throw duplicate(value);
            }
            forward.remove(prev);
            backward.put(value, key);
        }
        V old = forward.put(key, value);
        if (old != null) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Obj2ShortBiMap<V> {

        @Override
        public short forcePut(V key, short value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public short get(V key) {
            return backward.get(key);
        }

        @Override
        public short getOrDefault(V key, short fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(V key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(V key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(short value) {
            return forward.containsKey(value);
        }

        @Override
        public short put(V key, short value) {
            return bind(key, value, false);
        }

        @Override
        public short putIfAbsent(V key, short value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public short remove(V key) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            short old = backward.remove(key);
            forward.remove(old);
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public short addAndGet(V key, short delta) {
            short value = (short) (backward.get(key) + delta);
            bind(key, value, false);
            return value;
        }

        @Override
        public short getAndAdd(V key, short delta) {
            short old = backward.get(key);
            bind(key, (short) (old + delta), false);
            return old;
        }

        @Override
        public short updateAndGet(V key, ShortUnaryOperator update) {
            short value = update.applyAsShort(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public short getAndUpdate(V key, ShortUnaryOperator update) {
            short old = backward.get(key);
            bind(key, update.applyAsShort(old), false);
            return old;
        }

        @Override
        public short computeIfAbsent(V key, ToShortFunction<? super V> mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            short value = mapping.applyAsShort(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public short computeIfPresent(V key, ObjShortToShortFunction<? super V> remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            short value = remapping.applyAsShort(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public short merge(V key, short value, ShortBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            short merged = remapping.applyAsShort(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(ObjShortConsumer<? super V> action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(ObjShortPredicate<? super V> action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(ObjShortPredicate<? super V> filter) {
            int before = backward.size();
            for (Obj2ShortCursor<V> cursor = cursor(); cursor.hasNext();) {
                cursor.next();
                if (filter.test(cursor.key(), cursor.value())) {
                    cursor.remove();
                }
            }
            return backward.size() != before;
        }

        @Override
        public Stream<V> keyStream() {
            return backward.keyStream();
        }

        @Override
        public IntStream valueStream() {
            return backward.valueStream();
        }

        @Override
        public Obj2ShortCursor<V> cursor() {
            Obj2ShortCursor<V> cursor = backward.cursor();
            return new Obj2ShortCursor<V>() {

                @Override
                public boolean hasNext() {
                    return cursor.hasNext();
                }

                @Override
                public void next() {
                    cursor.next();
                }

                @Override
                public V key() {
                    return cursor.key();
                }

                @Override
                public short value() {
                    return cursor.value();
                }

                @Override
                public void value(short value) {
                    short old = cursor.value();
                    if (old == value) {
                        return;
                    }
                    if (forward.containsKey(value)) {
                        throw duplicate(value);
                    }
                    forward.remove(old);
                    cursor.value(value);
                    forward.put(value, cursor.key());
                }

                @Override
                public void remove() {
                    short old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<V, Short> asMap() {
            return new Obj2ShortMapView<>(this);
        }

        @Override
        public Short2ObjBiMap<V> inverse() {
            return Short2ObjHashBiMap.this;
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
         * Maps {@code key} to {@code value} in both directions. Throws if another key holds {@code value}, unless
         * {@code force} is set, which removes that key.
         */
        private short bind(V key, short value, boolean force) {
            // One probe both checks the value is free and binds it
            int size = forward.size();
            V prev = forward.putIfAbsent(value, key);
            if (forward.size() == size) {
                if (prev.equals(key)) {
                    return backward.get(key);
                }
                if (!force) {
                    throw duplicate(value);
                }
                backward.remove(prev);
                forward.put(value, key);
            }
            size = backward.size();
            short old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
