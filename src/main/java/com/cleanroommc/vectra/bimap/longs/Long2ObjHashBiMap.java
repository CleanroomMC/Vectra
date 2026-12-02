/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.bimap.longs;

import com.cleanroommc.vectra.api.bimap.longs.Long2ObjBiMap;
import com.cleanroommc.vectra.api.bimap.objs.Obj2LongBiMap;
import com.cleanroommc.vectra.api.function.LongObjConsumer;
import com.cleanroommc.vectra.api.function.LongObjFunction;
import com.cleanroommc.vectra.api.function.LongObjPredicate;
import com.cleanroommc.vectra.api.function.ObjLongPredicate;
import com.cleanroommc.vectra.api.function.ObjLongToLongFunction;
import com.cleanroommc.vectra.api.map.longs.Long2ObjCursor;
import com.cleanroommc.vectra.api.map.longs.Long2ObjMap;
import com.cleanroommc.vectra.api.map.objs.Obj2LongCursor;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.map.longs.Long2ObjHashMap;
import com.cleanroommc.vectra.map.objs.Obj2LongHashMap;
import com.cleanroommc.vectra.view.longs.Long2ObjMapView;
import com.cleanroommc.vectra.view.objs.Obj2LongMapView;

import java.util.Map;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.function.BiFunction;
import java.util.function.LongBinaryOperator;
import java.util.function.LongFunction;
import java.util.function.LongUnaryOperator;
import java.util.function.ObjLongConsumer;
import java.util.function.ToLongFunction;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/**
 * {@link Long2ObjBiMap} over two hash maps, {@link Long2ObjHashMap} forward and {@link Obj2LongHashMap} backward. Lookups in
 * either direction take one probe. Writes update both maps.
 *
 * <p>Modifying the bimap other than through the active cursor while iterating, or from inside a mapping function, is
 * undefined.
 *
 * @param <V> the value type
 */
public final class Long2ObjHashBiMap<V> implements Long2ObjBiMap<V> {

    private final Long2ObjHashMap<V> forward;
    private final Obj2LongHashMap<V> backward;

    /**
     * Creates an empty bimap.
     */
    public Long2ObjHashBiMap() {
        forward = new Long2ObjHashMap<>();
        backward = new Obj2LongHashMap<>();
    }

    /**
     * Creates an empty bimap that holds {@code expectedSize} entries before it resizes.
     *
     * @param expectedSize the number of entries to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that a table would exceed
     * 2<sup>30</sup> slots
     */
    public Long2ObjHashBiMap(int expectedSize) {
        forward = new Long2ObjHashMap<>(expectedSize);
        backward = new Obj2LongHashMap<>(expectedSize);
    }

    /**
     * Creates a bimap containing the entries of {@code map}.
     *
     * @param map the map whose entries to copy
     * @throws IllegalArgumentException if two keys of {@code map} share a value
     * @throws NullPointerException if {@code map} is {@code null}
     */
    public Long2ObjHashBiMap(Long2ObjMap<? extends V> map) {
        this(map.size());
        putAll(map);
    }

    private static IllegalArgumentException duplicate(Object value) {
        return new IllegalArgumentException("Value already present: " + value);
    }

    @Override
    public V forcePut(long key, V value) {
        return bind(key, value, true);
    }

    @Override
    public int size() {
        return forward.size();
    }

    @Override
    public V get(long key) {
        return forward.get(key);
    }

    @Override
    public V getOrDefault(long key, V fallback) {
        return forward.getOrDefault(key, fallback);
    }

    @Override
    public boolean containsKey(long key) {
        return forward.containsKey(key);
    }

    @Override
    public boolean containsValue(V value) {
        return backward.containsKey(value);
    }

    @Override
    public V put(long key, V value) {
        return bind(key, value, false);
    }

    @Override
    public V putIfAbsent(long key, V value) {
        V old = forward.get(key);
        return old != null ? old : bind(key, value, false);
    }

    @Override
    public V remove(long key) {
        V old = forward.remove(key);
        if (old != null) {
            backward.remove(old);
        }
        return old;
    }

    @Override
    public void clear() {
        forward.clear();
        backward.clear();
    }

    @Override
    public V computeIfAbsent(long key, LongFunction<? extends V> mapping) {
        V old = forward.get(key);
        if (old != null) {
            return old;
        }
        V value = mapping.apply(key);
        if (value != null) {
            bind(key, value, false);
        }
        return value;
    }

    @Override
    public V computeIfPresent(long key, LongObjFunction<? super V, ? extends V> remapping) {
        V old = forward.get(key);
        if (old == null) {
            return null;
        }
        V value = remapping.apply(key, old);
        if (value == null) {
            remove(key);
        } else {
            bind(key, value, false);
        }
        return value;
    }

    @Override
    public V compute(long key, LongObjFunction<? super V, ? extends V> remapping) {
        V old = forward.get(key);
        V value = remapping.apply(key, old);
        if (value == null) {
            if (old != null) {
                remove(key);
            }
        } else {
            bind(key, value, false);
        }
        return value;
    }

    @Override
    public V merge(long key, V value, BiFunction<? super V, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(value);
        V old = forward.get(key);
        V merged = old == null ? value : remapping.apply(old, value);
        if (merged == null) {
            remove(key);
        } else {
            bind(key, merged, false);
        }
        return merged;
    }

