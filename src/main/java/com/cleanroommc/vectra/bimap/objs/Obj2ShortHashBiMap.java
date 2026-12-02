/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.objs;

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
import com.cleanroommc.vectra.api.map.objs.Obj2ShortMap;
import com.cleanroommc.vectra.api.map.shorts.Short2ObjCursor;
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
 * {@link Obj2ShortBiMap} over two hash maps, {@link Obj2ShortHashMap} forward and {@link Short2ObjHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <K> the key type
 */
public final class Obj2ShortHashBiMap<K> implements Obj2ShortBiMap<K> {

    private final Obj2ShortHashMap<K> forward;
    private final Short2ObjHashMap<K> backward;

    /**
     * Creates an empty bimap.
     */
    public Obj2ShortHashBiMap() {
        forward = new Obj2ShortHashMap<>();
        backward = new Short2ObjHashMap<>();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Obj2ShortHashBiMap(int expectedSize) {
        forward = new Obj2ShortHashMap<>(expectedSize);
        backward = new Short2ObjHashMap<>(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Obj2ShortHashBiMap(Obj2ShortMap<? extends K> map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public short forcePut(K key, short value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public short get(K key) {
        return forward.get(key);
    }

    @Override
    public short getOrDefault(K key, short fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(K key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(K key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(short value) {
        return backward.containsKey(value);
    }

    @Override
    public short put(K key, short value) {
        return bind(key, value, false);
    }

    @Override
    public short putIfAbsent(K key, short value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public short remove(K key) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        short old = forward.remove(key);
        backward.remove(old);
        return old;
    }

    @Override
    public void clear() {
        forward.clear();
        backward.clear();
    }

    @Override
    public short addAndGet(K key, short delta) {
        short value = (short) (forward.get(key) + delta);
        bind(key, value, false);
        return value;
    }

    @Override
    public short getAndAdd(K key, short delta) {
        short old = forward.get(key);
        bind(key, (short) (old + delta), false);
        return old;
    }

    @Override
    public short updateAndGet(K key, ShortUnaryOperator update) {
        short value = update.applyAsShort(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public short getAndUpdate(K key, ShortUnaryOperator update) {
        short old = forward.get(key);
        bind(key, update.applyAsShort(old), false);
        return old;
    }

    @Override
    public short computeIfAbsent(K key, ToShortFunction<? super K> mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        short value = mapping.applyAsShort(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public short computeIfPresent(K key, ObjShortToShortFunction<? super K> remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        short value = remapping.applyAsShort(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public short merge(K key, short value, ShortBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        short merged = remapping.applyAsShort(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(ObjShortConsumer<? super K> action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjShortPredicate<? super K> action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjShortPredicate<? super K> filter) {
        int before = forward.size();
        for (Obj2ShortCursor<K> cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return forward.size() != before;
    }

    @Override
    public Stream<K> keyStream() {
        return forward.keyStream();
    }

    @Override
    public IntStream valueStream() {
        return forward.valueStream();
    }

    @Override
    public Obj2ShortCursor<K> cursor() {
        Obj2ShortCursor<K> cursor = forward.cursor();
        return new Obj2ShortCursor<K>() {

            @Override
            public boolean hasNext() {
                return cursor.hasNext();
            }

            @Override
            public void next() {
                cursor.next();
            }

            @Override
            public K key() {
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
                if (backward.containsKey(value)) {
                    throw duplicate(value);
                }
                backward.remove(old);
                cursor.value(value);
                backward.put(value, cursor.key());
            }

            @Override
            public void remove() {
                short old = cursor.value();
                cursor.remove();
                backward.remove(old);
            }

        };
    }

    @Override
    public Map<K, Short> asMap() {
        return new Obj2ShortMapView<>(this);
    }

    @Override
    public Short2ObjBiMap<K> inverse() {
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
    private short bind(K key, short value, boolean force) {
        // One probe both checks the value is free and binds it
        int size = backward.size();
        K prev = backward.putIfAbsent(value, key);
        if (backward.size() == size) {
            if (prev.equals(key)) {
                return forward.get(key);
            }
            if (!force) {
                throw duplicate(value);
            }
            forward.remove(prev);
            backward.put(value, key);
        }
        size = forward.size();
        short old = forward.put(key, value);
        if (forward.size() == size) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Short2ObjBiMap<K> {

        @Override
        public K forcePut(short key, K value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public K get(short key) {
            return backward.get(key);
        }

        @Override
        public K getOrDefault(short key, K fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public boolean containsKey(short key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(K value) {
            return forward.containsKey(value);
        }

        @Override
        public K put(short key, K value) {
            return bind(key, value, false);
        }

        @Override
        public K putIfAbsent(short key, K value) {
            K old = backward.get(key);
            return old != null ? old : bind(key, value, false);
        }

        @Override
        public K remove(short key) {
            K old = backward.remove(key);
            if (old != null) {
                forward.remove(old);
            }
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public K computeIfAbsent(short key, ShortFunction<? extends K> mapping) {
            K old = backward.get(key);
            if (old != null) {
                return old;
            }
            K value = mapping.apply(key);
            if (value != null) {
                bind(key, value, false);
            }
            return value;
        }

        @Override
        public K computeIfPresent(short key, ShortObjFunction<? super K, ? extends K> remapping) {
            K old = backward.get(key);
            if (old == null) {
                return null;
            }
            K value = remapping.apply(key, old);
            if (value == null) {
                remove(key);
            } else {
                bind(key, value, false);
            }
            return value;
        }

        @Override
        public K compute(short key, ShortObjFunction<? super K, ? extends K> remapping) {
            K old = backward.get(key);
            K value = remapping.apply(key, old);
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
        public K merge(short key, K value, BiFunction<? super K, ? super K, ? extends K> remapping) {
            Objects.requireNonNull(value);
            K old = backward.get(key);
            K merged = old == null ? value : remapping.apply(old, value);
            if (merged == null) {
                remove(key);
            } else {
                bind(key, merged, false);
            }
            return merged;
        }

        @Override
        public void forEach(ShortObjConsumer<? super K> action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(ShortObjPredicate<? super K> action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(ShortObjPredicate<? super K> filter) {
            int before = backward.size();
            for (Short2ObjCursor<K> cursor = cursor(); cursor.hasNext();) {
                cursor.next();
                if (filter.test(cursor.key(), cursor.value())) {
                    cursor.remove();
                }
            }
            return backward.size() != before;
        }

        @Override
        public IntStream keyStream() {
            return backward.keyStream();
        }

        @Override
        public Stream<K> valueStream() {
            return backward.valueStream();
        }

        @Override
        public Short2ObjCursor<K> cursor() {
            Short2ObjCursor<K> cursor = backward.cursor();
            return new Short2ObjCursor<K>() {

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
                public K value() {
                    return cursor.value();
                }

                @Override
                public void value(K value) {
                    Objects.requireNonNull(value);
                    K old = cursor.value();
                    if (old.equals(value)) {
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
                    K old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<Short, K> asMap() {
            return new Short2ObjMapView<>(this);
        }

        @Override
        public Obj2ShortBiMap<K> inverse() {
            return Obj2ShortHashBiMap.this;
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
        private K bind(short key, K value, boolean force) {
            Objects.requireNonNull(value);
            // One probe both checks the value is free and binds it
            int size = forward.size();
            short prev = forward.putIfAbsent(value, key);
            if (forward.size() == size) {
                if (prev == key) {
                    return backward.get(key);
                }
                if (!force) {
                    throw duplicate(value);
                }
                backward.remove(prev);
                forward.put(value, key);
            }
            K old = backward.put(key, value);
            if (old != null) {
                forward.remove(old);
            }
            return old;
        }

    }

}
