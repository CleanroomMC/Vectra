/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.chars;

import com.cleanroommc.vectra.api.bimap.chars.Char2IntBiMap;
import com.cleanroommc.vectra.api.bimap.ints.Int2CharBiMap;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharIntConsumer;
import com.cleanroommc.vectra.api.function.CharIntPredicate;
import com.cleanroommc.vectra.api.function.CharIntToIntFunction;
import com.cleanroommc.vectra.api.function.CharToIntFunction;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.IntCharConsumer;
import com.cleanroommc.vectra.api.function.IntCharPredicate;
import com.cleanroommc.vectra.api.function.IntCharToCharFunction;
import com.cleanroommc.vectra.api.function.IntToCharFunction;
import com.cleanroommc.vectra.api.map.chars.Char2IntCursor;
import com.cleanroommc.vectra.api.map.chars.Char2IntMap;
import com.cleanroommc.vectra.api.map.ints.Int2CharCursor;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.chars.Char2IntHashMap;
import com.cleanroommc.vectra.map.ints.Int2CharHashMap;
import com.cleanroommc.vectra.view.chars.Char2IntMapView;
import com.cleanroommc.vectra.view.ints.Int2CharMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/**
 * {@link Char2IntBiMap} over two hash maps, {@link Char2IntHashMap} forward and {@link Int2CharHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Char2IntHashBiMap implements Char2IntBiMap {

    private final Char2IntHashMap forward;
    private final Int2CharHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Char2IntHashBiMap() {
        forward = new Char2IntHashMap();
        backward = new Int2CharHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Char2IntHashBiMap(int expectedSize) {
        forward = new Char2IntHashMap(expectedSize);
        backward = new Int2CharHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Char2IntHashBiMap(Char2IntMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public int forcePut(char key, int value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public int get(char key) {
        return forward.get(key);
    }

    @Override
    public int getOrDefault(char key, int fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(char key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(char key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(int value) {
        return backward.containsKey(value);
    }

    @Override
    public int put(char key, int value) {
        return bind(key, value, false);
    }

    @Override
    public int putIfAbsent(char key, int value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public int remove(char key) {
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
    public int addAndGet(char key, int delta) {
        int value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public int getAndAdd(char key, int delta) {
        int old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public int updateAndGet(char key, IntUnaryOperator update) {
        int value = update.applyAsInt(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public int getAndUpdate(char key, IntUnaryOperator update) {
        int old = forward.get(key);
        bind(key, update.applyAsInt(old), false);
        return old;
    }

    @Override
    public int computeIfAbsent(char key, CharToIntFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        int value = mapping.applyAsInt(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public int computeIfPresent(char key, CharIntToIntFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        int value = remapping.applyAsInt(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public int merge(char key, int value, IntBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        int merged = remapping.applyAsInt(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(CharIntConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharIntPredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharIntPredicate filter) {
        int before = forward.size();
        for (Char2IntCursor cursor = cursor(); cursor.hasNext();) {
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
    public IntStream valueStream() {
        return forward.valueStream();
    }

    @Override
    public Char2IntCursor cursor() {
        Char2IntCursor cursor = forward.cursor();
        return new Char2IntCursor() {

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
    public Map<Character, Integer> asMap() {
        return new Char2IntMapView(this);
    }

    @Override
    public Int2CharBiMap inverse() {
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
    private int bind(char key, int value, boolean force) {
        // One probe both checks the value is free and binds it
        int size = backward.size();
        char prev = backward.putIfAbsent(value, key);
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
    private final class Inverse implements Int2CharBiMap {

        @Override
        public char forcePut(int key, char value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public char get(int key) {
            return backward.get(key);
        }

        @Override
        public char getOrDefault(int key, char fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(int key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(int key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(char value) {
            return forward.containsKey(value);
        }

        @Override
        public char put(int key, char value) {
            return bind(key, value, false);
        }

        @Override
        public char putIfAbsent(int key, char value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public char remove(int key) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            char old = backward.remove(key);
            forward.remove(old);
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public char addAndGet(int key, char delta) {
            char value = (char) (backward.get(key) + delta);
            bind(key, value, false);
            return value;
        }

        @Override
        public char getAndAdd(int key, char delta) {
            char old = backward.get(key);
            bind(key, (char) (old + delta), false);
            return old;
        }

        @Override
        public char updateAndGet(int key, CharUnaryOperator update) {
            char value = update.applyAsChar(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public char getAndUpdate(int key, CharUnaryOperator update) {
            char old = backward.get(key);
            bind(key, update.applyAsChar(old), false);
            return old;
        }

        @Override
        public char computeIfAbsent(int key, IntToCharFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            char value = mapping.applyAsChar(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public char computeIfPresent(int key, IntCharToCharFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            char value = remapping.applyAsChar(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public char merge(int key, char value, CharBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            char merged = remapping.applyAsChar(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(IntCharConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(IntCharPredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(IntCharPredicate filter) {
            int before = backward.size();
            for (Int2CharCursor cursor = cursor(); cursor.hasNext();) {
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
        public IntStream valueStream() {
            return backward.valueStream();
        }

        @Override
        public Int2CharCursor cursor() {
            Int2CharCursor cursor = backward.cursor();
            return new Int2CharCursor() {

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
                public char value() {
                    return cursor.value();
                }

                @Override
                public void value(char value) {
                    char old = cursor.value();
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
                    char old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<Integer, Character> asMap() {
            return new Int2CharMapView(this);
        }

        @Override
        public Char2IntBiMap inverse() {
            return Char2IntHashBiMap.this;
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
        private char bind(int key, char value, boolean force) {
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
            size = backward.size();
            char old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
