/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.objs;

import com.cleanroommc.vectra.api.bimap.ints.Int2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2IntBiMap;
import com.cleanroommc.vectra.api.function.IntObjConsumer;
import com.cleanroommc.vectra.api.function.IntObjFunction;
import com.cleanroommc.vectra.api.function.IntObjPredicate;
import com.cleanroommc.vectra.api.function.ObjIntPredicate;
import com.cleanroommc.vectra.api.function.ObjIntToIntFunction;
import com.cleanroommc.vectra.api.map.ints.Int2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2IntCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2IntMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.ints.Int2ObjHashMap;
import com.cleanroommc.vectra.map.objs.Obj2IntHashMap;
import com.cleanroommc.vectra.view.ints.Int2ObjMapView;
import com.cleanroommc.vectra.view.objs.Obj2IntMapView;

import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.function.BiFunction;
import java.util.function.IntBinaryOperator;
import java.util.function.IntFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * {@link Obj2IntBiMap} over two hash maps, {@link Obj2IntHashMap} forward and {@link Int2ObjHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <K> the key type
 */
public final class Obj2IntHashBiMap<K> implements Obj2IntBiMap<K> {

    private final Obj2IntHashMap<K> forward;
    private final Int2ObjHashMap<K> backward;

    /**
     * Creates an empty bimap.
     */
    public Obj2IntHashBiMap() {
        forward = new Obj2IntHashMap<>();
        backward = new Int2ObjHashMap<>();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Obj2IntHashBiMap(int expectedSize) {
        forward = new Obj2IntHashMap<>(expectedSize);
        backward = new Int2ObjHashMap<>(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Obj2IntHashBiMap(Obj2IntMap<? extends K> map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public int forcePut(K key, int value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public int get(K key) {
        return forward.get(key);
    }

    @Override
    public int getOrDefault(K key, int fallback) {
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
    public boolean containsValue(int value) {
        return backward.containsKey(value);
    }

    @Override
    public int put(K key, int value) {
        return bind(key, value, false);
    }

    @Override
    public int putIfAbsent(K key, int value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public int remove(K key) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        int old = forward.remove(key);
        backward.remove(old);
        return old;
    }

    @Override
    public void clear() {
        forward.clear();
        backward.clear();
    }

    @Override
    public int addAndGet(K key, int delta) {
        int value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public int getAndAdd(K key, int delta) {
        int old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public int updateAndGet(K key, IntUnaryOperator update) {
        int value = update.applyAsInt(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public int getAndUpdate(K key, IntUnaryOperator update) {
        int old = forward.get(key);
        bind(key, update.applyAsInt(old), false);
        return old;
    }

    @Override
    public int computeIfAbsent(K key, ToIntFunction<? super K> mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        int value = mapping.applyAsInt(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public int computeIfPresent(K key, ObjIntToIntFunction<? super K> remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        int value = remapping.applyAsInt(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public int merge(K key, int value, IntBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        int merged = remapping.applyAsInt(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(ObjIntConsumer<? super K> action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjIntPredicate<? super K> action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjIntPredicate<? super K> filter) {
        int before = forward.size();
        for (Obj2IntCursor<K> cursor = cursor(); cursor.hasNext();) {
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
    public Obj2IntCursor<K> cursor() {
        Obj2IntCursor<K> cursor = forward.cursor();
        return new Obj2IntCursor<K>() {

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
            public int value() {
                return cursor.value();
            }

            @Override
            public void value(int value) {
                int old = cursor.value();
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
                int old = cursor.value();
                cursor.remove();
                backward.remove(old);
            }

        };
    }

    @Override
    public Map<K, Integer> asMap() {
        return new Obj2IntMapView<>(this);
    }

    @Override
    public Int2ObjBiMap<K> inverse() {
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
    private int bind(K key, int value, boolean force) {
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
        int old = forward.put(key, value);
        if (forward.size() == size) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Int2ObjBiMap<K> {

        @Override
        public K forcePut(int key, K value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public K get(int key) {
            return backward.get(key);
        }

        @Override
        public K getOrDefault(int key, K fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public boolean containsKey(int key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(K value) {
            return forward.containsKey(value);
        }

        @Override
        public K put(int key, K value) {
            return bind(key, value, false);
        }

        @Override
        public K putIfAbsent(int key, K value) {
            K old = backward.get(key);
            return old != null ? old : bind(key, value, false);
        }

        @Override
        public K remove(int key) {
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
        public K computeIfAbsent(int key, IntFunction<? extends K> mapping) {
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
        public K computeIfPresent(int key, IntObjFunction<? super K, ? extends K> remapping) {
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
        public K compute(int key, IntObjFunction<? super K, ? extends K> remapping) {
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
        public K merge(int key, K value, BiFunction<? super K, ? super K, ? extends K> remapping) {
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
        public void forEach(IntObjConsumer<? super K> action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(IntObjPredicate<? super K> action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(IntObjPredicate<? super K> filter) {
            int before = backward.size();
            for (Int2ObjCursor<K> cursor = cursor(); cursor.hasNext();) {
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
        public Int2ObjCursor<K> cursor() {
            Int2ObjCursor<K> cursor = backward.cursor();
            return new Int2ObjCursor<K>() {

                @Override
                public boolean hasNext() {
                    return cursor.hasNext();
                }

                @Override
                public void next() {
                    cursor.next();
                }

                @Override
                public int key() {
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
        public Map<Integer, K> asMap() {
            return new Int2ObjMapView<>(this);
        }

        @Override
        public Obj2IntBiMap<K> inverse() {
            return Obj2IntHashBiMap.this;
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
        private K bind(int key, K value, boolean force) {
            Objects.requireNonNull(value);
            // One probe both checks the value is free and binds it
            int size = forward.size();
            int prev = forward.putIfAbsent(value, key);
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
