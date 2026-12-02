/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.chars;

import com.cleanroommc.vectra.api.bimap.bytes.Byte2CharBiMap;
import com.cleanroommc.vectra.api.bimap.chars.Char2ByteBiMap;
import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteCharConsumer;
import com.cleanroommc.vectra.api.function.ByteCharPredicate;
import com.cleanroommc.vectra.api.function.ByteCharToCharFunction;
import com.cleanroommc.vectra.api.function.ByteToCharFunction;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharByteConsumer;
import com.cleanroommc.vectra.api.function.CharBytePredicate;
import com.cleanroommc.vectra.api.function.CharByteToByteFunction;
import com.cleanroommc.vectra.api.function.CharToByteFunction;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2CharCursor;
import com.cleanroommc.vectra.api.map.chars.Char2ByteCursor;
import com.cleanroommc.vectra.api.map.chars.Char2ByteMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.bytes.Byte2CharHashMap;
import com.cleanroommc.vectra.map.chars.Char2ByteHashMap;
import com.cleanroommc.vectra.view.bytes.Byte2CharMapView;
import com.cleanroommc.vectra.view.chars.Char2ByteMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/**
 * {@link Char2ByteBiMap} over two hash maps, {@link Char2ByteHashMap} forward and {@link Byte2CharHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Char2ByteHashBiMap implements Char2ByteBiMap {

    private final Char2ByteHashMap forward;
    private final Byte2CharHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Char2ByteHashBiMap() {
        forward = new Char2ByteHashMap();
        backward = new Byte2CharHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Char2ByteHashBiMap(int expectedSize) {
        forward = new Char2ByteHashMap(expectedSize);
        backward = new Byte2CharHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Char2ByteHashBiMap(Char2ByteMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public byte forcePut(char key, byte value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public byte get(char key) {
        return forward.get(key);
    }

    @Override
    public byte getOrDefault(char key, byte fallback) {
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
    public boolean containsValue(byte value) {
        return backward.containsKey(value);
    }

    @Override
    public byte put(char key, byte value) {
        return bind(key, value, false);
    }

    @Override
    public byte putIfAbsent(char key, byte value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public byte remove(char key) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        byte old = forward.remove(key);
        backward.remove(old);
        return old;
    }

    @Override
    public void clear() {
        forward.clear();
        backward.clear();
    }

    @Override
    public byte addAndGet(char key, byte delta) {
        byte value = (byte) (forward.get(key) + delta);
        bind(key, value, false);
        return value;
    }

    @Override
    public byte getAndAdd(char key, byte delta) {
        byte old = forward.get(key);
        bind(key, (byte) (old + delta), false);
        return old;
    }

    @Override
    public byte updateAndGet(char key, ByteUnaryOperator update) {
        byte value = update.applyAsByte(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public byte getAndUpdate(char key, ByteUnaryOperator update) {
        byte old = forward.get(key);
        bind(key, update.applyAsByte(old), false);
        return old;
    }

    @Override
    public byte computeIfAbsent(char key, CharToByteFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        byte value = mapping.applyAsByte(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public byte computeIfPresent(char key, CharByteToByteFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        byte value = remapping.applyAsByte(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public byte merge(char key, byte value, ByteBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        byte merged = remapping.applyAsByte(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(CharByteConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharBytePredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharBytePredicate filter) {
        int before = forward.size();
        for (Char2ByteCursor cursor = cursor(); cursor.hasNext();) {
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
    public Char2ByteCursor cursor() {
        Char2ByteCursor cursor = forward.cursor();
        return new Char2ByteCursor() {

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
            public byte value() {
                return cursor.value();
            }

            @Override
            public void value(byte value) {
                byte old = cursor.value();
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
                byte old = cursor.value();
                cursor.remove();
                backward.remove(old);
            }

        };
    }

    @Override
    public Map<Character, Byte> asMap() {
        return new Char2ByteMapView(this);
    }

    @Override
    public Byte2CharBiMap inverse() {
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
    private byte bind(char key, byte value, boolean force) {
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
        byte old = forward.put(key, value);
        if (forward.size() == size) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Byte2CharBiMap {

        @Override
        public char forcePut(byte key, char value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public char get(byte key) {
            return backward.get(key);
        }

        @Override
        public char getOrDefault(byte key, char fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(byte key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(byte key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(char value) {
            return forward.containsKey(value);
        }

        @Override
        public char put(byte key, char value) {
            return bind(key, value, false);
        }

        @Override
        public char putIfAbsent(byte key, char value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public char remove(byte key) {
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
        public char addAndGet(byte key, char delta) {
            char value = (char) (backward.get(key) + delta);
            bind(key, value, false);
            return value;
        }

        @Override
        public char getAndAdd(byte key, char delta) {
            char old = backward.get(key);
            bind(key, (char) (old + delta), false);
            return old;
        }

        @Override
        public char updateAndGet(byte key, CharUnaryOperator update) {
            char value = update.applyAsChar(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public char getAndUpdate(byte key, CharUnaryOperator update) {
            char old = backward.get(key);
            bind(key, update.applyAsChar(old), false);
            return old;
        }

        @Override
        public char computeIfAbsent(byte key, ByteToCharFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            char value = mapping.applyAsChar(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public char computeIfPresent(byte key, ByteCharToCharFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            char value = remapping.applyAsChar(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public char merge(byte key, char value, CharBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            char merged = remapping.applyAsChar(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(ByteCharConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(ByteCharPredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(ByteCharPredicate filter) {
            int before = backward.size();
            for (Byte2CharCursor cursor = cursor(); cursor.hasNext();) {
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
        public Byte2CharCursor cursor() {
            Byte2CharCursor cursor = backward.cursor();
            return new Byte2CharCursor() {

                @Override
                public boolean hasNext() {
                    return cursor.hasNext();
                }

                @Override
                public void next() {
                    cursor.next();
                }

                @Override
                public byte key() {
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
        public Map<Byte, Character> asMap() {
            return new Byte2CharMapView(this);
        }

        @Override
        public Char2ByteBiMap inverse() {
            return Char2ByteHashBiMap.this;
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
        private char bind(byte key, char value, boolean force) {
            // One probe both checks the value is free and binds it
            int size = forward.size();
            byte prev = forward.putIfAbsent(value, key);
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
