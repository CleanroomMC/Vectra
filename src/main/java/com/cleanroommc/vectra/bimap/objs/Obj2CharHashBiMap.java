/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.objs;

import com.cleanroommc.vectra.api.bimap.chars.Char2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2CharBiMap;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharFunction;
import com.cleanroommc.vectra.api.function.CharObjConsumer;
import com.cleanroommc.vectra.api.function.CharObjFunction;
import com.cleanroommc.vectra.api.function.CharObjPredicate;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.ObjCharConsumer;
import com.cleanroommc.vectra.api.function.ObjCharPredicate;
import com.cleanroommc.vectra.api.function.ObjCharToCharFunction;
import com.cleanroommc.vectra.api.function.ToCharFunction;
import com.cleanroommc.vectra.api.map.chars.Char2ObjCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2CharCursor;
import com.cleanroommc.vectra.api.map.objs.Obj2CharMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.chars.Char2ObjHashMap;
import com.cleanroommc.vectra.map.objs.Obj2CharHashMap;
import com.cleanroommc.vectra.view.chars.Char2ObjMapView;
import com.cleanroommc.vectra.view.objs.Obj2CharMapView;

import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.function.BiFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * {@link Obj2CharBiMap} over two hash maps, {@link Obj2CharHashMap} forward and {@link Char2ObjHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <K> the key type
 */
public final class Obj2CharHashBiMap<K> implements Obj2CharBiMap<K> {

    private final Obj2CharHashMap<K> forward;
    private final Char2ObjHashMap<K> backward;

    /**
     * Creates an empty bimap.
     */
    public Obj2CharHashBiMap() {
        forward = new Obj2CharHashMap<>();
        backward = new Char2ObjHashMap<>();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Obj2CharHashBiMap(int expectedSize) {
        forward = new Obj2CharHashMap<>(expectedSize);
        backward = new Char2ObjHashMap<>(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Obj2CharHashBiMap(Obj2CharMap<? extends K> map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public char forcePut(K key, char value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public char get(K key) {
        return forward.get(key);
    }

    @Override
    public char getOrDefault(K key, char fallback) {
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
    public boolean containsValue(char value) {
        return backward.containsKey(value);
    }

    @Override
    public char put(K key, char value) {
        return bind(key, value, false);
    }

    @Override
    public char putIfAbsent(K key, char value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public char remove(K key) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        char old = forward.remove(key);
        backward.remove(old);
        return old;
    }

    @Override
    public void clear() {
        forward.clear();
        backward.clear();
    }

    @Override
    public char addAndGet(K key, char delta) {
        char value = (char) (forward.get(key) + delta);
        bind(key, value, false);
        return value;
    }

    @Override
    public char getAndAdd(K key, char delta) {
        char old = forward.get(key);
        bind(key, (char) (old + delta), false);
        return old;
    }

    @Override
    public char updateAndGet(K key, CharUnaryOperator update) {
        char value = update.applyAsChar(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public char getAndUpdate(K key, CharUnaryOperator update) {
        char old = forward.get(key);
        bind(key, update.applyAsChar(old), false);
        return old;
    }

    @Override
    public char computeIfAbsent(K key, ToCharFunction<? super K> mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        char value = mapping.applyAsChar(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public char computeIfPresent(K key, ObjCharToCharFunction<? super K> remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        char value = remapping.applyAsChar(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public char merge(K key, char value, CharBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        char merged = remapping.applyAsChar(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(ObjCharConsumer<? super K> action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(ObjCharPredicate<? super K> action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ObjCharPredicate<? super K> filter) {
        int before = forward.size();
        for (Obj2CharCursor<K> cursor = cursor(); cursor.hasNext();) {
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
    public Obj2CharCursor<K> cursor() {
        Obj2CharCursor<K> cursor = forward.cursor();
        return new Obj2CharCursor<K>() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
                char old = cursor.value();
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
                char old = cursor.value();
                cursor.remove();
                backward.remove(old);
            }

        };
    }

    @Override
    public Map<K, Character> asMap() {
        return new Obj2CharMapView<>(this);
    }

    @Override
    public Char2ObjBiMap<K> inverse() {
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
    private char bind(K key, char value, boolean force) {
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
        char old = forward.put(key, value);
        if (forward.size() == size) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Char2ObjBiMap<K> {

        @Override
        public K forcePut(char key, K value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public K get(char key) {
            return backward.get(key);
        }

        @Override
        public K getOrDefault(char key, K fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public boolean containsKey(char key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(K value) {
            return forward.containsKey(value);
        }

        @Override
        public K put(char key, K value) {
            return bind(key, value, false);
        }

        @Override
        public K putIfAbsent(char key, K value) {
            K old = backward.get(key);
            return old != null ? old : bind(key, value, false);
        }

        @Override
        public K remove(char key) {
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
        public K computeIfAbsent(char key, CharFunction<? extends K> mapping) {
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
        public K computeIfPresent(char key, CharObjFunction<? super K, ? extends K> remapping) {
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
        public K compute(char key, CharObjFunction<? super K, ? extends K> remapping) {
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
        public K merge(char key, K value, BiFunction<? super K, ? super K, ? extends K> remapping) {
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
        public void forEach(CharObjConsumer<? super K> action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(CharObjPredicate<? super K> action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(CharObjPredicate<? super K> filter) {
            int before = backward.size();
            for (Char2ObjCursor<K> cursor = cursor(); cursor.hasNext();) {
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
        public Char2ObjCursor<K> cursor() {
            Char2ObjCursor<K> cursor = backward.cursor();
            return new Char2ObjCursor<K>() {

                @Override
                public boolean hasNext() {
                    return cursor.hasNext();
                }

                @Override
                public void next() {
                    cursor.next();
                }

                @Override
                public char key() {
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
        public Map<Character, K> asMap() {
            return new Char2ObjMapView<>(this);
        }

        @Override
        public Obj2CharBiMap<K> inverse() {
            return Obj2CharHashBiMap.this;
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
        private K bind(char key, K value, boolean force) {
            Objects.requireNonNull(value);
            // One probe both checks the value is free and binds it
            int size = forward.size();
            char prev = forward.putIfAbsent(value, key);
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
