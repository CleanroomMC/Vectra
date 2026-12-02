/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.longs;

import com.cleanroommc.vectra.api.bimap.longs.Long2LongBiMap;
import com.cleanroommc.vectra.api.function.LongLongConsumer;
import com.cleanroommc.vectra.api.function.LongLongPredicate;
import com.cleanroommc.vectra.api.map.longs.Long2LongCursor;
import com.cleanroommc.vectra.api.map.longs.Long2LongMap;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.longs.Long2LongHashMap;
import com.cleanroommc.vectra.view.longs.Long2LongMapView;

import java.util.Map;
import java.util.OptionalLong;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;
import java.util.stream.LongStream;

/**
 * {@link Long2LongBiMap} over two hash maps, {@link Long2LongHashMap} forward and {@link Long2LongHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 */
public final class Long2LongHashBiMap implements Long2LongBiMap {

    private final Long2LongHashMap forward;
    private final Long2LongHashMap backward;

    /**
     * Creates an empty bimap.
     */
    public Long2LongHashBiMap() {
        forward = new Long2LongHashMap();
        backward = new Long2LongHashMap();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Long2LongHashBiMap(int expectedSize) {
        forward = new Long2LongHashMap(expectedSize);
        backward = new Long2LongHashMap(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Long2LongHashBiMap(Long2LongMap map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public long forcePut(long key, long value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public long get(long key) {
        return forward.get(key);
    }

    @Override
    public long getOrDefault(long key, long fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public OptionalLong getOptional(long key) {
        return forward.getOptional(key);
    }

    @Override
    public boolean containsKey(long key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(long value) {
        return backward.containsKey(value);
    }

    @Override
    public long put(long key, long value) {
        return bind(key, value, false);
    }

    @Override
    public long putIfAbsent(long key, long value) {
        return forward.containsKey(key) ? forward.get(key) : bind(key, value, false);
    }

    @Override
    public long remove(long key) {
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
    public long addAndGet(long key, long delta) {
        long value = forward.get(key) + delta;
        bind(key, value, false);
        return value;
    }

    @Override
    public long getAndAdd(long key, long delta) {
        long old = forward.get(key);
        bind(key, old + delta, false);
        return old;
    }

    @Override
    public long updateAndGet(long key, LongUnaryOperator update) {
        long value = update.applyAsLong(forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public long getAndUpdate(long key, LongUnaryOperator update) {
        long old = forward.get(key);
        bind(key, update.applyAsLong(old), false);
        return old;
    }

    @Override
    public long computeIfAbsent(long key, LongUnaryOperator mapping) {
        if (forward.containsKey(key)) {
            return forward.get(key);
        }
        long value = mapping.applyAsLong(key);
        bind(key, value, false);
        return value;
    }

    @Override
    public long computeIfPresent(long key, LongBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            return 0;
        }
        long value = remapping.applyAsLong(key, forward.get(key));
        bind(key, value, false);
        return value;
    }

    @Override
    public long merge(long key, long value, LongBinaryOperator remapping) {
        if (!forward.containsKey(key)) {
            bind(key, value, false);
            return value;
        }
        long merged = remapping.applyAsLong(forward.get(key), value);
        bind(key, merged, false);
        return merged;
    }

    @Override
    public void forEach(LongLongConsumer action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongLongPredicate action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongLongPredicate filter) {
        int before = forward.size();
        for (Long2LongCursor cursor = cursor(); cursor.hasNext();) {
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
    public LongStream valueStream() {
        return forward.valueStream();
    }

    @Override
    public Long2LongCursor cursor() {
        Long2LongCursor cursor = forward.cursor();
        return new Long2LongCursor() {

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
    public Map<Long, Long> asMap() {
        return new Long2LongMapView(this);
    }

    @Override
    public Long2LongBiMap inverse() {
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
    private long bind(long key, long value, boolean force) {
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
        long old = forward.put(key, value);
        if (forward.size() == size) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Long2LongBiMap {

        @Override
        public long forcePut(long key, long value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public long get(long key) {
            return backward.get(key);
        }

        @Override
        public long getOrDefault(long key, long fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalLong getOptional(long key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(long key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(long value) {
            return forward.containsKey(value);
        }

        @Override
        public long put(long key, long value) {
            return bind(key, value, false);
        }

        @Override
        public long putIfAbsent(long key, long value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public long remove(long key) {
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
        public long addAndGet(long key, long delta) {
            long value = backward.get(key) + delta;
            bind(key, value, false);
            return value;
        }

        @Override
        public long getAndAdd(long key, long delta) {
            long old = backward.get(key);
            bind(key, old + delta, false);
            return old;
        }

        @Override
        public long updateAndGet(long key, LongUnaryOperator update) {
            long value = update.applyAsLong(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public long getAndUpdate(long key, LongUnaryOperator update) {
            long old = backward.get(key);
            bind(key, update.applyAsLong(old), false);
            return old;
        }

        @Override
        public long computeIfAbsent(long key, LongUnaryOperator mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            long value = mapping.applyAsLong(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public long computeIfPresent(long key, LongBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            long value = remapping.applyAsLong(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public long merge(long key, long value, LongBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            long merged = remapping.applyAsLong(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(LongLongConsumer action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(LongLongPredicate action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(LongLongPredicate filter) {
            int before = backward.size();
            for (Long2LongCursor cursor = cursor(); cursor.hasNext();) {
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
        public LongStream valueStream() {
            return backward.valueStream();
        }

        @Override
        public Long2LongCursor cursor() {
            Long2LongCursor cursor = backward.cursor();
            return new Long2LongCursor() {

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
        public Map<Long, Long> asMap() {
            return new Long2LongMapView(this);
        }

        @Override
        public Long2LongBiMap inverse() {
            return Long2LongHashBiMap.this;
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
        private long bind(long key, long value, boolean force) {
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
            long old = backward.put(key, value);
            if (backward.size() == size) {
                forward.remove(old);
            }
            return old;
        }

    }

}
