/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.longs;

import com.cleanroommc.vectra.api.bimap.longs.Long2ShortBiMap;
import com.cleanroommc.vectra.api.bimap.shorts.Short2LongBiMap;
import com.cleanroommc.vectra.api.function.LongShortConsumer;
import com.cleanroommc.vectra.api.function.LongShortPredicate;
import com.cleanroommc.vectra.api.function.LongShortToShortFunction;
import com.cleanroommc.vectra.api.function.LongToShortFunction;
import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortLongConsumer;
import com.cleanroommc.vectra.api.function.ShortLongPredicate;
import com.cleanroommc.vectra.api.function.ShortLongToLongFunction;
import com.cleanroommc.vectra.api.function.ShortToLongFunction;
import com.cleanroommc.vectra.api.function.ShortUnaryOperator;
import com.cleanroommc.vectra.api.map.longs.Long2ShortCursor;
import com.cleanroommc.vectra.api.map.longs.Long2ShortMap;
import com.cleanroommc.vectra.api.map.shorts.Short2LongCursor;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.longs.Long2ShortHashMap;
import com.cleanroommc.vectra.map.shorts.Short2LongHashMap;
import com.cleanroommc.vectra.view.longs.Long2ShortMapView;
import com.cleanroommc.vectra.view.shorts.Short2LongMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * {@link Long2ShortBiMap} over two hash maps, {@link Long2ShortHashMap} forward and {@link Short2LongHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Long2ShortHashBiMap implements Long2ShortBiMap {

    private final Long2ShortHashMap forward;
    private final Short2LongHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Long2ShortHashBiMap() {
        forward = new Long2ShortHashMap();
        backward = new Short2LongHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Long2ShortHashBiMap(int expectedSize) {
        forward = new Long2ShortHashMap(expectedSize);
        backward = new Short2LongHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Long2ShortHashBiMap(Long2ShortMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public short forcePut(long key, short value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public short get(long key) {
        return forward.get(key);
    }

    @Override
    public short getOrDefault(long key, short fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalInt getOptional(long key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(long key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(short value) {
        return backward.containsKey(value);
    }

    @Override
    public short put(long key, short value) {
        return bind(key, value, false);
    }

    @Override
    public short putIfAbsent(long key, short value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public short remove(long key) {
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
    public short addAndGet(long key, short delta) {
        short value = (short) (forward.get(key) + delta);
        bind(key, value, false);
        return value;
    }

    @Override
    public short getAndAdd(long key, short delta) {
        short old = forward.get(key);
        bind(key, (short) (old + delta), false);
        return old;
    }

    @Override
    public short updateAndGet(long key, ShortUnaryOperator update) {
        short value = update.applyAsShort(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public short getAndUpdate(long key, ShortUnaryOperator update) {
        short old = forward.get(key);
        bind(key, update.applyAsShort(old), false);
        return old;
    }

    @Override
    public short computeIfAbsent(long key, LongToShortFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        short value = mapping.applyAsShort(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public short computeIfPresent(long key, LongShortToShortFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        short value = remapping.applyAsShort(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public short merge(long key, short value, ShortBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        short merged = remapping.applyAsShort(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(LongShortConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongShortPredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongShortPredicate filter) {
        int before = forward.size();
        for (Long2ShortCursor cursor = cursor(); cursor.hasNext();) {
            cursor.next();
            if (filter.test(cursor.key(), cursor.value())) {
                cursor.remove();
            }
        }
        return forward.size() != before;
    }

    @Override
    public LongStream keyStream() {
        return forward.keyStream();
    }

    @Override
    public IntStream valueStream() {
        return forward.valueStream();
    }

    @Override
    public Long2ShortCursor cursor() {
        Long2ShortCursor cursor = forward.cursor();
        return new Long2ShortCursor() {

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
    public Map<Long, Short> asMap() {
        return new Long2ShortMapView(this);
    }

    @Override
    public Short2LongBiMap inverse() {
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
    private short bind(long key, short value, boolean force) {
        // One probe both checks the value is free and binds it
        int size = backward.size();
        long prev = backward.putIfAbsent(value, key);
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
    private final class Inverse implements Short2LongBiMap {

        @Override
        public long forcePut(short key, long value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public long get(short key) {
            return backward.get(key);
        }

        @Override
        public long getOrDefault(short key, long fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalLong getOptional(short key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(short key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(long value) {
            return forward.containsKey(value);
        }

        @Override
        public long put(short key, long value) {
            return bind(key, value, false);
        }

        @Override
        public long putIfAbsent(short key, long value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public long remove(short key) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            long old = backward.remove(key);
            forward.remove(old);
            return old;
        }

        @Override
        public void clear() {
            backward.clear();
            forward.clear();
        }

        @Override
        public long addAndGet(short key, long delta) {
            long value = backward.get(key) + delta;
            bind(key, value, false);
            return value;
        }

        @Override
        public long getAndAdd(short key, long delta) {
            long old = backward.get(key);
            bind(key, old + delta, false);
            return old;
        }

        @Override
        public long updateAndGet(short key, LongUnaryOperator update) {
            long value = update.applyAsLong(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public long getAndUpdate(short key, LongUnaryOperator update) {
            long old = backward.get(key);
            bind(key, update.applyAsLong(old), false);
            return old;
        }

        @Override
        public long computeIfAbsent(short key, ShortToLongFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            long value = mapping.applyAsLong(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public long computeIfPresent(short key, ShortLongToLongFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            long value = remapping.applyAsLong(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public long merge(short key, long value, LongBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            long merged = remapping.applyAsLong(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(ShortLongConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(ShortLongPredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(ShortLongPredicate filter) {
            int before = backward.size();
            for (Short2LongCursor cursor = cursor(); cursor.hasNext();) {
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
        public LongStream valueStream() {
            return backward.valueStream();
        }

        @Override
        public Short2LongCursor cursor() {
            Short2LongCursor cursor = backward.cursor();
            return new Short2LongCursor() {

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
                public long value() {
                    return cursor.value();
                }

                @Override
                public void value(long value) {
                    long old = cursor.value();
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
                    long old = cursor.value();
                    cursor.remove();
                    forward.remove(old);
                }

            };
        }

        @Override
        public Map<Short, Long> asMap() {
            return new Short2LongMapView(this);
        }

        @Override
        public Long2ShortBiMap inverse() {
            return Long2ShortHashBiMap.this;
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
        private long bind(short key, long value, boolean force) {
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
            long old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
