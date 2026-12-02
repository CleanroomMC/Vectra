/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.ints;

import com.cleanroommc.vectra.api.bimap.bytes.Byte2IntBiMap;
import com.cleanroommc.vectra.api.bimap.ints.Int2ByteBiMap;
import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteIntConsumer;
import com.cleanroommc.vectra.api.function.ByteIntPredicate;
import com.cleanroommc.vectra.api.function.ByteIntToIntFunction;
import com.cleanroommc.vectra.api.function.ByteToIntFunction;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.IntByteConsumer;
import com.cleanroommc.vectra.api.function.IntBytePredicate;
import com.cleanroommc.vectra.api.function.IntByteToByteFunction;
import com.cleanroommc.vectra.api.function.IntToByteFunction;
import com.cleanroommc.vectra.api.map.bytes.Byte2IntCursor;
import com.cleanroommc.vectra.api.map.ints.Int2ByteCursor;
import com.cleanroommc.vectra.api.map.ints.Int2ByteMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.bytes.Byte2IntHashMap;
import com.cleanroommc.vectra.map.ints.Int2ByteHashMap;
import com.cleanroommc.vectra.view.bytes.Byte2IntMapView;
import com.cleanroommc.vectra.view.ints.Int2ByteMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/**
 * {@link Int2ByteBiMap} over two hash maps, {@link Int2ByteHashMap} forward and {@link Byte2IntHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Int2ByteHashBiMap implements Int2ByteBiMap {

    private final Int2ByteHashMap forward;
    private final Byte2IntHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Int2ByteHashBiMap() {
        forward = new Int2ByteHashMap();
        backward = new Byte2IntHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Int2ByteHashBiMap(int expectedSize) {
        forward = new Int2ByteHashMap(expectedSize);
        backward = new Byte2IntHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Int2ByteHashBiMap(Int2ByteMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public byte forcePut(int key, byte value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public byte get(int key) {
        return forward.get(key);
    }

    @Override
    public byte getOrDefault(int key, byte fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(int key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(int key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(byte value) {
        return backward.containsKey(value);
    }

    @Override
    public byte put(int key, byte value) {
        return bind(key, value, false);
    }

    @Override
    public byte putIfAbsent(int key, byte value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public byte remove(int key) {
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
    public byte addAndGet(int key, byte delta) {
        byte value = (byte) (forward.get(key) + delta);
        bind(key, value, false);
        return value;
    }

    @Override
    public byte getAndAdd(int key, byte delta) {
        byte old = forward.get(key);
        bind(key, (byte) (old + delta), false);
        return old;
    }

    @Override
    public byte updateAndGet(int key, ByteUnaryOperator update) {
        byte value = update.applyAsByte(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public byte getAndUpdate(int key, ByteUnaryOperator update) {
        byte old = forward.get(key);
        bind(key, update.applyAsByte(old), false);
        return old;
    }

    @Override
    public byte computeIfAbsent(int key, IntToByteFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        byte value = mapping.applyAsByte(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public byte computeIfPresent(int key, IntByteToByteFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        byte value = remapping.applyAsByte(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public byte merge(int key, byte value, ByteBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        byte merged = remapping.applyAsByte(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(IntByteConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntBytePredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntBytePredicate filter) {
        int before = forward.size();
        for (Int2ByteCursor cursor = cursor(); cursor.hasNext();) {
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
    public Int2ByteCursor cursor() {
        Int2ByteCursor cursor = forward.cursor();
        return new Int2ByteCursor() {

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
    public Map<Integer, Byte> asMap() {
        return new Int2ByteMapView(this);
    }

    @Override
    public Byte2IntBiMap inverse() {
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
    private byte bind(int key, byte value, boolean force) {
        // One probe both checks the value is free and binds it
        int size = backward.size();
        int prev = backward.putIfAbsent(value, key);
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
    private final class Inverse implements Byte2IntBiMap {

        @Override
        public int forcePut(byte key, int value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public int get(byte key) {
            return backward.get(key);
        }

        @Override
        public int getOrDefault(byte key, int fallback) {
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
        public boolean containsValue(int value) {
            return forward.containsKey(value);
        }

        @Override
        public int put(byte key, int value) {
            return bind(key, value, false);
        }

        @Override
        public int putIfAbsent(byte key, int value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public int remove(byte key) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            int old = backward.remove(key);
            forward.remove(old);
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public int addAndGet(byte key, int delta) {
            int value = backward.get(key) + delta;
            bind(key, value, false);
            return value;
        }

        @Override
        public int getAndAdd(byte key, int delta) {
            int old = backward.get(key);
            bind(key, old + delta, false);
            return old;
        }

        @Override
        public int updateAndGet(byte key, IntUnaryOperator update) {
            int value = update.applyAsInt(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public int getAndUpdate(byte key, IntUnaryOperator update) {
            int old = backward.get(key);
            bind(key, update.applyAsInt(old), false);
            return old;
        }

        @Override
        public int computeIfAbsent(byte key, ByteToIntFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            int value = mapping.applyAsInt(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public int computeIfPresent(byte key, ByteIntToIntFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            int value = remapping.applyAsInt(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public int merge(byte key, int value, IntBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            int merged = remapping.applyAsInt(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(ByteIntConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(ByteIntPredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(ByteIntPredicate filter) {
            int before = backward.size();
            for (Byte2IntCursor cursor = cursor(); cursor.hasNext();) {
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
        public Byte2IntCursor cursor() {
            Byte2IntCursor cursor = backward.cursor();
            return new Byte2IntCursor() {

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
                public int value() {
                    return cursor.value();
                }

                @Override
                public void value(int value) {
                    int old = cursor.value();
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
                    int old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<Byte, Integer> asMap() {
            return new Byte2IntMapView(this);
        }

        @Override
        public Int2ByteBiMap inverse() {
            return Int2ByteHashBiMap.this;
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
        private int bind(byte key, int value, boolean force) {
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
            int old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
