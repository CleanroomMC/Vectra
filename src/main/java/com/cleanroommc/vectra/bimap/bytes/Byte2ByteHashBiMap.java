/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.bytes;

import com.cleanroommc.vectra.api.bimap.bytes.Byte2ByteBiMap;
import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteByteConsumer;
import com.cleanroommc.vectra.api.function.ByteBytePredicate;
import com.cleanroommc.vectra.api.function.ByteUnaryOperator;
import com.cleanroommc.vectra.api.map.bytes.Byte2ByteCursor;
import com.cleanroommc.vectra.api.map.bytes.Byte2ByteMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.bytes.Byte2ByteHashMap;
import com.cleanroommc.vectra.view.bytes.Byte2ByteMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/**
 * {@link Byte2ByteBiMap} over two hash maps, {@link Byte2ByteHashMap} forward and {@link Byte2ByteHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Byte2ByteHashBiMap implements Byte2ByteBiMap {

    private final Byte2ByteHashMap forward;
    private final Byte2ByteHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Byte2ByteHashBiMap() {
        forward = new Byte2ByteHashMap();
        backward = new Byte2ByteHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Byte2ByteHashBiMap(int expectedSize) {
        forward = new Byte2ByteHashMap(expectedSize);
        backward = new Byte2ByteHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Byte2ByteHashBiMap(Byte2ByteMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public byte forcePut(byte key, byte value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public byte get(byte key) {
        return forward.get(key);
    }

    @Override
    public byte getOrDefault(byte key, byte fallback) {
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
    public boolean containsValue(byte value) {
        return backward.containsKey(value);
    }

    @Override
    public byte put(byte key, byte value) {
        return bind(key, value, false);
    }

    @Override
    public byte putIfAbsent(byte key, byte value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public byte remove(byte key) {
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
    public byte addAndGet(byte key, byte delta) {
        byte value = (byte) (forward.get(key) + delta);
        bind(key, value, false);
        return value;
    }

    @Override
    public byte getAndAdd(byte key, byte delta) {
        byte old = forward.get(key);
        bind(key, (byte) (old + delta), false);
        return old;
    }

    @Override
    public byte updateAndGet(byte key, ByteUnaryOperator update) {
        byte value = update.applyAsByte(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public byte getAndUpdate(byte key, ByteUnaryOperator update) {
        byte old = forward.get(key);
        bind(key, update.applyAsByte(old), false);
        return old;
    }

    @Override
    public byte computeIfAbsent(byte key, ByteUnaryOperator mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        byte value = mapping.applyAsByte(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public byte computeIfPresent(byte key, ByteBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        byte value = remapping.applyAsByte(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public byte merge(byte key, byte value, ByteBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        byte merged = remapping.applyAsByte(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(ByteByteConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteBytePredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteBytePredicate filter) {
        int before = forward.size();
        for (Byte2ByteCursor cursor = cursor(); cursor.hasNext();) {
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
    public Byte2ByteCursor cursor() {
        Byte2ByteCursor cursor = forward.cursor();
        return new Byte2ByteCursor() {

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
    public Map<Byte, Byte> asMap() {
        return new Byte2ByteMapView(this);
    }

    @Override
    public Byte2ByteBiMap inverse() {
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
    private byte bind(byte key, byte value, boolean force) {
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
        byte old = forward.put(key, value);
        if (forward.size() == size) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Byte2ByteBiMap {

        @Override
        public byte forcePut(byte key, byte value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public byte get(byte key) {
            return backward.get(key);
        }

        @Override
        public byte getOrDefault(byte key, byte fallback) {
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
        public boolean containsValue(byte value) {
            return forward.containsKey(value);
        }

        @Override
        public byte put(byte key, byte value) {
            return bind(key, value, false);
        }

        @Override
        public byte putIfAbsent(byte key, byte value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public byte remove(byte key) {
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
        public byte addAndGet(byte key, byte delta) {
            byte value = (byte) (backward.get(key) + delta);
            bind(key, value, false);
            return value;
        }

        @Override
        public byte getAndAdd(byte key, byte delta) {
            byte old = backward.get(key);
            bind(key, (byte) (old + delta), false);
            return old;
        }

        @Override
        public byte updateAndGet(byte key, ByteUnaryOperator update) {
            byte value = update.applyAsByte(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public byte getAndUpdate(byte key, ByteUnaryOperator update) {
            byte old = backward.get(key);
            bind(key, update.applyAsByte(old), false);
            return old;
        }

        @Override
        public byte computeIfAbsent(byte key, ByteUnaryOperator mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            byte value = mapping.applyAsByte(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public byte computeIfPresent(byte key, ByteBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            byte value = remapping.applyAsByte(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public byte merge(byte key, byte value, ByteBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            byte merged = remapping.applyAsByte(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(ByteByteConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(ByteBytePredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(ByteBytePredicate filter) {
            int before = backward.size();
            for (Byte2ByteCursor cursor = cursor(); cursor.hasNext();) {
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
        public Byte2ByteCursor cursor() {
            Byte2ByteCursor cursor = backward.cursor();
            return new Byte2ByteCursor() {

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
        public Map<Byte, Byte> asMap() {
            return new Byte2ByteMapView(this);
        }

        @Override
        public Byte2ByteBiMap inverse() {
            return Byte2ByteHashBiMap.this;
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
        private byte bind(byte key, byte value, boolean force) {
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
            byte old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
