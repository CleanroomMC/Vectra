/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.shorts;

import com.cleanroommc.vectra.api.bimap.ints.Int2ShortBiMap;
import com.cleanroommc.vectra.api.bimap.shorts.Short2IntBiMap;
import com.cleanroommc.vectra.api.function.IntShortConsumer;
import com.cleanroommc.vectra.api.function.IntShortPredicate;
import com.cleanroommc.vectra.api.function.IntShortToShortFunction;
import com.cleanroommc.vectra.api.function.IntToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortIntConsumer;
import com.cleanroommc.vectra.api.function.ShortIntPredicate;
import com.cleanroommc.vectra.api.function.ShortIntToIntFunction;
import com.cleanroommc.vectra.api.function.ShortToIntFunction;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.ints.Int2ShortCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2IntCursor;
import com.cleanroommc.vectra.api.map.shorts.Short2IntMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.ints.Int2ShortHashMap;
import com.cleanroommc.vectra.map.shorts.Short2IntHashMap;
import com.cleanroommc.vectra.view.ints.Int2ShortMapView;
import com.cleanroommc.vectra.view.shorts.Short2IntMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/**
 * {@link Short2IntBiMap} over two hash maps, {@link Short2IntHashMap} forward and {@link Int2ShortHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Short2IntHashBiMap implements Short2IntBiMap {

    private final Short2IntHashMap forward;
    private final Int2ShortHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Short2IntHashBiMap() {
        forward = new Short2IntHashMap();
        backward = new Int2ShortHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Short2IntHashBiMap(int expectedSize) {
        forward = new Short2IntHashMap(expectedSize);
        backward = new Int2ShortHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Short2IntHashBiMap(Short2IntMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public int forcePut(short key, int value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public int get(short key) {
        return forward.get(key);
    }

    @Override
    public int getOrDefault(short key, int fallback) {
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
    public boolean containsValue(int value) {
        return backward.containsKey(value);
    }

    @Override
    public int put(short key, int value) {
        return bind(key, value, false);
    }

    @Override
    public int putIfAbsent(short key, int value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public int remove(short key) {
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
    public int addAndGet(short key, int delta) {
        int value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public int getAndAdd(short key, int delta) {
        int old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public int updateAndGet(short key, IntUnaryOperator update) {
        int value = update.applyAsInt(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public int getAndUpdate(short key, IntUnaryOperator update) {
        int old = forward.get(key);
        bind(key, update.applyAsInt(old), false);
        return old;
    }

    @Override
    public int computeIfAbsent(short key, ShortToIntFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        int value = mapping.applyAsInt(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public int computeIfPresent(short key, ShortIntToIntFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        int value = remapping.applyAsInt(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public int merge(short key, int value, IntBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        int merged = remapping.applyAsInt(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(ShortIntConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortIntPredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortIntPredicate filter) {
        int before = forward.size();
        for (Short2IntCursor cursor = cursor(); cursor.hasNext();) {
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
    public Short2IntCursor cursor() {
        Short2IntCursor cursor = forward.cursor();
        return new Short2IntCursor() {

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
    public Map<Short, Integer> asMap() {
        return new Short2IntMapView(this);
    }

    @Override
    public Int2ShortBiMap inverse() {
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
    private int bind(short key, int value, boolean force) {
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
        int old = forward.put(key, value);
        if (forward.size() == size) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Int2ShortBiMap {

        @Override
        public short forcePut(int key, short value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public short get(int key) {
            return backward.get(key);
        }

        @Override
        public short getOrDefault(int key, short fallback) {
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
        public boolean containsValue(short value) {
            return forward.containsKey(value);
        }

        @Override
        public short put(int key, short value) {
            return bind(key, value, false);
        }

        @Override
        public short putIfAbsent(int key, short value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public short remove(int key) {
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
        public short addAndGet(int key, short delta) {
            short value = (short) (backward.get(key) + delta);
            bind(key, value, false);
            return value;
        }

        @Override
        public short getAndAdd(int key, short delta) {
            short old = backward.get(key);
            bind(key, (short) (old + delta), false);
            return old;
        }

        @Override
        public short updateAndGet(int key, ShortUnaryOperator update) {
            short value = update.applyAsShort(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public short getAndUpdate(int key, ShortUnaryOperator update) {
            short old = backward.get(key);
            bind(key, update.applyAsShort(old), false);
            return old;
        }

        @Override
        public short computeIfAbsent(int key, IntToShortFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            short value = mapping.applyAsShort(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public short computeIfPresent(int key, IntShortToShortFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            short value = remapping.applyAsShort(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public short merge(int key, short value, ShortBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            short merged = remapping.applyAsShort(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(IntShortConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(IntShortPredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(IntShortPredicate filter) {
            int before = backward.size();
            for (Int2ShortCursor cursor = cursor(); cursor.hasNext();) {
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
        public Int2ShortCursor cursor() {
            Int2ShortCursor cursor = backward.cursor();
            return new Int2ShortCursor() {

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
        public Map<Integer, Short> asMap() {
            return new Int2ShortMapView(this);
        }

        @Override
        public Short2IntBiMap inverse() {
            return Short2IntHashBiMap.this;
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
        private short bind(int key, short value, boolean force) {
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
            short old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
