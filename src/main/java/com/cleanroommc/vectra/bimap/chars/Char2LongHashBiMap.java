/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.chars;

import com.cleanroommc.vectra.api.bimap.chars.Char2LongBiMap;
import com.cleanroommc.vectra.api.bimap.longs.Long2CharBiMap;
import com.cleanroommc.vectra.api.function.CharBinaryOperator;
import com.cleanroommc.vectra.api.function.CharLongConsumer;
import com.cleanroommc.vectra.api.function.CharLongPredicate;
import com.cleanroommc.vectra.api.function.CharLongToLongFunction;
import com.cleanroommc.vectra.api.function.CharToLongFunction;
import com.cleanroommc.vectra.api.function.CharUnaryOperator;
import com.cleanroommc.vectra.api.function.LongCharConsumer;
import com.cleanroommc.vectra.api.function.LongCharPredicate;
import com.cleanroommc.vectra.api.function.LongCharToCharFunction;
import com.cleanroommc.vectra.api.function.LongToCharFunction;
import com.cleanroommc.vectra.api.map.chars.Char2LongCursor;
import com.cleanroommc.vectra.api.map.chars.Char2LongMap;
import com.cleanroommc.vectra.api.map.longs.Long2CharCursor;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.chars.Char2LongHashMap;
import com.cleanroommc.vectra.map.longs.Long2CharHashMap;
import com.cleanroommc.vectra.view.chars.Char2LongMapView;
import com.cleanroommc.vectra.view.longs.Long2CharMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * {@link Char2LongBiMap} over two hash maps, {@link Char2LongHashMap} forward and {@link Long2CharHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Char2LongHashBiMap implements Char2LongBiMap {

    private final Char2LongHashMap forward;
    private final Long2CharHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Char2LongHashBiMap() {
        forward = new Char2LongHashMap();
        backward = new Long2CharHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Char2LongHashBiMap(int expectedSize) {
        forward = new Char2LongHashMap(expectedSize);
        backward = new Long2CharHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Char2LongHashBiMap(Char2LongMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public long forcePut(char key, long value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public long get(char key) {
        return forward.get(key);
    }

    @Override
    public long getOrDefault(char key, long fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalLong getOptional(char key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(char key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(long value) {
        return backward.containsKey(value);
    }

    @Override
    public long put(char key, long value) {
        return bind(key, value, false);
    }

    @Override
    public long putIfAbsent(char key, long value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public long remove(char key) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        long old = forward.remove(key);
        backward.remove(old);
        return old;
    }

    @Override
    public void clear() {
        forward.clear();
        backward.clear();
    }

    @Override
    public long addAndGet(char key, long delta) {
        long value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public long getAndAdd(char key, long delta) {
        long old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public long updateAndGet(char key, LongUnaryOperator update) {
        long value = update.applyAsLong(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public long getAndUpdate(char key, LongUnaryOperator update) {
        long old = forward.get(key);
        bind(key, update.applyAsLong(old), false);
        return old;
    }

    @Override
    public long computeIfAbsent(char key, CharToLongFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        long value = mapping.applyAsLong(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public long computeIfPresent(char key, CharLongToLongFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        long value = remapping.applyAsLong(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public long merge(char key, long value, LongBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        long merged = remapping.applyAsLong(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(CharLongConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharLongPredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharLongPredicate filter) {
        int before = forward.size();
        for (Char2LongCursor cursor = cursor(); cursor.hasNext();) {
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
    public LongStream valueStream() {
        return forward.valueStream();
    }

    @Override
    public Char2LongCursor cursor() {
        Char2LongCursor cursor = forward.cursor();
        return new Char2LongCursor() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
                long old = cursor.value();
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
                long old = cursor.value();
                cursor.remove();
                backward.remove(old);
            }

        };
    }

    @Override
    public Map<Character, Long> asMap() {
        return new Char2LongMapView(this);
    }

    @Override
    public Long2CharBiMap inverse() {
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
    private long bind(char key, long value, boolean force) {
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
        long old = forward.put(key, value);
        if (forward.size() == size) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Long2CharBiMap {

        @Override
        public char forcePut(long key, char value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public char get(long key) {
            return backward.get(key);
        }

        @Override
        public char getOrDefault(long key, char fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(long key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(long key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(char value) {
            return forward.containsKey(value);
        }

        @Override
        public char put(long key, char value) {
            return bind(key, value, false);
        }

        @Override
        public char putIfAbsent(long key, char value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public char remove(long key) {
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
        public char addAndGet(long key, char delta) {
            char value = (char) (backward.get(key) + delta);
            bind(key, value, false);
            return value;
        }

        @Override
        public char getAndAdd(long key, char delta) {
            char old = backward.get(key);
            bind(key, (char) (old + delta), false);
            return old;
        }

        @Override
        public char updateAndGet(long key, CharUnaryOperator update) {
            char value = update.applyAsChar(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public char getAndUpdate(long key, CharUnaryOperator update) {
            char old = backward.get(key);
            bind(key, update.applyAsChar(old), false);
            return old;
        }

        @Override
        public char computeIfAbsent(long key, LongToCharFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            char value = mapping.applyAsChar(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public char computeIfPresent(long key, LongCharToCharFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            char value = remapping.applyAsChar(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public char merge(long key, char value, CharBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            char merged = remapping.applyAsChar(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(LongCharConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(LongCharPredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(LongCharPredicate filter) {
            int before = backward.size();
            for (Long2CharCursor cursor = cursor(); cursor.hasNext();) {
                cursor.next();
                if (filter.test(cursor.key(), cursor.value())) {
                    cursor.remove();
                }
            }
            return backward.size() != before;
        }

        @Override
        public LongStream keyStream() {
            return backward.keyStream();
        }

        @Override
        public IntStream valueStream() {
            return backward.valueStream();
        }

        @Override
        public Long2CharCursor cursor() {
            Long2CharCursor cursor = backward.cursor();
            return new Long2CharCursor() {

                @Override
                public boolean hasNext() {
                    return cursor.hasNext();
                }

                @Override
                public void next() {
                    cursor.next();
                }

                @Override
                public long key() {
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
        public Map<Long, Character> asMap() {
            return new Long2CharMapView(this);
        }

        @Override
        public Char2LongBiMap inverse() {
            return Char2LongHashBiMap.this;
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
        private char bind(long key, char value, boolean force) {
            // One probe both checks the value is free and binds it
            int size = forward.size();
            long prev = forward.putIfAbsent(value, key);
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
