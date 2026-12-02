/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.ints;

import com.cleanroommc.vectra.api.bimap.ints.Int2LongBiMap;
import com.cleanroommc.vectra.api.bimap.longs.Long2IntBiMap;
import com.cleanroommc.vectra.api.function.IntLongConsumer;
import com.cleanroommc.vectra.api.function.IntLongPredicate;
import com.cleanroommc.vectra.api.function.IntLongToLongFunction;
import com.cleanroommc.vectra.api.function.LongIntConsumer;
import com.cleanroommc.vectra.api.function.LongIntPredicate;
import com.cleanroommc.vectra.api.function.LongIntToIntFunction;
import com.cleanroommc.vectra.api.map.ints.Int2LongCursor;
import com.cleanroommc.vectra.api.map.ints.Int2LongMap;
import com.cleanroommc.vectra.api.map.longs.Long2IntCursor;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.ints.Int2LongHashMap;
import com.cleanroommc.vectra.map.longs.Long2IntHashMap;
import com.cleanroommc.vectra.view.ints.Int2LongMapView;
import com.cleanroommc.vectra.view.longs.Long2IntMapView;

import java.util.Map;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.function.IntBinaryOperator;
import java.util.function.IntToLongFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.LongBinaryOperator;
import java.util.function.LongToIntFunction;
import java.util.function.LongUnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * {@link Int2LongBiMap} over two hash maps, {@link Int2LongHashMap} forward and {@link Long2IntHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Int2LongHashBiMap implements Int2LongBiMap {

    private final Int2LongHashMap forward;
    private final Long2IntHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Int2LongHashBiMap() {
        forward = new Int2LongHashMap();
        backward = new Long2IntHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Int2LongHashBiMap(int expectedSize) {
        forward = new Int2LongHashMap(expectedSize);
        backward = new Long2IntHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Int2LongHashBiMap(Int2LongMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public long forcePut(int key, long value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public long get(int key) {
        return forward.get(key);
    }

    @Override
    public long getOrDefault(int key, long fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalLong getOptional(int key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(int key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(long value) {
        return backward.containsKey(value);
    }

    @Override
    public long put(int key, long value) {
        return bind(key, value, false);
    }

    @Override
    public long putIfAbsent(int key, long value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public long remove(int key) {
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
    public long addAndGet(int key, long delta) {
        long value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public long getAndAdd(int key, long delta) {
        long old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public long updateAndGet(int key, LongUnaryOperator update) {
        long value = update.applyAsLong(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public long getAndUpdate(int key, LongUnaryOperator update) {
        long old = forward.get(key);
        bind(key, update.applyAsLong(old), false);
        return old;
    }

    @Override
    public long computeIfAbsent(int key, IntToLongFunction mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        long value = mapping.applyAsLong(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public long computeIfPresent(int key, IntLongToLongFunction remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        long value = remapping.applyAsLong(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public long merge(int key, long value, LongBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        long merged = remapping.applyAsLong(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(IntLongConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntLongPredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntLongPredicate filter) {
        int before = forward.size();
        for (Int2LongCursor cursor = cursor(); cursor.hasNext();) {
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
    public Int2LongCursor cursor() {
        Int2LongCursor cursor = forward.cursor();
        return new Int2LongCursor() {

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
    public Map<Integer, Long> asMap() {
        return new Int2LongMapView(this);
    }

    @Override
    public Long2IntBiMap inverse() {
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
    private long bind(int key, long value, boolean force) {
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
        long old = forward.put(key, value);
        if (forward.size() == size) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Long2IntBiMap {

        @Override
        public int forcePut(long key, int value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public int get(long key) {
            return backward.get(key);
        }

        @Override
        public int getOrDefault(long key, int fallback) {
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
        public boolean containsValue(int value) {
            return forward.containsKey(value);
        }

        @Override
        public int put(long key, int value) {
            return bind(key, value, false);
        }

        @Override
        public int putIfAbsent(long key, int value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public int remove(long key) {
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
        public int addAndGet(long key, int delta) {
            int value = backward.get(key) + delta;
            bind(key, value, false);
            return value;
        }

        @Override
        public int getAndAdd(long key, int delta) {
            int old = backward.get(key);
            bind(key, old + delta, false);
            return old;
        }

        @Override
        public int updateAndGet(long key, IntUnaryOperator update) {
            int value = update.applyAsInt(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public int getAndUpdate(long key, IntUnaryOperator update) {
            int old = backward.get(key);
            bind(key, update.applyAsInt(old), false);
            return old;
        }

        @Override
        public int computeIfAbsent(long key, LongToIntFunction mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            int value = mapping.applyAsInt(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public int computeIfPresent(long key, LongIntToIntFunction remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            int value = remapping.applyAsInt(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public int merge(long key, int value, IntBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            int merged = remapping.applyAsInt(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(LongIntConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(LongIntPredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(LongIntPredicate filter) {
            int before = backward.size();
            for (Long2IntCursor cursor = cursor(); cursor.hasNext();) {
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
        public Long2IntCursor cursor() {
            Long2IntCursor cursor = backward.cursor();
            return new Long2IntCursor() {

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
        public Map<Long, Integer> asMap() {
            return new Long2IntMapView(this);
        }

        @Override
        public Int2LongBiMap inverse() {
            return Int2LongHashBiMap.this;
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
        private int bind(long key, int value, boolean force) {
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
            int old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