    @Override
    public void forEach(LongObjConsumer<? super V> action) {
        forward.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongObjPredicate<? super V> action) {
        return forward.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongObjPredicate<? super V> filter) {
        int before = forward.size();
        for (Long2ObjCursor<V> cursor = cursor(); cursor.hasNext();) {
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
    public Stream<V> valueStream() {
        return forward.valueStream();
    }

    @Override
    public Long2ObjCursor<V> cursor() {
        Long2ObjCursor<V> cursor = forward.cursor();
        return new Long2ObjCursor<V>() {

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
            public V value() {
                return cursor.value();
            }

            @Override
            public void value(V value) {
                Objects.requireNonNull(value);
                V old = cursor.value();
                if (old.equals(value)) {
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
                V old = cursor.value();
                cursor.remove();
                backward.remove(old);
            }

        };
    }

    @Override
    public Map<Long, V> asMap() {
        return new Long2ObjMapView<>(this);
    }

    @Override
    public Obj2LongBiMap<V> inverse() {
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
    private V bind(long key, V value, boolean force) {
        Objects.requireNonNull(value);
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
        V old = forward.put(key, value);
        if (old != null) {
            backward.remove(old);
        }
        return old;
    }

    /**
     * The inverse view over the same two maps with their roles swapped.
     */
    private final class Inverse implements Obj2LongBiMap<V> {

        @Override
        public long forcePut(V key, long value) {
            return bind(key, value, true);
        }

        @Override
        public int size() {
            return backward.size();
        }

        @Override
        public long get(V key) {
            return backward.get(key);
        }

        @Override
        public long getOrDefault(V key, long fallback) {
            return backward.getOrDefault(key, fallback);
        }

        @Override
        public OptionalLong getOptional(V key) {
            return backward.getOptional(key);
        }

        @Override
        public boolean containsKey(V key) {
            return backward.containsKey(key);
        }

        @Override
        public boolean containsValue(long value) {
            return forward.containsKey(value);
        }

        @Override
        public long put(V key, long value) {
            return bind(key, value, false);
        }

        @Override
        public long putIfAbsent(V key, long value) {
            return backward.containsKey(key) ? backward.get(key) : bind(key, value, false);
        }

        @Override
        public long remove(V key) {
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
        public long addAndGet(V key, long delta) {
            long value = backward.get(key) + delta;
            bind(key, value, false);
            return value;
        }

        @Override
        public long getAndAdd(V key, long delta) {
            long old = backward.get(key);
            bind(key, old + delta, false);
            return old;
        }

        @Override
        public long updateAndGet(V key, LongUnaryOperator update) {
            long value = update.applyAsLong(backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public long getAndUpdate(V key, LongUnaryOperator update) {
            long old = backward.get(key);
            bind(key, update.applyAsLong(old), false);
            return old;
        }

        @Override
        public long computeIfAbsent(V key, ToLongFunction<? super V> mapping) {
            if (backward.containsKey(key)) {
                return backward.get(key);
            }
            long value = mapping.applyAsLong(key);
            bind(key, value, false);
            return value;
        }

        @Override
        public long computeIfPresent(V key, ObjLongToLongFunction<? super V> remapping) {
            if (!backward.containsKey(key)) {
                return 0;
            }
            long value = remapping.applyAsLong(key, backward.get(key));
            bind(key, value, false);
            return value;
        }

        @Override
        public long merge(V key, long value, LongBinaryOperator remapping) {
            if (!backward.containsKey(key)) {
                bind(key, value, false);
                return value;
            }
            long merged = remapping.applyAsLong(backward.get(key), value);
            bind(key, merged, false);
            return merged;
        }

        @Override
        public void forEach(ObjLongConsumer<? super V> action) {
            backward.forEach(action);
        }

        @Override
        public boolean forEachWhile(ObjLongPredicate<? super V> action) {
            return backward.forEachWhile(action);
        }

        @Override
        public boolean removeIf(ObjLongPredicate<? super V> filter) {
            int before = backward.size();
            for (Obj2LongCursor<V> cursor = cursor(); cursor.hasNext();) {
                cursor.next();
                if (filter.test(cursor.key(), cursor.value())) {
                    cursor.remove();
                }
            }
            return backward.size() != before;
        }

        @Override
        public Stream<V> keyStream() {
            return backward.keyStream();
        }

        @Override
        public LongStream valueStream() {
            return backward.valueStream();
        }

        @Override
        public Obj2LongCursor<V> cursor() {
            Obj2LongCursor<V> cursor = backward.cursor();
            return new Obj2LongCursor<V>() {

                @Override
                public boolean hasNext() {
                    return cursor.hasNext();
                }

                @Override
                public void next() {
                    cursor.next();
                }

                @Override
                public V key() {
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
        public Map<V, Long> asMap() {
            return new Obj2LongMapView<>(this);
        }

        @Override
        public Long2ObjBiMap<V> inverse() {
            return Long2ObjHashBiMap.this;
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
        private long bind(V key, long value, boolean force) {
            // One probe both checks the value is free and binds it
            int size = forward.size();
            V prev = forward.putIfAbsent(value, key);
            if (forward.size() == size) {
                if (prev.equals(key)) {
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
