/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.shorts;

import com.cleanroommc.vectra.api.bimap.shorts.Short2ShortBiMap;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortShortConsumer;
import com.cleanroommc.vectra.api.function.ShortShortPredicate;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.shorts.Short2ShortCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2ShortMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.shorts.Short2ShortHashMap;
import com.cleanroommc.vectra.view.shorts.Short2ShortMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/**
 * {@link Short2ShortBiMap} over two hash maps, {@link Short2ShortHashMap} forward and {@link Short2ShortHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Short2ShortHashBiMap implements Short2ShortBiMap {

    private final Short2ShortHashMap forward;
    private final Short2ShortHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Short2ShortHashBiMap() {
        forward = new Short2ShortHashMap();
        backward = new Short2ShortHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Short2ShortHashBiMap(int expectedSize) {
        forward = new Short2ShortHashMap(expectedSize);
        backward = new Short2ShortHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Short2ShortHashBiMap(Short2ShortMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public short forcePut(short key, short value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public short get(short key) {
        return forward.get(key);
    }

    @Override
    public short getOrDefault(short key, short fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(short key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(short key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(short value) {
        return backward.containsKey(value);
    }

    @Override
    public short put(short key, short value) {
        return bind(key, value, false);
    }

    @Override
    public short putIfAbsent(short key, short value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public short remove(short key) {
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
    public short addAndGet(short key, short delta) {
        short value = (short) (forward.get(key) + delta);
        bind(key, value, false);
        return value;
    }

    @Override
    public short getAndAdd(short key, short delta) {
        short old = forward.get(key);
        bind(key, (short) (old + delta), false);
        return old;
    }

    @Override
    public short updateAndGet(short key, ShortUnaryOperator update) {
        short value = update.applyAsShort(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public short getAndUpdate(short key, ShortUnaryOperator update) {
        short old = forward.get(key);
        bind(key, update.applyAsShort(old), false);
        return old;
    }

    @Override
    public short computeIfAbsent(short key, ShortUnaryOperator mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        short value = mapping.applyAsShort(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public short computeIfPresent(short key, ShortBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        short value = remapping.applyAsShort(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public short merge(short key, short value, ShortBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        short merged = remapping.applyAsShort(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(ShortShortConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortShortPredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortShortPredicate filter) {
        int before = forward.size();
        for (Short2ShortCursor cursor = cursor(); cursor.hasNext();) {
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
    public Short2ShortCursor cursor() {
        Short2ShortCursor cursor = forward.cursor();
        return new Short2ShortCursor() {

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
    public Map<Short, Short> asMap() {
        return new Short2ShortMapView(this);
    }

    @Override
    public Short2ShortBiMap inverse() {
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
    private short bind(short key, short value, boolean force) {
        // One probe both checks the value is free and binds it
        int size = backward.size();
        short prev = backward.putIfAbsent(value, key);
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
    private final class Inverse implements Short2ShortBiMap {

        @Override
        public short forcePut(short key, short value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public short get(short key) {
            return backward.get(key);
        }

        @Override
        public short getOrDefault(short key, short fallback) {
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
        public boolean containsValue(short value) {
            return forward.containsKey(value);
        }

        @Override
        public short put(short key, short value) {
            return bind(key, value, false);
        }

        @Override
        public short putIfAbsent(short key, short value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public short remove(short key) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            short old = backward.remove(key);
            forward.remove(old);
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public short addAndGet(short key, short delta) {
            short value = (short) (backward.get(key) + delta);
            bind(key, value, false);
            return value;
        }

        @Override
        public short getAndAdd(short key, short delta) {
            short old = backward.get(key);
            bind(key, (short) (old + delta), false);
            return old;
        }

        @Override
        public short updateAndGet(short key, ShortUnaryOperator update) {
            short value = update.applyAsShort(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public short getAndUpdate(short key, ShortUnaryOperator update) {
            short old = backward.get(key);
            bind(key, update.applyAsShort(old), false);
            return old;
        }

        @Override
        public short computeIfAbsent(short key, ShortUnaryOperator mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            short value = mapping.applyAsShort(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public short computeIfPresent(short key, ShortBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            short value = remapping.applyAsShort(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public short merge(short key, short value, ShortBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            short merged = remapping.applyAsShort(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(ShortShortConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(ShortShortPredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(ShortShortPredicate filter) {
            int before = backward.size();
            for (Short2ShortCursor cursor = cursor(); cursor.hasNext();) {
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
        public Short2ShortCursor cursor() {
            Short2ShortCursor cursor = backward.cursor();
            return new Short2ShortCursor() {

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
                public short value() {
                    return cursor.value();
                }

                @Override
                public void value(short value) {
                    short old = cursor.value();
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
                    short old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<Short, Short> asMap() {
            return new Short2ShortMapView(this);
        }

        @Override
        public Short2ShortBiMap inverse() {
            return Short2ShortHashBiMap.this;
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
        private short bind(short key, short value, boolean force) {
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
            short old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
