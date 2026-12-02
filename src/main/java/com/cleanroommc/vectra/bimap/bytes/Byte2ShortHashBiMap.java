/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.bytes;

import com.cleanroommc.vectra.api.bimap.bytes.Byte2ShortBiMap;
import com.cleanroommc.vectra.api.bimap.shorts.Short2ByteBiMap;
import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteShortConsumer;
import com.cleanroommc.vectra.api.function.ByteShortPredicate;
import com.cleanroommc.vectra.api.function.ByteShortToShortFunction;
import com.cleanroommc.vectra.api.function.ByteToShortFunction;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortByteConsumer;
import com.cleanroommc.vectra.api.function.ShortBytePredicate;
import com.cleanroommc.vectra.api.function.ShortByteToByteFunction;
import com.cleanroommc.vectra.api.function.ShortToByteFunction;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2ShortCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2ShortMap;
import com.cleanroommc.vectra.api.map.shorts.Short2ByteCursor;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.bytes.Byte2ShortHashMap;
import com.cleanroommc.vectra.map.shorts.Short2ByteHashMap;
import com.cleanroommc.vectra.view.bytes.Byte2ShortMapView;
import com.cleanroommc.vectra.view.shorts.Short2ByteMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/**
 * {@link Byte2ShortBiMap} over two hash maps, {@link Byte2ShortHashMap} forward and {@link Short2ByteHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Byte2ShortHashBiMap implements Byte2ShortBiMap {

    private final Byte2ShortHashMap forward;
    private final Short2ByteHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Byte2ShortHashBiMap() {
        forward = new Byte2ShortHashMap();
        backward = new Short2ByteHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Byte2ShortHashBiMap(int expectedSize) {
        forward = new Byte2ShortHashMap(expectedSize);
        backward = new Short2ByteHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Byte2ShortHashBiMap(Byte2ShortMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public short forcePut(byte key, short value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public short get(byte key) {
        return forward.get(key);
    }

    @Override
    public short getOrDefault(byte key, short fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(byte key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(byte key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(short value) {
        return backward.containsKey(value);
    }

    @Override
    public short put(byte key, short value) {
        return bind(key, value, false);
    }

    @Override
    public short putIfAbsent(byte key, short value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public short remove(byte key) {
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
    public short addAndGet(byte key, short delta) {
        short value = (short) (forward.get(key) + delta);
        bind(key, value, false);
        return value;
    }

    @Override
    public short getAndAdd(byte key, short delta) {
        short old = forward.get(key);
        bind(key, (short) (old + delta), false);
        return old;
    }

    @Override
    public short updateAndGet(byte key, ShortUnaryOperator update) {
        short value = update.applyAsShort(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public short getAndUpdate(byte key, ShortUnaryOperator update) {
        short old = forward.get(key);
        bind(key, update.applyAsShort(old), false);
        return old;
    }

    @Override
    public short computeIfAbsent(byte key, ByteToShortFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        short value = mapping.applyAsShort(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public short computeIfPresent(byte key, ByteShortToShortFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        short value = remapping.applyAsShort(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public short merge(byte key, short value, ShortBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        short merged = remapping.applyAsShort(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(ByteShortConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteShortPredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteShortPredicate filter) {
        int before = forward.size();
        for (Byte2ShortCursor cursor = cursor(); cursor.hasNext();) {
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
    public Byte2ShortCursor cursor() {
        Byte2ShortCursor cursor = forward.cursor();
        return new Byte2ShortCursor() {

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
    public Map<Byte, Short> asMap() {
        return new Byte2ShortMapView(this);
    }

    @Override
    public Short2ByteBiMap inverse() {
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
    private short bind(byte key, short value, boolean force) {
        // One probe both checks the value is free and binds it
        int size = backward.size();
        byte prev = backward.putIfAbsent(value, key);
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
        short old = forward.put(key, value);
        if (forward.size() == size) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Short2ByteBiMap {

        @Override
        public byte forcePut(short key, byte value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public byte get(short key) {
            return backward.get(key);
        }

        @Override
        public byte getOrDefault(short key, byte fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalInt getOptional(short key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(short key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(byte value) {
            return forward.containsKey(value);
        }

        @Override
        public byte put(short key, byte value) {
            return bind(key, value, false);
        }

        @Override
        public byte putIfAbsent(short key, byte value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public byte remove(short key) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            byte old = backward.remove(key);
            forward.remove(old);
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public byte addAndGet(short key, byte delta) {
            byte value = (byte) (backward.get(key) + delta);
            bind(key, value, false);
            return value;
        }

        @Override
        public byte getAndAdd(short key, byte delta) {
            byte old = backward.get(key);
            bind(key, (byte) (old + delta), false);
            return old;
        }

        @Override
        public byte updateAndGet(short key, ByteUnaryOperator update) {
            byte value = update.applyAsByte(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public byte getAndUpdate(short key, ByteUnaryOperator update) {
            byte old = backward.get(key);
            bind(key, update.applyAsByte(old), false);
            return old;
        }

        @Override
        public byte computeIfAbsent(short key, ShortToByteFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            byte value = mapping.applyAsByte(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public byte computeIfPresent(short key, ShortByteToByteFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            byte value = remapping.applyAsByte(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public byte merge(short key, byte value, ByteBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            byte merged = remapping.applyAsByte(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(ShortByteConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(ShortBytePredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(ShortBytePredicate filter) {
            int before = backward.size();
            for (Short2ByteCursor cursor = cursor(); cursor.hasNext();) {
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
        public Short2ByteCursor cursor() {
            Short2ByteCursor cursor = backward.cursor();
            return new Short2ByteCursor() {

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
                public byte value() {
                    return cursor.value();
                }

                @Override
                public void value(byte value) {
                    byte old = cursor.value();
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
                    byte old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<Short, Byte> asMap() {
            return new Short2ByteMapView(this);
        }

        @Override
        public Byte2ShortBiMap inverse() {
            return Byte2ShortHashBiMap.this;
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
        private byte bind(short key, byte value, boolean force) {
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
            size = backward.size();
            byte old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
