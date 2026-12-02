/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.chars;

import com.cleanroommc.vectra.api.bimap.chars.Char2CharBiMap;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharCharConsumer;
import com.cleanroommc.vectra.api.function.CharCharPredicate;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.map.chars.Char2CharCursor;
import com.cleanroommc.vectra.api.map.chars.Char2CharMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.chars.Char2CharHashMap;
import com.cleanroommc.vectra.view.chars.Char2CharMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/**
 * {@link Char2CharBiMap} over two hash maps, {@link Char2CharHashMap} forward and {@link Char2CharHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Char2CharHashBiMap implements Char2CharBiMap {

    private final Char2CharHashMap forward;
    private final Char2CharHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Char2CharHashBiMap() {
        forward = new Char2CharHashMap();
        backward = new Char2CharHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Char2CharHashBiMap(int expectedSize) {
        forward = new Char2CharHashMap(expectedSize);
        backward = new Char2CharHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Char2CharHashBiMap(Char2CharMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public char forcePut(char key, char value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public char get(char key) {
        return forward.get(key);
    }

    @Override
    public char getOrDefault(char key, char fallback) {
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
    public boolean containsValue(char value) {
        return backward.containsKey(value);
    }

    @Override
    public char put(char key, char value) {
        return bind(key, value, false);
    }

    @Override
    public char putIfAbsent(char key, char value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public char remove(char key) {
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
    public char addAndGet(char key, char delta) {
        char value = (char) (forward.get(key) + delta);
        bind(key, value, false);
        return value;
    }

    @Override
    public char getAndAdd(char key, char delta) {
        char old = forward.get(key);
        bind(key, (char) (old + delta), false);
        return old;
    }

    @Override
    public char updateAndGet(char key, CharUnaryOperator update) {
        char value = update.applyAsChar(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public char getAndUpdate(char key, CharUnaryOperator update) {
        char old = forward.get(key);
        bind(key, update.applyAsChar(old), false);
        return old;
    }

    @Override
    public char computeIfAbsent(char key, CharUnaryOperator mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        char value = mapping.applyAsChar(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public char computeIfPresent(char key, CharBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        char value = remapping.applyAsChar(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public char merge(char key, char value, CharBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        char merged = remapping.applyAsChar(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(CharCharConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharCharPredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharCharPredicate filter) {
        int before = forward.size();
        for (Char2CharCursor cursor = cursor(); cursor.hasNext();) {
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
    public Char2CharCursor cursor() {
        Char2CharCursor cursor = forward.cursor();
        return new Char2CharCursor() {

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
    public Map<Character, Character> asMap() {
        return new Char2CharMapView(this);
    }

    @Override
    public Char2CharBiMap inverse() {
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
    private char bind(char key, char value, boolean force) {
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
        char old = forward.put(key, value);
        if (forward.size() == size) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Char2CharBiMap {

        @Override
        public char forcePut(char key, char value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public char get(char key) {
            return backward.get(key);
        }

        @Override
        public char getOrDefault(char key, char fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(char key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(char key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(char value) {
            return forward.containsKey(value);
        }

        @Override
        public char put(char key, char value) {
            return bind(key, value, false);
        }

        @Override
        public char putIfAbsent(char key, char value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public char remove(char key) {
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
        public char addAndGet(char key, char delta) {
            char value = (char) (backward.get(key) + delta);
            bind(key, value, false);
            return value;
        }

        @Override
        public char getAndAdd(char key, char delta) {
            char old = backward.get(key);
            bind(key, (char) (old + delta), false);
            return old;
        }

        @Override
        public char updateAndGet(char key, CharUnaryOperator update) {
            char value = update.applyAsChar(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public char getAndUpdate(char key, CharUnaryOperator update) {
            char old = backward.get(key);
            bind(key, update.applyAsChar(old), false);
            return old;
        }

        @Override
        public char computeIfAbsent(char key, CharUnaryOperator mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            char value = mapping.applyAsChar(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public char computeIfPresent(char key, CharBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            char value = remapping.applyAsChar(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public char merge(char key, char value, CharBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            char merged = remapping.applyAsChar(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(CharCharConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(CharCharPredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(CharCharPredicate filter) {
            int before = backward.size();
            for (Char2CharCursor cursor = cursor(); cursor.hasNext();) {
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
        public Char2CharCursor cursor() {
            Char2CharCursor cursor = backward.cursor();
            return new Char2CharCursor() {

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
        public Map<Character, Character> asMap() {
            return new Char2CharMapView(this);
        }

        @Override
        public Char2CharBiMap inverse() {
            return Char2CharHashBiMap.this;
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
        private char bind(char key, char value, boolean force) {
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
            size = backward.size();
            char old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
